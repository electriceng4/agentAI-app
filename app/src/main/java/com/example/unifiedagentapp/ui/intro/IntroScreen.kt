package com.example.unifiedagentapp.ui.intro

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.unifiedagentapp.core.util.DemoLogManager
import com.example.unifiedagentapp.ui.theme.UnifiedAgentAppTheme
import kotlinx.coroutines.launch
import java.io.File

data class IntroPage(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val iconColor: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun IntroScreen(
    onIntroComplete: () -> Unit,
    onNavigateToDev: () -> Unit = {}
) {
    val pages = listOf(
        IntroPage(
            title = "알림 수집",
            description = "모든 앱의 알림을 자동으로 수집하고 분석합니다.\n카카오톡, SMS, 이메일, 카드 사용 내역까지!",
            icon = Icons.Default.Notifications,
            iconColor = Color(0xFF1976D2)
        ),
        IntroPage(
            title = "AI 분석",
            description = "수집된 데이터를 AI가 분석하여\n중요한 일정과 정보를 자동으로 추출합니다.",
            icon = Icons.Default.Psychology,
            iconColor = Color(0xFF388E3C)
        ),
        IntroPage(
            title = "생활 관리",
            description = "개인화된 인사이트와 추천을 통해\n더 효율적인 일상을 만들어보세요!",
            icon = Icons.Default.Dashboard,
            iconColor = Color(0xFFFF9800)
        )
    )
    
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    
    // 데모 로그 파일 존재 여부 확인
    val hasDemoLogs = remember {
        val demoLogsDir = File(context.filesDir, "demo_logs")
        demoLogsDir.exists() && demoLogsDir.listFiles()?.isNotEmpty() == true
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Row with Skip Button and Demo Logs Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 지난 시연 기록 보기 버튼 (데모 로그가 있을 때만 표시)
            if (hasDemoLogs) {
                TextButton(
                    onClick = onNavigateToDev
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("📄 지난 시연 기록 보기")
                }
            } else {
                Spacer(modifier = Modifier.width(1.dp))
            }
            
            // Skip Button
            TextButton(
                onClick = onIntroComplete
            ) {
                Text("건너뛰기")
            }
        }
        
        // Pager Content
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { page ->
            IntroPageContent(
                page = pages[page],
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // Page Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            repeat(pages.size) { index ->
                val isSelected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (isSelected) 12.dp else 8.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) 
                                MaterialTheme.colorScheme.primary 
                            else 
                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                )
                if (index < pages.size - 1) {
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }
        }
        
        // Navigation Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Previous Button
            if (pagerState.currentPage > 0) {
                TextButton(
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
                ) {
                    Text("이전")
                }
            } else {
                Spacer(modifier = Modifier.width(64.dp))
            }
            
            // Next/Get Started Button
            Button(
                onClick = {
                    if (pagerState.currentPage < pages.size - 1) {
                        scope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    } else {
                        onIntroComplete()
                    }
                }
            ) {
                Text(
                    if (pagerState.currentPage < pages.size - 1) "다음" else "시작하기"
                )
            }
        }
    }
}

@Composable
private fun IntroPageContent(
    page: IntroPage,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon
        Icon(
            imageVector = page.icon,
            contentDescription = null,
            modifier = Modifier.size(120.dp),
            tint = page.iconColor
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Title
        Text(
            text = page.title,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.Bold
            ),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Description
        Text(
            text = page.description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
            lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IntroScreenPreview() {
    UnifiedAgentAppTheme {
        IntroScreen(
            onIntroComplete = { },
            onNavigateToDev = { }
        )
    }
}
