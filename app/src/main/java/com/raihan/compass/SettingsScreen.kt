@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.raihan.compass

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(settings: AppSettings, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val uriHandler = LocalUriHandler.current
    val scheme = MaterialTheme.colorScheme

    var checking by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateResult?>(null) }
    val version = remember { UpdateChecker.currentVersion(context) }

    fun checkForUpdate() {
        scope.launch {
            checking = true
            val r = UpdateChecker.check(context)
            checking = false
            when (r.status) {
                UpdateStatus.AVAILABLE -> updateResult = r
                UpdateStatus.UP_TO_DATE -> snackbar.showSnackbar("You're on the latest version 🎉")
                UpdateStatus.NO_RELEASES -> snackbar.showSnackbar("No releases published yet.")
                UpdateStatus.ERROR -> snackbar.showSnackbar("Couldn't check for updates. Check your internet and try again.")
            }
        }
    }

    Scaffold(
        containerColor = scheme.surface,
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 32.dp),
        ) {
            // ---------------- Customize ----------------
            SectionTitle("Customize")
            SectionCard {
                SwitchRow(
                    icon = Icons.Rounded.Wallpaper,
                    title = "Wallpaper colors",
                    subtitle = "Dynamic color (Android 12+)",
                    checked = settings.dynamicColor,
                    onChecked = settings::updateDynamicColor,
                )
                Text(
                    "Theme color",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                )
                FlowRow(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AppSettings.SEEDS.forEachIndexed { i, option ->
                        ColorDot(
                            option = option,
                            selected = !settings.dynamicColor && settings.seedIndex == i,
                            onClick = { settings.updateSeedIndex(i) },
                        )
                    }
                }
                Text(
                    "Theme",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(start = 16.dp, top = 4.dp),
                )
                val modes = listOf("Light" to 1, "Dark" to 2, "Auto" to 0)
                SingleChoiceSegmentedButtonRow(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    modes.forEachIndexed { index, (label, value) ->
                        SegmentedButton(
                            selected = settings.themeMode == value,
                            onClick = { settings.updateThemeMode(value) },
                            shape = SegmentedButtonDefaults.itemShape(index, modes.size),
                        ) { Text(label) }
                    }
                }
            }

            // ---------------- Sound & haptics ----------------
            SectionTitle("Sound & haptics")
            SectionCard {
                SwitchRow(
                    icon = Icons.Rounded.VolumeUp,
                    title = "Tick sounds",
                    checked = !settings.muted,
                    onChecked = { settings.updateMuted(!it) },
                )
                SwitchRow(
                    icon = Icons.Rounded.Vibration,
                    title = "Haptic feedback",
                    checked = settings.haptics,
                    onChecked = settings::updateHaptics,
                )
            }

            // ---------------- About the developer ----------------
            SectionTitle("About the developer")
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = scheme.secondaryContainer,
                    contentColor = scheme.onSecondaryContainer,
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(scheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "MR",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = scheme.onPrimary,
                            )
                        }
                        Spacer(Modifier.size(16.dp))
                        Text(
                            AppConfig.DEVELOPER_NAME,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.size(16.dp))
                    AppConfig.developerLines.forEach {
                        Text(it, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(bottom = 6.dp))
                    }
                    Spacer(Modifier.size(10.dp))
                    Button(onClick = { uriHandler.openUri(AppConfig.GITHUB_PROFILE) }) {
                        Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.size(8.dp))
                        Text("GitHub")
                    }
                }
            }

            // ---------------- Updates ----------------
            SectionTitle("Updates")
            SectionCard {
                ListItem(
                    modifier = Modifier.clickable(enabled = !checking) { checkForUpdate() },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    leadingContent = {
                        if (checking) {
                            CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 3.dp)
                        } else {
                            Icon(Icons.Rounded.SystemUpdate, contentDescription = null)
                        }
                    },
                    headlineContent = { Text("Check for update") },
                    supportingContent = { Text("Version $version") },
                    trailingContent = {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    },
                )
            }
        }
    }

    updateResult?.let { UpdateDialog(it) { updateResult = null } }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 12.dp, top = 20.dp, bottom = 8.dp),
    )
}

@Composable
private fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(vertical = 8.dp), content = content)
    }
}

@Composable
private fun SwitchRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
    subtitle: String? = null,
) {
    ListItem(
        modifier = Modifier.clickable { onChecked(!checked) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        leadingContent = { Icon(icon, contentDescription = null) },
        headlineContent = { Text(title) },
        supportingContent = subtitle?.let { { Text(it) } },
        trailingContent = { Switch(checked = checked, onCheckedChange = onChecked) },
    )
}

@Composable
private fun ColorDot(option: SeedOption, selected: Boolean, onClick: () -> Unit) {
    val borderColor by animateColorAsState(
        if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
        label = "dot-border",
    )
    Box(
        Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(option.color)
            .border(BorderStroke(3.dp, borderColor), CircleShape)
            .clickable(role = Role.RadioButton, onClickLabel = option.name, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = option.name, tint = Color.White)
        }
    }
}
