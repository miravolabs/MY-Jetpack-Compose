package com.miravolabs.mycompose.animation_learn.intermediate

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Animation Learning // Splash Screen Animation // 25/12/2026
@Composable
fun IntermediateAnimation5(){
    val splashState = remember {
        MutableTransitionState(false).apply {
            targetState = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(24.dp)
    ){
        AnimatedVisibility(
            visibleState = splashState,
            modifier = Modifier.align(Alignment.Center),
            enter = EnterTransition.None,
            exit = ExitTransition.None
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .animateEnterExit(
                            enter = scaleIn(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            ) + fadeIn(tween(400)),
                            exit = scaleOut() + fadeOut()
                        )
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ){
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(50.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "My Compose App",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.animateEnterExit(
                        enter = slideInVertically(
                            animationSpec = tween( durationMillis = 600, delayMillis = 300),
                            initialOffsetY = { it }
                        ) + fadeIn(tween(delayMillis = 300, durationMillis = 600)),
                        exit = fadeOut()
                    )
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Learn Animation Step by Step",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.animateEnterExit(
                        enter = slideInVertically(
                            animationSpec = tween(durationMillis = 600, delayMillis = 550),
                            initialOffsetY = { it }
                        ) + fadeIn(tween(durationMillis = 600, delayMillis = 550)),
                        exit = fadeOut()
                    )
                )
            }
        }


        Button(
            onClick = { splashState.targetState = !splashState.targetState },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Text(
                text = if (splashState.targetState) "Hide" else "Reply Splash"
            )
        }
    }
}