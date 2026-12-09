package com.example.bakery.home.presentation

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.bakery.home.presentation.components.ProductDetailPane
import com.example.bakery.home.presentation.components.ProductListPane
import org.koin.compose.viewmodel.koinViewModel

private val TwoPaneBreakpoint = 840.dp

@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val products = viewModel.products.collectAsLazyPagingItems()
    val categories by viewModel.categories.collectAsState()
    val category by viewModel.category.collectAsState()
    val selected by viewModel.selected.collectAsState()
    var detailOpen by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val twoPane = maxWidth >= TwoPaneBreakpoint
        val savedIds by viewModel.savedIds.collectAsState()

        val list: @Composable (Modifier) -> Unit = { modifier ->
            ProductListPane(
                products = products,
                categories = categories,
                selectedCategory = category,
                onCategory = viewModel::onCategory,
                selectedId = selected?.id,
                savedIds = savedIds,
                onToggleSaved = viewModel::onToggleSaved,
                onItemClick = { viewModel.onSelect(it); detailOpen = true },
                onRefresh = products::refresh,
                onLogout = viewModel::onLogout,
                modifier = modifier,
            )
        }

        if (twoPane) {
            Row(Modifier.fillMaxSize()) {
                list(Modifier.width(480.dp).fillMaxHeight())
                ProductDetailPane(product = selected, onBack = null, modifier = Modifier.weight(1f))
            }
        } else if (detailOpen && selected != null) {
            ProductDetailPane(product = selected, onBack = { detailOpen = false })
        } else {
            list(Modifier.fillMaxSize())
        }
    }
}
