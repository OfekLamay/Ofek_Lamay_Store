package com.example.ofek_lamay_store

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class ProductAdapter(
    private var items: List<Product>,
    private val buildColorsText: (List<String>) -> String,
    private val onItemClick: (ImageView, Product) -> Unit,
    private val onItemLongClick: (ImageView, Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.VH>() {

    private val selectedIds = mutableSetOf<String>()

    class VH(parent: ViewGroup) : RecyclerView.ViewHolder(
        LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
    ) {
        val img: ImageView = itemView.findViewById(R.id.imgProduct)
        val title: TextView = itemView.findViewById(R.id.tvTitle)
        val price: TextView = itemView.findViewById(R.id.tvPrice)
        val size: TextView = itemView.findViewById(R.id.tvSize)
        val colors: TextView = itemView.findViewById(R.id.tvColors)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH = VH(parent)

    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.img.setImageResource(p.imageRes)
        holder.title.text = p.title
        holder.price.text = String.format(Locale.US, "$%.2f", p.price)
        holder.size.text = holder.itemView.context.getString(R.string.size_format, p.size)
        holder.colors.text = buildColorsText(p.colors)

        holder.img.isSelected = selectedIds.contains(p.id)

        holder.img.setOnClickListener { onItemClick(holder.img, p) }
        holder.img.setOnLongClickListener { onItemLongClick(holder.img, p); true }
    }

    override fun getItemCount(): Int = items.size

    fun updateData(newItems: List<Product>) {
        val diff = DiffUtil.calculateDiff(object : DiffUtil.Callback() {
            override fun getOldListSize() = items.size
            override fun getNewListSize() = newItems.size
            override fun areItemsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                return items[oldItemPosition].id == newItems[newItemPosition].id
            }
            override fun areContentsTheSame(oldItemPosition: Int, newItemPosition: Int): Boolean {
                val old = items[oldItemPosition]
                val new = newItems[newItemPosition]
                return old.title == new.title &&
                        old.price == new.price &&
                        old.size == new.size &&
                        old.imageRes == new.imageRes &&
                        old.colors == new.colors
            }
        })
        items = newItems
        diff.dispatchUpdatesTo(this)
    }

    fun select(id: String) {
        if (selectedIds.add(id)) {
            notifyChangedById(id)
        }
    }

    fun unselect(id: String) {
        if (selectedIds.remove(id)) {
            notifyChangedById(id)
        }
    }

    fun isSelected(id: String): Boolean = selectedIds.contains(id)

    fun clearSelection() {
        if (selectedIds.isEmpty()) return
        val changed = selectedIds.toList()
        selectedIds.clear()
        changed.forEach { notifyChangedById(it) }
    }

    private fun notifyChangedById(id: String) {
        val index = items.indexOfFirst { it.id == id }
        if (index != -1) notifyItemChanged(index)
    }
}