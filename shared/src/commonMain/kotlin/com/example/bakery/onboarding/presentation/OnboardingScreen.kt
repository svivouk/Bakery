package com.example.bakery.onboarding.presentation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.window.core.layout.WindowHeightSizeClass
import androidx.window.core.layout.WindowSizeClass
import androidx.window.core.layout.WindowWidthSizeClass
import bakery.shared.generated.resources.Res
import bakery.shared.generated.resources.about_next
import bakery.shared.generated.resources.about_skip
import bakery.shared.generated.resources.about_start
import bakery.shared.generated.resources.popular_empty
import bakery.shared.generated.resources.popular_error
import bakery.shared.generated.resources.popular_retry
import bakery.shared.generated.resources.price_format
import bakery.shared.generated.resources.reviews_count
import com.example.bakery.common.ui.PageIllustration
import com.example.bakery.common.ui.theme.errorDark
import com.example.bakery.common.ui.theme.onSurfaceDark
import com.example.bakery.common.ui.theme.onSurfaceLight
import com.example.bakery.common.ui.theme.outlineVariantLight
import com.example.bakery.common.ui.theme.primaryContainerLight
import com.example.bakery.common.ui.theme.primaryLight
import com.example.bakery.onboarding.data.ProductListItem
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private val SinglePaneMaxWidth = 600.dp
private val TwoPaneTextMaxWidth = 460.dp
private val DotSize = 8.dp
private val ActiveDotWidth = 8.dp
private const val OffscreenScale = 0.85f

// ---------------------------------------------------------------------------
// Adaptive switch
// ---------------------------------------------------------------------------

/**
 * Two-pane, якщо вікно широке (Expanded: планшет, desktop, web)
 * або низьке (Compact height: телефон у ландшафті).
 * Інакше – одна колонка (телефон у портреті, малий планшет, складний пристрій).
 */
@Composable
internal fun isTwoPaneLayout(): Boolean {
    val sizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    val isShort = !sizeClass.isHeightAtLeastBreakpoint(WindowSizeClass.HEIGHT_DP_MEDIUM_LOWER_BOUND) // < 480dp: телефон у ландшафті
    val isWide = sizeClass.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND)   // ≥ 840dp: планшет, desktop
    return isShort || isWide
}

// ---------------------------------------------------------------------------
// Screen
// ---------------------------------------------------------------------------

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: OnboardingViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(pageCount = { state.pages.size })

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                OnboardingEffect.NavigateToHome -> onFinished()
            }
        }
    }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { index ->
            viewModel.onIntent(OnboardingIntent.PageChanged(index))
        }
    }

    val onSkip = { viewModel.onIntent(OnboardingIntent.SkipClicked) }
    val onRetry = { viewModel.onIntent(OnboardingIntent.RetryClicked) }
    val onNext = {
        if (state.isLastPage) {
            viewModel.onIntent(OnboardingIntent.NextClicked)
        } else {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
        Unit
    }
    val onSelectPage = { page: Int -> scope.launch { pagerState.animateScrollToPage(page) }; Unit }

    if (isTwoPaneLayout()) {
        OnboardingTwoPane(state, pagerState, onNext, onSkip, onRetry, onSelectPage, modifier)
    } else {
        OnboardingSinglePane(state, pagerState, onNext, onSkip, onRetry, onSelectPage, modifier)
    }
}

// ---------------------------------------------------------------------------
// Single pane (phone portrait, small tablet)
// ---------------------------------------------------------------------------

@Composable
private fun OnboardingSinglePane(
    state: OnboardingState,
    pagerState: PagerState,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onRetry: () -> Unit,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(primaryContainerLight)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.fillMaxSize().widthIn(max = SinglePaneMaxWidth)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                SkipButton(state, onSkip)
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { index ->
                val page = state.pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 32.dp)
                        .graphicsLayer { applyPageOffset(pagerState.pageOffset(index)) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    PageText(page, TextAlign.Center)
                    if (page.showsApiData) PopularProducts(state.popular, onRetry)
                }
            }

            PageIndicator(
                pageCount = state.pages.size,
                currentPage = pagerState.currentPage,
                onSelect = onSelectPage,
                modifier = Modifier
                    .padding(vertical = 16.dp)
                    .align(Alignment.CenterHorizontally),
            )
            NextButton(
                state = state,
                onClick = onNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Two pane (tablet / desktop / phone landscape)
// ---------------------------------------------------------------------------

/**
 * Ліворуч – текст поточної сторінки, індикатор і кнопки.
 * Праворуч – pager з «візуальною» частиною: список популярних товарів
 * на сторінці з API, на інших – великий номер сторінки.
 */
@Composable
private fun OnboardingTwoPane(
    state: OnboardingState,
    pagerState: PagerState,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onRetry: () -> Unit,
    onSelectPage: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxSize()
            .background(primaryContainerLight),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical),
                )
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
        ) {
            AnimatedContent(
                targetState = state.pages[pagerState.currentPage],
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                contentAlignment = Alignment.CenterStart,
            ) { page ->
                Column(Modifier.widthIn(max = TwoPaneTextMaxWidth)) {
                    PageText(page, TextAlign.Start, large = true)
                }
            }
            PageIndicator(
                pageCount = state.pages.size,
                currentPage = pagerState.currentPage,
                onSelect = onSelectPage,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NextButton(state = state, onClick = onNext)
                SkipButton(state, onSkip)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { index ->
                val page = state.pages[index]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { applyPageOffset(pagerState.pageOffset(index)) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (page.showsApiData) {
                        PopularProducts(state.popular, onRetry)
                    } else {
                        PageIllustration(
                            page = page,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Shared building blocks
// ---------------------------------------------------------------------------

private fun PagerState.pageOffset(page: Int): Float =
    ((currentPage - page) + currentPageOffsetFraction).absoluteValue.coerceAtMost(1f)

private fun GraphicsLayerScope.applyPageOffset(offset: Float) {
    alpha = 1f - offset
    val scale = 1f - (1f - OffscreenScale) * offset
    scaleX = scale
    scaleY = scale
}

@Composable
private fun PageText(page: OnboardingPage, align: TextAlign, large: Boolean = false) {
    Text(
        text = stringResource(page.title),
        style = if (large) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.titleLarge,
        textAlign = align,

        modifier = Modifier.padding(top = 24.dp),
    )
    Text(
        text = stringResource(page.text),
        style = if (large) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium,
        color = onSurfaceLight,
        textAlign = align,
        modifier = Modifier.padding(top = 12.dp, bottom = 16.dp),
    )
}

@Composable
private fun SkipButton(state: OnboardingState, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        enabled = !state.isLastPage && !state.isSaving,
        modifier = Modifier.alpha(if (state.isLastPage) 0f else 1f),
    ) {
        Text(stringResource(Res.string.about_skip))
    }
}

@Composable
private fun NextButton(
    state: OnboardingState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(onClick = onClick, enabled = !state.isSaving, modifier = modifier) {
        Text(
            text = stringResource(if (state.isLastPage) Res.string.about_start else Res.string.about_next),
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 8.dp),
        )
    }
}

@Composable
private fun PageIndicator(
    pageCount: Int,
    currentPage: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(pageCount) { index ->
            val selected = index == currentPage
            val width by animateDpAsState(if (selected) ActiveDotWidth else DotSize)
            val color by animateColorAsState(if (selected) primaryLight else outlineVariantLight)
            Box(
                Modifier
                    .size(width = width, height = DotSize)
                    .clip(CircleShape)
                    .background(color)
                    .clickable(role = Role.Tab) { onSelect(index) },
            )
        }
    }
}

@Composable
private fun PopularProducts(state: ProductsState, onRetry: () -> Unit) {
    when (state) {
        ProductsState.Loading -> CircularProgressIndicator()
        ProductsState.Failed -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(Res.string.popular_error),
                color = errorDark,
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = onRetry) { Text(stringResource(Res.string.popular_retry)) }
        }

        is ProductsState.Loaded ->
            if (state.items.isEmpty()) {
                Text(stringResource(Res.string.popular_empty), textAlign = TextAlign.Center)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.items.forEach { ProductRow(it) }
                }
            }
    }
}

@OptIn(ExperimentalResourceApi::class)
@Composable
private fun ProductRow(product: ProductListItem) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(product.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "★ ${formatRating(product.avgRating)} · " +
                            pluralStringResource(
                                Res.plurals.reviews_count,
                                product.reviewCount,
                                product.reviewCount,
                            ),
                    style = MaterialTheme.typography.bodySmall,
                    color = onSurfaceDark,
                )
            }
            Text(
                text = stringResource(Res.string.price_format, formatMoney(product.basePrice)),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
    }
}

private fun formatMoney(value: Double): String {
    val cents = (value * 100).roundToLong()
    return "${cents / 100}.${(cents % 100).toString().padStart(2, '0')}"
}

private fun formatRating(value: Double): String = ((value * 10).roundToInt() / 10.0).toString()