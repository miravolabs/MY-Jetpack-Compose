package agecalabir.android.myjetpackcompose.room_learning

import agecalabir.android.myjetpackcompose.shimmerEffect
import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Room Practice 6 // 29/11/2026


//=======================================
//Database layer (Entity , Dao , Database)
//========================================

@Entity(tableName = "subscriptions_table")
data class SubscriptionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val cost: Double,
    val renewalPeriod: String,
    val isActive: Boolean
)

@Dao
interface SubscriptionsDao {
    @Query("SELECT * FROM subscriptions_table ORDER BY isActive DESC , id DESC")
    fun getAllSubscription(): Flow<List<SubscriptionItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(item: SubscriptionItem)

    @Update
    suspend fun updateSubscription(item: SubscriptionItem)

    @Delete
    suspend fun deleteSubscription(item: SubscriptionItem)
}


@Database(entities = [SubscriptionItem::class] , version = 1, exportSchema = false)
abstract class SubscriptionDatabase: RoomDatabase(){
    abstract val dao : SubscriptionsDao

    companion object{
        @Volatile
        private var INSTANCE : SubscriptionDatabase? = null

        fun getDatabase(context: Context): SubscriptionDatabase{
            return INSTANCE?: synchronized(this){
                Room.databaseBuilder(
                    context.applicationContext,
                    SubscriptionDatabase::class.java,
                    "subscriptions_vault.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

// ==========================================
// ২. Repository Layer (Data Abstraction)
// ==========================================

class SubscriptionRepository(private val dao : SubscriptionsDao){
    val allSubscriptions: Flow<List<SubscriptionItem>> = dao.getAllSubscription()

    suspend fun addSubscription(item: SubscriptionItem){
        dao.insertSubscription(item)
    }

    suspend fun updateSubscription(item: SubscriptionItem){
        dao.updateSubscription(item)
    }

    suspend fun deleteSubscription(item: SubscriptionItem){
        dao.deleteSubscription(item)
    }
}

// ==========================================
// ৩. ViewModel Layer (State & Coroutine Scope)
// ==========================================

class SubscriptionViewModel(application: Application) : AndroidViewModel(application){

    private val repository : SubscriptionRepository

    val subscriptionList: StateFlow<List<SubscriptionItem>?>

    init {
        val dao = SubscriptionDatabase.getDatabase(application).dao
        repository = SubscriptionRepository(dao)

        subscriptionList = repository.allSubscriptions
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )
    }

    fun addSubscription(name: String, cost: Double, period: String){
        viewModelScope.launch {
            val item = SubscriptionItem(
                name = name,
                cost = cost,
                renewalPeriod = period,
                isActive = true
            )
            repository.addSubscription(item)
        }
    }

    fun toggleSubscriptionStatus(item: SubscriptionItem) {
        viewModelScope.launch {
            val updated = item.copy(isActive = !item.isActive)
            repository.updateSubscription(updated)
        }
    }

    fun deleteSubscription(item: SubscriptionItem){
        viewModelScope.launch {
            repository.deleteSubscription(item)
        }
    }
}

// ==========================================
// ৪. UI Layer (Pure Jetpack Compose)
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubTrackApp(
    viewModel: SubscriptionViewModel = viewModel()
){
    val context = LocalContext.current
    val subscriptions by viewModel.subscriptionList.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf("") }
    var inputCost by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableStateOf("Monthly") }

    val periods = listOf("Monthly", "Yearly")

    if(showDialog){
        Dialog(
            onDismissRequest = {showDialog = false}
        ){
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ){
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = Color(0xFF2563EB)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "New Subscription",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Service Name") },
                        placeholder = { Text("e.g. GitHub Copilot, VPS") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = inputCost,
                        onValueChange = { inputCost = it },
                        label = { Text("Cost ($)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        periods.forEachIndexed { index, period ->
                            SegmentedButton(
                                selected = selectedPeriod == period,
                                onClick = {selectedPeriod = period},
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = periods.size)
                            ) {
                                Text(period, fontSize = 12.sp)
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val parsedCost = inputCost.toDoubleOrNull()?: 0.0
                            if(inputName.isNotBlank() && parsedCost > 0.0 ){
                                viewModel.addSubscription(name = inputName, cost = parsedCost, period = selectedPeriod)
                                inputName = ""
                                inputCost = ""
                                showDialog = false
                            } else {
                                Toast.makeText(context,"Please enter valid details",Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                         colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                    ) {
                        Text("Save Subscription", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {Text("SubTrack", fontWeight = FontWeight.Bold)},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {showDialog = true},
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add"
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {

            val currentList = subscriptions

            when {
                currentList == null ->{
                    CardShimmer()
                }

                currentList.isEmpty() ->{
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No Subscriptions created yet", color = MaterialTheme.colorScheme.onBackground)
                    }
                }

                else ->{
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(items = currentList, key = { it.id })
                        { item ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ){
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ){
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.name,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ){
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ) {
                                                Text(
                                                    text = item.renewalPeriod
                                                )
                                            }
                                            Text(
                                                text = "$${item.cost}",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Switch(
                                            checked = item.isActive,
                                            onCheckedChange = { viewModel.toggleSubscriptionStatus(item) }
                                        )

                                        Spacer(modifier = Modifier.width(6.dp))

                                        IconButton(
                                            onClick = {viewModel.deleteSubscription(item)}
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteForever,
                                                contentDescription = "Delete",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CardShimmer(){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ){
            items(10){
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ){
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        Column(modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.5f)
                                    .height(22.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ){
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.2f)
                                        .height(17.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .shimmerEffect()
                                )
                                Box(
                                    Modifier
                                        .fillMaxWidth(0.3f)
                                        .height(17.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .shimmerEffect()
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically){
                            Box(
                                modifier = Modifier
                                    .height(30.dp)
                                    .width(56.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Box(
                                modifier = Modifier
                                    .height(25.dp)
                                    .width(20.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .shimmerEffect()
                            )
                            Spacer(modifier = Modifier.width(20.dp))
                        }
                    }
                }
            }
        }
    }
}