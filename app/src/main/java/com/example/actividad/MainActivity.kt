package com.example.actividad

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.actividad.ui.theme.ActividadTheme

// Modelo de datos para usuarios registrados
data class UserData(val email: String, val password: String)

// Modelo de datos para Clientes
data class Cliente(val nombre: String, val descripcion: String, val imagenRes: Int? = null)

// Simulación de base de datos en memoria
val registeredUsers = mutableStateListOf(
    UserData("admin@restaurante.com", "admin123")
)

// Lista de Clientes de ejemplo
val listaClientes = listOf(
    Cliente("Juan Pérez", "Cliente frecuente - Le gusta la pizza hawaiana."),
    Cliente("María García", "Prefiere mesas cerca de la ventana."),
    Cliente("Carlos López", "Alérgico a los mariscos."),
    Cliente("Ana Martínez", "Suele pedir para llevar."),
    Cliente("Luis Rodríguez", "Miembro del programa de puntos Gold."),
    Cliente("Sofía Hernández", "Suele venir en grupos grandes.")
)

// Rutas de navegación
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Clients : Screen("clients")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ActividadTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Screen.Login.route) {
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Register.route) { RegisterScreen(navController) }
        composable(Screen.Home.route) { HomeScreen(navController) }
        composable(Screen.Clients.route) { ClientsScreen(navController) }
    }
}

// --- PANTALLA: LOGIN ---
@Composable
fun LoginScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Restaurant, null, Modifier.size(100.dp), MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text("Sistema Restaurante", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Gestión de Punto de Venta", color = Color.Gray, fontSize = 14.sp)
        Spacer(Modifier.height(40.dp))

        OutlinedTextField(email, { email = it }, label = { Text("Correo electrónico") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Email, null) })
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(32.dp))
        
        Button(
            onClick = {
                val userFound = registeredUsers.any { it.email == email && it.password == password }
                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Por favor complete todos los campos", Toast.LENGTH_SHORT).show()
                } else if (userFound) {
                    navController.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } }
                } else {
                    Toast.makeText(context, "Correo o contraseña incorrectos", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text("Iniciar Sesión", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { navController.navigate(Screen.Register.route) }) {
            Text("¿No tienes cuenta? Regístrate aquí")
        }
    }
}

// --- PANTALLA: REGISTRO ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavHostController) {
    var nombre by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var cedula by remember { mutableStateOf("") }
    val genders = listOf("Masculino", "Femenino", "Otro")
    var selectedGender by remember { mutableStateOf(genders[0]) }
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    Column(Modifier.fillMaxSize().padding(24.dp).verticalScroll(scrollState), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(40.dp))
        Text("Registro de Empleado", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("Crea una nueva cuenta de acceso", color = Color.Gray)
        Spacer(Modifier.height(32.dp))

        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre Completo") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Person, null) })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(email, { email = it }, label = { Text("Correo Electrónico") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Email, null) })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(password, { password = it }, label = { Text("Contraseña") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Phone, null) })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(cedula, { cedula = it }, label = { Text("Cédula / ID") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), leadingIcon = { Icon(Icons.Default.Badge, null) })
        Spacer(Modifier.height(12.dp))

        ExposedDropdownMenuBox(expanded, { expanded = !expanded }, Modifier.fillMaxWidth()) {
            OutlinedTextField(selectedGender, {}, readOnly = true, label = { Text("Sexo") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(), modifier = Modifier.menuAnchor().fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            ExposedDropdownMenu(expanded, { expanded = false }) {
                genders.forEach { gender -> DropdownMenuItem(text = { Text(gender) }, onClick = { selectedGender = gender; expanded = false }) }
            }
        }

        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                if (nombre.isBlank() || email.isBlank() || password.isBlank() || telefono.isBlank() || cedula.isBlank()) {
                    Toast.makeText(context, "Todos los campos son obligatorios", Toast.LENGTH_SHORT).show()
                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                    Toast.makeText(context, "Formato de correo inválido", Toast.LENGTH_SHORT).show()
                } else {
                    registeredUsers.add(UserData(email, password))
                    Toast.makeText(context, "¡Registro Exitoso!", Toast.LENGTH_LONG).show()
                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)
        ) {
            Text("Registrarse", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { navController.popBackStack() }) { Text("Ya tengo cuenta. Volver") }
        Spacer(Modifier.height(24.dp))
    }
}

// --- PANTALLA: DASHBOARD (HOME) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavHostController) {
    val menuOptions = listOf(
        MenuOption("Nueva Cuenta", Icons.Default.AddCircle, Color(0xFFE3F2FD), Screen.Home.route),
        MenuOption("Ver Cuentas", Icons.Default.ReceiptLong, Color(0xFFF1F8E9), Screen.Home.route),
        MenuOption("Editar Cuenta", Icons.Default.Edit, Color(0xFFFFF3E0), Screen.Home.route),
        MenuOption("Clientes", Icons.Default.People, Color(0xFFF3E5F5), Screen.Clients.route),
        MenuOption("Reportes", Icons.Default.BarChart, Color(0xFFE0F2F1), Screen.Home.route)
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Sistema Restaurante", fontWeight = FontWeight.Bold) },
                actions = { IconButton({ navController.navigate(Screen.Login.route) { popUpTo(0) } }) { Icon(Icons.Default.Logout, null) } },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            )
        }
    ) { paddingValues ->
        Column(Modifier.fillMaxSize().padding(paddingValues).background(Color(0xFFF8F9FA))) {
            Text("Panel Administrativo", Modifier.padding(24.dp), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
            LazyVerticalGrid(columns = GridCells.Fixed(2), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(menuOptions) { option ->
                    DashboardCard(option) { navController.navigate(option.route) }
                }
            }
        }
    }
}

// --- PANTALLA: CLIENTES (LISTA) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(navController: NavHostController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nuestros Clientes") },
                navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }
            )
        }
    ) { paddingValues ->
        LazyColumn(Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(listaClientes) { cliente ->
                ClientItem(cliente)
            }
        }
    }
}

@Composable
fun ClientItem(cliente: Cliente) {
    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            // Representación de la Foto (Icono por defecto)
            Box(Modifier.size(60.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, modifier = Modifier.size(35.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(cliente.nombre, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(cliente.descripcion, color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}

data class MenuOption(val title: String, val icon: ImageVector, val bgColor: Color, val route: String)

@Composable
fun DashboardCard(option: MenuOption, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().height(150.dp).clickable { onClick() }, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Surface(Modifier.size(60.dp), shape = RoundedCornerShape(16.dp), color = option.bgColor) {
                Icon(option.icon, option.title, Modifier.padding(14.dp), tint = Color.DarkGray)
            }
            Spacer(Modifier.height(12.dp))
            Text(option.title, fontWeight = FontWeight.Bold, fontSize = 15.sp, textAlign = TextAlign.Center)
        }
    }
}
