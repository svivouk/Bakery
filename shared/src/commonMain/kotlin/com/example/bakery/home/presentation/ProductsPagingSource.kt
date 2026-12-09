package com.example.bakery.home.presentation

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.bakery.common.ApiError
import com.example.bakery.common.ApiResult
import com.example.bakery.home.domain.GetProductsPageUseCase
import com.example.bakery.home.domain.Product

class ProductsLoadException(val error: ApiError) : Exception("Products load failed: $error")

class ProductsPagingSource(
    private val getPage: GetProductsPageUseCase,
    private val pageSize: Int,
) : PagingSource<Int, Product>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Product> {
        val page = params.key ?: FIRST_PAGE
        return when (val result = getPage(page, pageSize)) {
            is ApiResult.Success -> LoadResult.Page(
                data = result.value.items,
                prevKey = if (page > FIRST_PAGE) page - 1 else null,
                nextKey = if (result.value.hasMore && result.value.items.isNotEmpty()) page + 1 else null,
            )
            is ApiResult.Failure -> LoadResult.Error(ProductsLoadException(result.error))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Product>): Int? = null

    private companion object { const val FIRST_PAGE = 1 }
}
