package agecalabir.android.myjetpackcompose.ktor_learning.basic
/*
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class AppModel(
    val id : Int,
    val name : String,
    val category : String
)

// ktor client
val ktorClient = HttpClient(CIO){
    install(ContentNegotiation){
        json()
    }
}
//i85 //192.168.0.103
//emulator //10.0.2.2
suspend fun getAppFromServer() : List<AppModel>{
    val response = ktorClient.get("http://10.0.2.2:8080/all-apps")
    return response.body()
}

suspend fun addAppToServer(newApp : AppModel) : Boolean {
    val response = ktorClient.post("http://10.0.2.2:8080/add-app"){
        contentType(ContentType.Application.Json)
        setBody(newApp)
    }
    return response.status == HttpStatusCode.Created
}

suspend fun deleteAppFromServer(appId : Int) : Boolean {
    val response = ktorClient.delete("http://10.0.2.2:8080/delete-app/$appId")
    return response.status == HttpStatusCode.OK
}

suspend fun updateAppOnServer(appId: Int, updateApp: AppModel) : Boolean {
    val response = ktorClient.put("http://10.0.2.2:8080/update-app/$appId"){
        contentType(ContentType.Application.Json)
        setBody(updateApp)
    }
    return response.status == HttpStatusCode.OK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KtorLearningScreen(){
    var appList by remember { mutableStateOf<List<AppModel>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var showDialog by remember { mutableStateOf(false) }
    var appToEdit by remember { mutableStateOf<AppModel?>(null) }
    var inputName by remember { mutableStateOf("") }
    var inputCategory by remember { mutableStateOf("") }
    var inputId by remember { mutableStateOf("") }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if(showDialog){
        Dialog(
            onDismissRequest = {showDialog = false}
        ) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ){
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputId,
                        onValueChange = {inputId = it},
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = {Text("ID")}
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = {inputName = it},
                        label = {Text("App Name")},
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputCategory,
                        onValueChange = {inputCategory = it},
                        modifier = Modifier.fillMaxWidth(),
                        label = {Text("Category")}
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                val idInt = inputId.toIntOrNull() ?: 0
                                if (inputName.isNotBlank() && inputCategory.isNotBlank() && inputId.isNotBlank()) {
                                    val newApp = AppModel(
                                        id = idInt,
                                        name = inputName,
                                        category = inputCategory
                                    )
                                    val isSuccess = addAppToServer(newApp)
                                    if (isSuccess){
                                        appList = getAppFromServer()
                                    }
                                    showDialog = false

                                    inputId = ""
                                    inputName = ""
                                    inputCategory = ""

                                    Toast.makeText(context,"App Added Successfully",Toast.LENGTH_SHORT).show()
                                } else {
                                    Toast.makeText(context,"Please fill all the requrements!",Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add App To Server")
                    }
                }
            }
        }
    }

    if(appToEdit != null){
        var editName by remember { mutableStateOf(appToEdit!!.name) }
        var editCategory by remember { mutableStateOf(appToEdit!!.category) }
        Dialog(
            onDismissRequest = {appToEdit = null}
        ) {
            Card(modifier = Modifier.fillMaxWidth()){
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = "Updated App(ID: ${appToEdit!!.id})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("App Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = editCategory,
                        onValueChange = { editCategory = it },
                        label = { Text("Category") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                if(editName.isNotBlank() && editCategory.isNotBlank()){
                                    val updatedModel = AppModel(
                                        id = appToEdit!!.id,
                                        name = editName,
                                        category = editCategory
                                    )
                                    val isSuccess = updateAppOnServer(appToEdit!!.id, updatedModel)
                                    if(isSuccess){
                                        appList = getAppFromServer()
                                        Toast.makeText(context, "App Updated Successfully", Toast.LENGTH_SHORT).show()
                                    }
                                    appToEdit = null
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        isLoading = true
        try {
            appList = getAppFromServer()
        } catch (e: Exception){
            errorMessage = e.localizedMessage
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ktor Server Data") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {showDialog = true},
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add App"
                )
            }
        }
    ) { innerPadding ->

        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = {
                scope.launch {
                    isLoading = true
                    errorMessage = null
                    try {
                        appList = getAppFromServer()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Failed to load app!", Toast.LENGTH_SHORT).show()
                    } finally {
                        isLoading = false
                    }
                }
            },
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            when {

                errorMessage != null -> {
                    Column(
                        modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Error: $errorMessage",
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = {
                                scope.launch {
                                    isLoading = true
                                    errorMessage = null
                                    try {
                                        appList = getAppFromServer()
                                    } catch (e: Exception) {
                                        errorMessage = e.localizedMessage
                                    } finally {
                                        isLoading = false
                                    }
                                }
                            }
                        ) {
                            Text("Retry")
                        }
                    }
                }

                appList.isEmpty() -> {
                    Column(
                        modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("No apps found on server!")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(appList) { app ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {

                                    Column(modifier = Modifier.weight(1f).padding(16.dp)) {
                                        Text(
                                            text = "${app.id}. ${app.name}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = app.category,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            appToEdit = app
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit App",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            scope.launch {
                                                val isDeleted = deleteAppFromServer(app.id)
                                                if (isDeleted) {
                                                    appList = getAppFromServer()
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteForever,
                                            contentDescription = "Delete App",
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