package com.miravolabs.mycompose.animation_learn.basic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.sp

// Animation Learning 2 // 24/12/2026
// Animate As State // Color

@Composable
fun BasicAnimation2(){
    var isBoxColorChanged by remember { mutableStateOf(false) }
    var isTextColorChanged by remember { mutableStateOf(false) }
    var isBackgroundChanged by remember { mutableStateOf(false) }

    val boxColor by animateColorAsState(
        targetValue = if(isBoxColorChanged) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
        animationSpec = tween(durationMillis = 200),
        label = "boxColor"
    )

    val textColor by animateColorAsState(
        targetValue = if(isTextColorChanged) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        animationSpec = tween(durationMillis = 100),
        label = "textColor"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if(isBackgroundChanged) MaterialTheme.colorScheme.surfaceContainerHighest else MaterialTheme.colorScheme.background,
        animationSpec = tween(durationMillis = 900),
        label = "backgroundColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundColor)
            .clickable {isBackgroundChanged = !isBackgroundChanged }
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(boxColor)
                .clickable { isBoxColorChanged = !isBoxColorChanged },
            contentAlignment = Alignment.Center
        ){
            Text(
              text = "AnimationColor",
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Animate Text Color",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .clickable {isTextColorChanged = !isTextColorChanged}
                .padding(10.dp)
        )
    }
}