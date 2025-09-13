package com.example.myapps.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapps.data.database.DatabaseProvider
import com.example.myapps.data.entity.BahanEntity
import com.example.myapps.viewmodel.BahanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

@Composable
fun InputBahanScreen(onBack: () -> Unit) {
    // handle tombol back hp
    BackHandler { onBack() }

    // state form input
    var namaBahan by remember { mutableStateOf("") }
    var hargaBeli by remember { mutableStateOf("") }
    var jumlahBeli by remember { mutableStateOf("") }
    var satuanBeli by remember { mutableStateOf("") }

    val viewModel: BahanViewModel = viewModel()
    val bahanList by viewModel.bahanList.collectAsState()

    val scope = rememberCoroutineScope()
    // load data awal
    LaunchedEffect(Unit) {
        viewModel.loadData()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Bagian input (scrollable)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            val defaultTextField = TextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                cursorColor = Color.Black,
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.DarkGray
            )
            Text("Input Modal Bahan Pokok", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = namaBahan,
                onValueChange = { namaBahan = it },
                label = { Text("Nama Bahan") },
                placeholder = { Text("Masukkan nama bahan", color = Color.Gray)},
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextField
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = jumlahBeli,
                onValueChange = { jumlahBeli = it },
                label = { Text("Jumlah Beli") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextField
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = hargaBeli,
                onValueChange = { hargaBeli = it },
                label = { Text("Harga Beli") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextField
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = satuanBeli,
                onValueChange = { satuanBeli = it },
                label = { Text("Masukkan Satuan (gr, ml, butir)") },
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextField
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val harga = hargaBeli.toIntOrNull() ?: 0
                    val jumlah = jumlahBeli.toFloatOrNull() ?: 0f

                    if (namaBahan.isNotBlank() && harga > 0 && jumlah > 0f && satuanBeli.isNotBlank()) {
                        val bahanEntity = BahanEntity(
                            nama = namaBahan,
                            harga = harga,
                            jumlah = jumlah,
                            satuan = satuanBeli
                        )

                        scope.launch(Dispatchers.IO) {
                            DatabaseProvider.db.bahanDao().insert(bahanEntity)
                            withContext(Dispatchers.Main) {
                                viewModel.loadData()
                            }
                        }

                        // reset form
                        namaBahan = ""
                        hargaBeli = ""
                        jumlahBeli = ""
                        satuanBeli = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Simpan Bahan")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Bagian daftar bahan (LazyColumn, tidak nested scroll)
        Text("Daftar Bahan:", style = MaterialTheme.typography.titleMedium)

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(top = 8.dp)
        ) {
            items(bahanList) { bahan ->
                Text("- ${bahan.nama} : Rp${bahan.harga} per ${bahan.jumlah} ${bahan.satuan}")
            }
        }
    }
}
