package com.example.tugas_pert_11.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.tugas_pert_11.data.DatabaseHelper
import com.example.tugas_pert_11.model.Customer
import com.example.tugas_pert_11.model.Product
import com.example.tugas_pert_11.util.formatRupiah

@Composable
fun OrderScreen(db: DatabaseHelper) {
    val context = LocalContext.current
    var orders by remember { mutableStateOf(db.getAllOrders()) }
    var customers by remember { mutableStateOf(db.getAllCustomers()) }
    var products by remember { mutableStateOf(db.getAllProducts()) }
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        if (orders.isEmpty()) {
            Text(
                text = "Belum ada pesanan. Tekan + untuk membuat pesanan.",
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(orders, key = { it.id }) { o ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("#${o.id} - ${o.customerName}", fontWeight = FontWeight.Bold)
                                Text(o.status, style = MaterialTheme.typography.labelMedium)
                            }
                            Text(o.itemsText)
                            Text(
                                "Total: ${formatRupiah(o.totalAmount)}",
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(o.orderDate, style = MaterialTheme.typography.bodySmall)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (o.status != "Selesai") {
                                    OutlinedButton(
                                        onClick = {
                                            db.updateOrderStatus(o.id, "Selesai")
                                            orders = db.getAllOrders()
                                        }
                                    ) {
                                        Text("Tandai Selesai")
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        db.deleteOrder(o.id)
                                        orders = db.getAllOrders()
                                    }
                                ) {
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                customers = db.getAllCustomers()
                products = db.getAllProducts()
                if (customers.isEmpty() || products.isEmpty()) {
                    Toast.makeText(
                        context,
                        "Tambahkan minimal 1 pelanggan dan 1 produk dulu",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    showDialog = true
                }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Buat Pesanan")
        }
    }

    if (showDialog) {
        AddOrderDialog(
            customers = customers,
            products = products,
            onDismiss = { showDialog = false },
            onSave = { custId, prod, qty ->
                db.createOrder(custId, prod, qty)
                orders = db.getAllOrders()
                showDialog = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddOrderDialog(
    customers: List<Customer>,
    products: List<Product>,
    onDismiss: () -> Unit,
    onSave: (Long, Product, Int) -> Unit
) {
    var selectedCust by remember { mutableStateOf(customers.first()) }
    var selectedProd by remember { mutableStateOf(products.first()) }
    var qtyText by remember { mutableStateOf("1") }
    var custExpanded by remember { mutableStateOf(false) }
    var prodExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Pesanan / PO") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = custExpanded,
                    onExpandedChange = { custExpanded = !custExpanded }
                ) {
                    OutlinedTextField(
                        value = selectedCust.name,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Pelanggan") },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = custExpanded,
                        onDismissRequest = { custExpanded = false }
                    ) {
                        customers.forEach { c ->
                            DropdownMenuItem(
                                text = { Text(c.name) },
                                onClick = {
                                    selectedCust = c
                                    custExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = prodExpanded,
                    onExpandedChange = { prodExpanded = !prodExpanded }
                ) {
                    OutlinedTextField(
                        value = "${selectedProd.name} (${formatRupiah(selectedProd.price)})",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Produk") },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = prodExpanded,
                        onDismissRequest = { prodExpanded = false }
                    ) {
                        products.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.name} - ${formatRupiah(p.price)}") },
                                onClick = {
                                    selectedProd = p
                                    prodExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.filter(Char::isDigit) },
                    label = { Text("Jumlah") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = qtyText.toIntOrNull() ?: 1
                    if (qty > 0) {
                        onSave(selectedCust.id, selectedProd, qty)
                    }
                }
            ) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}