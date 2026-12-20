package com.miravolabs.mycompose.viewModel_learning.basic

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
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

    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    fun increaseCount(){
        if(canIncrease()){
            _count.update {
                it + 1
            }
            onCountUpdated()
        }
    }

    private fun canIncrease(): Boolean {
        return _count.value < maxLimit
    }

    private fun onCountUpdated(){
        println("DebugLog: Present count: ${_count.value}")
    }
}

@Composable
fun CounterScreen(viewModel: CounterViewModel = viewModel()){

    val count by viewModel.count.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            text = "$count",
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