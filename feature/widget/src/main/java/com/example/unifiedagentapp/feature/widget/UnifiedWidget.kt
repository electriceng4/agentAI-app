package com.example.unifiedagentapp.feature.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.example.unifiedagentapp.MainActivity

class UnifiedWidget : GlanceAppWidget() {
    
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            GlanceTheme {
                WidgetContent()
            }
        }
    }
    
    @Composable
    private fun WidgetContent() {
        Box(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color.White)
                .cornerRadius(16.dp)
                .padding(16.dp)
                .clickable(actionStartActivity<MainActivity>()),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // App Title
                Text(
                    text = "Unified Agent",
                    style = TextStyle(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    ),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = GlanceModifier.height(8.dp))
                
                // Today's Schedule Summary
                Text(
                    text = "오늘 일정 3개",
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = Color(0xFF666666)
                    ),
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = GlanceModifier.height(4.dp))
                
                // Schedule Items
                repeat(3) { index ->
                    Row(
                        modifier = GlanceModifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "• ",
                            style = TextStyle(
                                fontSize = 12.sp,
                                color = Color(0xFF1976D2)
                            )
                        )
                        Text(
                            text = when (index) {
                                0 -> "팀 미팅 (10:00)"
                                1 -> "점심 약속 (12:30)"
                                else -> "프로젝트 리뷰 (15:00)"
                            },
                            style = TextStyle(
                                fontSize = 12.sp,
                                color = Color(0xFF333333)
                            )
                        )
                    }
                    
                    if (index < 2) {
                        Spacer(modifier = GlanceModifier.height(2.dp))
                    }
                }
                
                Spacer(modifier = GlanceModifier.height(8.dp))
                
                // Open App Button
                Text(
                    text = "앱 열기",
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1976D2)
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

class UnifiedWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = UnifiedWidget()
}
