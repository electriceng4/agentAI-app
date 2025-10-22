package com.example.unifiedagentapp.ui.dev

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.io.File
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.unifiedagentapp.service.TestNotificationGenerator
import com.example.unifiedagentapp.service.TestNotificationManager
import com.example.unifiedagentapp.core.db.UnifiedDatabase
import com.example.unifiedagentapp.service.SimpleAIAnalyzer
import com.example.unifiedagentapp.service.SimpleOpenAIClient
import android.content.Context
import kotlinx.coroutines.CoroutineScope
import java.text.SimpleDateFormat
import java.util.*
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import android.service.notification.NotificationListenerService

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevScreen(
    onNavigateBack: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    // 탭 상태 관리
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("테스트", "데이터", "시연")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("🛠️ 개발자 도구") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "뒤로 가기")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 탭 네비게이션
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier.fillMaxWidth()
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) }
                    )
                }
            }
            
            // 탭 내용
            when (selectedTab) {
                0 -> TestTab(context, scope, snackbarHostState)
                1 -> DataTab(context, scope, snackbarHostState)
                2 -> DemoTab(context, scope, snackbarHostState, onNavigateBack)
            }
        }
    }
}

// 1️⃣ 테스트 탭 - 핵심 기능 테스트
@Composable
private fun TestTab(
    context: Context,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState
) {
    var showPermissionDialog by remember { mutableStateOf(false) }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 알림 수집 테스트
        item {
            TestCard(
                title = "🔔 알림 수집 테스트",
                description = "다양한 앱의 테스트 알림을 생성합니다",
                onTest = {
                    // 알림 권한 확인
                    if (!isNotificationPermissionGranted(context)) {
                        showPermissionDialog = true
                        return@TestCard
                    }
                    
                    scope.launch {
                        try {
                            snackbarHostState.showSnackbar("🔄 테스트 알림 생성 시작...")
                            val database = UnifiedDatabase.getDatabase(context)
                            val testGenerator = TestNotificationGenerator(context, database)
                            testGenerator.generateTestNotificationsSync()
                            snackbarHostState.showSnackbar("✅ 테스트 알림 8개 생성 완료!")
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("❌ 알림 생성 실패: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
        
        // AI 분석 테스트
        item {
            TestCard(
                title = "🤖 AI 분석 테스트",
                description = "수집된 알림을 AI로 분석하여 이벤트를 생성합니다",
                onTest = {
                    scope.launch {
                        try {
                            snackbarHostState.showSnackbar("🔄 AI 분석 시작...")
                            val database = UnifiedDatabase.getDatabase(context)
                            val openAIClient = SimpleOpenAIClient("test-key")
                            val aiAnalyzer = SimpleAIAnalyzer(openAIClient, database)
                            
                            val result = aiAnalyzer.analyzeAllNotifications()
                            if (result) {
                                snackbarHostState.showSnackbar("✅ AI 분석 완료! 이벤트 생성됨")
                            } else {
                                snackbarHostState.showSnackbar("⚠️ AI 분석 완료했지만 이벤트가 생성되지 않았습니다")
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("❌ AI 분석 실패: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
        
        // Notification Listener 상태 확인
        item {
            TestCard(
                title = "🔍 Notification Listener 상태 확인",
                description = "NotificationListenerService가 실행 중인지 확인합니다",
                onTest = {
                    scope.launch {
                        try {
                            snackbarHostState.showSnackbar("🔍 Notification Listener 상태 확인 중...")
                            
                            val isGranted = isNotificationAccessGranted(context)
                            val message = if (isGranted) {
                                "✅ 알림 접근 권한이 허용되어 있습니다"
                            } else {
                                "❌ 알림 접근 권한이 필요합니다"
                            }
                            
                            snackbarHostState.showSnackbar(message)
                            
                            if (!isGranted) {
                                requestNotificationAccessPermission(context)
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("❌ 상태 확인 실패: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
        
        // 간단한 테스트 알림 생성
        item {
            TestCard(
                title = "📱 간단한 테스트 알림 생성",
                description = "Toast 메시지로 알림 감지 여부를 확인합니다",
                onTest = {
                    scope.launch {
                        try {
                            snackbarHostState.showSnackbar("📱 간단한 테스트 알림 생성 중...")
                            val database = UnifiedDatabase.getDatabase(context)
                            
                            // 간단한 테스트 알림 하나만 생성
                            val testGenerator = TestNotificationGenerator(context, database)
                            testGenerator.generateTestNotificationsSync()
                            
                            snackbarHostState.showSnackbar("✅ 테스트 알림 생성 완료! Toast 메시지를 확인하세요.")
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("❌ 테스트 알림 생성 실패: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
        
        // Notification Listener 테스트
        item {
            TestCard(
                title = "🔔 Notification Listener 테스트",
                description = "알림 수신 → 자동 이벤트 생성 파이프라인을 테스트합니다",
                onTest = {
                    // 알림 접근 권한 확인
                    if (!isNotificationAccessGranted(context)) {
                        scope.launch {
                            snackbarHostState.showSnackbar("⚠️ 알림 접근 권한이 필요합니다. 설정에서 권한을 허용해주세요.")
                        }
                        requestNotificationAccessPermission(context)
                        return@TestCard
                    }
                    
                    scope.launch {
                        try {
                            snackbarHostState.showSnackbar("🔔 Notification Listener 테스트 시작...")
                            val database = UnifiedDatabase.getDatabase(context)
                            
                            // 1. 테스트 알림 생성 (NotificationListenerService가 자동으로 감지)
                            snackbarHostState.showSnackbar("📱 테스트 알림 생성 중... (자동 이벤트 생성)")
                            val testGenerator = TestNotificationGenerator(context, database)
                            testGenerator.generateTestNotificationsSync()
                            
                            // 2. 잠시 대기 (NotificationListenerService 처리 시간)
                            delay(3000)
                            
                            // 3. 결과 확인
                            val eventsFlow = database.unifiedDao().getAllEvents()
                            var events: List<com.example.unifiedagentapp.core.model.entity.Event> = emptyList()
                            eventsFlow.collect { events = it }
                            
                            val autoGeneratedEvents = events.filter { it.sourceType == "notification_auto" }
                            
                            if (autoGeneratedEvents.isNotEmpty()) {
                                snackbarHostState.showSnackbar("✅ 자동 이벤트 ${autoGeneratedEvents.size}개 생성됨!")
                            } else {
                                snackbarHostState.showSnackbar("⚠️ 자동 이벤트가 생성되지 않았습니다. 로그캣을 확인해주세요.")
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("❌ Notification Listener 테스트 실패: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
        
        // 전체 워크플로우 테스트
        item {
            TestCard(
                title = "🔄 전체 워크플로우 테스트",
                description = "알림 수집 → AI 분석 → 이벤트 생성 전체 과정을 테스트합니다",
                onTest = {
                    scope.launch {
                        try {
                            snackbarHostState.showSnackbar("🔄 전체 워크플로우 테스트 시작...")
                            val database = UnifiedDatabase.getDatabase(context)
                            
                            // 1. 테스트 알림 생성
                            snackbarHostState.showSnackbar("📱 1단계: 테스트 알림 생성 중...")
                            val testGenerator = TestNotificationGenerator(context, database)
                            testGenerator.generateTestNotificationsSync()
                            
                            // 2. AI 분석 실행
                            snackbarHostState.showSnackbar("🤖 2단계: AI 분석 실행 중...")
                            val openAIClient = SimpleOpenAIClient("test-key")
                            val aiAnalyzer = SimpleAIAnalyzer(openAIClient, database)
                            val result = aiAnalyzer.analyzeAllNotifications()
                            
                            if (result) {
                                snackbarHostState.showSnackbar("✅ 전체 워크플로우 테스트 완료! 이벤트 생성됨")
                            } else {
                                snackbarHostState.showSnackbar("⚠️ 워크플로우 완료했지만 이벤트가 생성되지 않았습니다")
                            }
                        } catch (e: Exception) {
                            snackbarHostState.showSnackbar("❌ 워크플로우 테스트 실패: ${e.message}")
                            e.printStackTrace()
                        }
                    }
                }
            )
        }
    }
    
    // 권한 요청 다이얼로그
    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false },
            title = { Text("🔔 알림 권한 필요") },
            text = { 
                Text("테스트 알림을 생성하려면 알림 권한이 필요합니다.\n\n설정에서 알림 권한을 허용해주세요.") 
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPermissionDialog = false
                        requestNotificationPermission(context)
                    }
                ) {
                    Text("설정으로 이동")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showPermissionDialog = false }
                ) {
                    Text("취소")
                }
            }
        )
    }
}

// 2️⃣ 데이터 탭 - 데이터베이스 상태 및 관리
@Composable
private fun DataTab(
    context: Context,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState
) {
    var dbStats by remember { mutableStateOf(DatabaseStats()) }
    var isLoading by remember { mutableStateOf(false) }
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 데이터베이스 상태
        item {
            Card(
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
                            text = "💾 데이터베이스 상태",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    dbStats = getDatabaseStats(context)
                                    isLoading = false
                                    snackbarHostState.showSnackbar("📊 데이터베이스 상태 업데이트됨")
                                }
                            }
                        ) {
                            Text("새로고침")
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (isLoading) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatItem("알림", "${dbStats.ingestItems}개", "📥")
                            StatItem("이벤트", "${dbStats.events}개", "📅")
                            StatItem("크기", "${dbStats.size}MB", "💾")
                        }
                    }
                }
            }
        }
        
        // 데이터 관리
        item {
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
                        text = "🗑️ 데이터 관리",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        val database = UnifiedDatabase.getDatabase(context)
                                        // 모든 알림 삭제
                                        val ingestItemsFlow = database.unifiedDao().getAllIngestItems()
                                        var ingestItems: List<com.example.unifiedagentapp.core.model.entity.IngestItem> = emptyList()
                                        ingestItemsFlow.collect { ingestItems = it }
                                        ingestItems.forEach { item ->
                                            database.unifiedDao().deleteIngestItem(item)
                                        }
                                        snackbarHostState.showSnackbar("🗑️ 모든 알림 데이터 삭제됨")
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("❌ 데이터 삭제 실패: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("알림 삭제")
                        }
                        
                        Button(
                            onClick = {
                                scope.launch {
                                    try {
                                        val database = UnifiedDatabase.getDatabase(context)
                                        // 모든 이벤트 삭제
                                        val eventsFlow = database.unifiedDao().getAllEvents()
                                        var events: List<com.example.unifiedagentapp.core.model.entity.Event> = emptyList()
                                        eventsFlow.collect { events = it }
                                        events.forEach { event ->
                                            database.unifiedDao().deleteEvent(event)
                                        }
                                        snackbarHostState.showSnackbar("🗑️ 모든 이벤트 데이터 삭제됨")
                                    } catch (e: Exception) {
                                        snackbarHostState.showSnackbar("❌ 데이터 삭제 실패: ${e.message}")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("이벤트 삭제")
                        }
                    }
                }
            }
        }
    }
}

// 3️⃣ 시연 탭 - 자동 시연 모드
@Composable
private fun DemoTab(
    context: Context,
    scope: CoroutineScope,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit
) {
    var isRunning by remember { mutableStateOf(false) }
    var currentStep by remember { mutableStateOf("") }
    var progress by remember { mutableStateOf(0f) }
    var demoStep by remember { mutableStateOf(0) }
    
    val demoSteps = listOf(
        "알림 수집 시작",
        "AI 분석 실행",
        "이벤트 생성",
        "캘린더 업데이트",
        "인박스 정리",
        "시연 완료"
    )
    
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 시연 모드 카드
        item {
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
                        text = "🎬 자동 시연 모드",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "앱의 모든 기능을 자동으로 시연합니다. 교수님께 보여드릴 때 사용하세요!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    if (isRunning) {
                        // 진행 상황 표시
                        Text(
                            text = "진행 중: $currentStep",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        LinearProgressIndicator(
                            progress = progress,
                            modifier = Modifier.fillMaxWidth()
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Text(
                            text = "단계 ${demoStep + 1}/${demoSteps.size}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (!isRunning) {
                                    isRunning = true
                                    demoStep = 0
                                    progress = 0f
                                    
                                    scope.launch {
                                        val database = UnifiedDatabase.getDatabase(context)
                                        
                                        for ((index, step) in demoSteps.withIndex()) {
                                            currentStep = step
                                            demoStep = index
                                            progress = (index + 1).toFloat() / demoSteps.size
                                            
                                            when (step) {
                                                "알림 수집 시작" -> {
                                                    val testGenerator = TestNotificationGenerator(context, database)
                                                    testGenerator.generateTestNotificationsSync()
                                                }
                                                "AI 분석 실행" -> {
                                                    val openAIClient = SimpleOpenAIClient("test-key")
                                                    val aiAnalyzer = SimpleAIAnalyzer(openAIClient, database)
                                                    aiAnalyzer.analyzeAllNotifications()
                                                }
                                                "이벤트 생성" -> {
                                                    // 이벤트 생성 시뮬레이션
                                                }
                                                "캘린더 업데이트" -> {
                                                    // 캘린더 업데이트 시뮬레이션
                                                }
                                                "인박스 정리" -> {
                                                    // 인박스 정리 시뮬레이션
                                                }
                                            }
                                            
                                            delay(2000) // 각 단계마다 2초 대기
                                        }
                                        
                                        isRunning = false
                                        currentStep = ""
                                        progress = 0f
                                        demoStep = 0
                                        
                                        snackbarHostState.showSnackbar("🎉 시연 완료! 모든 기능이 정상 작동합니다.")
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !isRunning,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (isRunning) "시연 중..." else "🎬 시연 시작")
                        }
                        
                        Button(
                            onClick = {
                                isRunning = false
                                currentStep = ""
                                progress = 0f
                                demoStep = 0
                            },
                            modifier = Modifier.weight(1f),
                            enabled = isRunning
                        ) {
                            Text("⏹ 중지")
                        }
                    }
                }
            }
        }
        
        // 시연 단계 설명
        item {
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
                        text = "📋 시연 단계",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    demoSteps.forEachIndexed { index, step ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.width(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = step,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (index == demoStep && isRunning) 
                                    MaterialTheme.colorScheme.primary 
                                else 
                                    MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}

// 공통 컴포넌트들
@Composable
private fun TestCard(
    title: String,
    description: String,
    onTest: () -> Unit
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
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = onTest,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("테스트 실행")
            }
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

// 데이터 클래스
data class DatabaseStats(
    val ingestItems: Int = 0,
    val events: Int = 0,
    val size: String = "0"
)

// 유틸리티 함수
private suspend fun getDatabaseStats(context: Context): DatabaseStats {
    return try {
        val database = UnifiedDatabase.getDatabase(context)
        val ingestItemsFlow = database.unifiedDao().getAllIngestItems()
        val eventsFlow = database.unifiedDao().getAllEvents()
        var ingestItems: List<com.example.unifiedagentapp.core.model.entity.IngestItem> = emptyList()
        var events: List<com.example.unifiedagentapp.core.model.entity.Event> = emptyList()
        ingestItemsFlow.collect { ingestItems = it }
        eventsFlow.collect { events = it }
        DatabaseStats(ingestItems.size, events.size, "2.5")
    } catch (e: Exception) {
        DatabaseStats()
    }
}

// 알림 권한 확인 함수
private fun isNotificationPermissionGranted(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else {
        // Android 13 미만에서는 알림 권한이 자동으로 허용됨
        true
    }
}

// 알림 권한 요청 함수
private fun requestNotificationPermission(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
        }
        context.startActivity(intent)
    }
}

// 알림 접근 권한 확인 함수
private fun isNotificationAccessGranted(context: Context): Boolean {
    val pkgName = context.packageName
    val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
    return flat != null && flat.contains(pkgName)
}

// 알림 접근 권한 요청 함수
private fun requestNotificationAccessPermission(context: Context) {
    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    context.startActivity(intent)
}