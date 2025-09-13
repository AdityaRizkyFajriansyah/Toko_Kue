package com.example.myapps.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myapps.screens.InputBahanScreen
import com.example.myapps.screens.InputProdukScreen
import com.example.myapps.screens.ProdukListScreen

@Composable
fun HomeScreen(
    onNavigateToInputBahan: () -> Unit,
    onNavigateToInputProduk: () -> Unit,
    onNavigateToProdukList: () -> Unit
){
    Column(modifier = Modifier.padding(16.dp)){
        Text("Selamat Datang Admin", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onNavigateToInputBahan){
            Text("Input Modal Bahan")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onNavigateToInputProduk){
            Text("Input Produk Jadi")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(onClick = onNavigateToProdukList){
            Text("List Screen")
        }
    }
}