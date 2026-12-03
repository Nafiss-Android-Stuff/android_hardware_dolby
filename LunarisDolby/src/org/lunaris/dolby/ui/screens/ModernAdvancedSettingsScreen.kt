/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package org.lunaris.dolby.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.SurroundSound
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import org.lunaris.dolby.R
import org.lunaris.dolby.domain.models.DolbyUiState
import org.lunaris.dolby.ui.components.DolbyTopAppBar
import org.lunaris.dolby.ui.components.ExpressiveEmptyState
import org.lunaris.dolby.ui.components.ExpressiveErrorState
import org.lunaris.dolby.ui.components.ExpressiveLoadingState
import org.lunaris.dolby.ui.components.ExpressiveSectionHeader
import org.lunaris.dolby.ui.components.ExpressiveStatusPill
import org.lunaris.dolby.ui.components.ModernSettingSelector
import org.lunaris.dolby.ui.components.ModernSettingSlider
import org.lunaris.dolby.ui.components.ModernSettingSwitch
import org.lunaris.dolby.ui.components.groupedCardShape
import org.lunaris.dolby.ui.theme.dolbyCanvasColor
import org.lunaris.dolby.ui.theme.dolbyCardColor
import org.lunaris.dolby.ui.viewmodel.DolbyViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ModernAdvancedSettingsScreen(
    viewModel: DolbyViewModel,
    navController: NavController,
    bottomPadding: Dp = 0.dp,
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            DolbyTopAppBar(
                title = stringResource(R.string.dolby_category_adv_settings),
                subtitle = stringResource(R.string.dolby_advanced_summary),
                scrollBehavior = scrollBehavior
            )
        },
        containerColor = dolbyCanvasColor()
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (val state = uiState) {
                is DolbyUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        ExpressiveLoadingState(message = stringResource(R.string.loading))
                    }
                }
                is DolbyUiState.Success -> {
                    ModernAdvancedSettingsContent(
                        state = state,
                        listState = listState,
                        viewModel = viewModel,
                        bottomPadding = bottomPadding,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
                is DolbyUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                        contentAlignment = Alignment.Center
                    ) {
                        ExpressiveErrorState(
                            message = state.message,
                            onRetry = { viewModel.loadSettings() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModernAdvancedSettingsContent(
    state: DolbyUiState.Success,
    listState: LazyListState,
    viewModel: DolbyViewModel,
    bottomPadding: Dp,
    modifier: Modifier = Modifier
) {
    val profileEntries = stringArrayResource(R.array.dolby_profile_entries)
    val profileValues = stringArrayResource(R.array.dolby_profile_values)
    val activeProfileIndex = profileValues.indexOfFirst { it.toIntOrNull() == state.settings.currentProfile }
    val activeProfileName = profileEntries.getOrElse(activeProfileIndex.coerceAtLeast(0)) { "" }
    val outputName = stringResource(
        if (state.isOnSpeaker) R.string.dolby_output_speaker else R.string.dolby_output_headphones
    )
    val outputIcon = if (state.isOnSpeaker) Icons.Rounded.Speaker else Icons.Rounded.Headphones
    val contextBadge = if (state.settings.enabled && activeProfileName.isNotEmpty()) {
        "$activeProfileName · $outputName"
    } else {
        outputName
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        contentPadding = PaddingValues(
            start = 16.dp,
            top = 4.dp,
            end = 16.dp,
            bottom = 16.dp + bottomPadding,
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            ExpressiveStatusPill(
                text = contextBadge,
                icon = outputIcon
            )
        }

        if (state.settings.enabled) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveSectionHeader(
                        title = stringResource(R.string.dolby_category_settings),
                        icon = Icons.Rounded.Tune
                    )

                    val bassOn = state.profileSettings.bassLevel > 0
                    ModernSettingSwitch(
                        title = stringResource(R.string.dolby_bass_enhancer),
                        subtitle = stringResource(R.string.dolby_bass_enhancer_summary),
                        checked = bassOn,
                        badgeText = "${state.profileSettings.bassLevel}%",
                        shape = groupedCardShape(first = true, last = false),
                        onCheckedChange = { enabled ->
                            if (enabled && state.profileSettings.bassLevel == 0) {
                                viewModel.setBassLevel(50)
                            } else if (!enabled) {
                                viewModel.setBassLevel(0)
                            }
                        },
                        icon = Icons.Rounded.MusicNote
                    )

                    AnimatedVisibility(
                        visible = bassOn,
                        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                            expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                            shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec())
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            ModernSettingSelector(
                                title = stringResource(R.string.dolby_bass_curve),
                                currentValue = state.profileSettings.bassCurve,
                                entries = R.array.dolby_bass_curve_entries,
                                values = R.array.dolby_bass_curve_values,
                                onValueChange = { viewModel.setBassCurve(it) },
                                icon = Icons.Rounded.Equalizer,
                                shape = groupedCardShape(first = false, last = false)
                            )
                            ModernSettingSlider(
                                title = stringResource(R.string.dolby_bass_level),
                                value = state.profileSettings.bassLevel,
                                onValueChange = { viewModel.setBassLevel(it.toInt()) },
                                valueRange = 0f..100f,
                                steps = 19,
                                shape = groupedCardShape(first = false, last = false),
                                valueLabel = { "$it%" }
                            )
                        }
                    }

                    val midOn = state.profileSettings.midLevel > 0
                    ModernSettingSwitch(
                        title = stringResource(R.string.dolby_mid_enhancer),
                        subtitle = stringResource(R.string.dolby_mid_enhancer_summary),
                        checked = midOn,
                        badgeText = "${state.profileSettings.midLevel}%",
                        shape = groupedCardShape(first = false, last = false),
                        onCheckedChange = { enabled ->
                            if (enabled && state.profileSettings.midLevel == 0) {
                                viewModel.setMidLevel(40)
                            } else if (!enabled) {
                                viewModel.setMidLevel(0)
                            }
                        },
                        icon = Icons.Rounded.VolumeUp
                    )

                    AnimatedVisibility(
                        visible = midOn,
                        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                            expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                            shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec())
                    ) {
                        ModernSettingSlider(
                            title = stringResource(R.string.dolby_mid_level),
                            value = state.profileSettings.midLevel,
                            onValueChange = { viewModel.setMidLevel(it.toInt()) },
                            valueRange = 0f..100f,
                            steps = 19,
                            shape = groupedCardShape(first = false, last = false),
                            valueLabel = { "$it%" }
                        )
                    }

                    val trebleOn = state.profileSettings.trebleLevel > 0
                    ModernSettingSwitch(
                        title = stringResource(R.string.dolby_treble_enhancer),
                        subtitle = stringResource(R.string.dolby_treble_enhancer_summary),
                        checked = trebleOn,
                        badgeText = "${state.profileSettings.trebleLevel}%",
                        shape = groupedCardShape(first = false, last = !trebleOn),
                        onCheckedChange = { enabled ->
                            if (enabled && state.profileSettings.trebleLevel == 0) {
                                viewModel.setTrebleLevel(30)
                            } else if (!enabled) {
                                viewModel.setTrebleLevel(0)
                            }
                        },
                        icon = Icons.Rounded.GraphicEq
                    )

                    AnimatedVisibility(
                        visible = trebleOn,
                        enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                            expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                        exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                            shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec())
                    ) {
                        ModernSettingSlider(
                            title = stringResource(R.string.dolby_treble_level),
                            value = state.profileSettings.trebleLevel,
                            onValueChange = { viewModel.setTrebleLevel(it.toInt()) },
                            valueRange = 0f..100f,
                            steps = 19,
                            shape = groupedCardShape(first = false, last = true),
                            valueLabel = { "$it%" }
                        )
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    ExpressiveSectionHeader(
                        title = stringResource(R.string.dolby_volume_leveler),
                        icon = Icons.Rounded.VolumeDown
                    )
                    ModernSettingSwitch(
                        title = stringResource(R.string.dolby_volume_leveler),
                        subtitle = stringResource(R.string.dolby_volume_leveler_summary),
                        checked = state.settings.volumeLevelerEnabled,
                        onCheckedChange = { viewModel.setVolumeLeveler(it) },
                        shape = groupedCardShape(first = true, last = true),
                        icon = Icons.Rounded.BarChart
                    )
                }
            }

            if (state.settings.currentProfile != 0) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveSectionHeader(
                            title = stringResource(R.string.dolby_surround_virtualizer),
                            icon = Icons.Rounded.SurroundSound
                        )
                        if (state.isOnSpeaker) {
                            ModernSettingSwitch(
                                title = stringResource(R.string.dolby_spk_virtualizer),
                                subtitle = stringResource(R.string.dolby_spk_virtualizer_summary),
                                checked = state.profileSettings.speakerVirtualizerEnabled,
                                onCheckedChange = { viewModel.setSpeakerVirtualizer(it) },
                                shape = groupedCardShape(first = true, last = true),
                                icon = Icons.Rounded.Speaker
                            )
                        } else {
                            val hpOn = state.profileSettings.headphoneVirtualizerEnabled
                            ModernSettingSwitch(
                                title = stringResource(R.string.dolby_hp_virtualizer),
                                subtitle = stringResource(R.string.dolby_hp_virtualizer_summary),
                                checked = hpOn,
                                badgeText = state.profileSettings.stereoWideningAmount.toString(),
                                shape = groupedCardShape(first = true, last = !hpOn),
                                onCheckedChange = { viewModel.setHeadphoneVirtualizer(it) },
                                icon = Icons.Rounded.Headphones
                            )

                            AnimatedVisibility(
                                visible = hpOn,
                                enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                    expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                                exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                    shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec())
                            ) {
                                ModernSettingSlider(
                                    title = stringResource(R.string.dolby_hp_virtualizer_dolby_strength),
                                    value = state.profileSettings.stereoWideningAmount,
                                    onValueChange = { viewModel.setStereoWidening(it.toInt()) },
                                    valueRange = 4f..64f,
                                    steps = 59,
                                    shape = groupedCardShape(first = false, last = true)
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        ExpressiveSectionHeader(
                            title = stringResource(R.string.dolby_dialogue_enhancer),
                            icon = Icons.Rounded.RecordVoiceOver
                        )
                        val dialogueOn = state.profileSettings.dialogueEnhancerEnabled
                        ModernSettingSwitch(
                            title = stringResource(R.string.dolby_dialogue_enhancer),
                            subtitle = stringResource(R.string.dolby_dialogue_enhancer_summary),
                            checked = dialogueOn,
                            badgeText = state.profileSettings.dialogueEnhancerAmount.toString(),
                            shape = groupedCardShape(first = true, last = !dialogueOn),
                            onCheckedChange = { viewModel.setDialogueEnhancer(it) },
                            icon = Icons.Rounded.RecordVoiceOver
                        )

                        AnimatedVisibility(
                            visible = dialogueOn,
                            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                                expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()),
                            exit = fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()) +
                                shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec())
                        ) {
                            ModernSettingSlider(
                                title = stringResource(R.string.dolby_dialogue_enhancer_dolby_strength),
                                value = state.profileSettings.dialogueEnhancerAmount,
                                onValueChange = { viewModel.setDialogueEnhancerAmount(it.toInt()) },
                                valueRange = 1f..12f,
                                steps = 10,
                                shape = groupedCardShape(first = false, last = true)
                            )
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = stringResource(R.string.dolby_adv_settings_footer),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(
                        containerColor = dolbyCardColor()
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    ExpressiveEmptyState(
                        icon = Icons.Rounded.PowerSettingsNew,
                        title = stringResource(R.string.dolby_disabled_title),
                        subtitle = stringResource(R.string.dolby_disabled_advanced_summary),
                        actionLabel = stringResource(R.string.dolby_enable_action),
                        onAction = { viewModel.setDolbyEnabled(true) }
                    )
                }
            }
        }
    }
}
