package com.vavy.presentation

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.FileProvider
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vavy.data.local.entity.DailyLog
import com.vavy.data.local.entity.PeriodEntry
import com.vavy.presentation.home.VavyApp
import com.vavy.presentation.navigation.Screen
import com.vavy.presentation.onboarding.OnboardingScreen
import com.vavy.presentation.navigation.VavyNavHost
import com.vavy.presentation.navigation.bottomNavItems
import com.vavy.presentation.theme.AppTheme
import com.vavy.presentation.theme.VavyTheme
import com.vavy.util.DateUtils
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        var showOnboarding by mutableStateOf(false)
        var savedUserName by mutableStateOf("")

        VavyApp.exportCallback = { periods, logs, _ ->
            runOnUiThread {
                showExportDialog(periods, logs)
            }
        }

        setContent {
            val darkMode by VavyApp.settingsDataStore.darkMode.collectAsState(initial = false)
            val themeColor by VavyApp.settingsDataStore.themeColor.collectAsState(initial = "pink")
            val onboardingCompleted by VavyApp.settingsDataStore.onboardingCompleted.collectAsState(initial = false)
            val userName by VavyApp.settingsDataStore.userName.collectAsState(initial = "")

            LaunchedEffect(onboardingCompleted, userName) {
                if (!onboardingCompleted || userName.isEmpty()) {
                    showOnboarding = true
                }
            }

            val showTour by VavyApp.settingsDataStore.onboardingCompleted.collectAsState(initial = false)

            val theme = when (themeColor) {
                "lavender" -> AppTheme.LAVENDER
                "beige" -> AppTheme.BEIGE
                "blue" -> AppTheme.BLUE
                "coral" -> AppTheme.CORAL
                "peach" -> AppTheme.PEACH
                "mint" -> AppTheme.MINT
                "blood" -> AppTheme.BLOOD
                else -> AppTheme.PINK
            }

            VavyTheme(darkTheme = darkMode, theme = theme) {
                if (showOnboarding && (onboardingCompleted == false || userName.isEmpty())) {
                    OnboardingScreen(
                        settingsDataStore = VavyApp.settingsDataStore,
                        onComplete = {
                            showOnboarding = false
                        }
                    )
                } else {
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    val showBottomBar = currentRoute in bottomNavItems.map { it.route }

                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        bottomBar = {
if (showBottomBar) {
                                val navItemColors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                NavigationBar(
                                    containerColor = MaterialTheme.colorScheme.surface
                                ) {
                                    bottomNavItems.forEach { screen ->
                                        NavigationBarItem(
                                            icon = {
                                                Icon(
                                                        imageVector = if (currentRoute == screen.route) screen.selectedIcon!! else screen.unselectedIcon!!,
                                                        contentDescription = screen.title
                                                    )
                                            },
                                            label = { Text(screen.title) },
                                            selected = currentRoute == screen.route,
                                            colors = navItemColors,
                                            onClick = {
                                                if (currentRoute != screen.route) {
                                                    navController.navigate(screen.route) {
                                                        popUpTo(Screen.Home.route) { saveState = true }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        VavyNavHost(
                            navController = navController,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            }
        }
    }

    private fun showOnboardingComplete() {

    }
    
    private fun showExportDialog(periods: List<PeriodEntry>, logs: List<DailyLog>) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        
        val csvBuilder = StringBuilder()
        
        // Period data
        csvBuilder.append("PERIODS\n")
        csvBuilder.append("Start Date,End Date,Duration\n")
        periods.sortedBy { it.startDate }.forEach { period ->
            val start = dateFormat.format(Date(period.startDate))
            val end = period.endDate?.let { dateFormat.format(Date(it)) } ?: ""
            csvBuilder.append("$start,$end,${period.duration}\n")
        }
        
        csvBuilder.append("\nDAILY LOGS\n")
        csvBuilder.append("Date,Flow,Blood Color,Consistency,Mood,Pain,Cravings,Energy,Sleep,Symptoms\n")
        logs.sortedBy { it.date }.forEach { log ->
            val dateStr = dateFormat.format(Date(log.date))
            csvBuilder.append("$dateStr,${log.flow ?: ""},${log.bloodColor ?: ""},${log.consistency ?: ""},${log.mood ?: ""},${log.pain ?: ""},${log.cravings ?: ""},${log.energy ?: ""},${log.sleep ?: ""},${log.symptoms ?: ""}\n")
        }
        
        try {
            val fileName = "vavy_export_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}.csv"
            val file = File(getExternalFilesDir(null), fileName)
            file.writeText(csvBuilder.toString())
            
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Export Vavy Data"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}