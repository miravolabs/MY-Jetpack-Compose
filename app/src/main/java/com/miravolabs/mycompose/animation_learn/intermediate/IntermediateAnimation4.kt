package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun IntermediateAnimation4(){
    var isSelected by remember { mutableStateOf(false) }

    val transition = updateTransition(
        targetState = isSelected,
        label = "cardTransition"
    )

    val cardSize by transition.animateDp(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        },
        label = "cardSize"
    ) { selected ->
        if (selected) 200.dp else 120.dp
    }

    val cardColor by transition.animateColor(
        transitionSpec = { tween(durationMillis = 500) },
        label = "cardColor"
    ) { selected ->
        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondaryContainer
    }

    val borderWidth by transition.animateDp(
        transitionSpec = { tween(durationMillis = 500) },
        label = "borderWidth"
    ) { selected ->
        if (selected) 6.dp else 1.dp
    }

    val bordarShape by transition.animateDp(
        transitionSpec = {
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        }
    ) { selected ->
        if (selected) 24.dp else 10.dp
    }

    val boxRotation by transition.animateFloat(
        transitionSpec = { tween(durationMillis = 500) },
        label = "boxRotation"
    ) { selected ->
        if (selected) 45f else 0f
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
                .size(cardSize)
                .rotate(boxRotation)
                .clip(RoundedCornerShape(bordarShape))
                .background(cardColor)
                .border(
                    width = borderWidth,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    shape = RoundedCornerShape(bordarShape)
                )
                .clickable { isSelected = !isSelected},
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isSelected) "Selected" else "Tap me",
                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

enum class DownloadState {
    Idle,
    Loading,
    Done
}


@Composable
fun IntermediateAnimation4Smart(){
    var currentState by remember { mutableStateOf(DownloadState.Idle) }

    val transition = updateTransition(
        targetState = currentState,
        label = "downloadTransition"
    )

    val buttonWidth by transition.animateDp(
        transitionSpec = {
            when {
                DownloadState.Idle isTransitioningTo DownloadState.Loading ->
                    tween(durationMillis = 300)

                DownloadState.Loading isTransitioningTo DownloadState.Done ->
                    spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )

                else -> tween(durationMillis = 500)
            }
        },
        label = "buttonWidth"
    ) { state ->
        when(state) {
            DownloadState.Idle -> 180.dp
            DownloadState.Loading -> 60.dp
            DownloadState.Done -> 200.dp
        }
    }

    val buttonCorner by transition.animateDp(
        transitionSpec = {tween(durationMillis = 400) },
        label = "buttonCorner"
    ) { state ->
        when(state) {
            DownloadState.Idle -> 16.dp
            DownloadState.Loading -> 30.dp
            DownloadState.Done -> 30.dp
        }
    }

    val buttonColor by transition.animateColor(
        transitionSpec = { tween(durationMillis = 400) },
        label = "buttonColor"
    ) { state ->
        when(state) {
            DownloadState.Idle -> MaterialTheme.colorScheme.primary
            DownloadState.Loading -> Color(0xFFFB8C00)
            DownloadState.Done -> Color(0xFF2E7D32)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Box(
            modifier = Modifier
                .height(60.dp)
                .width(buttonWidth)
                .clip(RoundedCornerShape(buttonCorner))
                .background(buttonColor)
                .clickable {
                    currentState = when (currentState) {
                        DownloadState.Idle -> DownloadState.Loading
                        DownloadState.Loading -> DownloadState.Done
                        DownloadState.Done -> DownloadState.Idle
                    }
                },
            contentAlignment = Alignment.Center
        ){
            Crossfade(
                targetState = currentState,
                animationSpec = tween(durationMillis = 300),
                label = "downloadCrossfade"
            ) { state ->
                when (state) {
                    DownloadState.Idle ->
                        Text(
                            text = "Download",
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                    DownloadState.Loading ->
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(28.dp),
                            strokeWidth = 3.dp
                        )

                    DownloadState.Done ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Completed",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                }
            }
        }
    }
}