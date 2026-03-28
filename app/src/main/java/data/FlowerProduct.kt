package com.example.flowershop.data

data class FlowerProduct(
    val productId: String = "",
    val name: String = "",
    val description: String = "",
    val price: Int = 0,
    val priceText: String = "",
    val stock: Int = 0
)