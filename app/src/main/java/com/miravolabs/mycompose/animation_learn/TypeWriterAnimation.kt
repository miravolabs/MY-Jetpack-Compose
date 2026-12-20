package com.miravolabs.mycompose.animation_learn
/*
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.miravolabs.mycompose.ui.theme.Poppins
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin


@Composable
fun TypewriterText(
    text: String,
    modifier: Modifier = Modifier,
    trigger: Int = 0,
    cursorColor: Color = Color.Black,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontStyle: FontStyle? = null,
    fontWeight: FontWeight? = null,
    fontFamily: FontFamily? = null,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    textDecoration: TextDecoration? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    overflow: TextOverflow = TextOverflow.Clip,
    softWrap: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
    minLines: Int = 1,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    style: TextStyle = LocalTextStyle.current
) {
    var charIndex by remember(text, trigger) { mutableIntStateOf(0) }
    var isTyping by remember(text, trigger) { mutableStateOf(false) }

    LaunchedEffect(text, trigger) {
        charIndex = 0
        if (text.isNotEmpty()) {
            isTyping = true
            while (charIndex < text.length) {
                delay(35L)
                charIndex++
            }
            isTyping = false
        }
    }

    val displayedText = remember(text, charIndex) {
        text.take(charIndex)
    }

    val infiniteTransition = rememberInfiniteTransition(label = "CursorBlink")
    val blinkingAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 900
                1f at 0
                1f at 450
                0f at 480
                0f at 900
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "CursorAlpha"
    )

    val cursorAlpha = if (isTyping) 1f else blinkingAlpha
    val cursorId = "sharp_block_cursor"

    val actualFontSize = if (fontSize != TextUnit.Unspecified) fontSize else 16.sp

    val inlineContent = remember(cursorColor, cursorAlpha, actualFontSize) {
        mapOf(
            cursorId to InlineTextContent(
                Placeholder(
                    width = (actualFontSize.value * 0.5f).sp,
                    height = actualFontSize,
                    placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter
                )
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = cursorAlpha }
                ) {
                    drawRect(
                        color = cursorColor,
                        topLeft = Offset(x = 1.dp.toPx(), y = 0f),

                        size = Size(width = size.width - 1.dp.toPx(), height = size.height)
                    )
                }
            }
        )
    }

    Text(
        text = buildAnnotatedString {
            append(displayedText)
            if (text.isNotEmpty()) {
                appendInlineContent(cursorId, "[cursor]")
            }
        },
        inlineContent = inlineContent,
        modifier = modifier,
        color = color,
        fontSize = fontSize,
        fontStyle = fontStyle,
        fontWeight = fontWeight,
        fontFamily = fontFamily,
        letterSpacing = letterSpacing,
        textDecoration = textDecoration,
        textAlign = textAlign,
        lineHeight = lineHeight,
        overflow = overflow,
        softWrap = softWrap,
        maxLines = maxLines,
        minLines = minLines,
        onTextLayout = onTextLayout,
        style = style
    )
}



// Premium Heart Button
@Composable
fun PremiumHeartButton(
    isLiked: Boolean,
    onLikeChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    iconSize: Dp = 48.dp,
    likedColor: Color = Color(0xFFFF4B6A),
    unlikedColor: Color = Color.White
) {
    val interactionSource = remember { MutableInteractionSource() }

    val heartScale = remember { Animatable(1f) }
    val burstProgress = remember { Animatable(0f) }
    val ringProgress = remember { Animatable(0f) }

    var isFirstRender by remember { mutableStateOf(true) }

    LaunchedEffect(isLiked) {
        if (isFirstRender) {
            isFirstRender = false
            return@LaunchedEffect
        }

        if (isLiked) {
            coroutineScope {
                launch {
                    heartScale.snapTo(0.6f)
                    heartScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.42f, // পারফেক্ট বাউন্স
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
                launch {
                    ringProgress.snapTo(0f)
                    ringProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
                    )
                }
                launch {
                    burstProgress.snapTo(0f)
                    burstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 550, easing = LinearOutSlowInEasing)
                    )
                }
            }
        } else {
            burstProgress.snapTo(0f)
            ringProgress.snapTo(0f)
            heartScale.animateTo(0.8f, tween(80))
            heartScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
        }
    }

    val currentColor by animateColorAsState(
        targetValue = if (isLiked) likedColor else unlikedColor,
        animationSpec = tween(150),
        label = "HeartColor"
    )

    Box(
        modifier = modifier
            .size(iconSize * 2f)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onLikeChanged(!isLiked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val baseRadius = iconSize.toPx() / 2f

            val rProg = ringProgress.value
            if (rProg > 0f && rProg < 1f) {
                val ringRadius = baseRadius * (0.6f + rProg * 1.15f)
                val ringAlpha = (1f - rProg).coerceIn(0f, 1f)
                val ringStroke = (3.5.dp.toPx() * (1f - rProg * 0.7f)).coerceAtLeast(1f)

                drawCircle(
                    color = likedColor.copy(alpha = ringAlpha * 0.65f),
                    radius = ringRadius,
                    center = center,
                    style = Stroke(width = ringStroke)
                )
            }

            val bProg = burstProgress.value
            if (bProg > 0f && bProg < 1f) {
                val particleCount = 8
                val maxRadius = baseRadius * 1.85f

                val headProgress = (bProg * 1.25f).coerceAtMost(1f)
                val tailProgress = ((bProg - 0.18f) * 1.25f).coerceIn(0f, 1f)

                val headDist = baseRadius * 0.7f + (maxRadius - baseRadius * 0.7f) * headProgress
                val tailDist = baseRadius * 0.7f + (maxRadius - baseRadius * 0.7f) * tailProgress

                val particleAlpha = if (bProg > 0.7f) (1f - (bProg - 0.7f) / 0.3f) else 1f

                for (i in 0 until particleCount) {
                    val angleRad = Math.toRadians((i * 45.0) - 90.0)
                    val cosA = cos(angleRad).toFloat()
                    val sinA = sin(angleRad).toFloat()

                    val startPoint = Offset(
                        x = center.x + tailDist * cosA,
                        y = center.y + tailDist * sinA
                    )
                    val endPoint = Offset(
                        x = center.x + headDist * cosA,
                        y = center.y + headDist * sinA
                    )

                    drawLine(
                        color = likedColor.copy(alpha = particleAlpha.coerceIn(0f, 1f)),
                        start = startPoint,
                        end = endPoint,
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            scale(scale = heartScale.value, pivot = center) {
                val hSize = iconSize.toPx() * 0.85f
                val left = center.x - hSize / 2f
                val top = center.y - hSize / 2f

                val heartPath = Path().apply {
                    val w = hSize
                    val h = hSize

                    moveTo(left + w * 0.5f, top + h * 0.86f)
                    cubicTo(
                        left + w * 0.12f, top + h * 0.60f,
                        left - w * 0.05f, top + h * 0.26f,
                        left + w * 0.24f, top + h * 0.12f
                    )
                    cubicTo(
                        left + w * 0.38f, top + h * 0.05f,
                        left + w * 0.5f, top + h * 0.18f,
                        left + w * 0.5f, top + h * 0.27f
                    )
                    cubicTo(
                        left + w * 0.5f, top + h * 0.18f,
                        left + w * 0.62f, top + h * 0.05f,
                        left + w * 0.76f, top + h * 0.12f
                    )
                    cubicTo(
                        left + w * 1.05f, top + h * 0.26f,
                        left + w * 0.88f, top + h * 0.60f,
                        left + w * 0.5f, top + h * 0.86f
                    )
                    close()
                }

                if (isLiked) {
                    drawPath(
                        path = heartPath,
                        color = currentColor,
                        style = Fill
                    )
                } else {
                    drawPath(
                        path = heartPath,
                        color = currentColor,
                        style = Stroke(
                            width = 2.8.dp.toPx(),
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }
        }
    }
}


// ShakeOutlinedTextField
@Composable
fun ShakeOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Text",
    placeholder: String = "Enter your text",
    isError: Boolean = false,
    errorTrigger: Int = 0,
    errorMessage: String = "Max character limit 100 reached",
    maxLines: Int = 4,
    fontFamily: FontFamily = Poppins,
    errorColor: Color = Color(0xFFFF4B6A),

    shape: Shape = RoundedCornerShape(12.dp)
) {
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(errorTrigger, isError) {
        if (isError && errorTrigger > 0) {
            shakeOffset.snapTo(0f)
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 420
                    -16f at 50 using FastOutLinearInEasing
                    16f at 110 using FastOutLinearInEasing
                    -12f at 170 using FastOutLinearInEasing
                    12f at 230 using FastOutLinearInEasing
                    -6f at 290 using FastOutLinearInEasing
                    6f at 350 using FastOutLinearInEasing
                    0f at 420
                }
            )
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = shakeOffset.value * density
            }
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(text = label, fontFamily = fontFamily) },
            placeholder = { Text(text = placeholder, fontFamily = fontFamily) },
            modifier = Modifier.fillMaxWidth(),
            maxLines = maxLines,
            isError = isError,
            shape = shape,
            colors = OutlinedTextFieldDefaults.colors(
                errorBorderColor = errorColor,
                errorLabelColor = errorColor,
                errorCursorColor = errorColor
            )
        )

        AnimatedVisibility(
            visible = isError,
            enter = fadeIn(tween(200)) + expandVertically(tween(200)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(150))
        ) {
            Text(
                text = errorMessage,
                fontSize = 13.sp,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Normal,
                color = errorColor,
                modifier = Modifier.padding(start = 12.dp, top = 6.dp)
            )
        }
    }
}
*/
