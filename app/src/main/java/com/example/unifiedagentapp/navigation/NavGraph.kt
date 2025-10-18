package com.example.unifiedagentapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.unifiedagentapp.feature.calendar.CalendarScreen
import com.example.unifiedagentapp.ui.chat.ChatScreen
import com.example.unifiedagentapp.feature.dashboard.DashboardScreen
import com.example.unifiedagentapp.ui.dev.DevScreen
import com.example.unifiedagentapp.feature.inbox.InboxScreen
import com.example.unifiedagentapp.feature.settings.SettingsScreen
import com.example.unifiedagentapp.ui.intro.IntroScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    onIntroComplete: () -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = "intro"
    ) {
        composable("intro") {
            IntroScreen(
                onIntroComplete = {
                    onIntroComplete()
                    navController.navigate("dashboard") {
                        popUpTo("intro") { inclusive = true }
                    }
                },
                onNavigateToDev = {
                    navController.navigate("dev")
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                onNavigateToChat = { navController.navigate("chat") },
                onNavigateToCalendar = { navController.navigate("calendar") },
                onNavigateToInbox = { navController.navigate("inbox") },
                onNavigateToSettings = { navController.navigate("settings") },
                onAddEvent = { 
                    // TODO: 이벤트 추가 화면으로 이동
                },
                onGenerateSummary = {
                    // TODO: 요약 생성 기능
                },
                onStartMeetingSummary = {
                    // TODO: 회의 요약 시작
                }
            )
        }

        composable("chat") {
            ChatScreen(
                onStartConversation = {
                    // TODO: 대화 시작 로직
                }
            )
        }

        composable("calendar") {
            CalendarScreen(
                onEventClick = { eventId ->
                    // TODO: 이벤트 상세 화면으로 이동
                },
                onAddEvent = {
                    // TODO: 이벤트 추가 화면으로 이동
                }
            )
        }

        composable("inbox") {
            InboxScreen(
                onItemClick = { itemId ->
                    // TODO: 항목 상세 화면으로 이동
                },
                onMarkAsRead = { itemId ->
                    // TODO: 읽음 처리
                }
            )
        }

        composable("settings") {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToDev = {
                    navController.navigate("dev")
                }
            )
        }

        composable("dev") {
            DevScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
