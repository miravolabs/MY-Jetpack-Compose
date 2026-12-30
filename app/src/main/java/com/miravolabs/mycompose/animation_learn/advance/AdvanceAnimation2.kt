package com.miravolabs.mycompose.animation_learn.advance

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationEndReason
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Preview
@Composable
fun AdvanceAnimation2Part1(){
    val dragOffset = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val scope = rememberCoroutineScope()

    var isDragging by remember { mutableStateOf(false) }

    val grabScale by animateFloatAsState(
        targetValue = if (isDragging) 1.07f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "grabScale"
    )

    fun snapBackToCenter(){
        isDragging = false
        scope.launch {
            dragOffset.animateTo(
                targetValue = Offset.Zero,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .border(
                    width = 2.dp,
                    color = MaterialTheme.colorScheme.outlineVariant,
                    shape = RoundedCornerShape(28.dp)
                )
        )

        Card(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = dragOffset.value.x.roundToInt(),
                        y = dragOffset.value.y.roundToInt()
                    )
                }
                .graphicsLayer {
                    scaleX = grabScale
                    scaleY = grabScale
                    rotationZ = (dragOffset.value.x / 25f)
                }
                .size(160.dp)
                .pointerInput(Unit){
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scope.launch {
                                dragOffset.snapTo(dragOffset.value + dragAmount)
                            }
                        },
                        onDragEnd = {
                            snapBackToCenter()
                        },
                        onDragCancel = {
                            snapBackToCenter()
                        }
                    )
                },
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isDragging) 16.dp else 4.dp
            )
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ){
                Text(
                    text = if (isDragging) "Dragging!" else "Drag Me!",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }
    }
}


// Advance Animation Learning // 29-12-2026 . part 2

data class SwipeCardData(
    val id: Int,
    val title: String,
    val color: Color
)

@Composable
fun AdvanceAnimation2Part2(){
    val initialCards = remember {
        listOf(
            SwipeCardData(1, "Jetpack Compose", Color(0xFF1565C0)),
            SwipeCardData(2, "Coroutines & Flow", Color(0xFF2E7D32)),
            SwipeCardData(3, "Material 3 Design", Color(0xFF6A1B9A)),
            SwipeCardData(4, "Gesture Animation", Color(0xFFEF6C00)),
            SwipeCardData(5, "Keep Building! 🚀", Color(0xFFC62828))
        )
    }

    var cards by remember { mutableStateOf(initialCards) }
    var lastAction by remember { mutableStateOf("কার্ড ডানে বা বামে টানো ← →") }
    var isDismissing by remember { mutableStateOf(false) }

    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val density = LocalDensity.current
    val swipeThreshold = with(density) { 120.dp.toPx() }
    val flyOutDistance = with(density) { 500.dp.toPx() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = lastAction,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(28.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp),
            contentAlignment = Alignment.Center
        ) {
            if (cards.isEmpty()){
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sob Card Ses! ",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Button(
                        onClick = {
                            cards = initialCards
                            lastAction = "কার্ড ডানে বা বামে টানো ← →"
                        }
                    ){
                        Text(
                            text = "Reset Cards"
                        )
                    }
                }
            } else {
                if (cards.size > 1) {
                    val nextCard = cards[1]
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp)
                            .graphicsLayer {
                                val dragProgress = (offsetX.value.absoluteValue / swipeThreshold).coerceIn(0f,1f)
                                val scale = lerp(
                                    start = 0.90f,
                                    stop = 1f,
                                    fraction = dragProgress
                                )
                                scaleX = scale
                                scaleY = scale
                                alpha = lerp(
                                    start = 0.60f,
                                    stop = 1f,
                                    fraction = dragProgress
                                )
                                translationY = lerp(
                                    start = 24.dp.toPx(),
                                    stop = 0f,
                                    fraction = dragProgress
                                )
                            },
                        shape = RoundedCornerShape(28.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = nextCard.color
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = nextCard.title,
                                color = Color.White,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                val topCard = cards.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                        .offset {
                            IntOffset(x = offsetX.value.roundToInt(), y = 0)
                        }
                        .graphicsLayer {
                            rotationZ = offsetX.value / 25f
                        }
                        .pointerInput(topCard.id) {
                            detectHorizontalDragGestures(
                                onHorizontalDrag = { change, dragAmount ->
                                    if (isDismissing) return@detectHorizontalDragGestures
                                    change.consume()
                                    scope.launch {
                                        offsetX.snapTo(offsetX.value + dragAmount)
                                    }
                                },
                                onDragEnd = {
                                    if (isDismissing) return@detectHorizontalDragGestures
                                    scope.launch {
                                        if (offsetX.value > swipeThreshold || offsetX.value < -swipeThreshold) {
                                            val isRight = offsetX.value > 0f
                                            try {
                                                isDismissing = true
                                                lastAction = if (isRight) {
                                                    "Liked: ${topCard.title} ❤\uFE0F"
                                                } else {
                                                    "Skipped: ${topCard.title}"
                                                }
                                                offsetX.animateTo(
                                                    targetValue = if (isRight) flyOutDistance else -flyOutDistance,
                                                    animationSpec = tween(durationMillis = 280)
                                                )
                                                cards = cards.drop(1)
                                                offsetX.snapTo(0f)
                                            } finally {
                                                isDismissing = false
                                            }
                                        } else {
                                            offsetX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            )
                                        }
                                    }
                                },
                                onDragCancel = {
                                    if (isDismissing) return@detectHorizontalDragGestures
                                    scope.launch {
                                        offsetX.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                }
                            )
                        },
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = topCard.color
                    ),
                    elevation = CardDefaults.cardElevation(10.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Text(
                            text = topCard.title,
                            color = Color.White,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.Center)
                        )
                        Text(
                            text = "LIKE",
                            color = Color(0xFF69F0AE),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(24.dp)
                                .graphicsLayer {
                                    alpha = (offsetX.value / swipeThreshold).coerceIn(0f,1f)
                                    rotationZ = -15f
                                }
                                .border(
                                    width = 3.dp,
                                    color = Color(0xFF69F0AE),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        Text(
                            text = "NOPE",
                            color = Color(0xFFFF8A80),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(24.dp)
                                .graphicsLayer {
                                    alpha = (-offsetX.value / swipeThreshold).coerceIn(0f, 1f)
                                    rotationZ = 15f
                                }
                                .border(
                                    width = 3.dp,
                                    color = Color(0xFFFF8A80),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdvanceAnimation2Part3(){
    val ballSize = 90.dp
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable((0f)) }

    val velocityTracker = remember { VelocityTracker() }
    val decay = remember { exponentialDecay<Float>(frictionMultiplier = 1.1f) }

    suspend fun bounceDecay(
        animatable: Animatable<Float, AnimationVector1D>,
        initialVelocity: Float
    ){
        var currentVelocity = initialVelocity
        while (currentVelocity.absoluteValue > 100f){
            val result = animatable.animateDecay(
                initialVelocity = currentVelocity,
                animationSpec = decay
            )
            if (result.endReason == AnimationEndReason.BoundReached) {
                currentVelocity = -result.endState.velocity * 0.75f
            } else {
                break
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ){
        val maxOffsetX = with(density) {((maxWidth - ballSize) / 2).toPx().coerceAtLeast(0f)}
        val maxOffsetY = with(density) { ((maxHeight - ballSize) / 2).toPx().coerceAtLeast(0f) }


        LaunchedEffect(maxOffsetX, maxOffsetY) {
            offsetX.updateBounds(lowerBound = -maxOffsetX, upperBound = maxOffsetX)
            offsetY.updateBounds(lowerBound = -maxOffsetY, upperBound = maxOffsetY)
        }

        Text(
            text = "বলটাকে ধরে জোরে ছুঁড়ে মারো! \uD83C\uDFC0",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        )
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = offsetX.value.roundToInt(),
                        y = offsetY.value.roundToInt()
                    )
                }
                .size(ballSize)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFF8A65), Color(0xFFD84315))
                    )
                )
                .pointerInput(Unit){
                    detectDragGestures(
                        onDragStart = {
                            velocityTracker.resetTracking()
                            scope.launch {
                                offsetX.stop()
                                offsetY.stop()
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            velocityTracker.addPosition(
                                timeMillis = change.uptimeMillis,
                                position = change.position + Offset(offsetX.value, offsetY.value)
                            )
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo(offsetY.value + dragAmount.y)
                            }
                        },
                        onDragEnd = {
                            val velocity = velocityTracker.calculateVelocity()
                            scope.launch { bounceDecay(offsetX, velocity.x) }
                            scope.launch { bounceDecay(offsetY, velocity.y) }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "FLING",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            )
        }
    }
}

// Animation Learning . 30/12/2026
@Composable
fun AdvanceAnimation2Part4(){
    val bubbleSize = 68.dp
    val edgeMargin = 16.dp
    val density =  LocalDensity.current
    val scope = rememberCoroutineScope()

    val offsetX = remember { Animatable(0f) }
    val offsetY = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var isInitialized by remember { mutableStateOf(false) }

    val velocityTacker = remember { VelocityTracker() }
    val decay = remember { exponentialDecay<Float>(frictionMultiplier = 1.6f) }

    val bubbleScale by animateFloatAsState(
        targetValue = if (isDragging) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bubbleScale"
    )

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        val maxOffsetX = with(density) { ((maxWidth - bubbleSize) / 2 - edgeMargin).toPx().coerceAtLeast(0f) }
        val maxOffsetY = with(density) {((maxHeight -  bubbleSize) / 2 - edgeMargin).toPx().coerceAtLeast(0f)}


        LaunchedEffect(maxOffsetX, maxOffsetY) {
            offsetY.updateBounds(lowerBound = -maxOffsetX, upperBound = maxOffsetX)
            offsetY.updateBounds(lowerBound = -maxOffsetY, upperBound = maxOffsetY)

            if (!isInitialized && maxOffsetX > 0f) {
                offsetX.snapTo(maxOffsetX)
                isInitialized = true
            }
        }

        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        )

        Text(
            text = "বাবলটা টেনে যেকোনো জায়গায় ছাড়ো!",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        )

        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = offsetX.value.roundToInt(),
                        y = offsetY.value.roundToInt()
                    )
                }
                .graphicsLayer {
                    scaleX = bubbleScale
                    scaleY = bubbleScale
                }
                .size(bubbleSize)
                .shadow(elevation = if (isDragging) 16.dp else 8.dp, shape = CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF00B2FF), Color(0xFF006AFF))
                    )
                )
                .pointerInput(Unit){
                    detectDragGestures(
                        onDragStart = {
                            isDragging = true
                            velocityTacker.resetTracking()
                            scope.launch {
                                offsetX.stop()
                                offsetY.stop()
                            }
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            velocityTacker.addPosition(
                                timeMillis = change.uptimeMillis,
                                position = change.position + Offset(offsetX.value, offsetY.value)
                            )
                            scope.launch {
                                offsetX.snapTo(offsetX.value + dragAmount.x)
                                offsetY.snapTo(offsetY.value + dragAmount.y)
                            }
                        },
                        onDragEnd = {
                           isDragging = false
                           val velocity = velocityTacker.calculateVelocity()
                           val targetX = when{
                               velocity.x > 600f -> maxOffsetX
                               velocity.x < -600f -> maxOffsetX
                               offsetX.value >= 0f -> maxOffsetX
                               else -> maxOffsetX
                           }

                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = targetX,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    ),
                                    initialVelocity = velocity.x
                                )
                            }

                            scope.launch {
                                offsetY.animateDecay(
                                    initialVelocity = velocity.y,
                                    animationSpec = decay
                                )
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            val targetX = if (offsetX.value >= 0f) maxOffsetX else -maxOffsetX

                            scope.launch {
                                offsetX.animateTo(
                                    targetValue = targetX,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioLowBouncy,
                                        stiffness = Spring.StiffnessMediumLow
                                    )
                                )
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}