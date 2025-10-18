package com.example.unifiedagentapp.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun CalendarScreen(
    onEventClick: (String) -> Unit = {},
    onAddEvent: () -> Unit = {}
) {
    var selectedDate by remember { mutableStateOf(Date()) }
    var viewMode by remember { mutableStateOf("월") } // 월, 주, 일
    var events by remember { mutableStateOf(emptyList<CalendarEvent>()) }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📅 캘린더") },
                actions = {
                    // 뷰 모드 선택
                    Row {
                        listOf("월", "주", "일").forEach { mode ->
                            FilterChip(
                                onClick = { viewMode = mode },
                                label = { Text(mode) },
                                selected = viewMode == mode,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddEvent,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "이벤트 추가")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 날짜 선택기
            item {
                DateSelectorCard(
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it }
                )
            }
            
            // 캘린더 그리드 (월별)
            if (viewMode == "월") {
                item {
                    MonthlyCalendarCard(
                        selectedDate = selectedDate,
                        events = events,
                        onDateClick = { selectedDate = it },
                        onEventClick = onEventClick
                    )
                }
            }
            
            // 선택된 날짜의 이벤트 목록
            item {
                SelectedDateEventsCard(
                    selectedDate = selectedDate,
                    events = events.filter { 
                        isSameDay(it.startTime, selectedDate) 
                    },
                    onEventClick = onEventClick
                )
            }
            
            // 이번 주 이벤트 요약
            item {
                WeeklyEventsSummaryCard(
                    events = events.filter { 
                        isInSameWeek(it.startTime, selectedDate) 
                    }
                )
            }
        }
    }
}

@Composable
private fun DateSelectorCard(
    selectedDate: Date,
    onDateSelected: (Date) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "📅 날짜 선택",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SimpleDateFormat("yyyy년 MM월 dd일", Locale.getDefault()).format(selectedDate),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                
                Row {
                    IconButton(onClick = { 
                        val calendar = Calendar.getInstance()
                        calendar.time = selectedDate
                        calendar.add(Calendar.DAY_OF_MONTH, -1)
                        onDateSelected(calendar.time)
                    }) {
                        Icon(Icons.Default.KeyboardArrowLeft, contentDescription = "이전 날")
                    }
                    
                    IconButton(onClick = { 
                        val calendar = Calendar.getInstance()
                        calendar.time = selectedDate
                        calendar.add(Calendar.DAY_OF_MONTH, 1)
                        onDateSelected(calendar.time)
                    }) {
                        Icon(Icons.Default.KeyboardArrowRight, contentDescription = "다음 날")
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthlyCalendarCard(
    selectedDate: Date,
    events: List<CalendarEvent>,
    onDateClick: (Date) -> Unit,
    onEventClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "📆 월별 캘린더",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // 요일 헤더
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                listOf("일", "월", "화", "수", "목", "금", "토").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        color = if (day == "일") Color.Red else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // 간단한 캘린더 그리드 (5주)
            repeat(5) { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    repeat(7) { day ->
                        val dayNumber = week * 7 + day + 1
                        val hasEvent = events.any { 
                            val calendar = Calendar.getInstance()
                            calendar.time = it.startTime
                            calendar.get(Calendar.DAY_OF_MONTH) == dayNumber
                        }
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .padding(2.dp)
                                .background(
                                    if (hasEvent) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                                    else Color.Transparent,
                                    RoundedCornerShape(4.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (dayNumber <= 31) dayNumber.toString() else "",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (hasEvent) MaterialTheme.colorScheme.primary 
                                       else MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDateEventsCard(
    selectedDate: Date,
    events: List<CalendarEvent>,
    onEventClick: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "📋 ${SimpleDateFormat("MM월 dd일", Locale.getDefault()).format(selectedDate)} 일정",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (events.isEmpty()) {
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
                        text = "이 날에는 일정이 없습니다",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                }
            } else {
                events.forEach { event ->
                    EventItem(
                        event = event,
                        onClick = { onEventClick(event.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun WeeklyEventsSummaryCard(
    events: List<CalendarEvent>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "📊 이번 주 일정 요약",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            val totalEvents = events.size
            val highPriorityEvents = events.count { it.priority == "high" }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("총 일정:", style = MaterialTheme.typography.bodyMedium)
                Text("${totalEvents}개", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("중요 일정:", style = MaterialTheme.typography.bodyMedium)
                Text("${highPriorityEvents}개", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
            
            if (events.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "다가오는 일정: ${events.first().title}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun EventItem(
    event: CalendarEvent,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = when (event.priority) {
                "high" -> MaterialTheme.colorScheme.errorContainer
                "medium" -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surfaceVariant
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 시간 표시
            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(event.startTime),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(60.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column {
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                if (event.location != null) {
                    Text(
                        text = event.location,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // 우선순위 표시
            if (event.priority == "high") {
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
    }
}

// 데이터 클래스
data class CalendarEvent(
    val id: String,
    val title: String,
    val startTime: Date,
    val endTime: Date? = null,
    val location: String? = null,
    val priority: String = "normal", // high, medium, normal
    val confidence: Float = 1.0f
)

// 유틸리티 함수들
private fun isSameDay(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance()
    val cal2 = Calendar.getInstance()
    cal1.time = date1
    cal2.time = date2
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun isInSameWeek(date1: Date, date2: Date): Boolean {
    val cal1 = Calendar.getInstance()
    val cal2 = Calendar.getInstance()
    cal1.time = date1
    cal2.time = date2
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.WEEK_OF_YEAR) == cal2.get(Calendar.WEEK_OF_YEAR)
}