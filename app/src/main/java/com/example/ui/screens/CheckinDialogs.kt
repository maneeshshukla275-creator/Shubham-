package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EveningCheckinEntity
import com.example.data.local.MorningCheckinEntity
import com.example.data.model.BodyFeeling
import kotlin.math.roundToInt

@Composable
fun MorningCheckinDialog(
    dateIso: String,
    existing: MorningCheckinEntity?,
    defaultTempC: Int,
    onDismiss: () -> Unit,
    onSave: (MorningCheckinEntity) -> Unit
) {
    var sleepHours by remember { mutableFloatStateOf(existing?.sleepHours ?: 7.5f) }
    var bodyFeeling by remember { mutableStateOf(existing?.bodyFeeling ?: BodyFeeling.NORMAL) }
    var fatigueLevel by remember { mutableFloatStateOf((existing?.fatigueLevel ?: 3).toFloat()) }
    var hasPain by remember { mutableStateOf(existing?.hasPain ?: false) }
    var painDesc by remember { mutableStateOf(existing?.painDescription ?: "") }
    var morningTimeAvailable by remember { mutableStateOf(existing?.morningTimeAvailable ?: true) }
    var morningWorkoutDone by remember { mutableStateOf(existing?.morningWorkoutDone ?: false) }
    var tempText by remember { mutableStateOf((existing?.ambientTempC ?: defaultTempC).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("सुबह का Check-in (Morning Check-in)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("नींद: ${String.format("%.1f", sleepHours)} घंटे", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = sleepHours,
                    onValueChange = { sleepHours = (it * 2).roundToInt() / 2f },
                    valueRange = 3f..10f
                )

                Text("शरीर कैसा महसूस हो रहा है?", style = MaterialTheme.typography.titleSmall)
                BodyFeeling.entries.forEach { feeling ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilterChip(
                            selected = bodyFeeling == feeling,
                            onClick = { bodyFeeling = feeling },
                            label = { Text(feeling.labelHi) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Text("थकान स्तर: ${fatigueLevel.roundToInt()} / 10", style = MaterialTheme.typography.titleSmall)
                Slider(
                    value = fatigueLevel,
                    onValueChange = { fatigueLevel = it },
                    valueRange = 1f..10f,
                    steps = 8
                )

                OutlinedTextField(
                    value = tempText,
                    onValueChange = { tempText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("आज का अनुमानित तापमान (°C)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("कोई दर्द या असुविधा है?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = hasPain, onCheckedChange = { hasPain = it })
                }

                if (hasPain) {
                    OutlinedTextField(
                        value = painDesc,
                        onValueChange = { painDesc = it },
                        label = { Text("दर्द का स्थान/विवरण लिखें") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("सुबह समय उपलब्ध है?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = morningTimeAvailable, onCheckedChange = { morningTimeAvailable = it })
                }

                if (morningTimeAvailable) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = morningWorkoutDone, onCheckedChange = { morningWorkoutDone = it })
                        Text("सुबह का हल्का अभ्यास पूरा हुआ")
                    }
                } else {
                    Text(
                        "नोट: समय न मिलने पर सुबह का कार्य Missed दिखेगा, शाम का प्लान दोगुना नहीं होगा।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        MorningCheckinEntity(
                            dateIso = dateIso,
                            sleepHours = sleepHours,
                            bodyFeeling = bodyFeeling,
                            fatigueLevel = fatigueLevel.roundToInt(),
                            hasPain = hasPain,
                            painDescription = painDesc.trim(),
                            morningTimeAvailable = morningTimeAvailable,
                            morningWorkoutDone = morningTimeAvailable && morningWorkoutDone,
                            ambientTempC = tempText.toIntOrNull() ?: defaultTempC
                        )
                    )
                },
                modifier = Modifier.testTag("save_morning_checkin_button")
            ) {
                Text("सेव करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("बंद करें") }
        }
    )
}

@Composable
fun EveningCheckinDialog(
    dateIso: String,
    existing: EveningCheckinEntity?,
    defaultCycleRoundTripMin: Int,
    onDismiss: () -> Unit,
    onSave: (EveningCheckinEntity) -> Unit
) {
    var reachedGround by remember { mutableStateOf(existing?.reachedGround ?: true) }
    var cycleMin by remember { mutableStateOf((existing?.cycleCommuteTotalMin ?: defaultCycleRoundTripMin).toString()) }
    var runningCompleted by remember { mutableStateOf(existing?.runningCompleted ?: false) }
    var distKm by remember { mutableStateOf(existing?.actualDistanceKm?.toString() ?: "") }
    var runMins by remember { mutableStateOf(((existing?.actualRunTimeSec ?: 0) / 60).takeIf { it > 0 }?.toString() ?: "") }
    var runSecs by remember { mutableStateOf(((existing?.actualRunTimeSec ?: 0) % 60).takeIf { it > 0 }?.toString() ?: "") }
    var pullUps by remember { mutableStateOf((existing?.pullUpsDone ?: 0).toString()) }
    var pushUps by remember { mutableStateOf((existing?.pushUpsDone ?: 0).toString()) }
    var squats by remember { mutableStateOf((existing?.squatsDone ?: 0).toString()) }
    var plankSec by remember { mutableStateOf((existing?.plankSec ?: 0).toString()) }
    var feeling by remember { mutableStateOf(existing?.trainingFeeling ?: BodyFeeling.NORMAL) }
    var painOrDizziness by remember { mutableStateOf(existing?.painOrDizzinessReported ?: false) }
    var reason by remember { mutableStateOf(existing?.reasonIfReduced ?: "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("शाम का Ground Check-in (3:00 PM)") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Chormara Ground पहुँचे?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = reachedGround, onCheckedChange = { reachedGround = it })
                }

                if (reachedGround) {
                    OutlinedTextField(
                        value = cycleMin,
                        onValueChange = { cycleMin = it.filter { c -> c.isDigit() } },
                        label = { Text("साइकिल आने-जाने में कुल समय (मिनट)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = runningCompleted, onCheckedChange = { runningCompleted = it })
                        Text("निर्धारित रनिंग पूरी हुई?")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = distKm,
                            onValueChange = { distKm = it },
                            label = { Text("दूरी (km)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = runMins,
                            onValueChange = { runMins = it.filter { c -> c.isDigit() } },
                            label = { Text("मिनट") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = runSecs,
                            onValueChange = { runSecs = it.filter { c -> c.isDigit() } },
                            label = { Text("सेकंड") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = pullUps,
                            onValueChange = { pullUps = it.filter { c -> c.isDigit() } },
                            label = { Text("कुल Pull-ups") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = pushUps,
                            onValueChange = { pushUps = it.filter { c -> c.isDigit() } },
                            label = { Text("कुल Push-ups") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = squats,
                            onValueChange = { squats = it.filter { c -> c.isDigit() } },
                            label = { Text("कुल Squats") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = plankSec,
                            onValueChange = { plankSec = it.filter { c -> c.isDigit() } },
                            label = { Text("Plank (सेकंड)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("ग्राउंड न जाने / कम अभ्यास का कारण") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("ट्रेनिंग के दौरान कैसा महसूस हुआ?", style = MaterialTheme.typography.titleSmall)
                BodyFeeling.entries.forEach { bf ->
                    FilterChip(
                        selected = feeling == bf,
                        onClick = { feeling = bf },
                        label = { Text(bf.labelHi) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("दर्द, चक्कर या अस्वस्थता हुई?", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = painOrDizziness, onCheckedChange = { painOrDizziness = it })
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("अतिरिक्त टिप्पणी (Notes)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val totalRunSec = (runMins.toIntOrNull() ?: 0) * 60 + (runSecs.toIntOrNull() ?: 0)
                    onSave(
                        EveningCheckinEntity(
                            dateIso = dateIso,
                            reachedGround = reachedGround,
                            cycleCommuteTotalMin = if (reachedGround) (cycleMin.toIntOrNull() ?: defaultCycleRoundTripMin) else 0,
                            runningCompleted = reachedGround && runningCompleted,
                            actualDistanceKm = if (reachedGround) (distKm.toFloatOrNull() ?: 0f) else 0f,
                            actualRunTimeSec = if (reachedGround) totalRunSec else 0,
                            pullUpsDone = if (reachedGround) (pullUps.toIntOrNull() ?: 0) else 0,
                            pushUpsDone = if (reachedGround) (pushUps.toIntOrNull() ?: 0) else 0,
                            squatsDone = if (reachedGround) (squats.toIntOrNull() ?: 0) else 0,
                            plankSec = if (reachedGround) (plankSec.toIntOrNull() ?: 0) else 0,
                            trainingFeeling = feeling,
                            painOrDizzinessReported = painOrDizziness,
                            reasonIfReduced = reason.trim(),
                            notes = notes.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("save_evening_checkin_button")
            ) {
                Text("रिपोर्ट सेव करें")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("रद्द करें") }
        }
    )
}
