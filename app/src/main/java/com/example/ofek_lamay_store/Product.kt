package com.example.ofek_lamay_store

import androidx.annotation.DrawableRes

data class Product(
    val id: String,
    val title: String,
    val price: Double,
    val size: String,
    @param:DrawableRes val imageRes: Int,
    val colors: List<String> = emptyList()
)