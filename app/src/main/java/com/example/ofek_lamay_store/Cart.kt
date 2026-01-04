package com.example.ofek_lamay_store

object Cart {
    private val items = mutableListOf<Product>()

    fun add(product: Product) {
        items.add(product)
    }

    fun remove(product: Product) {
        items.remove(product)
    }

    fun contains(product: Product): Boolean = items.contains(product)

    fun all(): List<Product> = items.toList()

    fun total(): Double = items.sumOf { it.price }

    fun clear() {
        items.clear()
    }
}