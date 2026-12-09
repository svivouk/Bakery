package com.example.bakery.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import bakery.shared.generated.resources.Res
import bakery.shared.generated.resources.home_available
import bakery.shared.generated.resources.home_order
import bakery.shared.generated.resources.home_select_item
import bakery.shared.generated.resources.home_sold_out
import bakery.shared.generated.resources.product_category
import bakery.shared.generated.resources.product_rating
import bakery.shared.generated.resources.product_reviews
import com.example.bakery.common.ui.theme.inversePrimaryLight
import com.example.bakery.common.ui.theme.onBackgroundLight
import com.example.bakery.common.ui.theme.onPrimaryLight
import com.example.bakery.common.ui.theme.primaryLight
import com.example.bakery.common.ui.theme.secondaryLight
import com.example.bakery.home.domain.Product
import com.example.bakery.home.presentation.formatPrice
import com.example.bakery.home.presentation.formatRating
import org.jetbrains.compose.resources.stringResource

@Composable
fun ProductDetailPane(
    product: Product?,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    onOrder: (Product, Int) -> Unit = { _, _ -> },
) {
    Surface(modifier = modifier.fillMaxSize(), color = onPrimaryLight) {
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (onBack != null) {
                Text(
                    "←",
                    color = secondaryLight,
                    fontSize = 24.sp,
                    modifier = Modifier.clickable(onClick = onBack).padding(16.dp),
                )
            }
            if (product == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(Res.string.home_select_item), color = onBackgroundLight)
                }
            } else {
                var quantity by rememberSaveable(product.id) { mutableStateOf(1) }

                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    Box(Modifier.fillMaxWidth().padding(horizontal = 32.dp), contentAlignment = Alignment.Center) {
                        ProductPlate(product.name, letterSize = 96.sp, modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth())
                    }
                    Text(
                        product.name,
                        fontFamily = FontFamily.Serif,
                        fontSize = 28.sp,
                        color = primaryLight,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )

                    Row(
                        Modifier.fillMaxWidth().background(primaryLight).padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(stringResource(Res.string.product_rating, formatRating(product.rating)), color = onPrimaryLight, fontSize = 13.sp)
                        Text(
                            stringResource(if (product.inStock) Res.string.home_available else Res.string.home_sold_out),
                            color = onPrimaryLight, fontSize = 13.sp, modifier = Modifier.weight(1f),
                        )
                        Text("♥ ${product.reviewCount}", color = onPrimaryLight, fontSize = 13.sp)
                    }

                    Column(
                        Modifier.fillMaxWidth().background(primaryLight).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (product.category.isNotBlank()) {
                            Text(stringResource(Res.string.product_category, product.category), color = onPrimaryLight)
                        }
                        Text(stringResource(Res.string.product_reviews, product.reviewCount), color = onPrimaryLight.copy(alpha = 0.8f), fontSize = 13.sp)
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Spacer12()
                            Text(
                                "₴" + formatPrice(product.price * quantity),
                                color = onPrimaryLight, fontFamily = FontFamily.Serif, fontSize = 32.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                Modifier.clip(RoundedCornerShape(50)).background(inversePrimaryLight).padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StepperButton("−") { if (quantity > 1) quantity-- }
                                Text("$quantity", color = onPrimaryLight, modifier = Modifier.padding(horizontal = 12.dp))
                                StepperButton("+") { if (quantity < 99) quantity++ }
                            }
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(50)).background(onPrimaryLight)
                                    .clickable(enabled = product.inStock) { onOrder(product, quantity) }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(stringResource(Res.string.home_order), color = primaryLight, fontFamily = FontFamily.Serif, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable private fun Spacer12() = Box(Modifier.size(0.dp))

@Composable
private fun StepperButton(symbol: String, onClick: () -> Unit) {
    Box(Modifier.size(36.dp).clip(CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Text(symbol, color = onPrimaryLight, fontSize = 20.sp)
    }
}
