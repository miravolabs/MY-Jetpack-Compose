package com.miravolabs.mycompose.animation_learn.basic

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.unit.dp

// Animation Learning 5 // 24/12/2026


@Composable
fun BasicAnimation5(){
    var isLoading by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Crossfade(
            targetState = isLoading,
            animationSpec = tween(durationMillis = 600),
            label = "LoadingCrossfade"
        ) { loading ->
            if(loading) {
                Column(
                    modifier = Modifier.size(160.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "Loading...")
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text=  "Data Loaded!",
                        color = Color.White
                    )
                }
            }

        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = { isLoading = !isLoading }
        ) {
            Text(
                text = if(isLoading) "Show Data" else "Reload"
            )
        }

    }
}

@Composable
fun BasicAnimation5Steps(){
    var step by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Crossfade(
            targetState = step,
            animationSpec = tween(durationMillis = 600),
            label = "stepCrossFade"
        ) { currentStep ->
            when(currentStep) {
                1 -> StepBox(text = "Loading...", color = Color.Gray)
                2 -> StepBox(text = "Success!", color = Color(0xFF2E7D32))
                3 -> StepBox(text = "Error!", color =  Color(0xFFC62828))
                4 -> StepBox(text = "Empty!", color = Color.Magenta)
            }
        }

        Spacer(modifier = Modifier.height(30.dp))

        Button(
            onClick = {
                step = if (step < 4) step + 1 else 1
            }
        ) {
            Text(text = "Next Step")
        }
    }
}

@Composable
private fun StepBox(text: String, color: Color){
    Box(
        modifier = Modifier
            .size(160.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(color),
        contentAlignment = Alignment.Center
    ){
        Text(text = text, color = Color.White)
    }
}