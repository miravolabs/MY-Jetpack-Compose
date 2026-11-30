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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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

// ktor learning practice 28/11/2026

@Serializable
data class Book(
    val id: Int = 0,
    val title : String,
    val author : String
)

private val bookClient = HttpClient(CIO){
    install(ContentNegotiation){
        json()
    }
}

private const val BASE_URL = "https://learn-ktor.onrender.com/books"

suspend fun fetchBooksFromServer() : List<Book> {
    val response = bookClient.get(BASE_URL)
    return response.body()
}

suspend fun postBookToServer(book: Book) : Boolean {
    val response = bookClient.post(BASE_URL) {
        contentType(ContentType.Application.Json)
        setBody(book)
    }
    return response.status == HttpStatusCode.Created
}

suspend fun deleteBookFromServer(bookId : Int): Boolean {
    val response = bookClient.delete("$BASE_URL/$bookId")
    return response.status == HttpStatusCode.OK
}

suspend fun updateBookFromServer(bookID : Int, updatedBook : Book): Boolean {
    val response = bookClient.put("$BASE_URL/$bookID") {
        contentType(ContentType.Application.Json)
        setBody(updatedBook)
    }
    return response.status == HttpStatusCode.OK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookStoreScreen(){
    var bookList by remember { mutableStateOf<List<Book>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    var newBookDialog by remember {mutableStateOf(false)}
    var inputTitle by remember { mutableStateOf("") }
    var inputAuthor by remember { mutableStateOf("") }

    var bookToEdit by remember { mutableStateOf<Book?>(null) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current


    fun refreshBooks(){
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                bookList = fetchBooksFromServer()
            } catch (e: Exception){
                errorMessage = e.localizedMessage
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshBooks()
    }

    if(newBookDialog){
        Dialog(
            onDismissRequest = {newBookDialog = false}
        ) {
            Card(modifier = Modifier.fillMaxWidth()){
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = "Add New Book",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = inputTitle,
                        onValueChange = { inputTitle = it },
                        label = { Text("Book Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = inputAuthor,
                        onValueChange = { inputAuthor = it },
                        label = { Text("Author Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if(inputTitle.isNotBlank() && inputAuthor.isNotBlank()){
                                scope.launch {
                                    val newBook = Book(title = inputTitle, author = inputAuthor)
                                    val isSuccess  = postBookToServer(newBook)
                                    if(isSuccess){
                                        refreshBooks()
                                        newBookDialog = false
                                        inputTitle = ""
                                        inputAuthor = ""
                                        Toast.makeText(context,"Book Added Successfully!",Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                Toast.makeText(context,"Fields cannot be empty!",Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Save to Cloud DB"
                        )
                    }
                }
            }
        }
    }

    if(bookToEdit != null){
        var editTitle by remember { mutableStateOf(bookToEdit!!.title) }
        var editAuthor by remember { mutableStateOf(bookToEdit!!.author) }

        Dialog(
            onDismissRequest = {bookToEdit = null}
        ) {
            Card(modifier = Modifier.fillMaxWidth()){
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Text(
                        text = "Update Book (ID: ${bookToEdit!!.id})",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text("Book Title") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = editAuthor,
                        onValueChange = { editAuthor = it },
                        label = { Text("Author Name") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Button(
                        onClick = {
                            if(editTitle.isNotBlank() && editAuthor.isNotBlank()){
                                scope.launch {
                                    val updatedModel = Book(
                                        id = bookToEdit!!.id,
                                        title = editTitle,
                                        author = editAuthor
                                    )

                                    val isSuccess = updateBookFromServer(bookID = bookToEdit!!.id , updatedBook = updatedModel)
                                    if(isSuccess){
                                        refreshBooks()
                                        Toast.makeText(context,"Book Updated in DB!",Toast.LENGTH_SHORT).show()
                                    }
                                    bookToEdit = null
                                }
                            } else {
                                Toast.makeText(context,"Fields cannot be empty!",Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Update in Cloud DB")
                    }
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("MiravoLabs BookStore") }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { newBookDialog = true }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Book")
            }
        }
    ){innerPadding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = {refreshBooks()},
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            when {
                errorMessage != null ->{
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
                            onClick = {refreshBooks()}
                        ) {
                            Text("Retry")
                        }
                    }
                }

                bookList.isEmpty() ->{
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ){
                        Text("No books found in Database!")
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(bookList) {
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Book Name: ${it.title}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "By ${it.author}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                bookToEdit = it
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Book",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    val isDeleted = deleteBookFromServer(it.id)
                                                    if (isDeleted) {
                                                        refreshBooks()
                                                        Toast.makeText(
                                                            context,
                                                            "Deleted Successfully!",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.DeleteForever,
                                                contentDescription = "Delete Book",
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


//ktor server
/*@Serializable
data class Book(
    val id : Int = 0,
    val title : String,
    val author : String
)

object BookTable : Table(name = "books"){
    val id = integer("id").autoIncrement()
    val title = varchar("title" , length = 150)
    val author = varchar("author", length = 150)

    override val primaryKey = PrimaryKey(id)
}

fun main(){

    Database.connect(
        url = "jdbc:postgresql://aws-1-ap-northeast-1.pooler.supabase.com:5432/postgres",
        driver = "org.postgresql.Driver",
        user = "postgres.tylsjalkluyfjtowgtqb",
        password = "ktor_learning_2026_2009"
    )

    transaction {
        SchemaUtils.create(BookTable)
    }

    embeddedServer(Netty, 8080) {
        install(ContentNegotiation) {
            json()
        }

        routing {
            get("/books"){
                val allBooks = transaction {
                    BookTable.selectAll().map {row ->
                        Book(
                            id = row[BookTable.id],
                            title = row[BookTable.title],
                            author = row[BookTable.author]
                        )
                    }
                }
                call.respond(allBooks)
            }

            post("/books") {
                val newBook = call.receive<Book>()

                val generatedId = transaction {
                    BookTable.insert { row ->
                        row[BookTable.title] = newBook.title
                        row[BookTable.author] = newBook.author
                    } get BookTable.id
                }

                call.respondText(
                    text = "Book Saved to DB with ID $generatedId",
                    status = HttpStatusCode.Created
                )
            }

            put("/books/{id}"){

                val idParm = call.parameters["id"]?.toIntOrNull()

                if(idParm == null){
                    call.respondText(
                        text = "Invalid ID!",
                        status = HttpStatusCode.BadRequest
                    )
                    return@put
                }

                val updatedData = call.receive<Book>()

                val updatedRows = transaction {
                    BookTable.update({ BookTable.id eq idParm }) {row->
                        row[title] = updatedData.title
                        row[author] = updatedData.author
                    }
                }

                if(updatedRows > 0){
                    call.respondText(
                        text = "Book ID $idParm updated in Supabase DB!",
                        status = HttpStatusCode.OK
                    )
                } else {
                    call.respondText(
                        text = "Book not found! in DB to update!",
                        status = HttpStatusCode.NotFound
                    )
                }
            }

            delete("/books/{id}"){

                val idParm = call.parameters["id"]?.toIntOrNull()

                if(idParm == null){
                    call.respondText(
                        text = "Invalid ID!",
                        status = HttpStatusCode.BadRequest
                    )
                    return@delete
                }

                val deletedRow = transaction {
                    BookTable.deleteWhere { BookTable.id eq idParm }
                }

                if(deletedRow > 0){
                    call.respondText(
                        text = "Book ID $idParm deleted from Supabase DB!",
                        status = HttpStatusCode.OK
                    )
                } else {
                    call.respondText(
                        text = "Book not found in DB to delete!",
                        status = HttpStatusCode.NotFound
                    )
                }
            }
        }
    }.start(wait = true)
}
*/
 */