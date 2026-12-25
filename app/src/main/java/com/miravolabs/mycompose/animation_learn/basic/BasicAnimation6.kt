package com.miravolabs.mycompose.animation_learn.basic

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BasicAnimation6() {
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = count,
            transitionSpec = {
                (slideInHorizontally(
                    animationSpec = tween(durationMillis = 500),
                    initialOffsetX = { -it }
                ) + fadeIn()) togetherWith (slideOutHorizontally(
                    animationSpec = tween(durationMillis = 500),
                    targetOffsetX = { it }
                ) + fadeOut())
            },
            label = "counterAnimation"
        ) { targetCount ->
            Text(
                text = "$targetCount",
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

        }

        Spacer(modifier = Modifier.height(30.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                    if (count > 0) {
                        count--
                    }
                }
            ) {
                Text(
                    text = "-",
                    fontSize = 20.sp
                )
            }
            Button(
                onClick = { count++ }
            ) {
                Text(
                    text = "+",
                    fontSize = 20.sp
                )
            }
        }
    }
}

@Composable
fun BasicAnimation6Smart() {
    var count by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AnimatedContent(
            targetState = count,
            transitionSpec = {
                if (targetState > initialState) {
                    (slideInVertically(
                        animationSpec = tween(durationMillis = 500),
                        initialOffsetY = { it }
                    )) + fadeIn(animationSpec = tween(500)) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(durationMillis = 500),
                                targetOffsetY = { -it }
                            )) + fadeOut(animationSpec = tween(500))
                } else {
                    (slideInVertically(
                        animationSpec = tween(durationMillis = 500),
                        initialOffsetY = { -it }
                    )) + fadeIn(animationSpec = tween(500)) togetherWith
                            (slideOutVertically(
                                animationSpec = tween(durationMillis = 500),
                                targetOffsetY = { it }
                            )) + fadeOut(animationSpec = tween(500))
                }
            },
            label = "counterAnimationSmartVersion"
        ) { targetCount ->
            Text(
                text = "$targetCount",
                fontSize = 60.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

        }

        Spacer(modifier = Modifier.height(30.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = {
                    if (count > 0) {
                        count--
                    }
                }
            ) {
                Text(
                    text = "-",
                    fontSize = 20.sp
                )
            }
            Button(
                onClick = { count++ }
            ) {
                Text(
                    text = "+",
                    fontSize = 20.sp
                )
            }
        }
    }
}