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
import androidx.compose.ui.unit.dp

object RegisterTheme {
    val DeepBlue = Color(0xFF0F3C56)      // T3 ocean teal-blue header & spine
    val OceanBlue = Color(0xFF1A658F)     // Buttons & left balance accent
    val SkyTint = Color(0xFFEAF2F8)       // Soft blueish background
    val PaperWhite = Color(0xFFFAFDFF)    // Crisp register page white
    val RowAlt = Color(0xFFF1F7FB)        // Subtle alternating ruled row
    val GridLine = Color(0xFFB5CBE0)      // Crisp vertical & horizontal grid line
    val MarginLine = Color(0xFFD96B6B)    // Classic red/coral book margin line
    val InkDark = Color(0xFF0F2537)       // Deep ink text
    val InkMuted = Color(0xFF4F6B82)      // Secondary labels
    val DueRed = Color(0xFFC62828)
    val PaidGreen = Color(0xFF2E7D32)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = lightColorScheme(
                primary = RegisterTheme.DeepBlue,
                onPrimary = Color.White,
                secondary = RegisterTheme.OceanBlue,
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD4E6F2),
                onSecondaryContainer = RegisterTheme.DeepBlue,
                background = RegisterTheme.SkyTint,
                surface = RegisterTheme.PaperWhite,
                onSurface = RegisterTheme.InkDark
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
        containerColor = RegisterTheme.SkyTint,
        bottomBar = {
            NavigationBar(
                containerColor = RegisterTheme.DeepBlue,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Credits") },
                    label = { Text("Credits", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RegisterTheme.DeepBlue,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFD4E6F2),
                        unselectedIconColor = Color(0xFFB5CEE0),
                        unselectedTextColor = Color(0xFFB5CEE0)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "Stocks") },
                    label = { Text("Stocks", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = RegisterTheme.DeepBlue,
                        selectedTextColor = Color.White,
                        indicatorColor = Color(0xFFD4E6F2),
                        unselectedIconColor = Color(0xFFB5CEE0),
                        unselectedTextColor = Color(0xFFB5CEE0)
                    )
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
