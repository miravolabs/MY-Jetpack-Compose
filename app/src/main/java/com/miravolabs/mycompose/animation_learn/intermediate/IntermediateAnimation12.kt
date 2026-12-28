package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun IntermediateAnimation12(){
    var isLiked by remember { mutableStateOf(false) }

    val transition = updateTransition(
        targetState = isLiked,
        label = "likeTransition"
    )

    val heartScale by transition.animateFloat(
        transitionSpec = {
            if (false isTransitioningTo true) {
                keyframes {
                    durationMillis = 550
                    1.0f at 0 using FastOutSlowInEasing
                    1.6f at 150 using FastOutSlowInEasing
                    0.85f at 280 using FastOutSlowInEasing
                    1.3f at 420 using FastOutSlowInEasing
                    1.2f at 550

                }
            } else {
                tween(durationMillis = 200)
            }
        },
        label = "heartScale"
    ) { liked ->
        if (liked) 1.2f else 1.0f
    }

    val heartColor by transition.animateColor(
        transitionSpec = { tween(durationMillis = 200) },
        label = "heartColor"
    ) { liked ->
        if (liked) MaterialTheme.colorScheme.primary else Color.Gray
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        IconButton(
            onClick = { isLiked = !isLiked },
            modifier = Modifier.size(110.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = heartColor,
                modifier = Modifier
                    .size(72.dp)
                    .graphicsLayer {
                        scaleX = heartScale
                        scaleY = heartScale
                    }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = if (isLiked) "Liked!" else "Tap the Heart",
            fontWeight = FontWeight.Bold
        )
    }
}