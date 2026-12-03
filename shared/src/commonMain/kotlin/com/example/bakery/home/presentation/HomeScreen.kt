package com.example.bakery.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.bakery.common.ui.theme.onPrimaryLight
import com.example.bakery.common.ui.theme.primaryLight

@Composable
fun HomeScreen(){
    Column(
        modifier = Modifier
            .background(primaryLight)
            .fillMaxSize(),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Placeholder for HomeScreen",
            color = onPrimaryLight
        )
    }
}