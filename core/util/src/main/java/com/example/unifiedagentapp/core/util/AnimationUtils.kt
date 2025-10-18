package com.example.unifiedagentapp.core.util

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

/**
 * 공통 애니메이션 유틸리티 함수들
 */

// Animation Specs
val FastAnimationSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 300)
val MediumAnimationSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 500)
val SlowAnimationSpec: FiniteAnimationSpec<Float> = tween(durationMillis = 1000)

val FastSpringSpec = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow
)

// Crossfade Transition
@Composable
fun CrossfadeTransition(
    targetState: Boolean,
    animationSpec: FiniteAnimationSpec<Float> = MediumAnimationSpec,
    content: @Composable (Boolean) -> Unit
) {
    Crossfade(
        targetState = targetState,
        animationSpec = animationSpec,
        label = "crossfade_transition"
    ) { state ->
        content(state)
    }
}

// Slide Transition
@Composable
fun SlideTransition(
    direction: SlideDirection,
    targetState: Boolean,
    content: @Composable (Boolean) -> Unit
) {
    AnimatedVisibility(
        visible = targetState,
        enter = when (direction) {
            SlideDirection.LeftToRight -> slideInHorizontally(
                initialOffsetX = { -it }
            ) + fadeIn()
            SlideDirection.RightToLeft -> slideInHorizontally(
                initialOffsetX = { it }
            ) + fadeIn()
            SlideDirection.TopToBottom -> slideInVertically(
                initialOffsetY = { -it }
            ) + fadeIn()
            SlideDirection.BottomToTop -> slideInVertically(
                initialOffsetY = { it }
            ) + fadeIn()
        },
        exit = when (direction) {
            SlideDirection.LeftToRight -> slideOutHorizontally(
                targetOffsetX = { it }
            ) + fadeOut()
            SlideDirection.RightToLeft -> slideOutHorizontally(
                targetOffsetX = { -it }
            ) + fadeOut()
            SlideDirection.TopToBottom -> slideOutVertically(
                targetOffsetY = { it }
            ) + fadeOut()
            SlideDirection.BottomToTop -> slideOutVertically(
                targetOffsetY = { -it }
            ) + fadeOut()
        }
    ) {
        content(targetState)
    }
}

// FAB Rotation Animation
@Composable
fun FabRotation(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 45f else 0f,
        animationSpec = FastSpringSpec,
        label = "fab_rotation"
    )
    
    Box(
        modifier = modifier.rotate(rotation),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

// Confidence Color Animation
@Composable
fun ConfidenceColorAnimation(
    confidence: Float,
    animationSpec: AnimationSpec<Color> = tween(800),
    content: @Composable (Color) -> Unit
) {
    val targetColor = when {
        confidence >= 0.8f -> MaterialTheme.colorScheme.primary
        confidence >= 0.5f -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.error
    }
    
    val animatedColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = animationSpec,
        label = "confidence_color"
    )
    
    content(animatedColor)
}

// Scale Animation for Buttons
@Composable
fun ScaleAnimation(
    isPressed: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = FastSpringSpec,
        label = "scale_animation"
    )
    
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
    ) {
        content()
    }
}

// Typing Indicator Animation
@Composable
fun TypingIndicator(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "typing_indicator")
    
    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1_alpha"
    )
    
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2_alpha"
    )
    
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, delayMillis = 400),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3_alpha"
    )
    
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val alpha = when (index) {
                0 -> dot1Alpha
                1 -> dot2Alpha
                else -> dot3Alpha
            }
            
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = alpha)
                    )
            )
        }
    }
}

// Pulse Animation for Important Elements
@Composable
fun PulseAnimation(
    isActive: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_animation")
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 1.1f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isActive) 0.7f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    
    Box(
        modifier = modifier.graphicsLayer {
            scaleX = scale
            scaleY = scale
            this.alpha = alpha
        }
    ) {
        content()
    }
}

// Shake Animation for Errors
@Composable
fun ShakeAnimation(
    isShaking: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "shake_animation")
    
    val offsetX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isShaking) 10f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shake_offset"
    )
    
    Box(
        modifier = modifier.graphicsLayer {
            translationX = offsetX
        }
    ) {
        content()
    }
}

enum class SlideDirection {
    LeftToRight,
    RightToLeft,
    TopToBottom,
    BottomToTop
}
