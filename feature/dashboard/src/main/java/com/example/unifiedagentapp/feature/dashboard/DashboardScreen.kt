package com.example.unifiedagentapp.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

// 데이터 클래스들
data class EventItem(
    val id: String,
    val title: String,
    val time: String,
    val location: String? = null,
    val confidence: Float = 1.0f
)

data class InsightItem(
    val id: String,
    val icon: String,
    val title: String,
    val description: String,
    val priority: String = "normal" // high, normal, low
)

data class NotificationItem(
    val id: String,
    val app: String,
    val content: String,
    val time: String,
    val isRead: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onNavigateToChat: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToInbox: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onAddEvent: () -> Unit,
    onGenerateSummary: () -> Unit,
    onStartMeetingSummary: () -> Unit
) {
    // TODO: ViewModel과 연동하여 실제 데이터 가져오기
    val todayEvents = remember { mutableStateOf(emptyList<EventItem>()) }
    val aiInsights = remember { mutableStateOf(emptyList<InsightItem>()) }
    val recentNotifications = remember { mutableStateOf(emptyList<NotificationItem>()) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "안녕하세요, 고객님!",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "설정")
                    }
                }
            )
        },
        floatingActionButton = {
            SpeedDialFAB(
                onAddEvent = onAddEvent,
                onGenerateSummary = onGenerateSummary,
                onStartMeetingSummary = onStartMeetingSummary
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 오늘 일정 카드
            item {
                TodayScheduleCard(
                    events = todayEvents.value,
                    onNavigateToCalendar = onNavigateToCalendar
                )
            }

            // AI 인사이트 카드
            item {
                AIInsightCard(
                    insights = aiInsights.value,
                    onNavigateToChat = onNavigateToChat
                )
            }

            // 새 알림 요약 카드
            item {
                NewNotificationCard(
                    notifications = recentNotifications.value,
                    onNavigateToInbox = onNavigateToInbox
                )
            }
        }
    }
}

// HTML 구조에 맞는 카드 컴포넌트들
@Composable
private fun TodayScheduleCard(
    events: List<EventItem>,
    onNavigateToCalendar: () -> Unit
) {
    Card(
        onClick = onNavigateToCalendar,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📅 오늘 일정",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "더보기")
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (events.isEmpty()) {
                // 일정이 없을 때
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📅",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "오늘 일정이 없습니다",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
            } else {
                // 일정 항목들
                events.take(3).forEach { event ->
                    ScheduleItem(
                        time = event.time,
                        title = event.title,
                        location = event.location,
                        confidence = event.confidence
                    )
                }
                
                if (events.size > 3) {
                    Text(
                        text = "+${events.size - 3}개 더",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AIInsightCard(
    insights: List<InsightItem>,
    onNavigateToChat: () -> Unit
) {
    Card(
        onClick = onNavigateToChat,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🤖 AI 인사이트",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "더보기")
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (insights.isEmpty()) {
                // 인사이트가 없을 때
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🤖",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "AI 분석 결과가 없습니다",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            } else {
                // 인사이트 항목들
                insights.take(2).forEach { insight ->
                    InsightItem(
                        icon = insight.icon,
                        title = insight.title,
                        description = insight.description,
                        priority = insight.priority
                    )
                }
                
                if (insights.size > 2) {
                    Text(
                        text = "+${insights.size - 2}개 더",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NewNotificationCard(
    notifications: List<NotificationItem>,
    onNavigateToInbox: () -> Unit
) {
    Card(
        onClick = onNavigateToInbox,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "📥 새 알림 요약",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "더보기")
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (notifications.isEmpty()) {
                // 알림이 없을 때
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📥",
                        style = MaterialTheme.typography.displayMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "새로운 알림이 없습니다",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                }
            } else {
                // 알림 항목들
                notifications.take(3).forEach { notification ->
                    NotificationItem(
                        app = notification.app,
                        content = notification.content,
                        time = notification.time,
                        isRead = notification.isRead
                    )
                }
                
                if (notifications.size > 3) {
                    Text(
                        text = "+${notifications.size - 3}개 더",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SpeedDialFAB(
    onAddEvent: () -> Unit,
    onGenerateSummary: () -> Unit,
    onStartMeetingSummary: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    Column(
        horizontalAlignment = Alignment.End
    ) {
        if (expanded) {
            // 새 일정 추가
            FloatingActionButton(
                onClick = onAddEvent,
                modifier = Modifier.padding(bottom = 8.dp),
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "새 일정 추가")
            }
            
            // 오늘 요약 생성
            FloatingActionButton(
                onClick = onGenerateSummary,
                modifier = Modifier.padding(bottom = 8.dp),
                containerColor = MaterialTheme.colorScheme.secondary
            ) {
                Text("📝", style = MaterialTheme.typography.titleLarge)
            }
            
            // 회의 요약 시작
            FloatingActionButton(
                onClick = onStartMeetingSummary,
                modifier = Modifier.padding(bottom = 8.dp),
                containerColor = MaterialTheme.colorScheme.tertiary
            ) {
                Text("👥", style = MaterialTheme.typography.titleLarge)
            }
        }
        
        // 메인 FAB
        FloatingActionButton(
            onClick = { expanded = !expanded },
            containerColor = MaterialTheme.colorScheme.primary
        ) {
            Icon(
                if (expanded) Icons.Default.Close else Icons.Default.Add,
                contentDescription = if (expanded) "닫기" else "열기"
            )
        }
    }
}

// 서브 컴포넌트들
@Composable
private fun ScheduleItem(
    time: String,
    title: String,
    location: String?,
    confidence: Float = 1.0f
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = time,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(60.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            if (location != null) {
                Text(
                    text = location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
            // 신뢰도 표시 (낮은 신뢰도일 때만)
            if (confidence < 0.8f) {
                Text(
                    text = "신뢰도: ${(confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                )
            }
        }
    }
}

@Composable
private fun InsightItem(
    icon: String,
    title: String,
    description: String,
    priority: String = "normal"
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.width(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                // 우선순위 표시
                if (priority == "high") {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "긴급",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.errorContainer,
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun NotificationItem(
    app: String,
    content: String,
    time: String,
    isRead: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = app,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
                // 읽지 않은 알림 표시
                if (!isRead) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(4.dp)
                            )
                    )
                }
            }
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isRead) 
                    MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.6f)
                else 
                    MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        Text(
            text = time,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
        )
    }
}