package com.example.ofek_lamay_store

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import android.content.Intent
class CheckoutActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        val recycler = findViewById<RecyclerView>(R.id.recyclerCart)
        val tvTotal = findViewById<TextView>(R.id.tvTotal)
        val btnBack = findViewById<Button>(R.id.btnBack)
        val btnConfirm = findViewById<Button>(R.id.btnConfirmPurchase)

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = CartAdapter(Cart.all())

        val total = Cart.total()
        tvTotal.text = getString(R.string.total_format, total)

        btnBack.setOnClickListener { finish() }

        btnConfirm.setOnClickListener {
            val itemCount = Cart.all().size
            if (itemCount == 0) {
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.nothing_to_confirm_title))
                    .setMessage(getString(R.string.empty_cart_message))
                    .setPositiveButton(getString(R.string.confirm), null)
                    .show()
                return@setOnClickListener
            }

            val itemCountText = resources.getQuantityString(
                R.plurals.items_count,
                itemCount,
                itemCount
            )

            val totalNow = Cart.total()
            val message = getString(R.string.purchase_confirm_message, itemCountText, totalNow)

            AlertDialog.Builder(this)
                .setTitle(getString(R.string.confirm_purchase))
                .setMessage(message)
                .setNegativeButton(getString(R.string.cancel), null)
                .setPositiveButton(getString(R.string.confirm)) { dialog, _ ->
                    Cart.clear()
                    val data = Intent().putExtra("purchase_confirmed", true)
                    setResult(RESULT_OK, data)
                    recycler.adapter = CartAdapter(Cart.all())
                    tvTotal.text = getString(R.string.total_0_00)
                    dialog.dismiss()
                    finish()
                }
                .show()
        }
    }
}