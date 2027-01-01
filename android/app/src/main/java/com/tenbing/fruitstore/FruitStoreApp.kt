package com.tenbing.fruitstore

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.tenbing.fruitstore.core.ui.theme.FruitStoreTheme
import com.tenbing.fruitstore.feature.home.HomeScreen
import com.tenbing.fruitstore.feature.login.LoginScreen
import com.tenbing.fruitstore.navigation.FruitStoreNavigation

@Composable
fun FruitStoreApp() {

    // 暂时使用模拟登录状态
    var isLoggedIn by rememberSaveable {
        mutableStateOf(false)
    }

    FruitStoreTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isLoggedIn) {
                    FruitStoreNavigation(
                        onLogout = {
                            isLoggedIn = false
                        }
                    )
                } else {
                    LoginScreen(
                        onLoginSuccess = {
                            isLoggedIn = true
                        }
                    )
                }
            }
        }
    }
}