package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.ChildProfileEntity
import com.example.data.local.frogLearningAgeMonths
import com.example.data.local.parsedEquippedAccessories
import com.example.data.local.resolvedFrogAppearance
import com.example.domain.engine.AdaptiveEngine
import com.example.domain.frog.AccessoryCategory
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.ui.components.AmphibianPondBackdrop
import com.example.ui.components.LilyPadEmblemIcon
import com.example.ui.components.LilyPadStagePodium
import com.example.ui.components.ParentPrivacyDialog
import com.example.ui.components.ProfileAvatar
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.theme.BerryPlum
import com.example.ui.theme.BerryPlumSoft
import com.example.ui.theme.FrogGold
import com.example.ui.theme.PondDeep
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SunnyAmber
import com.example.ui.theme.SunnyAmberOnSoft
import com.example.ui.theme.SunnyAmberSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfilesScreen(
    profiles: List<ChildProfileEntity>,
    onSelectProfile: (Long) -> Unit,
    onOpenCreateProfile: () -> Unit,
    onOpenEditProfile: (Long) -> Unit,
    onDeleteProfile: (Long) -> Unit,
    onTapSound: () -> Unit = {},
    onBackSound: () -> Unit = {},
    onOpenDevSampler: (() -> Unit)? = null
) {
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var profileToDelete by remember { mutableStateOf<ChildProfileEntity?>(null) }

    Scaffold(
        containerColor = Color.Transparent
    ) { innerPadding ->
        AmphibianPondBackdrop(
            accentTint = SproutEmerald,
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val topRightHudClearance = com.example.ui.components.LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 156.dp
                    // Parents & Privacy (+ emulator-only Dev QA pill) on the left so Top-Right Level & Star HUD stays unobstructed
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = topRightHudClearance),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = {
                                onTapSound()
                                showPrivacyDialog = true
                            },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                            shadowElevation = 2.dp,
                            modifier = Modifier
                                .align(Alignment.CenterVertically)
                                .minimumInteractiveComponentSize()
                                .testTag("parent_privacy_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(17.dp)
                                )
                                Text(
                                    text = stringResource(R.string.parent_privacy_button),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (onOpenDevSampler != null) {
                            Surface(
                                onClick = onOpenDevSampler,
                                shape = RoundedCornerShape(50),
                                color = SunnyAmberSoft,
                                border = BorderStroke(1.2.dp, SunnyAmber),
                                shadowElevation = 2.dp,
                                modifier = Modifier
                                    .align(Alignment.CenterVertically)
                                    .minimumInteractiveComponentSize()
                                    .testTag("dev_qa_entry_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.BugReport,
                                        contentDescription = stringResource(R.string.dev_sampler_title),
                                        tint = SunnyAmberOnSoft,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.dev_sampler_button),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = SunnyAmberOnSoft,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Editorial Botanical Pond Hero Header Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            // Serene illustrated lily-pond header banner art
                            Image(
                                painter = painterResource(id = R.drawable.img_pond_hero_banner_1797429539721),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp)
                            )
                            // Soft bottom gradient blend into card surface
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(106.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                                                MaterialTheme.colorScheme.surface
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 46.dp, bottom = 16.dp, start = 18.dp, end = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = PondDeep,
                                    modifier = Modifier
                                        .size(74.dp)
                                        .border(3.dp, FrogGold, CircleShape),
                                    shadowElevation = 8.dp
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_froggy_logo),
                                        contentDescription = stringResource(R.string.profiles_emblem_description),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = stringResource(R.string.profiles_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = stringResource(R.string.profiles_spawn_tagline),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (profiles.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            shape = RoundedCornerShape(30.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .lilyPadCornerWatermark(tint = SproutEmerald, alpha = 0.08f, topRight = true)
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Showcase 3 lively modular frogs perched above a pond lily-pad podium!
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(116.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    LilyPadStagePodium(
                                        modifier = Modifier
                                            .width(236.dp)
                                            .height(44.dp),
                                        padColor = PondLilyBright,
                                        rippleColor = SkyCerulean,
                                        animate = true
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy((-14).dp),
                                        verticalAlignment = Alignment.Bottom,
                                        modifier = Modifier.padding(bottom = 14.dp)
                                    ) {
                                        ProfileAvatar(
                                            appearance = FrogAppearance.starterPresets[8].second,
                                            equippedAccessories = EquippedAccessories(
                                                mapOf(
                                                    AccessoryCategory.EYEWEAR to "eye_cool_shades",
                                                    AccessoryCategory.BACK to "back_leaf_pack"
                                                )
                                            ),
                                            size = 78.dp,
                                            animateIdle = true
                                        )
                                        ProfileAvatar(
                                            appearance = FrogAppearance.starterPresets[0].second,
                                            equippedAccessories = EquippedAccessories(
                                                mapOf(
                                                    AccessoryCategory.HEADGEAR to "head_royal_crown",
                                                    AccessoryCategory.NECKWEAR to "neck_polka_bow",
                                                    AccessoryCategory.HELD to "held_magic_wand"
                                                )
                                            ),
                                            size = 96.dp,
                                            borderColor = FrogGold,
                                            borderWidth = 3.5.dp,
                                            animateIdle = true
                                        )
                                        ProfileAvatar(
                                            appearance = FrogAppearance.starterPresets[9].second,
                                            equippedAccessories = EquippedAccessories(
                                                mapOf(
                                                    AccessoryCategory.HEADGEAR to "head_daisy_flower",
                                                    AccessoryCategory.BACK to "back_butterfly_wings"
                                                )
                                            ),
                                            size = 78.dp,
                                            animateIdle = true
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = stringResource(R.string.profiles_empty_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Mix & match frog heads, eyes, mouths, bodies, legs, colours, textures & patterns — then unlock awesome gear with stars!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Button(
                                    onClick = onOpenCreateProfile,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(58.dp)
                                        .testTag("create_first_profile_button"),
                                    shape = RoundedCornerShape(20.dp),
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp)
                                ) {
                                    Icon(Icons.Filled.AutoFixHigh, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(R.string.profiles_spawn_frog_cta),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 158.dp),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(profiles, key = { it.id }) { profile ->
                                ProfileCard(
                                    profile = profile,
                                    onClick = { onSelectProfile(profile.id) },
                                    onEditClick = { onOpenEditProfile(profile.id) },
                                    onDeleteClick = {
                                        onTapSound()
                                        profileToDelete = profile
                                    }
                                )
                            }
                            item(key = "add_new_card") {
                                AddProfileCard(onClick = onOpenCreateProfile)
                            }
                        }
                    }
                }
            }
        }
    }

    profileToDelete?.let { target ->
        AlertDialog(
            onDismissRequest = {
                onBackSound()
                profileToDelete = null
            },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Remove ${target.name}?") },
            text = { Text("This will remove ${target.name}'s local scores, stars, and gear from this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteProfile(target.id)
                        profileToDelete = null
                    }
                ) {
                    Text("Remove", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onBackSound()
                    profileToDelete = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showPrivacyDialog) {
        ParentPrivacyDialog(onDismiss = {
            onBackSound()
            showPrivacyDialog = false
        })
    }
}

@Composable
private fun ProfileCard(
    profile: ChildProfileEntity,
    onClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val appearance = remember(profile.avatarKey, profile.equippedSkinId) { profile.resolvedFrogAppearance() }
    val equipped = remember(profile.equippedAccessories) { profile.parsedEquippedAccessories() }
    val frogAccent = Color(appearance.color.skinHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("profile_card_${profile.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.6.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .lilyPadCornerWatermark(tint = frogAccent, alpha = 0.085f, topRight = false, scaleFraction = 0.36f)
        ) {
            IconButton(
                onClick = onEditClick,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(48.dp)
                    .testTag("edit_profile_${profile.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = "Edit ${profile.name}",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(48.dp)
                    .testTag("delete_profile_${profile.id}")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete ${profile.name}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 16.dp, start = 12.dp, end = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier.height(102.dp)
                ) {
                    LilyPadStagePodium(
                        modifier = Modifier
                            .width(96.dp)
                            .height(28.dp),
                        padColor = PondLilyBright,
                        rippleColor = frogAccent,
                        animate = false
                    )
                    ProfileAvatar(
                        appearance = appearance,
                        equippedAccessories = equipped,
                        size = 90.dp,
                        borderColor = frogAccent.copy(alpha = 0.62f),
                        borderWidth = 3.dp,
                        animateIdle = true,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = appearance.shortDescription(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Current Level + Star balance badges
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, SproutEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier.testTag("profile_level_${profile.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            LilyPadEmblemIcon(size = 12.dp, tint = SproutEmerald)
                            Text(
                                text = "Lvl ${profile.levelsCompleted + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        border = BorderStroke(1.dp, SunnyAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "Stars",
                                tint = SunnyAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${profile.stars}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Frog Learning Age pill + compact Maths & English sub-badges
                val frogAgeMonths = profile.frogLearningAgeMonths()
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0xFFFFE5EE),
                    border = BorderStroke(1.dp, Color(0xFFFF5E8E).copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Cake,
                            contentDescription = "Frog Learning Age",
                            tint = Color(0xFFD81B60),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Frog Age ${AdaptiveEngine.formatMathsAgeShort(frogAgeMonths)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF9B1145)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "M ${AdaptiveEngine.formatMathsAgeShort(profile.mathsAgeMonths)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = BerryPlumSoft
                    ) {
                        Text(
                            text = "E ${AdaptiveEngine.formatMathsAgeShort(profile.englishAgeMonths)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = BerryPlum,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AddProfileCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 252.dp)
            .testTag("add_profile_button")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.44f)
        ),
        border = BorderStroke(1.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.50f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .lilyPadCornerWatermark(tint = SproutEmerald, alpha = 0.12f, topRight = true)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                shadowElevation = 4.dp,
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.profiles_spawn_new_frog_cd),
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                LilyPadEmblemIcon(size = 15.dp, tint = MaterialTheme.colorScheme.primary)
                Text(
                    text = stringResource(R.string.profiles_spawn_new_frog),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Heads, eyes, mouths & more",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f)
            )
        }
    }
}
