package com.example.myapps.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.myapps.data.database.DatabaseProvider
import com.example.myapps.data.entity.ProdukEntity
import com.example.myapps.models.BahanDipakai
import com.example.myapps.viewmodel.BahanViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.room.withTransaction
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

@Composable
fun InputProdukScreen(
    onBack: () -> Unit
) {
    val viewModel: BahanViewModel = viewModel()
    val bahanDb by viewModel.bahanList.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadData() }

    // hanya tampilkan bahan dengan stok > 0
    val bahanList = remember(bahanDb) { bahanDb.filter { it.jumlah > 0f } }

    var namaProduk by remember { mutableStateOf("") }
    var jumlahJadi by remember { mutableStateOf("") }
    var hargaJualPerPcs by remember { mutableStateOf("") }

    val bahanDigunakan = remember { mutableStateListOf<BahanDipakai>() }
    val takaranMap = remember { mutableStateMapOf<String, String>() }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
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

        Text("Input Produk Jadi", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = namaProduk,
            onValueChange = { namaProduk = it },
            label = { Text("Nama Produk") },
            modifier = Modifier.fillMaxWidth(),
            colors = defaultTextField
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = jumlahJadi,
            onValueChange = { jumlahJadi = it },
            label = { Text("Jumlah Jadi (pcs)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = defaultTextField
        )
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = hargaJualPerPcs,
            onValueChange = { hargaJualPerPcs = it },
            label = { Text("Harga Jual per Pcs") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = defaultTextField
        )

        Spacer(Modifier.height(16.dp))

        Text("Bahan Digunakan:", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        // Daftar bahan: input di samping + tombol kecil
        // sesudah
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            bahanList.forEach { bahan ->
                val takaran = takaranMap[bahan.nama] ?: ""
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${bahan.nama} (${bahan.jumlah} ${bahan.satuan}, Rp${bahan.harga})",
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = takaran,
                        onValueChange = { takaranMap[bahan.nama] = it },
                        label = { Text("Pakainya?") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.width(110.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        val pakai = takaran.toFloatOrNull() ?: 0f
                        if (pakai > 0f) {
                            val hargaPakai = ((pakai / bahan.jumlah) * bahan.harga).toInt()
                            bahanDigunakan.add(
                                BahanDipakai(
                                    namaBahan = bahan.nama,
                                    takaranDigunakan = pakai,
                                    satuan = bahan.satuan,
                                    hargaPakai = hargaPakai
                                )
                            )
                            takaranMap[bahan.nama] = ""
                        }
                    }) { Text("Tambah") }
                }
            }
        }


        // Ringkasan
        val totalModal = bahanDigunakan.sumOf { it.hargaPakai }
        val jualPerPcs = hargaJualPerPcs.toIntOrNull() ?: 0
        val totalJadi = jumlahJadi.toIntOrNull() ?: 0
        val totalOmset = jualPerPcs * totalJadi
        val labaPerPcs = jualPerPcs - (if (totalJadi > 0) totalModal / totalJadi else 0)
        val totalLaba = totalOmset - totalModal

        Spacer(Modifier.height(8.dp))
        Text("Total Modal: Rp$totalModal")
        Text("Laba per pcs: Rp$labaPerPcs")
        Text("Total Laba: Rp$totalLaba")
        Spacer(Modifier.height(24.dp))

        // Tombol fixed di bawah
        Button(
            modifier = Modifier
                .fillMaxWidth(),
            onClick = {
                scope.launch(Dispatchers.IO) {
                    // Transaksi suspend → aman panggil suspend DAO di dalamnya
                    DatabaseProvider.db.withTransaction {
                        val bahanDao = DatabaseProvider.db.bahanDao()

                        // Kurangi stok; jika sisa <= 0 → hapus
                        bahanDigunakan.forEach { b ->
                            val asli = bahanDao.getByName(b.namaBahan)
                            if (asli != null) {
                                val sisa = asli.jumlah - b.takaranDigunakan
                                if (sisa > 0f) {
                                    bahanDao.update(asli.copy(jumlah = sisa))
                                } else {
                                    bahanDao.delete(asli)
                                }
                            }
                        }

                        // Simpan batch produk (opsional, bagus untuk rekap)
                        if (namaProduk.isNotBlank() && totalJadi > 0 && jualPerPcs > 0) {
                            DatabaseProvider.db.produkDao().insert(
                                ProdukEntity(
                                    nama = namaProduk,
                                    jumlahJadi = totalJadi,
                                    hargaJualPerPcs = jualPerPcs,
                                    totalModal = totalModal,
                                    totalLaba = totalLaba
                                )
                            )
                        }
                    }

                    withContext(Dispatchers.Main) {
                        // Reset & refresh: bahan stok 0 akan hilang dari daftar
                        namaProduk = ""; jumlahJadi = ""; hargaJualPerPcs = ""
                        bahanDigunakan.clear()
                        viewModel.loadData()
                        // onBack() // aktifkan kalau ingin kembali ke Home setelah simpan
                    }
                }
            }
        ) {
            Text("Simpan Produk & Kurangi Bahan")
        }
    }
}
