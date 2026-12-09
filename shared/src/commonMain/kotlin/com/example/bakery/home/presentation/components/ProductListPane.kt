package com.example.bakery.home.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import org.jetbrains.compose.resources.Font
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import bakery.shared.generated.resources.CARMENCI
import bakery.shared.generated.resources.Res
import bakery.shared.generated.resources.home_all
import bakery.shared.generated.resources.home_available
import bakery.shared.generated.resources.home_empty
import bakery.shared.generated.resources.home_error_network
import bakery.shared.generated.resources.home_error_server
import bakery.shared.generated.resources.home_error_unauthorized
import bakery.shared.generated.resources.home_error_unknown
import bakery.shared.generated.resources.home_logout
import bakery.shared.generated.resources.home_refresh
import bakery.shared.generated.resources.home_retry
import bakery.shared.generated.resources.home_sold_out
import bakery.shared.generated.resources.home_title
import bakery.shared.generated.resources.product_price
import bakery.shared.generated.resources.product_rating
import com.example.bakery.common.ApiError
import com.example.bakery.common.ui.theme.inverseSurfaceLight
import com.example.bakery.common.ui.theme.onPrimaryLight
import com.example.bakery.common.ui.theme.onPrimaryLightMediumContrast
import com.example.bakery.common.ui.theme.onSurfaceDark
import com.example.bakery.common.ui.theme.onSurfaceLight
import com.example.bakery.common.ui.theme.primaryLight
import com.example.bakery.common.ui.theme.primaryLightMediumContrast
import com.example.bakery.common.ui.theme.scrimLight
import com.example.bakery.home.domain.Product
import com.example.bakery.home.presentation.ProductsLoadException
import com.example.bakery.home.presentation.formatPrice
import com.example.bakery.home.presentation.formatRating
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProductListPane(
    products: LazyPagingItems<Product>,
    categories: List<String>,
    selectedCategory: String?,
    onCategory: (String?) -> Unit,
    selectedId: String?,
    savedIds: Set<String>,
    onToggleSaved: (Product) -> Unit,
    onItemClick: (Product) -> Unit,
    onRefresh: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,

) {
    val refresh = products.loadState.refresh
    val append = products.loadState.append

    Surface(modifier = modifier.fillMaxSize(), color = onSurfaceDark) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            TopBar(onRefresh = onRefresh, onLogout = onLogout)
            CategoryBar(categories, selectedCategory, onCategory)

            Text(
                text = selectedCategory ?: stringResource(Res.string.home_all),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Serif,
                fontSize = 24.sp,
                color = primaryLight,
            )

            if (refresh is LoadState.Loading && products.itemCount > 0) {
                LinearProgressIndicator(Modifier.fillMaxWidth(), color = primaryLight)
            }
            if (refresh is LoadState.Error && products.itemCount > 0) {
                ErrorBlock(refresh.error, onRetry = products::retry)
            }

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    refresh is LoadState.Loading && products.itemCount == 0 ->
                        CircularProgressIndicator(Modifier.align(Alignment.Center), color = primaryLight)

                    refresh is LoadState.Error && products.itemCount == 0 ->
                        ErrorBlock(refresh.error, onRetry = products::retry, modifier = Modifier.align(Alignment.Center))

                    refresh is LoadState.NotLoading && products.itemCount == 0 ->
                        Text(
                            stringResource(Res.string.home_empty),
                            modifier = Modifier.align(Alignment.Center).padding(24.dp),
                            color = scrimLight,
                            textAlign = TextAlign.Center,
                        )

                    else -> LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(
                            count = products.itemCount,
                            key = products.itemKey { it.id },
                        ) { index ->
                            products[index]?.let { product ->
                                ProductCard(
                                    product = product,
                                    selected = product.id == selectedId,
                                    isSaved = product.id in savedIds,
                                    onToggleSaved = { onToggleSaved(product) },
                                    onClick = { onItemClick(product) },
                                )
                            }
                        }
                        when (append) {
                            is LoadState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp, color = primaryLight)
                                }
                            }
                            is LoadState.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
                                ErrorBlock(append.error, onRetry = products::retry)
                            }
                            is LoadState.NotLoading -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBar(onRefresh: () -> Unit, onLogout: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            stringResource(Res.string.home_title),
            fontSize = 36.sp,
            fontFamily = FontFamily(Font(Res.font.CARMENCI)),
            color = primaryLight,
            modifier = Modifier.weight(1f),
        )
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onRefresh) { Text(stringResource(Res.string.home_refresh), color = primaryLightMediumContrast) }
            TextButton(onClick = onLogout) { Text(stringResource(Res.string.home_logout), color = primaryLightMediumContrast) }
        }
    }
}

@Composable
private fun CategoryBar(categories: List<String>, selected: String?, onSelect: (String?) -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .background(primaryLight, RoundedCornerShape(4.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        CategoryTab(stringResource(Res.string.home_all), selected == null) { onSelect(null) }
        categories.forEach { c -> CategoryTab(c, selected == c) { onSelect(c) } }
    }
}

@Composable
private fun CategoryTab(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(Modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(34.dp).clip(CircleShape)
                .background(if (selected) primaryLightMediumContrast else onSurfaceDark),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                label.firstOrNull()?.uppercase() ?: "•",
                color = if (selected) onPrimaryLight else primaryLight,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            label,
            color = onPrimaryLight,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ProductCard(product: Product, selected: Boolean, isSaved: Boolean,  onToggleSaved: () -> Unit, onClick: () -> Unit,) {
    Surface(
        color = primaryLight,
        shape = RoundedCornerShape(10.dp),
        shadowElevation = 8.dp,
        border = if (selected) BorderStroke(2.dp, primaryLightMediumContrast) else null,
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(if (product.inStock) Res.string.home_available else Res.string.home_sold_out),
                    color = onPrimaryLight, fontSize = 11.sp, modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (isSaved) "♥" else "♡",
                    color = onPrimaryLight,
                    fontSize = 20.sp,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onToggleSaved).padding(horizontal = 6.dp),
                )
                Text("₴" + formatPrice(product.price), color = onPrimaryLight, fontFamily = FontFamily.Serif, fontSize = 14.sp)
            }
            ProductPlate(product.name, letterSize = 36.sp, modifier = Modifier.fillMaxWidth(0.8f).padding(vertical = 6.dp))
            Text(
                product.name,
                color = onPrimaryLight,
                fontFamily = FontFamily.Serif,
                fontSize = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text(
                    stringResource(Res.string.product_rating, formatRating(product.rating)),
                    color = onPrimaryLight.copy(alpha = 0.8f), fontSize = 11.sp, modifier = Modifier.weight(1f),
                )
                Text("→", color = onPrimaryLightMediumContrast, fontSize = 16.sp)
            }
        }
    }
}

@Composable
private fun ErrorBlock(error: Throwable, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val apiError = (error as? ProductsLoadException)?.error ?: ApiError.Unknown
    Column(
        modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(apiError.toRes()), color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        Button(onClick = onRetry, colors = ButtonDefaults.buttonColors(containerColor = primaryLight)) {
            Text(stringResource(Res.string.home_retry), color = onPrimaryLight)
        }
    }
}

private fun ApiError.toRes() = when (this) {
    ApiError.Network -> Res.string.home_error_network
    ApiError.Server -> Res.string.home_error_server
    ApiError.Unauthorized -> Res.string.home_error_unauthorized
    ApiError.Unknown -> Res.string.home_error_unknown
}
