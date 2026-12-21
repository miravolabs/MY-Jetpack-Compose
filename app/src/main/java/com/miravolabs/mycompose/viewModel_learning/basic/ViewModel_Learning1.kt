package com.miravolabs.mycompose.viewModel_learning.basic

/*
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

// viewmodel practice 4 , 05/12/2026- 20/12/2026

class CounterViewModel : ViewModel(){

    init {
        println("LifecycleLog: CounterViewModel Toiri holo! (init)")
    }

    private val maxLimit = 100
    private val minLimit = 0

    private val _count = MutableStateFlow(0)
    val count: StateFlow<Int> = _count.asStateFlow()

    fun increment(){
        if(canIncrease()){
            _count.update {
                it + 1
            }
            onCountUpdated()
        }
    }

    fun decrement(){
        if(canDecrease()){
            _count.update {
                it - 1
            }
            onCountUpdated()
        }
    }

    private fun canIncrease() : Boolean {
        return _count.value < maxLimit
    }

    private fun canDecrease(): Boolean {
        return _count.value > minLimit
    }

    private fun onCountUpdated(){
        println("DebugLog: Present count: ${_count.value}")
    }

    override fun onCleared() {
        super.onCleared()
        println("LifecycleLog: CounterViewModel Dongso Holo! (onCleared)")
    }
}

@Preview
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

        SideEffect {
            println("ComposeLog: CounterScreen Recompose holo! count = $count")
        }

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
                onClick = { viewModel.increment() },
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
                onClick = { viewModel.decrement() },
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

 */