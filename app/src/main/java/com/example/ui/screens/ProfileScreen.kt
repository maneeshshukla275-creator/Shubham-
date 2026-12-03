package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.ReminderConfigEntity
import com.example.data.local.UserProfileEntity
import com.example.ui.AppUiState
import com.example.ui.components.CadetAvatarBadge
import com.example.ui.components.SectionHeader
import com.example.ui.components.TacticalCard
import com.example.ui.theme.LocalTacticalPalette
import com.example.ui.theme.StatusCompleted
import com.example.ui.theme.TacticalMonoFont
import java.util.Locale

@Composable
fun ProfileScreen(
    state: AppUiState,
    onUpdateProfile: (UserProfileEntity) -> Unit,
    onToggleReminder: (ReminderConfigEntity) -> Unit,
    onSyncAndTestNotifications: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onExportJsonBackup: () -> Unit,
    onImportJsonBackup: () -> Unit,
    onExportCsv: () -> Unit,
    onOpenSettings: () -> Unit,
    onDownloadApk: () -> Unit = {}
) {
    val profile = state.profile ?: return
    val palette = LocalTacticalPalette.current

    var weightStr by remember(profile.weightKg) { mutableStateOf(profile.weightKg.toInt().toString()) }
    var heightStr by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toInt().toString()) }
    var chestStr by remember(profile.chestCm) { mutableStateOf(profile.chestCm.toInt().toString()) }
    var tempStr by remember(profile.currentTempC) { mutableStateOf(profile.currentTempC.toString()) }
    var cycleMinStr by remember(profile.cycleOneWayMin) { mutableStateOf(profile.cycleOneWayMin.toString()) }
    var studyMinStr by remember(profile.dailyStudyTargetMin) { mutableStateOf(profile.dailyStudyTargetMin.toString()) }
    var negMarking by remember(profile.negativeMarkingEnabled) { mutableStateOf(profile.negativeMarkingEnabled) }
    var negPenaltyStr by remember(profile.negativePenalty) { mutableStateOf(profile.negativePenalty.toString()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Personal Profile Card
        item {
            TacticalCard(highlightGold = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CadetAvatarBadge(size = 68.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.fullName, style = MaterialTheme.typography.titleLarge, color = palette.accent)
                        Text(
                            text = "AGNIVEER GD ASPIRANT • 2027",
                            style = MaterialTheme.typography.labelSmall,
                            color = StatusCompleted
                        )
                        Text(
                            text = "${profile.village}, ${profile.district}, ${profile.state} (${profile.pinCode})",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "लक्ष्य: ${profile.targetExam} • रैली अवधि: 29 March – 14 April 2027",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Text(
                    text = "प्रशिक्षण ग्राउंड: ${profile.groundName} (${profile.groundOneWayKm} km एक तरफ / 18 km आना-जाना)",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "शुरुआती क्षमता: Pull-ups ${profile.baselinePullUps} | Push-ups ${profile.baselinePushUps} | Squats ${profile.baselineSquats} | Plank ${profile.baselinePlankSec}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "पुराना 1600m अनुमान: ${profile.oldEstimated1600mMinRange}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_open_settings_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ऐप सेटिंग्स: थीम व नाम बदलें", color = MaterialTheme.colorScheme.onPrimary)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDownloadApk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_download_apk_button"),
                    border = BorderStroke(1.dp, palette.accent)
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null, tint = palette.accent)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("APK फ़ाइल डाउनलोड करें (.apk)", color = palette.accent)
                }
            }
        }

        // 2. Editable Body Metrics, Weather & Exam Config
        item {
            SectionHeader(titleHi = "शारीरिक माप, मौसम व परीक्षा नियम", badgeEn = "SETTINGS")
        }

        item {
            TacticalCard {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { weightStr = it.filter { c -> c.isDigit() } },
                        label = { Text("वजन (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = heightStr,
                        onValueChange = { heightStr = it.filter { c -> c.isDigit() } },
                        label = { Text("ऊँचाई (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = chestStr,
                        onValueChange = { chestStr = it.filter { c -> c.isDigit() } },
                        label = { Text("छाती (cm)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "महत्वपूर्ण: छाती (${chestStr} cm) वर्तमान माप है — आधिकारिक Agniveer GD मानकों (सामान्य व फुलाव सहित) से अलग से मिलान अवश्य करें।",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = tempStr,
                        onValueChange = { tempStr = it.filter { c -> c.isDigit() } },
                        label = { Text("तापमान (°C)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = cycleMinStr,
                        onValueChange = { cycleMinStr = it.filter { c -> c.isDigit() } },
                        label = { Text("साइकिल (1-way min)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = studyMinStr,
                        onValueChange = { studyMinStr = it.filter { c -> c.isDigit() } },
                        label = { Text("पढ़ाई (min/दिन)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Mock Test Negative Marking", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = negMarking, onCheckedChange = { negMarking = it })
                }
                if (negMarking) {
                    OutlinedTextField(
                        value = negPenaltyStr,
                        onValueChange = { negPenaltyStr = it },
                        label = { Text("गलत उत्तर कटौती अंक (Penalty)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        onUpdateProfile(
                            profile.copy(
                                weightKg = weightStr.toFloatOrNull() ?: profile.weightKg,
                                heightCm = heightStr.toFloatOrNull() ?: profile.heightCm,
                                chestCm = chestStr.toFloatOrNull() ?: profile.chestCm,
                                currentTempC = tempStr.toIntOrNull() ?: profile.currentTempC,
                                cycleOneWayMin = cycleMinStr.toIntOrNull() ?: profile.cycleOneWayMin,
                                dailyStudyTargetMin = studyMinStr.toIntOrNull() ?: profile.dailyStudyTargetMin,
                                negativeMarkingEnabled = negMarking,
                                negativePenalty = negPenaltyStr.toFloatOrNull() ?: profile.negativePenalty
                            )
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_profile_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("प्रोफाइल सहेजें", color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        }

        // 3. Notifications & Daily Routine
        item {
            SectionHeader(titleHi = "दैनिक रूटीन व रिमाइंडर", badgeEn = "${state.reminders.count { it.enabled }} ACTIVE")
        }

        item {
            TacticalCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Notifications, contentDescription = null, tint = palette.accent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.notificationsGranted) "सूचना अनुमति सक्रिय है" else "सूचना अनुमति नहीं मिली (Dashboard रिमाइंडर चालू)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.notificationsGranted) StatusCompleted else palette.accent
                        )
                    }
                    if (!state.notificationsGranted) {
                        OutlinedButton(onClick = onRequestNotificationPermission) {
                            Text("अनुमति")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                state.reminders.forEach { reminder ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.8.dp, palette.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(reminder.labelHi, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = String.format(Locale.US, "%02d:%02d", reminder.hour, reminder.minute),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = TacticalMonoFont),
                                    color = palette.accent
                                )
                            }
                            Switch(
                                checked = reminder.enabled,
                                onCheckedChange = { onToggleReminder(reminder) }
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onSyncAndTestNotifications,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_notification_button")
                ) {
                    Text("रिमाइंडर सिंक करें व टेस्ट सूचना भेजें")
                }
            }
        }

        // 4. Data Storage, Backup Export/Import, CSV Export
        item {
            SectionHeader(titleHi = "ऑफलाइन डेटा बैकअप व एक्सपोर्ट", badgeEn = "ROOM + SAF")
        }

        item {
            TacticalCard {
                Text(
                    text = "आपका सारा डेटा डिवाइस के सुरक्षित लोकल डेटाबेस (Room SQLite) में सेव रहता है और ऐप बंद करने पर नहीं मिटता।",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onExportJsonBackup,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("export_json_backup_button")
                    ) {
                        Icon(Icons.Filled.Download, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Backup Export")
                    }
                    OutlinedButton(
                        onClick = onImportJsonBackup,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_json_backup_button")
                    ) {
                        Icon(Icons.Filled.Upload, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Backup Import")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("export_csv_button")
                ) {
                    Icon(Icons.Filled.TableChart, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("CSV Progress Report डाउनलोड करें")
                }
            }
        }
    }
}
