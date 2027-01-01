package com.tenbing.fruitstore.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.tenbing.fruitstore.core.navigation.HomeRoute
import com.tenbing.fruitstore.core.navigation.Navigator
import com.tenbing.fruitstore.core.navigation.ProductDetailRoute
import com.tenbing.fruitstore.feature.home.HomeScreen

@Composable
fun FruitStoreNavigation(
    onLogout: () -> Unit
) {
    // 1. 创建返回栈，首页作为初始页面
    val backStack = rememberNavBackStack(HomeRoute)

    // 2. Create Navigator
    val navigator = remember(backStack) {
        Navigator(backStack)
    }

    // 3. 根据返回栈显示对应页面
    NavDisplay(
        backStack = backStack,

        onBack = {
            navigator.goBack()
        },

        entryProvider = entryProvider {

            // 首页
            entry<HomeRoute> {
                HomeScreen(
                    onLogout = onLogout,
                    onProductClick = { productId ->
                        navigator.openProductDetail(productId)
                    }
                )
            }

            // 商品详情页
            entry<ProductDetailRoute> { route ->

                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "商品详情"
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "商品ID：${route.productId}"
                    )

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )

                    Button(
                        onClick = {
                            navigator.goBack()
                        }
                    ) {
                        Text("返回上一页")
                    }
                }
            }
        }
    )
}