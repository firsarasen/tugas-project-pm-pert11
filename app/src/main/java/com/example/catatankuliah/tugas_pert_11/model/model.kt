package com.example.tugas_pert_11.model

data class Customer(
    val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String
)

data class Product(
    val id: Long = 0,
    val name: String,
    val category: String,
    val price: Int,
    val stock: Int,
    val isPreorder: Boolean
)

data class OrderSummary(
    val id: Long,
    val customerName: String,
    val orderDate: String,
    val status: String,
    val totalAmount: Int,
    val itemsText: String
)