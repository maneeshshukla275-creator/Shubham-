package com.example

import android.Manifest
import android.app.DownloadManager
import android.content.ContentValues
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PhysicalScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudyScreen
import com.example.ui.theme.ArmyGdMissionTheme
import com.example.ui.theme.LocalTacticalPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class MainNavTab(
    val route: String,
    val labelHi: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    PHYSICAL("physical", "Physical", Icons.Filled.DirectionsRun, Icons.Outlined.DirectionsRun),
    STUDY("study", "Study", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    PROGRESS("progress", "Progress", Icons.Filled.Assessment, Icons.Outlined.Assessment),
    PROFILE("profile", "Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainRoot()
        }
    }
}

@Composable
fun MainRoot(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val themeKey = state.profile?.themePreset ?: "MILITARY_GOLD"
    ArmyGdMissionTheme(themePresetKey = themeKey) {
        ArmyGdMissionApp(viewModel = viewModel)
    }
}

@Composable
fun ArmyGdMissionApp(viewModel: MainViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stopwatchRunning by viewModel.stopwatchRunning.collectAsStateWithLifecycle()
    val stopwatchElapsedSec by viewModel.stopwatchElapsedSec.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MainNavTab.HOME.route

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var savedApkDialogMessage by remember { mutableStateOf<String?>(null) }

    // Runtime permission launcher for Android 13+ notifications
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.refreshNotificationPermission()
        if (granted) {
            viewModel.syncAllReminders()
            viewModel.showMessage("सूचना अनुमति सक्रिय हो गई!")
        } else {
            viewModel.showMessage("अनुमति अस्वीकृत — रिमाइंडर Dashboard पर दिखते रहेंगे।")
        }
    }

    val requestNotifPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.refreshNotificationPermission()
            viewModel.syncAllReminders()
        }
    }

    // SAF Backup Export / Import / CSV Export (zero broad storage permissions)
    val exportJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.buildBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    viewModel.showMessage("JSON बैकअप सफलतापूर्वक सेव हुआ!")
                } catch (e: Exception) {
                    viewModel.showMessage("एक्सपोर्ट त्रुटि: ${e.message}")
                }
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (!json.isNullOrBlank()) {
                        viewModel.restoreFromJson(json)
                    }
                } catch (e: Exception) {
                    viewModel.showMessage("इम्पोर्ट त्रुटि: ${e.message}")
                }
            }
        }
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val csv = viewModel.buildCsvText()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    }
                    viewModel.showMessage("CSV रिपोर्ट सफलतापूर्वक एक्सपोर्ट हुई!")
                } catch (e: Exception) {
                    viewModel.showMessage("CSV त्रुटि: ${e.message}")
                }
            }
        }
    }

    val exportApkLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    withContext(Dispatchers.IO) {
                        val sourceApk = File(context.applicationInfo.sourceDir)
                        sourceApk.inputStream().use { input ->
                            context.contentResolver.openOutputStream(uri)?.use { output ->
                                input.copyTo(output)
                            } ?: error("फ़ाइल आउटपुट स्ट्रीम नहीं खुली")
                        }
                    }
                    savedApkDialogMessage = "APK फ़ाइल आपके चुने हुए फ़ोल्डर में सेव हो गई है!"
                    viewModel.showMessage("APK फ़ाइल सफलतापूर्वक सेव हो गई!")
                } catch (e: Exception) {
                    viewModel.showMessage("APK एक्सपोर्ट त्रुटि: ${e.message}")
                }
            }
        }
    }

    val saveApkToDownloadsOrPicker: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            scope.launch {
                try {
                    val fileName = "Army_GD_Mission_2027.apk"
                    withContext(Dispatchers.IO) {
                        val values = ContentValues().apply {
                            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                            put(MediaStore.Downloads.MIME_TYPE, "application/vnd.android.package-archive")
                            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                            put(MediaStore.Downloads.IS_PENDING, 1)
                        }
                        val resolver = context.contentResolver
                        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                            ?: error("Downloads में फ़ाइल नहीं बन सकी")
                        val sourceApk = File(context.applicationInfo.sourceDir)
                        sourceApk.inputStream().use { input ->
                            resolver.openOutputStream(uri)?.use { output ->
                                input.copyTo(output)
                            } ?: error("आउटपुट स्ट्रीम त्रुटि")
                        }
                        values.clear()
                        values.put(MediaStore.Downloads.IS_PENDING, 0)
                        resolver.update(uri, values, null, null)
                    }
                    savedApkDialogMessage = "फ़ाइल नाम: $fileName\nस्थान: डिवाइस का Downloads फ़ोल्डर"
                    viewModel.showMessage("Downloads/$fileName में सेव हो गया!")
                } catch (_: Exception) {
                    exportApkLauncher.launch("Army_GD_Mission_2027.apk")
                }
            }
        } else {
            exportApkLauncher.launch("Army_GD_Mission_2027.apk")
        }
    }

    val shareApkToExternalApp: () -> Unit = {
        scope.launch {
            try {
                val shareUri = withContext(Dispatchers.IO) {
                    val sourceApk = File(context.applicationInfo.sourceDir)
                    val cachedApk = File(context.cacheDir, "Army_GD_Mission_2027.apk")
                    sourceApk.copyTo(cachedApk, overwrite = true)
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        cachedApk
                    )
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "application/vnd.android.package-archive"
                    putExtra(Intent.EXTRA_STREAM, shareUri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "APK फ़ाइल भेजें"))
            } catch (e: Exception) {
                viewModel.showMessage("APK शेयर त्रुटि: ${e.message}")
            }
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val palette = LocalTacticalPalette.current

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val showNavChrome = currentRoute != "settings"

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useNavRail && showNavChrome) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        MainNavTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelHi
                                    )
                                },
                                label = { Text(tab.labelHi, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = palette.accent,
                                    selectedTextColor = palette.accent,
                                    indicatorColor = palette.accent.copy(alpha = 0.18f),
                                    unselectedIconColor = palette.textMuted,
                                    unselectedTextColor = palette.textMuted
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = palette.accent)
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail && showNavChrome) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MainNavTab.entries.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelHi
                                        )
                                    },
                                    label = { Text(tab.labelHi) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = palette.accent,
                                        selectedTextColor = palette.accent,
                                        indicatorColor = palette.accent.copy(alpha = 0.18f),
                                        unselectedIconColor = palette.textMuted,
                                        unselectedTextColor = palette.textMuted
                                    ),
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = MainNavTab.HOME.route,
                            modifier = Modifier.widthIn(max = 720.dp)
                        ) {
                            composable(MainNavTab.HOME.route) {
                                HomeScreen(
                                    state = state,
                                    onUpdateTaskStatus = { task, status -> viewModel.updateTaskStatus(task, status) },
                                    onSaveMorningCheckin = { viewModel.saveMorningCheckin(it) },
                                    onSaveEveningCheckin = { viewModel.saveEveningCheckin(it) },
                                    onRegenerateMission = { viewModel.regenerateTodayMission() },
                                    onGenerateNightReport = { viewModel.generateNightReport() },
                                    onRequestNotificationPermission = requestNotifPermission,
                                    onNavigateToProgress = { navigateToTab(MainNavTab.PROGRESS.route) },
                                    onOpenSettings = { navController.navigate("settings") },
                                    onDownloadApk = saveApkToDownloadsOrPicker
                                )
                            }
                            composable(MainNavTab.PHYSICAL.route) {
                                PhysicalScreen(
                                    state = state,
                                    stopwatchRunning = stopwatchRunning,
                                    stopwatchElapsedSec = stopwatchElapsedSec,
                                    onToggleStopwatch = { viewModel.toggleStopwatch() },
                                    onResetStopwatch = { viewModel.resetStopwatch() },
                                    onSave1600mRecord = { sec, loc, notes -> viewModel.save1600mRecord(sec, loc, notes) },
                                    onDelete1600mRecord = { viewModel.delete1600mRecord(it) },
                                    onUpdateTaskStatus = { task, status -> viewModel.updateTaskStatus(task, status) },
                                    onSaveEveningCheckin = { viewModel.saveEveningCheckin(it) }
                                )
                            }
                            composable(MainNavTab.STUDY.route) {
                                StudyScreen(
                                    state = state,
                                    onUpdateTaskStatus = { task, status -> viewModel.updateTaskStatus(task, status) },
                                    onUpdateTopicStatus = { topic, st -> viewModel.updateTopicStatus(topic, st) },
                                    onAddPyqQuestion = { subj, topic, q, a, b, c, d, corr, exp, paper ->
                                        viewModel.addPyqQuestion(subj, topic, q, a, b, c, d, corr, exp, paper)
                                    },
                                    onToggleBookmark = { viewModel.toggleBookmark(it) },
                                    onRecordPyqAnswer = { q, idx -> viewModel.recordPyqAnswer(q, idx) },
                                    onSaveMockAttempt = { t, s, tot, att, cor, wr, sk, neg, cm, np, dur ->
                                        viewModel.saveMockAttempt(t, s, tot, att, cor, wr, sk, neg, cm, np, dur)
                                    }
                                )
                            }
                            composable(MainNavTab.PROGRESS.route) {
                                ProgressScreen(
                                    state = state,
                                    onGenerateNightReport = { viewModel.generateNightReport() }
                                )
                            }
                            composable(MainNavTab.PROFILE.route) {
                                ProfileScreen(
                                    state = state,
                                    onUpdateProfile = { viewModel.updateProfile(it) },
                                    onToggleReminder = { viewModel.toggleReminder(it) },
                                    onSyncAndTestNotifications = { viewModel.syncAllReminders() },
                                    onRequestNotificationPermission = requestNotifPermission,
                                    onExportJsonBackup = {
                                        exportJsonLauncher.launch("maneesh_army_gd_backup_${state.todayIso}.json")
                                    },
                                    onImportJsonBackup = {
                                        importJsonLauncher.launch(arrayOf("application/json", "*/*"))
                                    },
                                    onExportCsv = {
                                        exportCsvLauncher.launch("maneesh_army_gd_progress_${state.todayIso}.csv")
                                    },
                                    onOpenSettings = { navController.navigate("settings") },
                                    onDownloadApk = saveApkToDownloadsOrPicker
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onUpdateProfile = { viewModel.updateProfile(it) },
                                    onExportInstalledApk = saveApkToDownloadsOrPicker,
                                    onShareInstalledApk = shareApkToExternalApp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    savedApkDialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { savedApkDialogMessage = null },
            title = { Text("APK डाउनलोड हो गया ✓") },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = {
                    savedApkDialogMessage = null
                    try {
                        context.startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
                    } catch (_: Exception) {
                        viewModel.showMessage("फ़ोन के Files → Downloads में फ़ाइल देखें।")
                    }
                }) {
                    Text("Downloads खोलें")
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        savedApkDialogMessage = null
                        shareApkToExternalApp()
                    }) {
                        Text("शेयर करें")
                    }
                    TextButton(onClick = { savedApkDialogMessage = null }) {
                        Text("बंद करें")
                    }
                }
            }
        )
    }
}
