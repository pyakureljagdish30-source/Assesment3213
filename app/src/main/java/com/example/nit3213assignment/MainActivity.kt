package com.example.nit3213assignment

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.nit3213assignment.model.Entity
import com.example.nit3213assignment.ui.theme.NIT3213AssignmentTheme
import com.example.nit3213assignment.viewmodel.DashboardViewModel
import com.example.nit3213assignment.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NIT3213AssignmentTheme {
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

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                onLoginSuccess = { keypass ->
                    navController.navigate("dashboard/$keypass") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable(
            route = "dashboard/{keypass}",
            arguments = listOf(navArgument("keypass") { type = NavType.StringType })
        ) { backStackEntry ->
            val keypass = backStackEntry.arguments?.getString("keypass") ?: ""
            DashboardScreen(
                keypass = keypass,
                onEntityClick = { entity ->
                    val encodedName = URLEncoder.encode(entity.name ?: "N/A", StandardCharsets.UTF_8.toString())
                    val encodedArchitect = URLEncoder.encode(entity.architect ?: "N/A", StandardCharsets.UTF_8.toString())
                    val encodedLocation = URLEncoder.encode(entity.location ?: "N/A", StandardCharsets.UTF_8.toString())
                    val encodedYear = URLEncoder.encode((entity.yearCompleted ?: 0).toString(), StandardCharsets.UTF_8.toString())
                    val encodedStyle = URLEncoder.encode(entity.style ?: "N/A", StandardCharsets.UTF_8.toString())
                    val encodedHeight = URLEncoder.encode((entity.height ?: 0).toString(), StandardCharsets.UTF_8.toString())
                    val encodedDescription = URLEncoder.encode(entity.description ?: "No description", StandardCharsets.UTF_8.toString())
                    
                    navController.navigate("details/$encodedName/$encodedArchitect/$encodedLocation/$encodedYear/$encodedStyle/$encodedHeight/$encodedDescription")
                }
            )
        }
        composable(
            route = "details/{name}/{architect}/{location}/{year}/{style}/{height}/{desc}",
            arguments = listOf(
                navArgument("name") { type = NavType.StringType },
                navArgument("architect") { type = NavType.StringType },
                navArgument("location") { type = NavType.StringType },
                navArgument("year") { type = NavType.StringType },
                navArgument("style") { type = NavType.StringType },
                navArgument("height") { type = NavType.StringType },
                navArgument("desc") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val name = URLDecoder.decode(backStackEntry.arguments?.getString("name") ?: "", StandardCharsets.UTF_8.toString())
            val architect = URLDecoder.decode(backStackEntry.arguments?.getString("architect") ?: "", StandardCharsets.UTF_8.toString())
            val location = URLDecoder.decode(backStackEntry.arguments?.getString("location") ?: "", StandardCharsets.UTF_8.toString())
            val year = URLDecoder.decode(backStackEntry.arguments?.getString("year") ?: "", StandardCharsets.UTF_8.toString())
            val style = URLDecoder.decode(backStackEntry.arguments?.getString("style") ?: "", StandardCharsets.UTF_8.toString())
            val height = URLDecoder.decode(backStackEntry.arguments?.getString("height") ?: "", StandardCharsets.UTF_8.toString())
            val desc = URLDecoder.decode(backStackEntry.arguments?.getString("desc") ?: "", StandardCharsets.UTF_8.toString())
            
            DetailsScreen(
                name = name,
                architect = architect,
                location = location,
                year = year,
                style = style,
                height = height,
                desc = desc,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    val loginResult by viewModel.loginResult.collectAsState()
    val message by viewModel.message.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(loginResult) {
        loginResult?.keypass?.let {
            onLoginSuccess(it)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("NIT3213 Architecture App", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(32.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(24.dp))
        if (isLoading) {
            CircularProgressIndicator()
        } else {
            Button(
                onClick = { viewModel.login(username, password) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Login")
            }
        }
        Spacer(Modifier.height(16.dp))
        if (message.isNotEmpty() && message != "SUCCESS") {
            Text(message, color = MaterialTheme.colorScheme.error)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    keypass: String,
    onEntityClick: (Entity) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val entities by viewModel.entities.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(keypass) {
        viewModel.loadDashboard(keypass)
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Dashboard") }) }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn {
                    items(entities) { entity ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .clickable { onEntityClick(entity) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(entity.name ?: "N/A", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Architect: ${entity.architect ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                                Text("Location: ${entity.location ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    name: String,
    architect: String,
    location: String,
    year: String,
    style: String,
    height: String,
    desc: String,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Text("Building Name:", style = MaterialTheme.typography.labelLarge)
            Text(name, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            
            Spacer(Modifier.height(16.dp))
            
            Text("Architect:", style = MaterialTheme.typography.labelLarge)
            Text(architect, style = MaterialTheme.typography.bodyLarge)
            
            Spacer(Modifier.height(8.dp))
            
            Text("Location:", style = MaterialTheme.typography.labelLarge)
            Text(location, style = MaterialTheme.typography.bodyLarge)
            
            Spacer(Modifier.height(8.dp))
            
            Text("Year Completed:", style = MaterialTheme.typography.labelLarge)
            Text(year, style = MaterialTheme.typography.bodyLarge)
            
            Spacer(Modifier.height(8.dp))
            
            Text("Architectural Style:", style = MaterialTheme.typography.labelLarge)
            Text(style, style = MaterialTheme.typography.bodyLarge)
            
            Spacer(Modifier.height(8.dp))
            
            Text("Height:", style = MaterialTheme.typography.labelLarge)
            Text("$height meters", style = MaterialTheme.typography.bodyLarge)
            
            Spacer(Modifier.height(16.dp))

            Text("Description:", style = MaterialTheme.typography.labelLarge)
            Text(desc, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
