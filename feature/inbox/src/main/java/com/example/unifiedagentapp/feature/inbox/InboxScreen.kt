package com.example.unifiedagentapp.feature.inbox

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    onItemClick: (String) -> Unit = {},
    onMarkAsRead: (String) -> Unit = {}
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("전체") }
    var selectedTab by remember { mutableStateOf("전체") }
    var notifications by remember { mutableStateOf(emptyList<InboxItem>()) }
    
    val filters = listOf("전체", "카카오톡", "SMS", "이메일", "알림", "기타")
    val tabs = listOf("전체", "검토", "처리됨")
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📥 인박스") },
                actions = {
                    IconButton(onClick = { /* TODO: 새로고침 */ }) {
                        Icon(Icons.Default.Refresh, contentDescription = "새로고침")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 검색 바
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("알림 검색") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "검색") },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "지우기")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    singleLine = true
                )
            }
            
            // 필터 칩
            LazyRow(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filters.size) { index ->
                    val filter = filters[index]
                    FilterChip(
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        selected = selectedFilter == filter
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 탭
            TabRow(
                selectedTabIndex = tabs.indexOf(selectedTab),
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, tab ->
                    Tab(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        text = { Text(tab) }
                    )
                }
            }
            
            // 알림 목록
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 통계 카드
                item {
                    InboxStatsCard(notifications)
                }
                
                // 알림 항목들
                val filteredNotifications = notifications.filter { notification ->
                    val matchesSearch = searchQuery.isEmpty() || 
                                      notification.title.contains(searchQuery, ignoreCase = true) ||
                                      notification.content.contains(searchQuery, ignoreCase = true)
                    val matchesFilter = selectedFilter == "전체" || notification.source == selectedFilter
                    val matchesTab = when (selectedTab) {
                        "전체" -> true
                        "검토" -> !notification.isProcessed
                        "처리됨" -> notification.isProcessed
                        else -> true
                    }
                    matchesSearch && matchesFilter && matchesTab
                }
                
                if (filteredNotifications.isEmpty()) {
                    item {
                        EmptyInboxCard()
                    }
                } else {
                    items(filteredNotifications) { notification ->
                        InboxItemCard(
                            item = notification,
                            onClick = { onItemClick(notification.id) },
                            onMarkAsRead = { onMarkAsRead(notification.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InboxStatsCard(notifications: List<InboxItem>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatItem(
                label = "전체",
                value = "${notifications.size}",
                icon = "📥"
            )
            StatItem(
                label = "미처리",
                value = "${notifications.count { !it.isProcessed }}",
                icon = "⏳"
            )
            StatItem(
                label = "처리됨",
                value = "${notifications.count { it.isProcessed }}",
                icon = "✅"
            )
            StatItem(
                label = "중요",
                value = "${notifications.count { it.priority == "high" }}",
                icon = "🔴"
            )
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    icon: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            style = MaterialTheme.typography.titleLarge
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}

@Composable
private fun InboxItemCard(
    item: InboxItem,
    onClick: () -> Unit,
    onMarkAsRead: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (item.isProcessed) 
                MaterialTheme.colorScheme.surfaceVariant 
            else 
                MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            // 앱 아이콘
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        getSourceColor(item.source),
                        RoundedCornerShape(8.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getSourceIcon(item.source),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            // 알림 내용
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (item.isProcessed) FontWeight.Normal else FontWeight.Medium,
                        color = if (item.isProcessed) 
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        else 
                            MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 우선순위 표시
                        if (item.priority == "high") {
                            Text(
                                text = "🔴",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        
                        // 읽음 상태 표시
                        if (!item.isProcessed) {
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
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = item.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                    maxLines = 2,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.source,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Text(
                        text = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault()).format(item.timestamp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyInboxCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "📥",
                style = MaterialTheme.typography.displayLarge
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "알림이 없습니다",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "새로운 알림이 수집되면 여기에 표시됩니다",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

// 데이터 클래스
data class InboxItem(
    val id: String,
    val title: String,
    val content: String,
    val source: String,
    val timestamp: Date,
    val priority: String = "normal", // high, medium, normal
    val isProcessed: Boolean = false,
    val confidence: Float = 1.0f
)

// 유틸리티 함수들
private fun getSourceIcon(source: String): String {
    return when (source) {
        "카카오톡" -> "💬"
        "SMS" -> "📱"
        "이메일" -> "📧"
        "알림" -> "🔔"
        else -> "📄"
    }
}

private fun getSourceColor(source: String): Color {
    return when (source) {
        "카카오톡" -> Color(0xFFFEE500)
        "SMS" -> Color(0xFF4CAF50)
        "이메일" -> Color(0xFF2196F3)
        "알림" -> Color(0xFFFF9800)
        else -> Color(0xFF9E9E9E)
    }
}