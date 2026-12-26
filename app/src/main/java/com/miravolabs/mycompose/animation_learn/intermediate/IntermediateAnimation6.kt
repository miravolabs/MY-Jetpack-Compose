package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun IntermediateAnimation6(){
    var isFlipped by remember { mutableStateOf(false) }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) -80f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cardFlip"
    )

    val isFront by remember {
        derivedStateOf { rotation <= 90 }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Box(
            modifier = Modifier
                .size(width = 260.dp , height = 160.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(0f,0.5f)
                    rotationY = rotation
                    cameraDistance = 12 * density
                }
                .clip(RoundedCornerShape(24.dp))
                .background(
                    if (isFront) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                )
                .clickable { isFlipped = !isFlipped },
            contentAlignment = Alignment.Center
        ){
            if (isFront) {
                Text(
                    text = "Font Side (Tap Me)",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(
                    text = "Back Side",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                   modifier = Modifier.graphicsLayer {
                       rotationY = 180f
                   }
                )
            }
        }
    }
}

@Composable
fun IntermediateAnimation6Pro(){
    var isMenuOpen by remember { mutableStateOf(false) }

    val transition = updateTransition(
        targetState = isMenuOpen,
        label = "menuTransition"
    )

    val animScale by transition.animateFloat(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        },
        label = "scale"
    ) { open ->
        if (open) 1f else 0.3f
    }

    val animAlpha by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 250) },
        label = "alpha"
    ) { open ->
        if (open) 1f else 0f
    }

    val animOffsetY by transition.animateDp(
        transitionSpec = { tween(durationMillis = 300) },
        label = "offsetY"
    ) { open ->
        if (open) 0.dp else (-20).dp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.End
    ) {
        Button(
            onClick = { isMenuOpen = !isMenuOpen }
        ) {
            Text(
                text = if (isMenuOpen) "Close Menu" else "Open Menu"
            )
        }

        Box(
            modifier = Modifier
                .size(width = 220.dp , height = 140.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(pivotFractionX = 1f , pivotFractionY = 0f)
                    scaleX = animScale
                    scaleY = animScale
                    alpha = animAlpha
                    translationY = animOffsetY.toPx()
                }
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ){
            Text(
                text = "ios Style Menu",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}