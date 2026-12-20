package com.miravolabs.mycompose.animation_learn
/*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Shimmer Animation with Dynamic Material 3 Support

fun Modifier.shimmerEffect(
    baseColor: Color = Color.Unspecified,
    highlightColor: Color = Color.Unspecified
): Modifier = composed {

    val defaultBase = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
    val defaultHighlight = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.20f)

    val actualBase = if (baseColor != Color.Unspecified) baseColor else defaultBase
    val actualHighlight = if (highlightColor != Color.Unspecified) highlightColor else defaultHighlight

    val shimmerColors = listOf(
        actualBase,
        actualHighlight,
        actualBase
    )

    val transition = rememberInfiniteTransition(label = "ShimmerTransition")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ShimmerTranslate"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    this.background(brush)
}

 */