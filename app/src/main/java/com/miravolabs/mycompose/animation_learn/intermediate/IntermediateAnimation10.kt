package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miravolabs.mycompose.R

// Animated Blur ও Glassmorphism (Modifier.blur)
// 27/12/2026 ,
// Animation Learning

@Composable
fun IntermediateAnimation10(){
    var isBlurred by remember { mutableStateOf(false) }

    val blurRadius by animateDpAsState(
        targetValue = if (isBlurred) 40.dp else 0.dp,
        animationSpec = tween(durationMillis = 600),
        label = "blurRadius"
    )

    val glassAlpha by animateFloatAsState(
        targetValue = if (isBlurred) 0.22f else 0.10f,
        animationSpec = tween(durationMillis = 600),
        label = "glassAlpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
    ){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(
                    radius = blurRadius,
                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                )
        ) {
            Box(
                modifier = Modifier
                    .offset(x = (-40).dp, y = 120.dp)
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEC4899))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 40.dp, y = (-40).dp)
                    .size(240.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF3B82F6))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = (-120).dp)
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF8B5CF6))
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = glassAlpha))
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.6f),
                            Color.White.copy(alpha = 0.1f)
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .clickable {isBlurred = !isBlurred }
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ios Style Glass Card",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isBlurred) "Blur On (tap to clear)" else "Tap to on Blur",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun IntermediateAnimation10Pro() {
    var isClearMode by remember { mutableStateOf(false) }

    val infiniteTransition = rememberInfiniteTransition(label = "skyDrift")
    val driftX by infiniteTransition.animateFloat(
        initialValue = -40f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "driftX"
    )

    val surfaceAlpha by animateFloatAsState(
        targetValue = if (isClearMode) 0.14f else 0.30f,
        animationSpec = tween(durationMillis = 400),
        label = "surfaceAlpha"
    )

    val borderHighlightAlpha by animateFloatAsState(
        targetValue = if (isClearMode) 0.90f else 0.65f,
        animationSpec = tween(durationMillis = 400),
        label = "borderHighlight"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0C4A6E),
                        Color(0xFF0284C7),
                        Color(0xFF7DD3FC)
                    )
                )
            )
    ){
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(
                    radius = 45.dp,
                    edgeTreatment = BlurredEdgeTreatment.Rectangle
                )
        ){

            Image(
                painter = painterResource(R.drawable.app_back),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            /*
            Box(
                modifier = Modifier
                    .offset(x = driftX.dp, y = 100.dp)
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.75f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = (-driftX).dp, y = (-80).dp)
                    .size(260.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE0F2FE).copy(alpha = 0.70f))
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = 40.dp, y = (-120).dp)
                    .size(200.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF38BDF8).copy(alpha = 0.85f))
            )
            */
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassSurface(
                    surfaceAlpha = surfaceAlpha,
                    borderHighlightAlpha = borderHighlightAlpha,
                    onClick = { isClearMode = !isClearMode },
                    modifier = Modifier
                        .height(48.dp)
                ) {
                    Text(
                        text = "Select All",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(10.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassSurface(
                        surfaceAlpha = surfaceAlpha,
                        borderHighlightAlpha = borderHighlightAlpha,
                        onClick = { },
                        modifier = Modifier
                            .size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    GlassSurface(
                        surfaceAlpha = surfaceAlpha,
                        borderHighlightAlpha = borderHighlightAlpha,
                        onClick = { },
                        modifier = Modifier
                            .size(48.dp)

                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
            GlassSurface(
                surfaceAlpha = surfaceAlpha,
                borderHighlightAlpha = borderHighlightAlpha,
                shape = RoundedCornerShape(28.dp),
                onClick =  { isClearMode = !isClearMode },
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isClearMode) "Clear Glass (ios 27 style)" else "Frosted Glass (ios 26 style)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "ট্যাপ করে বদলাও • চেপে ধরলে হালকা বড় হবে!",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassSurface(
    surfaceAlpha: Float,
    borderHighlightAlpha: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "glassPressScale"
    )

    val pressGlow by animateFloatAsState(
        targetValue = if (isPressed) 0.14f else 0f,
        animationSpec = tween(durationMillis = 150),
        label = "glassPressGlow"
    )

    Box(
        modifier = Modifier
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = (surfaceAlpha + pressGlow).coerceAtMost(0.6f)),
                        Color.White .copy(alpha = ((surfaceAlpha * 0.45f) + pressGlow).coerceAtMost(0.5f))
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = borderHighlightAlpha),
                        Color.White.copy(alpha = 0.15f),
                        Color.White.copy(alpha = borderHighlightAlpha * 0.6f)
                    )
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}