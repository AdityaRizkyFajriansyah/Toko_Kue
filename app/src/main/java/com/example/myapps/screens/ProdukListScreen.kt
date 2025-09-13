package com.example.myapps.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import com.example.myapps.data.database.DatabaseProvider
import com.example.myapps.data.entity.ProdukEntity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProdukListScreen(
    onBack: () -> Unit
){
    BackHandler { onBack() }

    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(true)}
    var products by remember { mutableStateOf(emptyList<ProdukEntity>())}
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var toDelete by remember { mutableStateOf<ProdukEntity?>(null)}

    fun rupiah(x: Int): String =
        NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(x).replace(",00","")

    suspend fun load(){
        isLoading = true
        errorMsg = null
        try {
            val data = withContext(Dispatchers.IO){
                // asumsi: produkdao punya getAll() : List<ProdukEntity>
                DatabaseProvider.db.produkDao().getAll()
            }
            products = data
        } catch (t: Throwable){
            errorMsg = t.message ?: "Gagal memuat data"
        } finally {
            isLoading = false
        }
    }

    // pertama kali masuk, load data
    LaunchedEffect(Unit) { load() }

    if (toDelete != null){
        AlertDialog(
            onDismissRequest = { toDelete = null},
            confirmButton = {
                TextButton(onClick = {
                    scope.launch{
                        withContext(Dispatchers.IO) {
                            DatabaseProvider.db.produkDao().deleteById(toDelete!!.id)
                        }
                        load()
                    }
                    toDelete = null
                }){
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = {toDelete = null}) {
                    Text("Batal")
                }
            },
            title = { Text("Hapus Produk")},
            text = {Text ("Apakah anda yakin ingin menghapus produk ini?")}
        )
    }

    Scaffold (
        topBar = {
            TopAppBar(
                title = { Text("Daftar Produk")},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "kembali")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { scope.launch { load() } },
                        enabled = !isLoading
                    ) {
                        Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        }
    ) { inner ->
        Box(
            modifier = Modifier
                .padding(inner)
                .fillMaxSize()
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                }
                errorMsg != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Terjadi kesalahan:\n${errorMsg}", color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { scope.launch { load() } }){
                            Text("Coba Lagi")
                        }
                    }
                }

                products.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment =  Alignment.CenterHorizontally
                    ){
                        Text("Belum ada produk tersimpan")
                        Spacer(Modifier.height(8.dp))
                        Text("Tambahkan produk dari halaman Input Produk.")
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ){
                        items(
                            items = products,
                            key = { it.id }
                        ){ p ->
                            ProdukItemCard(
                                produk = p,
                                rupiah = ::rupiah,
                                onDelete = {
                                    scope.launch {
                                        withContext(Dispatchers.IO){
                                            DatabaseProvider.db.produkDao().deleteById(p.id)
                                        }
                                        load()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProdukItemCard(
    produk: ProdukEntity,
    rupiah: (Int) -> String,
    onDelete: () -> Unit
){
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                produk.nama,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text("Jumlah jadi: ${produk.jumlahJadi} pcs")
            Text("Harga jual/pcs: ${rupiah(produk.hargaJualPerPcs)}")
            Text("Total modal: ${rupiah(produk.totalModal)}")
            Text("Total laba: ${rupiah(produk.totalLaba)}")

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(onClick = onDelete){
                    Text("Hapus")
                }
            }
        }
    }
}