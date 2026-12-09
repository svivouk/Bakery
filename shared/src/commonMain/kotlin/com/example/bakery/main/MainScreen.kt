package com.example.bakery.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.bakery.common.ui.theme.onPrimaryLight
import com.example.bakery.common.ui.theme.primaryLight
import com.example.bakery.common.ui.theme.primaryLightMediumContrast
import com.example.bakery.home.presentation.HomeScreen
import com.example.bakery.home.presentation.SavedScreen


private enum class MainTab(val label: String, val glyph: String) {
    Network("Каталог", "☰"),
    Saved("Збережені", "♥"),
}

@Composable
fun MainScreen() {
    var tab by rememberSaveable { mutableStateOf(MainTab.Network) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            NavigationBar(
                containerColor = primaryLight,
                contentColor = onPrimaryLight,
            ) {
                MainTab.entries.forEach { t ->
                    NavigationBarItem(
                        selected = tab == t,
                        onClick = { tab = t },
                        icon = { Text(t.glyph) },
                        label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = onPrimaryLight,
                            selectedTextColor = onPrimaryLight,
                            unselectedIconColor = onPrimaryLight.copy(alpha = 0.6f),
                            unselectedTextColor = onPrimaryLight.copy(alpha = 0.6f),
                            indicatorColor = primaryLightMediumContrast,
                        ),
                    )
                }
            }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding)
            .background(onPrimaryLight)) {
            when (tab) {
                MainTab.Network -> HomeScreen()
                MainTab.Saved -> SavedScreen()
            }
        }
    }
}


