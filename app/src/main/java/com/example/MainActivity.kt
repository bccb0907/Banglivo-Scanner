package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.model.ScannedDocument
import com.example.ui.components.AppNavTab
import com.example.ui.components.BottomNavWithFab
import com.example.ui.screens.CameraAndCropScreen
import com.example.ui.screens.DocumentDetailScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.BanglivoScannerTheme

sealed class AppScreen {
    data object MainTabs : AppScreen()
    data object CameraAndCrop : AppScreen()
    data class DocumentDetail(val documentId: String) : AppScreen()
    data object Settings : AppScreen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BanglivoScannerTheme {
                BanglivoApp()
            }
        }
    }
}

@Composable
fun BanglivoApp() {
    val context = LocalContext.current
    var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.MainTabs) }
    var currentTab by remember { mutableStateOf(AppNavTab.HOME) }

    when (val screen = currentScreen) {
        is AppScreen.MainTabs -> {
            // Handle back from other tabs to Home
            if (currentTab != AppNavTab.HOME) {
                BackHandler {
                    currentTab = AppNavTab.HOME
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                bottomBar = {
                    BottomNavWithFab(
                        currentTab = currentTab,
                        onTabSelected = { tab ->
                            currentTab = tab
                        },
                        onCameraFabClick = {
                            currentScreen = AppScreen.CameraAndCrop
                        }
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_animation"
                    ) { tab ->
                        when (tab) {
                            AppNavTab.HOME -> {
                                HomeScreen(
                                    onScanClick = { currentScreen = AppScreen.CameraAndCrop },
                                    onDocumentClick = { doc ->
                                        currentScreen = AppScreen.DocumentDetail(doc.id)
                                    },
                                    onOpenSettings = {
                                        currentScreen = AppScreen.Settings
                                    },
                                    onOpenOcr = { doc ->
                                        currentScreen = AppScreen.DocumentDetail(doc.id)
                                    },
                                    onShareDocument = { doc ->
                                        Toast.makeText(
                                            context,
                                            "Sharing ${doc.title} via Banglivo Cloud...",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    onExportPdf = { doc ->
                                        currentScreen = AppScreen.DocumentDetail(doc.id)
                                    }
                                )
                            }
                            AppNavTab.TOOLS -> {
                                ToolsScreen(
                                    onScanIdCard = {
                                        currentScreen = AppScreen.CameraAndCrop
                                    }
                                )
                            }
                            AppNavTab.FILES -> {
                                FilesScreen(
                                    onDocumentClick = { doc ->
                                        currentScreen = AppScreen.DocumentDetail(doc.id)
                                    }
                                )
                            }
                            AppNavTab.ME -> {
                                SettingsScreen(
                                    onNavigateBack = { currentTab = AppNavTab.HOME }
                                )
                            }
                        }
                    }
                }
            }
        }

        is AppScreen.CameraAndCrop -> {
            BackHandler {
                currentScreen = AppScreen.MainTabs
            }

            CameraAndCropScreen(
                onDismiss = {
                    currentScreen = AppScreen.MainTabs
                },
                onDocumentCreated = { createdDoc ->
                    currentScreen = AppScreen.DocumentDetail(createdDoc.id)
                }
            )
        }

        is AppScreen.DocumentDetail -> {
            BackHandler {
                currentScreen = AppScreen.MainTabs
            }

            DocumentDetailScreen(
                documentId = screen.documentId,
                onNavigateBack = {
                    currentScreen = AppScreen.MainTabs
                },
                onOpenOcr = {
                    // Open in OCR tab
                }
            )
        }

        is AppScreen.Settings -> {
            BackHandler {
                currentScreen = AppScreen.MainTabs
            }

            SettingsScreen(
                onNavigateBack = {
                    currentScreen = AppScreen.MainTabs
                }
            )
        }
    }
}
