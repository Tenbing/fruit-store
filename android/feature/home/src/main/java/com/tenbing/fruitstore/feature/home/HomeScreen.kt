package com.tenbing.fruitstore.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onLogout: () -> Unit,
    onProductClick: (Long) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,

    ) {
        Text(
            text = "欢迎来到水果店",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onProductClick(1001L)
            }
        ) {
            Text("查看水果详情")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 退出登录按钮
        Button(
            onClick = onLogout
        ) {
            Text("退出登录")
        }

    }
}