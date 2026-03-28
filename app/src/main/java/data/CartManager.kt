package com.example.flowershop.data

object CartManager {
    val items = mutableListOf<FlowerItem>()

    fun addItem(item: FlowerItem) {
        val existingItem = items.find { it.productId == item.productId }

        if (existingItem != null) {
            existingItem.quantity += 1
        } else {
            items.add(item)
        }
    }

    fun increaseItem(productId: String) {
        val item = items.find { it.productId == productId }
        if (item != null) {
            item.quantity += 1
        }
    }

    fun decreaseItem(productId: String) {
        val item = items.find { it.productId == productId }
        if (item != null) {
            item.quantity -= 1
            if (item.quantity <= 0) {
                items.remove(item)
            }
        }
    }

    fun clearCart() {
        items.clear()
    }

    fun getTotalPrice(): Int {
        var total = 0
        for (item in items) {
            total += item.price * item.quantity
        }
        return total
    }
}