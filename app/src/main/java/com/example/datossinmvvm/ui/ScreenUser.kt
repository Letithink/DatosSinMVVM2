package com.example.datossinmvvm.ui
import android.content.Context
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.example.datossinmvvm.data.User
import com.example.datossinmvvm.data.UserDao
import com.example.datossinmvvm.data.UserDatabase
import kotlinx.coroutines.launch
import androidx.compose.material3.TextFieldDefaults


@OptIn(ExperimentalMaterial3Api::class)
@Composable

fun ScreenUser() {
    val context = LocalContext.current
    val db = remember { crearDatabase(context) }
    val dao = db.userDao()
    val coroutineScope = rememberCoroutineScope()

    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dataUser by remember { mutableStateOf("") }

    Scaffold(
        containerColor = Color(0xFF101820), // Fondo oscuro
        topBar = {
            TopAppBar(
                title = { Text("Gestión de Usuarios", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF0066CC)
                ),
                actions = {
                    TextButton(onClick = {
                        coroutineScope.launch {
                            dataUser = getUsers(dao)
                        }
                    }) {
                        Text("Listar", color = Color.White)
                    }
                    TextButton(onClick = {
                        coroutineScope.launch {
                            eliminarUltimoUsuario(dao)
                            dataUser = getUsers(dao)
                        }
                    }) {
                        Text("Eliminar Último", color = Color.White)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            TextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("First Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF2C2C2C),
                    unfocusedContainerColor = Color(0xFF2C2C2C),
                    cursorColor = Color.Cyan,
                    focusedIndicatorColor = Color.Cyan,
                    unfocusedIndicatorColor = Color.Gray
                )
            )

            TextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("Last Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF2C2C2C),
                    unfocusedContainerColor = Color(0xFF2C2C2C),
                    cursorColor = Color.Cyan,
                    focusedIndicatorColor = Color.Cyan,
                    unfocusedIndicatorColor = Color.Gray
                )
            )

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    if (firstName.isNotBlank() && lastName.isNotBlank()) {
                        val user = User(0, firstName, lastName)
                        coroutineScope.launch {
                            AgregarUsuario(user, dao)
                        }
                        firstName = ""
                        lastName = ""
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0066CC)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar Usuario", fontSize = 16.sp, color = Color.White)
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = if (dataUser.isEmpty()) "No hay usuarios registrados" else dataUser,
                fontSize = 18.sp,
                color = Color.White,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}




// 🔹 Crear la base de datos
fun crearDatabase(context: Context): UserDatabase {
    return Room.databaseBuilder(
        context,
        UserDatabase::class.java,
        "user_db"
    ).build()
}

// 🔹 Insertar usuario
suspend fun AgregarUsuario(user: User, dao: UserDao) {
    try {
        dao.insert(user)
    } catch (e: Exception) {
        Log.e("User", "Error insert: ${e.message}")
    }
}

//  Obtener todos los usuarios
suspend fun getUsers(dao: UserDao): String {
    val users = dao.getAll()
    return buildString {
        users.forEach { user ->
            append("${user.uid}: ${user.firstName} ${user.lastName}\n")
        }
    }
}

//  Eliminar el último usuario insertado
suspend fun eliminarUltimoUsuario(dao: UserDao) {
    try {
        val lista = dao.getAll()
        if (lista.isNotEmpty()) {
            dao.delete(lista.last())
        }
    } catch (e: Exception) {
        Log.e("User", "Error delete: ${e.message}")
    }
}

