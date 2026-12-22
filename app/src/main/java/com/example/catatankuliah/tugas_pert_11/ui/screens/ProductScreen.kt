package com.example.tugas_pert_11.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tugas_pert_11.data.DatabaseHelper
import com.example.tugas_pert_11.model.Product
import com.example.tugas_pert_11.util.formatRupiah

@Composable
fun ProductScreen(db: DatabaseHelper) {
    val context = LocalContext.current
    var products by remember { mutableStateOf(db.getAllProducts()) }
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (products.isEmpty()) {
            Text(
                text = "Belum ada produk.",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products, key = { it.id }) { p ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.name, fontWeight = FontWeight.Bold)
                                Text("${p.category} • ${formatRupiah(p.price)}")
                                Text(
                                    if (p.isPreorder) "Status: Pre-Order" else "Stok: ${p.stock}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(
                                onClick = {
                                    val deleted = db.deleteProduct(p.id)
                                    if (!deleted) {
                                        Toast.makeText(
                                            context,
                                            "Tidak bisa dihapus: produk ada di pesanan",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                    products = db.getAllProducts()
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Hapus")
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah Produk")
        }
    }

    if (showDialog) {
        AddProductDialog(
            onDismiss = { showDialog = false },
            onSave = { product ->
                db.insertProduct(product)
                products = db.getAllProducts()
                showDialog = false
            }
        )
    }
}

@Composable
private fun AddProductDialog(onDismiss: () -> Unit, onSave: (Product) -> Unit) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tas") }
    var price by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("0") }
    var isPreorder by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Produk") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Produk") }
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Kategori") }
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter(Char::isDigit) },
                    label = { Text("Harga (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (!isPreorder) {
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it.filter(Char::isDigit) },
                        label = { Text("Stok") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPreorder, onCheckedChange = { isPreorder = it })
                    Text("Sistem Pre-Order")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pVal = price.toIntOrNull() ?: 0
                    if (name.isNotBlank() && pVal > 0) {
                        onSave(
                            Product(
                                name = name.trim(),
                                category = category.trim().ifEmpty { "Umum" },
                                price = pVal,
                                stock = if (isPreorder) 0 else (stock.toIntOrNull() ?: 0),
                                isPreorder = isPreorder
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}