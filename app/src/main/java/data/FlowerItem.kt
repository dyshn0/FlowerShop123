package com.example.flowershop.data

data class FlowerItem(
    val productId: String,
    val name: String,
    val price: Int,
    var quantity: Int = 1
)