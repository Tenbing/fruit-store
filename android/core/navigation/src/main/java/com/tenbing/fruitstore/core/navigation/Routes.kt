package com.tenbing.fruitstore.core.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

//Home page
@Serializable
data object HomeRoute : NavKey

// Product detail page
@Serializable
data class ProductDetailRoute(
    val productId: Long
) : NavKey