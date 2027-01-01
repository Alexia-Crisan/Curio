package com.example.curio.feature.settings

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.curio.ui.displayTitle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.curio.R
import com.example.curio.domain.DailyMode
import com.example.curio.domain.UserProfile
import com.example.curio.ui.AppLanguage
import com.example.curio.ui.apply
import com.example.curio.ui.current
import com.example.curio.feature.onboarding.modeDescription
import com.example.curio.feature.onboarding.modeLabel
import com.example.curio.hardware.LightSensor
import com.example.curio.hardware.VibrationMotor
import com.example.curio.ui.theme.Spacing
import com.example.curio.ui.theme.curioCardBorder
import com.example.curio.ui.theme.curioCardColors
import com.example.curio.ui.theme.curioCardElevation

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    currentUser: UserProfile? = null,
    onOpenProfile: () -> Unit = {},
    onOpenLogin: () -> Unit = {},
    onOpenSources: () -> Unit,
    shakeEnabled: Boolean,
    onShakeToggle: (Boolean) -> Unit,
    hapticsEnabled: Boolean,
    onHapticsToggle: (Boolean) -> Unit,
    tiltEnabled: Boolean = true,
    onTiltToggle: (Boolean) -> Unit = {},
    autoLightEnabled: Boolean = false,
    onAutoLightToggle: (Boolean) -> Unit = {},
    darkMode: String = "SYSTEM",
    onDarkModeChange: (String) -> Unit = {},
) {
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val msgDone = stringResource(R.string.settings_reset_done)
    val msgFailed = stringResource(R.string.settings_reset_failed)

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val text = when (event) {
                SettingsEvent.ResetDone -> msgDone
                SettingsEvent.ResetFailed -> msgFailed
            }
            snackbar.showSnackbar(text)
        }
    }

    val context = LocalContext.current
    val hasLightSensor = remember {
        LightSensor(context).isAvailable
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            Text(stringResource(R.string.settings_title), style = MaterialTheme.typography.headlineMedium)

            Card(colors = curioCardColors(), elevation = curioCardElevation(), border = curioCardBorder(false)) {
                Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_shake_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.settings_shake_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = shakeEnabled, onCheckedChange = onShakeToggle)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_tilt_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.settings_tilt_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = tiltEnabled, onCheckedChange = onTiltToggle)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.settings_haptics_title), style = MaterialTheme.typography.titleMedium)
                            Text(stringResource(R.string.settings_haptics_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = hapticsEnabled, onCheckedChange = onHapticsToggle)
                    }

                    if (hasLightSensor) {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(stringResource(R.string.settings_auto_light_title), style = MaterialTheme.typography.titleMedium)
                                Text(stringResource(R.string.settings_auto_light_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = autoLightEnabled, onCheckedChange = onAutoLightToggle)
                        }
                    }
                }
            }

            Text(stringResource(R.string.settings_appearance), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            if (autoLightEnabled) {
                Text(
                    stringResource(R.string.settings_appearance_auto),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val modes = listOf("SYSTEM", "LIGHT", "DARK")
                val labels = listOf<Int>(R.string.appearance_system, R.string.appearance_light, R.string.appearance_dark)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { i, mode ->
                        SegmentedButton(
                            selected = darkMode == mode,
                            onClick = { onDarkModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                        ) { Text(stringResource(labels[i])) }
                    }
                }
            }

            Text(stringResource(R.string.settings_language), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text(
                stringResource(R.string.settings_language_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            var lang by remember { mutableStateOf(current()) }
            val languages = listOf(AppLanguage.RO, AppLanguage.EN)
            val langLabels = listOf(R.string.lang_ro, R.string.lang_en)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                languages.forEachIndexed { i, l ->
                    SegmentedButton(
                        selected = lang == l,
                        onClick = {
                            if (lang != l) {
                                lang = l
                                apply(l)
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(i, languages.size),
                    ) { Text(stringResource(langLabels[i])) }
                }
            }

            Text(stringResource(R.string.settings_sensors), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            val hasAccelerometer = remember {
                (context.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
                    .getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null
            }
            val hasGyroscope = remember {
                (context.getSystemService(Context.SENSOR_SERVICE) as SensorManager)
                    .getDefaultSensor(Sensor.TYPE_GYROSCOPE) != null
            }
            val hasVibration = remember {
                VibrationMotor(context).isAvailable
            }

            Card(colors = curioCardColors(), elevation = curioCardElevation(), border = curioCardBorder(false)) {
                Column(Modifier.padding(Spacing.sm)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.sensor_touchscreen)) },
                        supportingContent = { Text(stringResource(R.string.sensor_touchscreen_use)) },
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.sensor_accelerometer)) },
                        supportingContent = {
                            Text(stringResource(if (hasAccelerometer) R.string.sensor_accelerometer_use else R.string.sensor_missing))
                        },
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.sensor_gyroscope)) },
                        supportingContent = {
                            Text(stringResource(if (hasGyroscope) R.string.sensor_gyroscope_use else R.string.sensor_missing))
                        },
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.sensor_vibration)) },
                        supportingContent = {
                            Text(stringResource(if (hasVibration) R.string.sensor_vibration_use else R.string.sensor_missing))
                        },
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.sensor_light)) },
                        supportingContent = {
                            Text(stringResource(if (hasLightSensor) R.string.sensor_light_use else R.string.sensor_missing))
                        },
                    )
                }
            }

            Text(stringResource(R.string.settings_theme), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Card(colors = curioCardColors(), elevation = curioCardElevation(), border = curioCardBorder(false)) {
                Column(Modifier.padding(Spacing.sm)) {
                    ui.themes.forEach { theme ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(
                                    selected = theme.id == ui.themeId,
                                    enabled = theme.available,
                                    role = Role.RadioButton,
                                    onClick = { viewModel.onThemeSelected(theme.id) },
                                )
                                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            RadioButton(selected = theme.id == ui.themeId, onClick = null, enabled = theme.available)
                            Text(theme.displayTitle(), style = MaterialTheme.typography.bodyLarge)
                            if (!theme.available) Text(stringResource(R.string.theme_coming_soon), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Text(stringResource(R.string.settings_mode), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Card(colors = curioCardColors(), elevation = curioCardElevation(), border = curioCardBorder(false)) {
                Column(Modifier.padding(Spacing.sm)) {
                    DailyMode.values().forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .selectable(
                                    selected = mode == ui.mode,
                                    role = Role.RadioButton,
                                    onClick = { viewModel.onModeSelected(mode) },
                                )
                                .padding(horizontal = Spacing.md, vertical = Spacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            RadioButton(selected = mode == ui.mode, onClick = null)
                            Column {
                                Text(stringResource(modeLabel(mode)), style = MaterialTheme.typography.bodyLarge)
                                Text(stringResource(modeDescription(mode)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
            Text(stringResource(R.string.settings_change_tomorrow_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedButton(
                onClick = viewModel::onResetRequested,
                enabled = !ui.resetting,
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.settings_reset), style = MaterialTheme.typography.labelLarge)
            }

            Card(colors = curioCardColors(), elevation = curioCardElevation(), border = curioCardBorder(false)) {
                Text(
                    text = stringResource(R.string.settings_sources),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .clickable(role = Role.Button, onClick = onOpenSources)
                        .padding(Spacing.lg),
                )
            }
        }
    }

    if (ui.resetDialogVisible) {
        AlertDialog(
            onDismissRequest = viewModel::onResetCancelled,
            title = { Text(stringResource(R.string.settings_reset_title), style = MaterialTheme.typography.headlineSmall) },
            text = { Text(stringResource(R.string.settings_reset_message), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = viewModel::onResetConfirmed) {
                    Text(stringResource(R.string.settings_reset_confirm), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onResetCancelled) {
                    Text(stringResource(R.string.settings_reset_cancel))
                }
            },
        )
    }
}
