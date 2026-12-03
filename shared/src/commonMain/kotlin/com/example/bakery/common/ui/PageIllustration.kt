package com.example.bakery.common.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import com.example.bakery.onboarding.presentation.OnboardingPage
import org.jetbrains.compose.resources.painterResource

@Composable
fun PageIllustration(
    page: OnboardingPage,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(page.image),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.fillMaxSize(),
    )
}