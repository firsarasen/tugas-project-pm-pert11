package com.example.tugas_pert_11.util

fun formatRupiah(amount: Int): String {
    return "Rp %,d".format(amount).replace(',', '.')
}