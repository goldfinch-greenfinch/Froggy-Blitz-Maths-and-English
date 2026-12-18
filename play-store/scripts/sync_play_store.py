#!/usr/bin/env python3
"""
Froggy Blitz — Google Play "Store Listing as Code" validator & publisher.

Validates local Play Store metadata, release notes, and graphics against Google Play
policy and asset constraints, then syncs changes to Google Play Console via the
Google Play Developer API v3 using Application Default Credentials (works natively
with GitHub Actions OIDC / Workload Identity Federation).

Usage:
  # Offline validation only (no credentials or external packages required):
  python3 play-store/scripts/sync_play_store.py --validate-only

  # Validate against Play Console API without committing:
  python3 play-store/scripts/sync_play_store.py --package-name com.froggyblitz.app.jxdyyp --dry-run

  # Sync and commit changes to Google Play Console:
  python3 play-store/scripts/sync_play_store.py --package-name com.froggyblitz.app.jxdyyp
"""

from __future__ import annotations

import argparse
import hashlib
import json
import mimetypes
import re
import struct
import sys
from pathlib import Path
from typing import Any

PLAY_STORE_SCOPES = ["https://www.googleapis.com/auth/androidpublisher"]

MAX_TITLE_CHARS = 30
MAX_SHORT_DESC_CHARS = 80
MAX_FULL_DESC_CHARS = 4000
MAX_WHATSNEW_CHARS = 500

BANNED_TITLE_TERMS = (
    "free",
    "best",
    "#1",
    "download now",
)

SUPPORTED_IMAGE_TYPES = (
    "icon",
    "featureGraphic",
    "phoneScreenshots",
    "sevenInchScreenshots",
    "tenInchScreenshots",
    "tvBanner",
    "tvScreenshots",
    "wearScreenshots",
)

SCREENSHOT_IMAGE_TYPES = {
    "phoneScreenshots",
    "sevenInchScreenshots",
    "tenInchScreenshots",
    "tvScreenshots",
    "wearScreenshots",
}

IMAGE_EXTENSIONS = {".png", ".jpg", ".jpeg"}
LOCALE_PATTERN = re.compile(r"^[a-z]{2,3}(-[A-Z0-9]{2,4})?$")


def read_image_info(path: Path) -> tuple[str, int, int, bool]:
    """Return (format, width, height, has_alpha) for PNG or JPEG using stdlib only."""
    data = path.read_bytes()

    # PNG: 8-byte signature + IHDR chunk
    if data[:8] == b"\x89PNG\r\n\x1a\n" and len(data) >= 26:
        width, height = struct.unpack(">II", data[16:24])
        color_type = data[25]
        # Color types 4 (grayscale+alpha) and 6 (RGBA) have an alpha channel
        has_alpha = color_type in (4, 6)
        return ("PNG", width, height, has_alpha)

    # JPEG: SOI marker (0xFFD8) followed by segments until SOF marker
    if data[:2] == b"\xff\xd8":
        pos = 2
        length = len(data)
        while pos + 4 <= length:
            if data[pos] != 0xFF:
                break
            while pos < length and data[pos] == 0xFF:
                pos += 1
            if pos >= length:
                break
            marker = data[pos]
            pos += 1
            if marker in (0xD8, 0xD9, 0x01) or (0xD0 <= marker <= 0xD7):
                continue
            if pos + 2 > length:
                break
            seg_len = struct.unpack(">H", data[pos : pos + 2])[0]
            if seg_len < 2 or pos + seg_len > length:
                break
            # SOF0..SOF15 except DHT (0xC4), JPG (0xC8), DAC (0xCC)
            if 0xC0 <= marker <= 0xCF and marker not in (0xC4, 0xC8, 0xCC):
                if pos + 7 <= length:
                    height, width = struct.unpack(">HH", data[pos + 3 : pos + 7])
                    return ("JPEG", width, height, False)
                break
            pos += seg_len

    raise ValueError(f"Unsupported or corrupted image format: {path}")


def list_image_files(directory: Path) -> list[Path]:
    if not directory.is_dir():
        return []
    return sorted(
        p for p in directory.iterdir()
        if p.is_file() and p.suffix.lower() in IMAGE_EXTENSIONS
    )


def resolve_locale_images(play_store_dir: Path, locale: str, image_type: str) -> list[Path]:
    """Use locale-specific images if present; otherwise fall back to shared play-store/images/."""
    locale_dir = play_store_dir / "listings" / locale / "images" / image_type
    locale_files = list_image_files(locale_dir)
    if locale_files:
        return locale_files
    shared_dir = play_store_dir / "images" / image_type
    return list_image_files(shared_dir)


def sha256_file(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest().lower()


def validate_image_set(
    image_type: str,
    files: list[Path],
    context_label: str,
    errors: list[str],
    warnings: list[str],
) -> None:
    if not files:
        return

    if image_type in ("icon", "featureGraphic", "tvBanner") and len(files) > 1:
        errors.append(
            f"[{context_label}/{image_type}] Expected at most 1 file, found {len(files)}."
        )

    if image_type in SCREENSHOT_IMAGE_TYPES:
        if len(files) > 8:
            errors.append(
                f"[{context_label}/{image_type}] Google Play allows at most 8 screenshots, found {len(files)}."
            )
        elif len(files) == 1:
            warnings.append(
                f"[{context_label}/{image_type}] Only 1 screenshot found; Play Console typically requires at least 2."
            )

    for img_path in files:
        size_bytes = img_path.stat().st_size
        try:
            fmt, width, height, has_alpha = read_image_info(img_path)
        except ValueError as exc:
            errors.append(f"[{context_label}/{image_type}] {exc}")
            continue

        if image_type == "icon":
            if fmt != "PNG":
                errors.append(f"[{img_path}] Play Store icon must be a PNG (found {fmt}).")
            if (width, height) != (512, 512):
                errors.append(f"[{img_path}] Play Store icon must be 512x512 px (found {width}x{height}).")
            if size_bytes > 1024 * 1024:
                errors.append(f"[{img_path}] Play Store icon exceeds 1 MB ({size_bytes} bytes).")

        elif image_type == "featureGraphic":
            if (width, height) != (1024, 500):
                errors.append(f"[{img_path}] featureGraphic must be 1024x500 px (found {width}x{height}).")
            if fmt == "PNG" and has_alpha:
                errors.append(f"[{img_path}] featureGraphic must be a 24-bit PNG (no alpha) or JPEG.")
            if size_bytes > 15 * 1024 * 1024:
                errors.append(f"[{img_path}] featureGraphic exceeds 15 MB ({size_bytes} bytes).")

        elif image_type == "tvBanner":
            if (width, height) != (1280, 720):
                errors.append(f"[{img_path}] tvBanner must be 1280x720 px (found {width}x{height}).")
            if fmt == "PNG" and has_alpha:
                errors.append(f"[{img_path}] tvBanner must be a 24-bit PNG (no alpha) or JPEG.")

        elif image_type in SCREENSHOT_IMAGE_TYPES:
            min_side = min(width, height)
            max_side = max(width, height)
            if fmt == "PNG" and has_alpha:
                errors.append(f"[{img_path}] Screenshot must be a 24-bit PNG (no alpha) or JPEG.")
            if min_side < 320 or max_side > 3840:
                errors.append(
                    f"[{img_path}] Screenshot dimensions must be between 320 and 3840 px (found {width}x{height})."
                )
            if min_side > 0 and (max_side / min_side) > 2.0:
                errors.append(
                    f"[{img_path}] Screenshot aspect ratio exceeds 2:1 ({width}x{height})."
                )
            if size_bytes > 8 * 1024 * 1024:
                errors.append(f"[{img_path}] Screenshot exceeds 8 MB ({size_bytes} bytes).")


def load_and_validate(play_store_dir: Path) -> tuple[dict[str, Any], dict[str, dict[str, str]], list[str], list[str]]:
    errors: list[str] = []
    warnings: list[str] = []

    # 1. Validate details.json
    details: dict[str, Any] = {}
    details_path = play_store_dir / "details.json"
    if details_path.is_file():
        try:
            raw_details = json.loads(details_path.read_text(encoding="utf-8"))
            if not isinstance(raw_details, dict):
                errors.append(f"[{details_path}] Must contain a JSON object.")
            else:
                allowed_keys = {"defaultLanguage", "contactEmail", "contactWebsite", "contactPhone"}
                unknown = set(raw_details.keys()) - allowed_keys
                if unknown:
                    errors.append(f"[{details_path}] Unknown keys: {', '.join(sorted(unknown))}")
                for key, val in raw_details.items():
                    if val is None:
                        continue
                    if not isinstance(val, str):
                        errors.append(f"[{details_path}] '{key}' must be a string.")
                        continue
                    cleaned = val.strip()
                    if not cleaned:
                        continue
                    if key == "contactEmail" and "@" not in cleaned:
                        errors.append(f"[{details_path}] Invalid contactEmail: {cleaned}")
                    if key == "contactWebsite" and not cleaned.startswith(("https://", "http://")):
                        errors.append(f"[{details_path}] contactWebsite must start with https:// or http://")
                    if key == "defaultLanguage" and not LOCALE_PATTERN.match(cleaned):
                        errors.append(f"[{details_path}] Invalid BCP-47 defaultLanguage: {cleaned}")
                    details[key] = cleaned
        except json.JSONDecodeError as exc:
            errors.append(f"[{details_path}] Invalid JSON: {exc}")

    # 2. Validate localized listings
    listings_dir = play_store_dir / "listings"
    listings: dict[str, dict[str, str]] = {}
    if not listings_dir.is_dir():
        errors.append(f"Missing listings directory: {listings_dir}")
    else:
        locale_dirs = sorted(p for p in listings_dir.iterdir() if p.is_dir())
        if not locale_dirs:
            errors.append(f"No locale folders found under {listings_dir}")

        for locale_dir in locale_dirs:
            locale = locale_dir.name
            if not LOCALE_PATTERN.match(locale):
                errors.append(f"[{locale_dir}] Invalid BCP-47 locale folder name '{locale}'.")
                continue

            title_path = locale_dir / "title.txt"
            short_path = locale_dir / "short_description.txt"
            full_path = locale_dir / "full_description.txt"
            video_path = locale_dir / "video.txt"

            missing = [p.name for p in (title_path, short_path, full_path) if not p.is_file()]
            if missing:
                errors.append(f"[{locale}] Missing required listing files: {', '.join(missing)}")
                continue

            title = title_path.read_text(encoding="utf-8").strip()
            short_desc = short_path.read_text(encoding="utf-8").strip()
            full_desc = full_path.read_text(encoding="utf-8").strip()

            if not title or len(title) > MAX_TITLE_CHARS:
                errors.append(
                    f"[{locale}/title.txt] Title must be 1..{MAX_TITLE_CHARS} chars (found {len(title)})."
                )
            if title and title == title.upper() and any(ch.isalpha() for ch in title):
                errors.append(f"[{locale}/title.txt] Title must not be ALL CAPS (Play metadata policy).")
            lowered_title = title.lower()
            for term in BANNED_TITLE_TERMS:
                if re.search(rf"(^|\W){re.escape(term)}(\W|$)", lowered_title):
                    errors.append(
                        f"[{locale}/title.txt] Title contains restricted promotional term '{term}'."
                    )

            if not short_desc or len(short_desc) > MAX_SHORT_DESC_CHARS:
                errors.append(
                    f"[{locale}/short_description.txt] Short description must be 1..{MAX_SHORT_DESC_CHARS} chars (found {len(short_desc)})."
                )

            if not full_desc or len(full_desc) > MAX_FULL_DESC_CHARS:
                errors.append(
                    f"[{locale}/full_description.txt] Full description must be 1..{MAX_FULL_DESC_CHARS} chars (found {len(full_desc)})."
                )

            listing_payload: dict[str, str] = {
                "title": title,
                "shortDescription": short_desc,
                "fullDescription": full_desc,
            }

            if video_path.is_file():
                video_url = video_path.read_text(encoding="utf-8").strip()
                if video_url and not video_url.startswith(("https://", "http://")):
                    errors.append(f"[{locale}/video.txt] Video URL must start with https:// or http://")
                listing_payload["video"] = video_url

            listings[locale] = listing_payload

            # Validate resolved images for this locale
            for image_type in SUPPORTED_IMAGE_TYPES:
                files = resolve_locale_images(play_store_dir, locale, image_type)
                validate_image_set(image_type, files, locale, errors, warnings)

    # Ensure defaultLanguage (if specified) exists in listings
    default_lang = details.get("defaultLanguage")
    if default_lang and default_lang not in listings:
        errors.append(
            f"[details.json] defaultLanguage '{default_lang}' has no matching folder in play-store/listings/."
        )

    # 3. Validate shared images directory directly (even if no locale overrides it)
    for image_type in SUPPORTED_IMAGE_TYPES:
        shared_files = list_image_files(play_store_dir / "images" / image_type)
        validate_image_set(image_type, shared_files, "shared", errors, warnings)

    # 4. Validate release notes (play-store/whatsnew/whatsnew-<locale>)
    whatsnew_dir = play_store_dir / "whatsnew"
    if whatsnew_dir.is_dir():
        for entry in sorted(whatsnew_dir.iterdir()):
            if not entry.is_file() or entry.name.startswith("."):
                continue
            if not entry.name.startswith("whatsnew-"):
                errors.append(
                    f"[{entry}] Files in play-store/whatsnew/ must be named 'whatsnew-<LOCALE>' with no extension."
                )
                continue
            locale = entry.name.removeprefix("whatsnew-")
            if not LOCALE_PATTERN.match(locale):
                errors.append(
                    f"[{entry}] Invalid locale '{locale}' in filename (do not add a .txt extension)."
                )
            text = entry.read_text(encoding="utf-8").strip()
            if not text or len(text) > MAX_WHATSNEW_CHARS:
                errors.append(
                    f"[{entry}] Release notes must be 1..{MAX_WHATSNEW_CHARS} chars (found {len(text)})."
                )

    return details, listings, errors, warnings


def sync_to_google_play(
    package_name: str,
    play_store_dir: Path,
    details: dict[str, Any],
    listings: dict[str, dict[str, str]],
    *,
    dry_run: bool,
    skip_images: bool,
    force_images: bool,
    changes_not_sent_for_review: bool,
) -> None:
    import google.auth
    from googleapiclient.discovery import build
    from googleapiclient.errors import HttpError
    from googleapiclient.http import MediaFileUpload

    credentials, _ = google.auth.default(scopes=PLAY_STORE_SCOPES)
    service = build("androidpublisher", "v3", credentials=credentials, cache_discovery=False)

    print(f"Creating Google Play edit for {package_name}...")
    edit = service.edits().insert(body={}, packageName=package_name).execute()
    edit_id = edit["id"]
    print(f"Edit created: {edit_id}")

    try:
        # 1. Sync localized listings first (required before switching defaultLanguage, if set)
        for locale, payload in listings.items():
            print(f"Updating store listing [{locale}]: title='{payload['title']}' ({len(payload['title'])} chars)")
            service.edits().listings().update(
                packageName=package_name,
                editId=edit_id,
                language=locale,
                body=payload,
            ).execute()

        # 2. Sync app contact details (patch only provided non-empty fields)
        if details:
            print(f"Patching app details: {', '.join(sorted(details.keys()))}")
            service.edits().details().patch(
                packageName=package_name,
                editId=edit_id,
                body=details,
            ).execute()

        # 3. Sync store graphics & screenshots (only non-empty categories; idempotent via SHA-256)
        if skip_images:
            print("Skipping image sync (--skip-images enabled).")
        else:
            for locale in listings:
                for image_type in SUPPORTED_IMAGE_TYPES:
                    local_files = resolve_locale_images(play_store_dir, locale, image_type)
                    if not local_files:
                        continue

                    local_hashes = [sha256_file(p) for p in local_files]
                    remote_resp = (
                        service.edits()
                        .images()
                        .list(
                            packageName=package_name,
                            editId=edit_id,
                            language=locale,
                            imageType=image_type,
                        )
                        .execute()
                    )
                    remote_images = remote_resp.get("images", [])
                    remote_hashes = [
                        (img.get("sha256") or "").lower() for img in remote_images
                    ]

                    if not force_images and remote_hashes == local_hashes:
                        print(f"Unchanged images [{locale}/{image_type}] ({len(local_files)} file(s)) — skipping upload.")
                        continue

                    if remote_images:
                        print(f"Replacing {len(remote_images)} existing image(s) for [{locale}/{image_type}]...")
                        service.edits().images().deleteall(
                            packageName=package_name,
                            editId=edit_id,
                            language=locale,
                            imageType=image_type,
                        ).execute()

                    for img_path in local_files:
                        mime_type, _ = mimetypes.guess_type(img_path.name)
                        mime_type = mime_type or "image/png"
                        print(f"Uploading [{locale}/{image_type}] {img_path.name}...")
                        media = MediaFileUpload(str(img_path), mimetype=mime_type, resumable=False)
                        service.edits().images().upload(
                            packageName=package_name,
                            editId=edit_id,
                            language=locale,
                            imageType=image_type,
                            media_body=media,
                        ).execute()

        # 4. Validate or commit edit
        if dry_run:
            print("Dry-run mode: validating edit against Google Play API...")
            service.edits().validate(packageName=package_name, editId=edit_id).execute()
            print("Google Play edit validation PASSED! Deleting temporary dry-run edit...")
            service.edits().delete(packageName=package_name, editId=edit_id).execute()
            print("Dry-run complete (no changes committed).")
        else:
            print(
                f"Committing edit {edit_id} (changesNotSentForReview={changes_not_sent_for_review})..."
            )
            service.edits().commit(
                packageName=package_name,
                editId=edit_id,
                changesNotSentForReview=changes_not_sent_for_review,
            ).execute()
            print("Store listing successfully committed to Google Play Console!")

    except HttpError as exc:
        print(f"Google Play API error: {exc}", file=sys.stderr)
        if "changesNotSentForReview" in str(exc) and not changes_not_sent_for_review:
            print(
                "Hint: Re-run the workflow with 'changes_not_sent_for_review' set to true "
                "to stage changes in Play Console for manual review submission.",
                file=sys.stderr,
            )
        try:
            service.edits().delete(packageName=package_name, editId=edit_id).execute()
        except Exception:
            pass
        sys.exit(1)
    except Exception:
        try:
            service.edits().delete(packageName=package_name, editId=edit_id).execute()
        except Exception:
            pass
        raise


def main() -> int:
    parser = argparse.ArgumentParser(description="Validate and sync Google Play Store listing from Git.")
    parser.add_argument(
        "--package-name",
        default="com.froggyblitz.app.jxdyyp",
        help="Android applicationId in Google Play Console.",
    )
    parser.add_argument(
        "--play-store-dir",
        default="play-store",
        help="Path to the play-store directory containing details.json, listings/, images/, and whatsnew/.",
    )
    parser.add_argument(
        "--validate-only",
        action="store_true",
        help="Validate local metadata and graphics offline without calling Google Play API.",
    )
    parser.add_argument(
        "--dry-run",
        action="store_true",
        help="Send changes to a temporary Play Console edit and run edits.validate without committing.",
    )
    parser.add_argument(
        "--skip-images",
        action="store_true",
        help="Sync only text metadata and contact details; skip uploading icons, feature graphics, and screenshots.",
    )
    parser.add_argument(
        "--force-images",
        action="store_true",
        help="Re-upload images even if SHA-256 hashes match what is already in Play Console.",
    )
    parser.add_argument(
        "--changes-not-sent-for-review",
        action="store_true",
        help="Commit changes to Play Console without automatically submitting them for review.",
    )
    args = parser.parse_args()

    play_store_dir = Path(args.play_store_dir).resolve()
    details, listings, errors, warnings = load_and_validate(play_store_dir)

    for warning in warnings:
        print(f"WARNING: {warning}")

    if errors:
        print("Store listing validation FAILED:", file=sys.stderr)
        for err in errors:
            print(f"  - {err}", file=sys.stderr)
        return 1

    print(
        f"Validation PASSED: {len(listings)} locale(s) ({', '.join(sorted(listings.keys()))}), "
        f"{len(details)} app detail field(s)."
    )

    if args.validate_only:
        return 0

    sync_to_google_play(
        package_name=args.package_name,
        play_store_dir=play_store_dir,
        details=details,
        listings=listings,
        dry_run=args.dry_run,
        skip_images=args.skip_images,
        force_images=args.force_images,
        changes_not_sent_for_review=args.changes_not_sent_for_review,
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
