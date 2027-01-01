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

object T3Theme {
    val HeaderTop = Color(0xFFD6EBF6)     // Soft T3 Mart ice-blue top wash
    val HeaderBottom = Color(0xFFFFFFFF)  // Fades cleanly into white
    val BrandTeal = Color(0xFF0E5A75)     // T3 Mart pill button & active accent
    val BrandDark = Color(0xFF0C2D3D)     // Crisp dark heading ink
    val ActivePill = Color(0xFFD9ECF6)    // Soft blue bottom nav active pill
    val BgWhite = Color(0xFFFFFFFF)       // Pure clean paper/page background
    val CardSoft = Color(0xFFF6FAFC)      // Subtle airy card tint
    val BorderSoft = Color(0xFFDDE9F1)    // Light card border
    val PaperRule = Color(0xFF9EC0DA)     // Lined notebook horizontal blue rule
    val PaperColRule = Color(0xFFCDE0EE)  // Subtle vertical column divider
    val MarginRed = Color(0xFFD96E6E)     // Classic red notebook margin line
    val InkText = Color(0xFF132A38)       // Main body ink
    val InkMuted = Color(0xFF607B8C)      // Secondary labels
    val DueRed = Color(0xFFC62828)
    val PaidGreen = Color(0xFF1F7A3E)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val colors = lightColorScheme(
                primary = T3Theme.BrandTeal,
                onPrimary = Color.White,
                secondary = T3Theme.BrandTeal,
                secondaryContainer = T3Theme.ActivePill,
                onSecondaryContainer = T3Theme.BrandTeal,
                background = T3Theme.BgWhite,
                surface = T3Theme.BgWhite,
                onSurface = T3Theme.InkText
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
        containerColor = T3Theme.BgWhite,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = currentTab == 0,
                    onClick = { currentTab = 0 },
                    icon = { Icon(Icons.Default.MenuBook, contentDescription = "Credits") },
                    label = { Text("Credits", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = T3Theme.BrandTeal,
                        selectedTextColor = T3Theme.BrandTeal,
                        indicatorColor = T3Theme.ActivePill,
                        unselectedIconColor = Color(0xFF6F8492),
                        unselectedTextColor = Color(0xFF6F8492)
                    )
                )
                NavigationBarItem(
                    selected = currentTab == 1,
                    onClick = { currentTab = 1 },
                    icon = { Icon(Icons.Default.Inventory2, contentDescription = "Stocks") },
                    label = { Text("Stocks", fontWeight = FontWeight.SemiBold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = T3Theme.BrandTeal,
                        selectedTextColor = T3Theme.BrandTeal,
                        indicatorColor = T3Theme.ActivePill,
                        unselectedIconColor = Color(0xFF6F8492),
                        unselectedTextColor = Color(0xFF6F8492)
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
