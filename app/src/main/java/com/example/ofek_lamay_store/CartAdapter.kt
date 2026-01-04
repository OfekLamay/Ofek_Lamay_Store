package com.example.ofek_lamay_store

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class CartAdapter(private val items: List<Product>) : RecyclerView.Adapter<CartAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.itemImage)
        val title: TextView = itemView.findViewById(R.id.itemTitle)
        val price: TextView = itemView.findViewById(R.id.itemPrice)
        val size: TextView = itemView.findViewById(R.id.itemSize)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_cart_product, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.img.setImageResource(p.imageRes)
        holder.title.text = p.title
        holder.price.text = String.format(Locale.US, "$%.2f", p.price)
        holder.size.text = holder.itemView.context.getString(R.string.size_format, p.size)
    }

    override fun getItemCount(): Int = items.size
}