package com.miravolabs.mycompose.viewModel_learning.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.miravolabs.mycompose.ui.theme.MyJetpackComposeTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Learning ViewModel 21/12/2026

data class CounterUiState(
    val count: Int = 0,
    val stepSize: Int = 1,
    val maxLimit: Int = 100,
    val minLimit: Int = 0
){
    val canIncrease: Boolean
        get() = count + stepSize <= maxLimit

    val canDecrease: Boolean
        get() = count - stepSize >= minLimit
}

sealed interface CounterAction {
    data object Increment: CounterAction
    data object Decrement: CounterAction
    data object Reset: CounterAction
    data class ChangeStep(val step: Int): CounterAction
}

class CounterViewModel: ViewModel() {

    private val _uiState = MutableStateFlow(CounterUiState())
    val uiState: StateFlow<CounterUiState> = _uiState.asStateFlow()

    fun onAction(action: CounterAction) {
        when (action) {
            CounterAction.Increment -> increment()
            CounterAction.Decrement -> decrement()
            CounterAction.Reset -> reset()
            is CounterAction.ChangeStep -> changeStep(action.step)
        }
    }

    private fun increment() {
        _uiState.update { state ->
            if (state.canIncrease){
                state.copy(count = state.count + state.stepSize)
            } else {
                state
            }
        }
    }

    private fun decrement() {
        _uiState.update { state ->
            if (state.canDecrease) {
                state.copy(count = state.count - state.stepSize)
            } else {
                state
            }
        }
    }

    private fun reset() {
        _uiState.update { state ->
            state.copy(count = 0, stepSize = 1)
        }
    }

    private fun changeStep(newStep: Int) {
        _uiState.update { state ->
            state.copy(stepSize = newStep)
        }
    }
}


@Composable
fun CounterScreenRoot(
    viewModel: CounterViewModel = viewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    CounterScreen(
        state = uiState,
        onAction = viewModel::onAction
    )
}

//val gradientColor = Brush.verticalGradient(
//    colors = listOf(
//        Color(0xFF0F2027),
//        Color(0xFF203A43),
//        Color(0xFF2C5364)
//    )
//)
//import androidx.compose.ui.graphics.Brush

@Composable
fun CounterScreen(
    state: CounterUiState,
    onAction: (CounterAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "${state.count}",
            fontSize = 52.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Step: +${state.stepSize} | Limit: ${state.minLimit} - ${state.maxLimit}",
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Step বাছাই করার বাটন
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1, 5, 10).forEach { step ->
                OutlinedButton(
                    onClick = { onAction(CounterAction.ChangeStep(step)) }
                ) {
                    Text("Step $step")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { onAction(CounterAction.Increment) },
                enabled = state.canIncrease, // লিমিট শেষ হলে অটো Disable!
                modifier = Modifier.weight(1f)
            ) {
                Text("Increase (+${state.stepSize})")
            }

            Button(
                onClick = { onAction(CounterAction.Decrement) },
                enabled = state.canDecrease, // ০ হলে অটো Disable!
                modifier = Modifier.weight(1f)
            ) {
                Text("Decrease (-${state.stepSize})")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        TextButton(onClick = { onAction(CounterAction.Reset) }) {
            Text("Reset")
        }
    }
}

//@Preview
@Composable
private fun CounterScreenPreview() {
    MyJetpackComposeTheme {
        CounterScreen(
            state = CounterUiState(),
            onAction = {}
        )
    }
}
/*
@Composable
fun myButton(){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .statusBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Dynamic color app",
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            state = rememberTextFieldState(),
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = OutlinedTextFieldDefaults.roundedShape,
            colors = OutlinedTextFieldDefaults.colors(),
            labelPosition = TextFieldLabelPosition.Inside(),
            label = { Text("Text") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {},
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Button"
            )
        }
    }
}*/