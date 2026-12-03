package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.ui.AppUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.AppThemePreset
import com.example.ui.theme.LocalTacticalPalette
import java.io.File
import java.util.Locale

@Composable
fun SettingsScreen(
    state: AppUiState,
    onBack: () -> Unit,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onExportInstalledApk: () -> Unit,
    onShareInstalledApk: () -> Unit
) {
    val profile = state.profile ?: return
    val palette = LocalTacticalPalette.current
    val context = LocalContext.current

    val apkFile = remember(context.applicationInfo.sourceDir) {
        File(context.applicationInfo.sourceDir)
    }
    val apkSizeMb = remember(apkFile) {
        if (apkFile.exists()) String.format(Locale.US, "%.2f MB", apkFile.length() / (1024f * 1024f)) else "--"
    }

    var appTitle by remember(profile.appTitle) { mutableStateOf(profile.appTitle) }
    var fullName by remember(profile.fullName) { mutableStateOf(profile.fullName) }
    var village by remember(profile.village) { mutableStateOf(profile.village) }
    var district by remember(profile.district) { mutableStateOf(profile.district) }
    var appStateName by remember(profile.state) { mutableStateOf(profile.state) }
    var pinCode by remember(profile.pinCode) { mutableStateOf(profile.pinCode) }
    var targetExam by remember(profile.targetExam) { mutableStateOf(profile.targetExam) }
    var groundName by remember(profile.groundName) { mutableStateOf(profile.groundName) }
    var rallyStart by remember(profile.rallyStartDateIso) { mutableStateOf(profile.rallyStartDateIso) }
    var rallyEnd by remember(profile.rallyEndDateIso) { mutableStateOf(profile.rallyEndDateIso) }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "वापस जाएँ",
                        tint = palette.accent
                    )
                }
                Column {
                    Text(
                        text = "ऐप सेटिंग्स व कस्टमाइज़ेशन",
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.accent
                    )
                    Text(
                        text = "Theme, App Name, Details & APK Export",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. APK File Export / Save Card (Top for immediate access)
            item {
                SectionHeader(titleHi = "APK फ़ाइल डाउनलोड व सेव", badgeEn = "ANDROID APK")
            }
            item {
                TacticalCard(highlightGold = true) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Android, contentDescription = null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "APK फ़ाइल डाउनलोड / शेयर करें",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accent
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "इस ऐप की वास्तविक APK फ़ाइल ($apkSizeMb) को सीधे डिवाइस के Downloads फ़ोल्डर में सेव या शेयर करें।",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onExportInstalledApk,
                        enabled = apkFile.exists(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_apk_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Downloads में APK सेव करें (.apk)", color = MaterialTheme.colorScheme.onPrimary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onShareInstalledApk,
                        enabled = apkFile.exists(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("share_apk_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("APK शेयर / भेजें (Share APK)")
                    }
                }
            }

            // 2. Live Theme Customizer
            item {
                SectionHeader(titleHi = "ऐप थीम चुनें (Theme Customizer)", badgeEn = "LIVE")
            }
            item {
                TacticalCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "तुरंत लागू होने वाली कलर थीम",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.accent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppThemePreset.entries.forEach { preset ->
                            val selected = profile.themePreset == preset.key
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onUpdateProfile(profile.copy(themePreset = preset.key))
                                    }
                                    .testTag("theme_option_${preset.key.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) palette.accent.copy(alpha = 0.14f) else palette.surfaceElevated,
                                border = BorderStroke(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) palette.accent else palette.border
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(preset.previewBg)
                                            .border(2.dp, preset.previewPrimary, CircleShape)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = preset.labelHi,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = preset.subtitleHi,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textMuted
                                        )
                                    }
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "चयनित",
                                            tint = palette.accent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. App Name & Details Customizer
            item {
                SectionHeader(titleHi = "ऐप नाम व व्यक्तिगत विवरण बदलें", badgeEn = "CUSTOMIZE")
            }
            item {
                TacticalCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("नाम, पता व लक्ष्य कस्टमाइज़ करें", style = MaterialTheme.typography.titleMedium, color = palette.accent)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = appTitle,
                            onValueChange = { appTitle = it },
                            label = { Text("ऐप हेडर / मिशन नाम") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("settings_app_title_input")
                        )
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("पूरा नाम") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = village,
                                onValueChange = { village = it },
                                label = { Text("गाँव") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = district,
                                onValueChange = { district = it },
                                label = { Text("जिला") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = appStateName,
                                onValueChange = { appStateName = it },
                                label = { Text("राज्य") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = pinCode,
                                onValueChange = { pinCode = it.filter { c -> c.isDigit() } },
                                label = { Text("PIN Code") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = targetExam,
                            onValueChange = { targetExam = it },
                            label = { Text("मुख्य लक्ष्य (Exam/Rally)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = groundName,
                            onValueChange = { groundName = it },
                            label = { Text("प्रशिक्षण ग्राउंड का नाम") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = rallyStart,
                                onValueChange = { rallyStart = it },
                                label = { Text("रैली शुरू (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = rallyEnd,
                                onValueChange = { rallyEnd = it },
                                label = { Text("रैली अंतिम (YYYY-MM-DD)") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Button(
                            onClick = {
                                onUpdateProfile(
                                    profile.copy(
                                        appTitle = appTitle.ifBlank { "MANEESH ARMY GD – MISSION 2027" },
                                        fullName = fullName.ifBlank { profile.fullName },
                                        village = village.ifBlank { profile.village },
                                        district = district.ifBlank { profile.district },
                                        state = appStateName.ifBlank { profile.state },
                                        pinCode = pinCode.ifBlank { profile.pinCode },
                                        targetExam = targetExam.ifBlank { profile.targetExam },
                                        groundName = groundName.ifBlank { profile.groundName },
                                        rallyStartDateIso = rallyStart.ifBlank { profile.rallyStartDateIso },
                                        rallyEndDateIso = rallyEnd.ifBlank { profile.rallyEndDateIso }
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_save_details_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("नाम व विवरण सहेजें", color = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }
    }
}
