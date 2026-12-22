package com.example.tugas_pert_11

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.tugas_pert_11.data.DatabaseHelper
import com.example.tugas_pert_11.ui.navigation.Screen
import com.example.tugas_pert_11.ui.screens.CustomerScreen
import com.example.tugas_pert_11.ui.screens.OrderScreen
import com.example.tugas_pert_11.ui.screens.ProductScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dbHelper = DatabaseHelper(this)

        setContent {
            MaterialTheme {
                MainNavigation(dbHelper)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigation(db: DatabaseHelper) {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Products) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("tugas_pert_11 — ${currentScreen.title}") }
            )
        },
        bottomBar = {
            NavigationBar {
                Screen.items.forEach { screen ->
                    NavigationBarItem(
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen },
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) }
                    )
                }
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (currentScreen) {
                Screen.Products -> ProductScreen(db)
                Screen.Customers -> CustomerScreen(db)
                Screen.Orders -> OrderScreen(db)
            }
        }
    }
}