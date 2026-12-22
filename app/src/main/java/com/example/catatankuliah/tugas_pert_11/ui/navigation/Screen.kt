package com.example.tugas_pert_11.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object Products : Screen("products", "Produk", Icons.Default.List)
    data object Customers : Screen("customers", "Pelanggan", Icons.Default.Person)
    data object Orders : Screen("orders", "Pesanan", Icons.Default.ShoppingCart)

    companion object {
        val items: List<Screen>
            get() = listOf(Products, Customers, Orders)
    }
}