package com.tenbing.fruitstore.core.navigation

import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey

class Navigator(
    private val backStack: NavBackStack<NavKey>
) {

    /**
     * 跳转到商品详情页
     */
    fun openProductDetail(productId: Long) {
        val route = ProductDetailRoute(productId)

        if (backStack.lastOrNull() != route) {
            backStack.add(route)
        }
    }

    /**
     * 返回上一页
     */
    fun goBack() {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    /**
     * 返回首页
     */
    fun backToHome() {
        while (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
}