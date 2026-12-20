package com.miravolabs.mycompose.viewModel_learning.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/*
//viewModelLearning 05/12/2026

class CounterViewModel : ViewModel() {

    private val maxLimit = 10

    var count by mutableIntStateOf(0)
        private set
    fun increaseCount(){
        if(canIncrease()){
            count++
            onCountUpdated()
        }
    }

    private fun canIncrease(): Boolean{
        return count < maxLimit
    }

    private fun onCountUpdated(){
        println("DebugLog: Present count: $count")
    }

}

@Composable
fun CounterScreen(viewModel: CounterViewModel = viewModel()){

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Count: ${viewModel.count}",
            fontSize = 50.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {viewModel.increaseCount()}
        ) {
            Text("Increase count")
        }
    }
}

 */

// viewmodel practice 4 , 05/12/2026

class CounterViewModel : ViewModel(){

    private val maxLimit = 100
    private val minLimit = 0

    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    fun increaseCount() {
        if(canIncrease()){
            _count.update {
                it + 1
            }
            onCountUpdated()
        }
    }

    fun decreaseCount() {
        if(canDecrease()){
            _count.update {
                it - 1
            }
            onCountUpdated()
        }
    }

    private fun canIncrease(): Boolean {
        return _count.value < maxLimit
    }

    private fun canDecrease(): Boolean {
        return _count.value > minLimit
    }

    private fun onCountUpdated(){
        println("DebugLog: Present count: ${_count.value}")
    }
}

@Composable
fun CounterScreen(
    viewModel: CounterViewModel = viewModel()
){
    val count by viewModel.count.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "$count",
            fontSize = 52.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = { viewModel.increaseCount() },
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Increase count"
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = { viewModel.decreaseCount() },
                shapes = ButtonDefaults.shapes(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Decrease count"
                )
            }
        }
    }
}