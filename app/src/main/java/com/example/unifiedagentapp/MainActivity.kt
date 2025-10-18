package com.example.unifiedagentapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.unifiedagentapp.navigation.NavGraph
import com.example.unifiedagentapp.ui.theme.UnifiedAgentAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            UnifiedAgentAppTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    Scaffold(
                        bottomBar = {
                            if (currentRoute != "intro" && currentRoute != "dev") {
                                NavigationBar {
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Home, contentDescription = "대시보드") },
                                        label = { Text("대시보드") },
                                        selected = currentRoute == "dashboard",
                                        onClick = { navController.navigate("dashboard") }
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Chat, contentDescription = "채팅") },
                                        label = { Text("채팅") },
                                        selected = currentRoute == "chat",
                                        onClick = { navController.navigate("chat") }
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "캘린더") },
                                        label = { Text("캘린더") },
                                        selected = currentRoute == "calendar",
                                        onClick = { navController.navigate("calendar") }
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Inbox, contentDescription = "인박스") },
                                        label = { Text("인박스") },
                                        selected = currentRoute == "inbox",
                                        onClick = { navController.navigate("inbox") }
                                    )
                                    NavigationBarItem(
                                        icon = { Icon(Icons.Default.Settings, contentDescription = "설정") },
                                        label = { Text("설정") },
                                        selected = currentRoute == "settings",
                                        onClick = { navController.navigate("settings") }
                                    )
                                }
                            }
                        }
                    ) { paddingValues ->
                        NavGraph(
                            navController = navController,
                            onIntroComplete = { 
                                // Intro 완료 시 추가 로직이 필요하면 여기에 추가
                            }
                        )
                    }
                }
            }
        }
    }
}

