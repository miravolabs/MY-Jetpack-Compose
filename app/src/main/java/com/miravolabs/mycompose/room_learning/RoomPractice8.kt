package com.miravolabs.mycompose.room_learning

import android.app.Application
import android.content.Context
import android.os.Build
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
// room learning 02/12/2026


@Entity(tableName = "scratchpad_table")
data class ScratchpadEntity(
    @PrimaryKey
    val id: Int = 1,
    val content: String,
    val lastUpdated: String
)

@Dao
interface ScratchpadDao {
    @Query("SELECT * FROM scratchpad_table WHERE id = 1")
    suspend fun getNoteOnce(): ScratchpadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNote(note: ScratchpadEntity)

}

@Database(entities = [ScratchpadEntity::class] , version = 1, exportSchema = false)
abstract class ScratchpadDatabase: RoomDatabase() {
    abstract val dao: ScratchpadDao

    companion object {
        @Volatile
        private var INSTANCE: ScratchpadDatabase? = null

        fun getDatabase(context: Context): ScratchpadDatabase{
            return INSTANCE?: synchronized(this){
                Room.databaseBuilder(
                    context.applicationContext,
                    ScratchpadDatabase::class.java,
                    "scratchpad_vault.db"
                )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}


class ScratchpadRepository(private val dao: ScratchpadDao){
    suspend fun fetchNote() : ScratchpadEntity? = dao.getNoteOnce()

    suspend fun autoSave(text: String){
        val timeStamp = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
        dao.saveNote(ScratchpadEntity(id = 1, content = text, lastUpdated = timeStamp))
    }
}

sealed interface SaveStatus {
    data object Saved: SaveStatus
    data object Typing: SaveStatus
    data object Saving: SaveStatus
}

@OptIn(FlowPreview::class)
class ScratchpadViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ScratchpadRepository

    val noteText = MutableStateFlow("")
    val savedStatus = MutableStateFlow<SaveStatus>(SaveStatus.Saved)
    val lastSavedTime = MutableStateFlow("Never")

    private var isInitialLoaded = false

    init {
        val dao = ScratchpadDatabase.getDatabase(application).dao
        repository = ScratchpadRepository(dao)

        viewModelScope.launch {
            val exiting = repository.fetchNote()
            if(exiting != null){
                noteText.value = exiting.content
                lastSavedTime.value = exiting.lastUpdated
            }
            isInitialLoaded = true
        }

        noteText
            .debounce(600L)
            .distinctUntilChanged()
            .onEach { text->
                if(!isInitialLoaded) return@onEach

                savedStatus.value = SaveStatus.Saving
                delay(200)
                repository.autoSave(text)

                lastSavedTime.value = SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(Date())
                savedStatus.value = SaveStatus.Saved
            }
            .launchIn(viewModelScope)
    }

    fun onTextChange(updated: String){
        noteText.value = updated
        if(isInitialLoaded){
            savedStatus.value = SaveStatus.Typing
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoSaveScratchpadScreen(
    viewModel: ScratchpadViewModel = viewModel()
){
    val text by viewModel.noteText.collectAsState()
    val status by viewModel.savedStatus.collectAsState()
    val lastSaved by viewModel.lastSavedTime.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Live Scratchpad",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Last synced: $lastSaved",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = when(status){
                            SaveStatus.Saved -> Color(0xFF16A34A).copy(alpha = 0.15f)
                            SaveStatus.Saving -> Color(0xFF2563EB).copy(alpha = 0.15f)
                            SaveStatus.Typing -> Color(0xFFCA8A04).copy(alpha = 0.15f)
                        },
                        modifier = Modifier.padding(end = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = when(status){
                                    SaveStatus.Saved -> Icons.Default.CheckCircle
                                    SaveStatus.Saving -> Icons.Default.Refresh
                                    SaveStatus.Typing -> Icons.Default.Edit
                                },
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                                tint = when(status){
                                    SaveStatus.Saved -> Color(0xFF16A34A)
                                    SaveStatus.Saving -> Color(0xFF2563EB)
                                    SaveStatus.Typing -> Color(0xFFCA8A04)
                                }
                            )
                            Text(
                                text = when(status){
                                    SaveStatus.Saved -> "Saved"
                                    SaveStatus.Saving -> "Saving..."
                                    SaveStatus.Typing -> "Typing..."
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = when (status) {
                                    SaveStatus.Saved -> Color(0xFF16A34A)
                                    SaveStatus.Saving -> Color(0xFF2563EB)
                                    SaveStatus.Typing -> Color(0xFFCA8A04)
                                }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ){
                TextField(
                    value = text,
                    onValueChange = {viewModel.onTextChange(it)},
                    placeholder = {
                        Text(
                            text = "Start typing anything... It will automatically persist to Room without pressing any button.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column {


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){
                    Text(
                        text = "${text.length} Characters | ${text.split("\\s+".toRegex()).filter { it.isNotBlank() }.size} Words",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Debounce window: 600ms",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ){

                    val brand = Build.BRAND
                    val model = Build.MODEL
                    val androidVersion = Build.VERSION.RELEASE

                    Text(
                        text = "Device Name: $brand $model",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Android Version: $androidVersion",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }
        }
    }
}
