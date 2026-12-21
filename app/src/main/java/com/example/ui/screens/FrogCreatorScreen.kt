package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.frog.EquippedAccessories
import com.example.domain.frog.FrogAppearance
import com.example.domain.frog.FrogAppearanceUnlocks
import com.example.domain.frog.FrogBodyStyle
import com.example.domain.frog.FrogColorPalette
import com.example.domain.frog.FrogCustomizationTab
import com.example.domain.frog.FrogEyeStyle
import com.example.domain.frog.FrogHeadStyle
import com.example.domain.frog.FrogLegStyle
import com.example.domain.frog.FrogMouthStyle
import com.example.domain.frog.FrogPattern
import com.example.domain.frog.FrogTexture
import com.example.domain.frog.FrogTraitTier
import com.example.ui.components.FrogAnimationDriver
import com.example.ui.components.LilyPadStagePodium
import com.example.ui.components.ModularFrogCanvas
import com.example.ui.components.lilyPadCornerWatermark
import com.example.ui.components.rememberFrogAnimationDriver
import com.example.ui.theme.FrogGold
import com.example.ui.theme.InkCharcoal
import com.example.ui.theme.PondLilyBright
import com.example.ui.theme.SkyCerulean
import com.example.ui.theme.SkyCeruleanSoft
import com.example.ui.theme.SproutEmerald
import com.example.ui.theme.SproutEmeraldSoft
import kotlinx.coroutines.launch

@Composable
fun FrogCreatorScreen(
    title: String,
    confirmLabel: String,
    initialName: String,
    initialAppearance: FrogAppearance,
    equippedAccessories: EquippedAccessories = EquippedAccessories.EMPTY,
    canOpenWardrobe: Boolean = false,
    onOpenWardrobe: ((name: String, appearance: FrogAppearance) -> Unit)? = null,
    isInitialCreation: Boolean = false,
    levelsCompleted: Int = 0,
    preservedAppearance: FrogAppearance? = null,
    onTapSound: () -> Unit = {},
    onTabSwitchSound: () -> Unit = {},
    onEquipSound: () -> Unit = {},
    onFrogHopSound: () -> Unit = {},
    onLockedBumpSound: () -> Unit = {},
    onBack: () -> Unit,
    onConfirm: (name: String, appearance: FrogAppearance) -> Unit
) {
    BackHandler(onBack = onBack)

    var name by remember(initialName) { mutableStateOf(initialName) }
    var hasEditedName by remember(initialName) { mutableStateOf(false) }
    var showMissingNameInfo by remember(initialName) { mutableStateOf(false) }
    var appearance by remember(initialAppearance) { mutableStateOf(initialAppearance) }
    var selectedTab by remember { mutableStateOf(FrogCustomizationTab.HEAD) }
    var tapHopCount by remember { mutableIntStateOf(0) }
    var showEquippedGear by remember { mutableStateOf(true) }
    var snackbarIsError by remember { mutableStateOf(false) }

    val activeStageGear = remember(showEquippedGear, equippedAccessories) {
        if (showEquippedGear) equippedAccessories else EquippedAccessories.EMPTY
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val nameFocusRequester = remember { FocusRequester() }
    val missingNameMessage = stringResource(R.string.create_profile_name_missing_info)

    val trimmedName = name.trim()
    val isNameValid = trimmedName.isNotEmpty()
    val isNameErrorVisible = (showMissingNameInfo || hasEditedName) && !isNameValid
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f

    val unlockedTraitCount = remember(levelsCompleted) {
        FrogAppearanceUnlocks.unlockedTraitCount(levelsCompleted)
    }

    // Single shared animation driver for high-tier part tiles & preset chips (zero recomposition overhead)
    val highTierTileAnimDriver = rememberFrogAnimationDriver(animateIdle = true, reactionKey = null)
    val stageTier = remember(appearance) { appearance.highestTraitTier() }

    val presetsToShow = FrogAppearance.allPresetsByProgression

    val selectAppearance: (FrogAppearance) -> Unit = { next ->
        if (next != appearance) {
            appearance = next
            onEquipSound()
        } else {
            onTapSound()
        }
    }

    val showLockedNotice: (String, Int) -> Unit = { traitName, requiredLevels ->
        onLockedBumpSound()
        val remaining = (requiredLevels - levelsCompleted).coerceAtLeast(1)
        val message = if (levelsCompleted == 0) {
            "Complete $requiredLevels Maths & English levels to unlock $traitName!"
        } else {
            "Complete $remaining more level${if (remaining == 1) "" else "s"} (Lvl $requiredLevels) to unlock $traitName!"
        }
        snackbarIsError = false
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val attemptConfirm: () -> Unit = {
        if (isNameValid) {
            onConfirm(trimmedName, appearance)
        } else {
            onLockedBumpSound()
            showMissingNameInfo = true
            hasEditedName = true
            snackbarIsError = true
            nameFocusRequester.requestFocus()
            coroutineScope.launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                snackbarHostState.showSnackbar(
                    message = missingNameMessage,
                    duration = SnackbarDuration.Short
                )
            }
        }
    }

    val stageBrush = if (isDarkTheme) {
        Brush.verticalGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.80f),
                Color(appearance.color.skinDarkHex).copy(alpha = 0.55f),
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                SkyCeruleanSoft.copy(alpha = 0.72f),
                Color(appearance.color.badgeBgHex).copy(alpha = 0.85f),
                SproutEmeraldSoft.copy(alpha = 0.65f)
            )
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                val containerColor = if (snackbarIsError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                }
                val contentColor = if (snackbarIsError) {
                    MaterialTheme.colorScheme.onErrorContainer
                } else {
                    MaterialTheme.colorScheme.onSecondaryContainer
                }
                val iconTint = if (snackbarIsError) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.secondary
                }
                Snackbar(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag(if (snackbarIsError) "missing_name_snackbar" else "locked_trait_snackbar"),
                    shape = RoundedCornerShape(16.dp),
                    containerColor = containerColor,
                    contentColor = contentColor
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (snackbarIsError) Icons.Filled.Info else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = data.visuals.message,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = contentColor
                        )
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (canOpenWardrobe && onOpenWardrobe != null) {
                        Surface(
                            onClick = { onOpenWardrobe(trimmedName.ifEmpty { initialName }, appearance) },
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("creator_wardrobe_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Checkroom,
                                    contentDescription = "Frog Wardrobe",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Gear",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }

                    Button(
                        onClick = attemptConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("save_profile_button"),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isNameValid) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                            },
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(
                            text = confirmLabel,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
            ) {
                // Top Live Frog Pond Stage Banner with clean curved bottom edge & lily-pad podium
                Surface(
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(stageBrush)
                            .lilyPadCornerWatermark(
                                tint = Color(appearance.color.skinHex),
                                alpha = 0.10f,
                                topRight = true,
                                scaleFraction = 0.30f
                            )
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val topRightHudClearance = com.example.ui.components.LocalTopRightHudWidth.current.takeIf { it > 0.dp } ?: 152.dp
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(end = topRightHudClearance),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                    border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                                    shadowElevation = 2.dp
                                ) {
                                    IconButton(
                                        onClick = onBack,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("creator_back_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back",
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isInitialCreation) {
                                            "Lvl 1 • Unlock looks up to Lvl ${FrogAppearanceUnlocks.MAX_TRAIT_UNLOCK_LEVEL}"
                                        } else {
                                            "Lvl ${levelsCompleted + 1} • $unlockedTraitCount/${FrogAppearanceUnlocks.totalTraitCount} looks"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Live animated modular frog preview perched on a botanical lily-pad podium
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(166.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                LilyPadStagePodium(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .width(204.dp)
                                        .height(48.dp),
                                    padColor = PondLilyBright,
                                    rippleColor = SkyCerulean,
                                    animate = true
                                )
                                Box(
                                    modifier = Modifier
                                        .size(162.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            tapHopCount++
                                            onFrogHopSound()
                                        }
                                        .testTag("creator_frog_preview"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ModularFrogCanvas(
                                        appearance = appearance,
                                        equipped = activeStageGear,
                                        showLilyPad = true,
                                        animateIdle = true,
                                        hopTrigger = tapHopCount,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Show Gear visibility toggle only when player actually wears gear (no high-tier spoilers!)
                                if (!isInitialCreation && equippedAccessories.slots.isNotEmpty()) {
                                    Surface(
                                        onClick = {
                                            showEquippedGear = !showEquippedGear
                                            onTabSwitchSound()
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (showEquippedGear) {
                                            MaterialTheme.colorScheme.secondaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                                        },
                                        border = BorderStroke(
                                            1.2.dp,
                                            if (showEquippedGear) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                                        ),
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .minimumInteractiveComponentSize()
                                            .testTag("creator_try_gear_button")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Checkroom,
                                                contentDescription = "Toggle equipped gear",
                                                tint = if (showEquippedGear) {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                },
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (showEquippedGear) "My Gear" else "No Gear",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (showEquippedGear) {
                                                    MaterialTheme.colorScheme.onSecondaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                }
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (stageTier.ordinal >= FrogTraitTier.EPIC.ordinal) {
                                        Color(stageTier.badgeBgHex).copy(alpha = 0.94f)
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.90f)
                                    },
                                    border = BorderStroke(
                                        width = if (stageTier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) 1.5.dp else 1.dp,
                                        color = if (stageTier.ordinal >= FrogTraitTier.EPIC.ordinal) {
                                            Color(stageTier.borderHex)
                                        } else {
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                                        }
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(start = 2.dp, bottom = 4.dp)
                                        .testTag("creator_texture_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (stageTier.ordinal >= FrogTraitTier.EPIC.ordinal) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = Color(stageTier.badgeTextHex),
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = "${appearance.head.label} • ${appearance.texture.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (stageTier.ordinal >= FrogTraitTier.EPIC.ordinal) {
                                                Color(stageTier.badgeTextHex)
                                            } else {
                                                MaterialTheme.colorScheme.onSurface
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.widthIn(max = 148.dp)
                                        )
                                    }
                                }

                                Surface(
                                    onClick = {
                                        appearance = FrogAppearanceUnlocks.randomUnlocked(
                                            levelsCompleted = levelsCompleted,
                                            preserved = preservedAppearance
                                        )
                                        tapHopCount++
                                        onFrogHopSound()
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                                    border = BorderStroke(1.5.dp, FrogGold),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .minimumInteractiveComponentSize()
                                        .testTag("randomise_frog_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Casino,
                                            contentDescription = "Randomise frog",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Surprise!",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // High-contrast name input card right beneath frog stage
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 4.dp,
                                border = BorderStroke(
                                    width = if (isNameErrorVisible) 2.dp else 1.5.dp,
                                    color = if (isNameErrorVisible) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = name,
                                        onValueChange = {
                                            if (it.length <= 18) {
                                                name = it
                                                hasEditedName = true
                                                if (it.trim().isNotEmpty()) {
                                                    showMissingNameInfo = false
                                                    snackbarHostState.currentSnackbarData?.dismiss()
                                                }
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(R.string.create_profile_name_label),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        },
                                        placeholder = {
                                            Text(stringResource(R.string.create_profile_name_hint))
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Edit,
                                                contentDescription = null,
                                                tint = if (isNameErrorVisible) {
                                                    MaterialTheme.colorScheme.error
                                                } else {
                                                    MaterialTheme.colorScheme.primary
                                                }
                                            )
                                        },
                                        isError = isNameErrorVisible,
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                        keyboardActions = KeyboardActions(onDone = { attemptConfirm() }),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                            errorContainerColor = MaterialTheme.colorScheme.surface,
                                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                            errorTextColor = MaterialTheme.colorScheme.onSurface,
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            errorBorderColor = MaterialTheme.colorScheme.error,
                                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                                            unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                                            errorLabelColor = MaterialTheme.colorScheme.error,
                                            focusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            cursorColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(nameFocusRequester)
                                            .testTag("profile_name_input")
                                    )

                                    AnimatedVisibility(visible = isNameErrorVisible) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp, start = 4.dp, end = 4.dp)
                                                .testTag("profile_name_error_message"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Info,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = missingNameMessage,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Frog Character Presets strip (Starter unlocked first; cooler characters shown disabled with lock icon)
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(presetsToShow, key = { it.first }) { (presetName, preset) ->
                        val isMatch = appearance == preset
                        val presetTier = remember(preset) { preset.highestTraitTier() }
                        val requiredLevels = remember(preset) {
                            FrogAppearanceUnlocks.requiredLevelsForAppearance(preset)
                        }
                        val isPresetUnlocked = FrogAppearanceUnlocks.isAppearanceUnlocked(
                            appearance = preset,
                            levelsCompleted = levelsCompleted,
                            preserved = preservedAppearance
                        )

                        Surface(
                            onClick = {
                                if (isPresetUnlocked) {
                                    selectAppearance(preset)
                                } else {
                                    showLockedNotice(presetName, requiredLevels)
                                }
                            },
                            shape = RoundedCornerShape(50),
                            color = when {
                                isMatch -> MaterialTheme.colorScheme.primaryContainer
                                presetTier.ordinal >= FrogTraitTier.LEGENDARY.ordinal -> Color(presetTier.badgeBgHex).copy(alpha = if (isPresetUnlocked) 0.52f else 0.30f)
                                !isPresetUnlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = when {
                                    isMatch -> 1.8.dp
                                    presetTier.ordinal >= FrogTraitTier.LEGENDARY.ordinal -> 1.5.dp
                                    else -> 1.2.dp
                                },
                                color = when {
                                    isMatch -> MaterialTheme.colorScheme.primary
                                    presetTier.ordinal >= FrogTraitTier.EPIC.ordinal -> Color(presetTier.borderHex).copy(alpha = if (isPresetUnlocked) 0.85f else 0.52f)
                                    else -> MaterialTheme.colorScheme.outline.copy(alpha = if (isPresetUnlocked) 1f else 0.45f)
                                }
                            ),
                            shadowElevation = if (isMatch) 2.dp else 0.dp,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("preset_${presetName.lowercase().replace(" ", "_")}")
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 5.dp, end = 11.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.color.badgeBgHex).copy(alpha = if (isPresetUnlocked) 1f else 0.52f))
                                        .border(1.dp, Color(preset.color.skinDarkHex).copy(alpha = if (isPresetUnlocked) 0.55f else 0.30f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    ModularFrogCanvas(
                                        appearance = preset,
                                        showLilyPad = false,
                                        animateIdle = false,
                                        externalAnimDriver = if (presetTier.ordinal >= FrogTraitTier.RARE.ordinal) highTierTileAnimDriver else null,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .alpha(if (isPresetUnlocked) 1f else 0.52f)
                                    )
                                    if (!isPresetUnlocked) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color(0xCC1E293B),
                                            modifier = Modifier.size(18.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Lock,
                                                    contentDescription = "Locked",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (presetTier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(presetTier.borderHex),
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = presetName,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isMatch) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isMatch -> MaterialTheme.colorScheme.onPrimaryContainer
                                        isPresetUnlocked -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    }
                                )
                                if (!isPresetUnlocked) {
                                    Text(
                                        text = "Lvl $requiredLevels",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    )
                                }
                            }
                        }
                    }
                }

                // 8 Modular Part Tabs with per-tab unlock progress
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FrogCustomizationTab.entries, key = { it.name }) { tab ->
                        val selected = selectedTab == tab
                        val (unlockedInTab, totalInTab) = tabUnlockProgress(tab, levelsCompleted, preservedAppearance)
                        Surface(
                            onClick = {
                                if (selectedTab != tab) onTabSwitchSound()
                                selectedTab = tab
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("tab_${tab.name.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "$unlockedInTab/$totalInTab",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) {
                                        MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Option Grid for active customization tab (always shows all traits; locked ones disabled with lock symbol)
                when (selectedTab) {
                    FrogCustomizationTab.HEAD -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogHeadStyle.entries, key = { it.name }) { head ->
                                val isUnlocked = FrogAppearanceUnlocks.isHeadUnlocked(head, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = head.label,
                                    subtitle = head.subtitle,
                                    previewAppearance = appearance.copy(head = head),
                                    isSelected = appearance.head == head,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = head.unlockLevels,
                                    tier = head.tier,
                                    tag = "head_${head.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    previewSizeDp = 74,
                                    previewZoom = 1.18f,
                                    previewOffsetYFraction = 0.08f,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(head = head))
                                        } else {
                                            showLockedNotice(head.label, head.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.EYES -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogEyeStyle.entries, key = { it.name }) { eyeStyle ->
                                val isUnlocked = FrogAppearanceUnlocks.isEyeUnlocked(eyeStyle, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = eyeStyle.label,
                                    subtitle = eyeStyle.subtitle,
                                    previewAppearance = appearance.copy(eyes = eyeStyle),
                                    isSelected = appearance.eyes == eyeStyle,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = eyeStyle.unlockLevels,
                                    tier = eyeStyle.tier,
                                    tag = "eyes_${eyeStyle.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    previewSizeDp = 74,
                                    previewZoom = 1.50f,
                                    previewOffsetYFraction = 0.22f,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(eyes = eyeStyle))
                                        } else {
                                            showLockedNotice(eyeStyle.label, eyeStyle.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.MOUTH -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogMouthStyle.entries, key = { it.name }) { mouthStyle ->
                                val isUnlocked = FrogAppearanceUnlocks.isMouthUnlocked(mouthStyle, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = mouthStyle.label,
                                    subtitle = mouthStyle.subtitle,
                                    previewAppearance = appearance.copy(mouth = mouthStyle),
                                    isSelected = appearance.mouth == mouthStyle,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = mouthStyle.unlockLevels,
                                    tier = mouthStyle.tier,
                                    tag = "mouth_${mouthStyle.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    previewSizeDp = 74,
                                    previewZoom = 1.46f,
                                    previewOffsetYFraction = 0.14f,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(mouth = mouthStyle))
                                        } else {
                                            showLockedNotice(mouthStyle.label, mouthStyle.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.BODY -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogBodyStyle.entries, key = { it.name }) { body ->
                                val isUnlocked = FrogAppearanceUnlocks.isBodyUnlocked(body, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = body.label,
                                    subtitle = body.subtitle,
                                    previewAppearance = appearance.copy(body = body),
                                    isSelected = appearance.body == body,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = body.unlockLevels,
                                    tier = body.tier,
                                    tag = "body_${body.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(body = body))
                                        } else {
                                            showLockedNotice(body.label, body.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.LEGS -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogLegStyle.entries, key = { it.name }) { legs ->
                                val isUnlocked = FrogAppearanceUnlocks.isLegUnlocked(legs, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = legs.label,
                                    subtitle = legs.subtitle,
                                    previewAppearance = appearance.copy(legs = legs),
                                    isSelected = appearance.legs == legs,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = legs.unlockLevels,
                                    tier = legs.tier,
                                    tag = "legs_${legs.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(legs = legs))
                                        } else {
                                            showLockedNotice(legs.label, legs.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.COLOR -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 104.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogColorPalette.entries, key = { it.name }) { palette ->
                                val isUnlocked = FrogAppearanceUnlocks.isColorUnlocked(palette, levelsCompleted, preservedAppearance)
                                ColorPaletteTile(
                                    palette = palette,
                                    isSelected = appearance.color == palette,
                                    isUnlocked = isUnlocked,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(color = palette))
                                        } else {
                                            showLockedNotice(palette.label, palette.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.TEXTURE -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogTexture.entries, key = { it.name }) { tex ->
                                val isUnlocked = FrogAppearanceUnlocks.isTextureUnlocked(tex, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = tex.label,
                                    subtitle = tex.subtitle,
                                    previewAppearance = appearance.copy(texture = tex),
                                    isSelected = appearance.texture == tex,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = tex.unlockLevels,
                                    tier = tex.tier,
                                    tag = "texture_${tex.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    previewSizeDp = 74,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(texture = tex))
                                        } else {
                                            showLockedNotice(tex.label, tex.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    FrogCustomizationTab.PATTERN -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 112.dp),
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(FrogPattern.entries, key = { it.name }) { pat ->
                                val isUnlocked = FrogAppearanceUnlocks.isPatternUnlocked(pat, levelsCompleted, preservedAppearance)
                                ModularOptionTile(
                                    label = pat.label,
                                    subtitle = pat.subtitle,
                                    previewAppearance = appearance.copy(pattern = pat),
                                    isSelected = appearance.pattern == pat,
                                    isUnlocked = isUnlocked,
                                    requiredLevels = pat.unlockLevels,
                                    tier = pat.tier,
                                    tag = "pattern_${pat.name.lowercase()}",
                                    tileAnimDriver = highTierTileAnimDriver,
                                    onClick = {
                                        if (isUnlocked) {
                                            selectAppearance(appearance.copy(pattern = pat))
                                        } else {
                                            showLockedNotice(pat.label, pat.unlockLevels)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun tabUnlockProgress(
    tab: FrogCustomizationTab,
    levelsCompleted: Int,
    preserved: FrogAppearance?
): Pair<Int, Int> = when (tab) {
    FrogCustomizationTab.HEAD ->
        FrogHeadStyle.entries.count { FrogAppearanceUnlocks.isHeadUnlocked(it, levelsCompleted, preserved) } to FrogHeadStyle.entries.size
    FrogCustomizationTab.EYES ->
        FrogEyeStyle.entries.count { FrogAppearanceUnlocks.isEyeUnlocked(it, levelsCompleted, preserved) } to FrogEyeStyle.entries.size
    FrogCustomizationTab.MOUTH ->
        FrogMouthStyle.entries.count { FrogAppearanceUnlocks.isMouthUnlocked(it, levelsCompleted, preserved) } to FrogMouthStyle.entries.size
    FrogCustomizationTab.BODY ->
        FrogBodyStyle.entries.count { FrogAppearanceUnlocks.isBodyUnlocked(it, levelsCompleted, preserved) } to FrogBodyStyle.entries.size
    FrogCustomizationTab.LEGS ->
        FrogLegStyle.entries.count { FrogAppearanceUnlocks.isLegUnlocked(it, levelsCompleted, preserved) } to FrogLegStyle.entries.size
    FrogCustomizationTab.COLOR ->
        FrogColorPalette.entries.count { FrogAppearanceUnlocks.isColorUnlocked(it, levelsCompleted, preserved) } to FrogColorPalette.entries.size
    FrogCustomizationTab.TEXTURE ->
        FrogTexture.entries.count { FrogAppearanceUnlocks.isTextureUnlocked(it, levelsCompleted, preserved) } to FrogTexture.entries.size
    FrogCustomizationTab.PATTERN ->
        FrogPattern.entries.count { FrogAppearanceUnlocks.isPatternUnlocked(it, levelsCompleted, preserved) } to FrogPattern.entries.size
}

@Composable
private fun ModularOptionTile(
    label: String,
    subtitle: String,
    previewAppearance: FrogAppearance,
    isSelected: Boolean,
    isUnlocked: Boolean,
    requiredLevels: Int,
    tier: FrogTraitTier,
    tag: String,
    tileAnimDriver: FrogAnimationDriver? = null,
    previewSizeDp: Int = 72,
    previewZoom: Float = 1f,
    previewOffsetYFraction: Float = 0f,
    onClick: () -> Unit
) {
    val tierAccent = Color(tier.borderHex)
    val isHighTier = tier.ordinal >= FrogTraitTier.EPIC.ordinal
    val shouldAnimateTile = tileAnimDriver != null && tier.ordinal >= FrogTraitTier.UNCOMMON.ordinal
    val tileGlowBrush = remember(tier, isUnlocked) {
        when (tier) {
            FrogTraitTier.EPIC -> Brush.verticalGradient(
                listOf(tierAccent.copy(alpha = if (isUnlocked) 0.14f else 0.08f), Color.Transparent)
            )
            FrogTraitTier.LEGENDARY -> Brush.verticalGradient(
                listOf(Color(0xFFFFD166).copy(alpha = if (isUnlocked) 0.24f else 0.13f), Color.Transparent)
            )
            FrogTraitTier.MYTHIC -> Brush.verticalGradient(
                listOf(
                    Color(0xFF64DFDF).copy(alpha = if (isUnlocked) 0.24f else 0.14f),
                    Color(0xFFA855F7).copy(alpha = if (isUnlocked) 0.12f else 0.07f),
                    Color.Transparent
                )
            )
            else -> null
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.primaryContainer, 0.72f)
                !isUnlocked -> lerp(MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant, 0.56f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = when {
                isSelected -> 2.5.dp
                tier == FrogTraitTier.MYTHIC -> 2.0.dp
                tier == FrogTraitTier.LEGENDARY -> 1.8.dp
                tier == FrogTraitTier.EPIC -> 1.5.dp
                else -> 1.2.dp
            },
            color = when {
                isSelected -> SproutEmerald
                tier.ordinal >= FrogTraitTier.RARE.ordinal -> tierAccent.copy(alpha = if (isUnlocked) 0.85f else 0.50f)
                !isUnlocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = when {
                isSelected -> 4.dp
                isUnlocked && tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal -> 3.dp
                isUnlocked -> 1.5.dp
                else -> 0.dp
            }
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (tileGlowBrush != null && !isSelected) {
                        Modifier.background(tileGlowBrush)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (isSelected) {
                        Modifier.lilyPadCornerWatermark(tint = SproutEmerald, alpha = 0.11f, topRight = false)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (isSelected) {
                Surface(
                    shape = CircleShape,
                    color = SproutEmerald,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Selected",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            } else if (!isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(tier.badgeBgHex).copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, tierAccent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(tier.badgeTextHex),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = "Lvl $requiredLevels",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(tier.badgeTextHex)
                        )
                    }
                }
            } else if (tier != FrogTraitTier.STARTER) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(tier.badgeBgHex),
                    border = if (isHighTier) BorderStroke(1.dp, tierAccent.copy(alpha = 0.7f)) else null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(tier.badgeTextHex),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                        Text(
                            text = tier.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(tier.badgeTextHex)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(previewSizeDp.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        ModularFrogCanvas(
                            appearance = previewAppearance,
                            showLilyPad = false,
                            animateIdle = false,
                            externalAnimDriver = if (shouldAnimateTile) tileAnimDriver else null,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = previewZoom
                                    scaleY = previewZoom
                                    translationY = size.height * previewOffsetYFraction
                                }
                                .alpha(
                                    when {
                                        isUnlocked -> 1f
                                        isHighTier -> 0.74f
                                        else -> 0.62f
                                    }
                                )
                        )
                    }
                    if (!isUnlocked) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xD91E293B),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(2.dp)
                                .size(22.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isUnlocked) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (isUnlocked) subtitle else "${tier.label} • Lvl $requiredLevels",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = if (isUnlocked) 1f else 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ColorPaletteTile(
    palette: FrogColorPalette,
    isSelected: Boolean,
    isUnlocked: Boolean,
    onClick: () -> Unit
) {
    val tier = palette.tier
    val tierAccent = Color(tier.borderHex)
    val swatchGlowBrush = remember(tier, isUnlocked) {
        when (tier) {
            FrogTraitTier.EPIC -> Brush.verticalGradient(
                listOf(tierAccent.copy(alpha = if (isUnlocked) 0.14f else 0.08f), Color.Transparent)
            )
            FrogTraitTier.LEGENDARY -> Brush.verticalGradient(
                listOf(Color(0xFFFFD166).copy(alpha = if (isUnlocked) 0.24f else 0.13f), Color.Transparent)
            )
            FrogTraitTier.MYTHIC -> Brush.verticalGradient(
                listOf(
                    Color(0xFF64DFDF).copy(alpha = if (isUnlocked) 0.24f else 0.14f),
                    Color(0xFFA855F7).copy(alpha = if (isUnlocked) 0.12f else 0.07f),
                    Color.Transparent
                )
            )
            else -> null
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("color_${palette.name.lowercase()}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isSelected -> Color(palette.badgeBgHex)
                !isUnlocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.56f)
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = when {
                isSelected -> 2.5.dp
                tier == FrogTraitTier.MYTHIC -> 2.0.dp
                tier == FrogTraitTier.LEGENDARY -> 1.8.dp
                tier == FrogTraitTier.EPIC -> 1.5.dp
                else -> 1.2.dp
            },
            color = when {
                isSelected -> Color(palette.skinDarkHex)
                tier.ordinal >= FrogTraitTier.RARE.ordinal -> tierAccent.copy(alpha = if (isUnlocked) 0.85f else 0.50f)
                !isUnlocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outline
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = when {
                isSelected -> 3.dp
                isUnlocked && tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal -> 2.5.dp
                isUnlocked -> 1.dp
                else -> 0.dp
            }
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (swatchGlowBrush != null && !isSelected) {
                        Modifier.background(swatchGlowBrush)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (!isUnlocked) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(tier.badgeBgHex).copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, tierAccent.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        if (tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = Color(tier.badgeTextHex),
                                modifier = Modifier.size(9.dp)
                            )
                        }
                        Text(
                            text = "L${palette.unlockLevels}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(tier.badgeTextHex)
                        )
                    }
                }
            } else if (tier.ordinal >= FrogTraitTier.EPIC.ordinal && !isSelected) {
                Surface(
                    shape = CircleShape,
                    color = Color(tier.badgeBgHex),
                    border = BorderStroke(1.dp, tierAccent.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = tier.label,
                            tint = Color(tier.badgeTextHex),
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp, horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(50.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .alpha(if (isUnlocked) 1f else 0.70f)
                            .clip(CircleShape)
                            .background(Color(palette.skinHex))
                            .border(
                                width = if (tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) 2.8.dp else 2.5.dp,
                                color = if (tier.ordinal >= FrogTraitTier.LEGENDARY.ordinal) tierAccent else Color(palette.skinDarkHex),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 30.dp, height = 16.dp)
                                .clip(CircleShape)
                                .background(Color(palette.bellyHex))
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 6.dp)
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Color(palette.patternHex))
                                .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected",
                                tint = Color.White,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(22.dp)
                            )
                        }
                    }
                    if (!isUnlocked) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xD91E293B),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(20.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked",
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = palette.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                        isSelected -> InkCharcoal
                        isUnlocked -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
