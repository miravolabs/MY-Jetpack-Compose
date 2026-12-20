package com.miravolabs.mycompose.room_learning
/*
import android.app.Application
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// room practice 7 day - 30/11/2026

@Entity(tableName = "subscriptions_table")
data class SubscriptionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val cost: Double,
    val renewalPeriod: String,
    val isActive: Boolean,
    val category: String = "General"
)

@Dao
interface SubscriptionDao {
    @Query("SELECT * FROM subscriptions_table ORDER BY isActive DESC, id DESC")
    fun getAllSubscription(): Flow<List<SubscriptionItem>>

    @Query("SELECT * FROM subscriptions_table WHERE name LIKE '%' || :query || '%' ORDER BY isActive DESC , id DESC")
    fun searchSubscriptions(query: String): Flow<List<SubscriptionItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubscription(item: SubscriptionItem)

    @Update
    suspend fun updateSubscription(item: SubscriptionItem)

    @Delete
    suspend fun deleteSubscription(item: SubscriptionItem)
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // SQLite অল্টার টেবিল কুয়েরি
        db.execSQL("ALTER TABLE subscriptions_table ADD COLUMN category TEXT NOT NULL DEFAULT 'General'")
    }
}

@Database(entities = [SubscriptionItem::class], version = 2, exportSchema = false)
abstract class SubscriptionDatabase : RoomDatabase() {
    abstract val dao: SubscriptionDao

    companion object {
        @Volatile
        private var INSTANCE : SubscriptionDatabase? = null

        fun  getDatabase(context : Context) : SubscriptionDatabase {
            return INSTANCE?: synchronized(this){
                Room.databaseBuilder(
                    context.applicationContext,
                    SubscriptionDatabase::class.java,
                    "subscriptions_vault.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class SubscriptionRepository(private val dao: SubscriptionDao){
    val allSubscriptions: Flow<List<SubscriptionItem>> = dao.getAllSubscription()

    fun searchSubscriptions(query: String): Flow<List<SubscriptionItem>>{
        return dao.searchSubscriptions(query)
    }

    suspend fun addSubscription(item: SubscriptionItem) {
        dao.insertSubscription(item)
    }

    suspend fun updateSubscription(item: SubscriptionItem){
        dao.updateSubscription(item)
    }

    suspend fun deleteSubscription(item: SubscriptionItem){
        dao.deleteSubscription(item)
    }
}

data class WalletSummary(
    val activeCount: Int = 0,
    val monthlyBurnRate: Double = 0.0
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalCoroutinesApi::class)
class SubscriptionViewModel(application: Application) : AndroidViewModel(application){

    private val repository : SubscriptionRepository

    val searchQuery = MutableStateFlow("")

    val subscriptionsList: StateFlow<List<SubscriptionItem>>

    val summaryMatrics: StateFlow<WalletSummary>

    init {
        val dao = SubscriptionDatabase.getDatabase(application).dao
        repository = SubscriptionRepository(dao)

        subscriptionsList = searchQuery
            .flatMapLatest { query ->
                if(query.isBlank()){
                    repository.allSubscriptions
                } else {
                    repository.searchSubscriptions(query.trim())
                }
            }
            .onStart { delay(600) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

        summaryMatrics = repository.allSubscriptions
            .map { list->
                val activeItems = list.filter {it.isActive}
                val totalMonthly = activeItems.sumOf { item->
                    if(item.renewalPeriod.equals("Yearly", ignoreCase = true)){
                        item.cost / 12.0
                    } else {
                        item.cost
                    }
                }
                WalletSummary(
                    activeCount = activeItems.size,
                    monthlyBurnRate = totalMonthly
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = WalletSummary()
            )
    }

    fun onSearchQueryChange(newQuery: String){
        searchQuery.value = newQuery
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

    fun toggleSubscriptionStatus(item: SubscriptionItem){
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubTrackAdvancedApp(
    viewModel: SubscriptionViewModel = viewModel()
){
    val context = LocalContext.current
    val subscriptions by viewModel.subscriptionsList.collectAsState()
    val summary by viewModel.summaryMatrics.collectAsState()
    val searchText by viewModel.searchQuery.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf("") }
    var inputCost by remember { mutableStateOf("") }
    var selectedPeriod by remember { mutableStateOf("Monthly") }
    val periods = listOf("Monthly","Yearly")

    if (showDialog) {
        Dialog(onDismissRequest = { showDialog = false }) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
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
                        placeholder = { Text("e.g. Gemini Pro, JetBrains") },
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
                                onClick = { selectedPeriod = period },
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = periods.size)
                            ) {
                                Text(period, fontSize = 12.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            val parsedCost = inputCost.toDoubleOrNull() ?: 0.0
                            if (inputName.isNotBlank() && parsedCost > 0.0) {
                                viewModel.addSubscription(inputName, parsedCost, selectedPeriod)
                                inputName = ""
                                inputCost = ""
                                showDialog = false
                            } else {
                                Toast.makeText(context, "Please enter valid details", Toast.LENGTH_SHORT).show()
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
            Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
                TopAppBar(
                    title = {
                        Text(
                            text = "SubTrack Pro",
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = Color(0xFF2563EB)
                        )
                    }
                )
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    placeholder = { Text("Search subscriptions by name...", maxLines = 1) },
                    leadingIcon = {
                        Icon(imageVector = Icons.Default.Search, contentDescription = "Search")
                    },
                    trailingIcon = {
                        if (searchText.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Color(0xFF2563EB),
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add")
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
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ){
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
                ){
                    Column{
                        Text(
                            text = "Estimated Monthly Burn",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$${String.format("%.2f",summary.monthlyBurnRate)}/mo",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF2563EB)
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Active Plans",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Badge(
                          containerColor = Color(0xFF16A34A),
                            contentColor = Color.White
                        ){
                            Text(
                                text = "${summary.activeCount} Subscriptions",
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if(subscriptions.isEmpty()){
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if(searchText.isBlank()) "No Subscriptions created yet" else "No matching results for '$searchText'",
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = subscriptions, key = {it.id}){ item ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            ),
                            elevation = CardDefaults.cardElevation(3.dp)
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
                                    ) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        ) {
                                            Text(text = item.renewalPeriod)
                                        }

                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ) {
                                            Text(text = item.category, fontSize = 11.sp)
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

                                    IconButton(onClick = { viewModel.deleteSubscription(item) }) {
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

 */