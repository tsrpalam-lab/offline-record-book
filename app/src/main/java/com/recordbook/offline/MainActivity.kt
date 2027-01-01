package com.recordbook.offline

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = lightColorScheme(
                primary = Color(0xFF1A2332),
                onPrimary = Color.White,
                secondary = Color(0xFF1565C0),
                secondaryContainer = Color(0xFFDDE7F3),
                onSecondaryContainer = Color(0xFF1A2332),
                background = Color(0xFFF2F5F8),
                surface = Color.White,
                onSurface = Color(0xFF1A2332)
            )
            MaterialTheme(colorScheme = colors) {
                RecordBookApp()
            }
        }
    }
}

@Composable
private fun RecordBookApp() {
    val context = LocalContext.current
    var data by remember { mutableStateOf(Storage.load(context)) }
    var currentTab by remember { mutableIntStateOf(0) }

    val updateData: (AppData) -> Unit = { newData ->
        data = newData
        Storage.save(context, newData)
    }

    Scaffold(
        containerColor = Color(0xFFF2F5F8),
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Credits") },
                    label = { Text("Credits", fontWeight = FontWeight.SemiBold) }
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "Stocks") },
                    label = { Text("Stocks", fontWeight = FontWeight.SemiBold) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (currentTab == 0) {
                CreditsTab(
                    places = data.places,
                    onUpdatePlaces = { newPlaces ->
                        updateData(data.copy(places = newPlaces))
                    }
                )
            } else {
                StocksTab(
                    categories = data.categories,
                    onUpdateCategories = { newCategories ->
                        updateData(data.copy(categories = newCategories))
                    }
                )
            }
        }
    }
}
