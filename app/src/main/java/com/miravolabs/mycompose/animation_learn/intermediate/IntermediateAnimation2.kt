package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.core.EaseOutBounce
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun IntermediateAnimation2(){
    var isMoved by remember { mutableStateOf(false) }

    val offsetLinear by animateDpAsState(
        targetValue = if (isMoved) 220.dp else 0.dp,
        animationSpec = tween(durationMillis = 1500, easing = LinearEasing),
        label = "linear"
    )

    val offsetFastSlow by animateDpAsState(
        targetValue = if (isMoved) 220.dp else 0.dp,
        animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
        label = "fastSlow"
    )

    val offsetBounce by animateDpAsState(
        targetValue = if (isMoved) 220.dp else 0.dp,
        animationSpec = tween(durationMillis = 1500, easing = EaseOutBounce),
        label = "bounce"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ){
        Text(text = "1. LinearEasing (সমান গতি)", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .offset(x = offsetLinear)
                .size(55.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E88E5))
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "2. FastOutSlowInEasing (শুরুতে ফাস্ট, শেষে স্লো)", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .offset(x = offsetFastSlow)
                .size(55.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF43A047))
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(text = "3. EaseOutBounce (শেষে বাউন্স করবে)", fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .offset(x = offsetBounce)
                .size(55.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE53935))
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { isMoved = !isMoved },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text(
                text = if (isMoved) "Reset" else "Start Rase!"
            )
        }
    }
}

@Composable
fun IntermediateAnimation2Practice() {
    val infiniteTransition = rememberInfiniteTransition(label = "boxInfiniteTransition")

    val boxTransition by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boxInfiniteAnimation"
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .offset(y = boxTransition.dp)
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Animation,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(60.dp)
                    )
                }
            }
        }
    }
}