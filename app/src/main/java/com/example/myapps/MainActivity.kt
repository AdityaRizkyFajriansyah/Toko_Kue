package com.example.myapps

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myapps.ui.theme.MyAppsTheme
import androidx.compose.runtime.*
import com.example.myapps.screens.LoginScreen
import com.example.myapps.screens.HomeScreen
import com.example.myapps.screens.InputBahanScreen
import com.example.myapps.screens.InputProdukScreen
import com.example.myapps.data.database.DatabaseProvider
import com.example.myapps.screens.ProdukListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        DatabaseProvider.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            MyAppsTheme {

                val nav = rememberNavController()

                NavHost(
                    navController = nav,
                    startDestination = "home"
                ){
                    composable("login"){
                        LoginScreen(
                            onLoginSuccess = {
                                nav.navigate("home"){
                                    popUpTo("login"){inclusive = true}
                                }
                            }
                        )
                    }

                    composable("home"){
                        HomeScreen(
                            onNavigateToInputBahan = {nav.navigate("inputBahan")},
                            onNavigateToInputProduk = {nav.navigate("inputProduk")},
                            onNavigateToProdukList = {nav.navigate("produkList")}
                        )
                    }

                    composable("inputBahan"){
                        InputBahanScreen(
                            onBack = {nav.popBackStack()}
                        )
                    }

                    composable("inputProduk"){
                        InputProdukScreen(
                            onBack = {nav.popBackStack()}
                        )
                    }

                    composable("produkList"){
                        ProdukListScreen(
                            onBack = {nav.popBackStack()}
                        )
                    }
                }
            }
        }
    }
}

