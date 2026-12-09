package com.example.bakery.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bakery.shared.generated.resources.CARMENCI
import bakery.shared.generated.resources.Res
import bakery.shared.generated.resources.home_title
import com.example.bakery.common.ui.theme.onPrimaryLight
import com.example.bakery.common.ui.theme.onSurfaceDark
import com.example.bakery.common.ui.theme.primaryLight
import com.example.bakery.common.ui.theme.scrimLight
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SavedScreen(viewModel: SavedViewModel = koinViewModel()) {
    val categories by viewModel.categories.collectAsState()

    Surface(Modifier.fillMaxSize(), color = onSurfaceDark) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            Text(
                stringResource(Res.string.home_title),
                fontSize = 36.sp,
                fontFamily = FontFamily(Font(Res.font.CARMENCI)),
                color = primaryLight,
                modifier = Modifier.weight(1f),
            )
            if (categories.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Немає збережених продуктів", color = scrimLight)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    categories.forEach { group ->
                        item(key = "category_${group.name}") {
                            Text(
                                "${group.name} (${group.products.size})",
                                color = primaryLight,
                                fontFamily = FontFamily.Serif,
                                fontSize = 20.sp,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                        items(group.products, key = { it.id }) { p ->
                            Surface(
                                color = primaryLight,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            p.name,
                                            color = onPrimaryLight,
                                            fontFamily = FontFamily.Serif,
                                            fontSize = 16.sp
                                        )
                                        Text(
                                            "★ ${formatRating(p.rating)} (${p.reviewCount})",
                                            color = onPrimaryLight.copy(alpha = 0.8f),
                                            fontSize = 12.sp
                                        )
                                    }
                                    Text(
                                        "₴" + formatPrice(p.price),
                                        color = onPrimaryLight,
                                        fontFamily = FontFamily.Serif
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}