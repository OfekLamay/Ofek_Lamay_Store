package com.example.ofek_lamay_store

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    lateinit var recycler: RecyclerView
    lateinit var adapter: ProductAdapter

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    lateinit var switchNike: Switch
    lateinit var spinnerSort: Spinner
    lateinit var seekMaxPrice: SeekBar
    lateinit var tvMaxPriceValue: TextView

    val allProducts = mutableListOf<Product>()
    var filteredProducts = mutableListOf<Product>()

    val checkoutLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val confirmed = result.resultCode == RESULT_OK &&
                (result.data?.getBooleanExtra("purchase_confirmed", false) == true)
        if (confirmed) {
            adapter.clearSelection()
            updateCheckoutButton()
        }
    }

    fun buildColorsText(colors: List<String>): String {
        val localized = colors.map { key ->
            when (key.lowercase()) {
                "red" -> getString(R.string.color_red)
                "blue" -> getString(R.string.color_blue)
                "green" -> getString(R.string.color_green)
                "black" -> getString(R.string.color_black)
                "white" -> getString(R.string.color_white)
                "grey" -> getString(R.string.color_grey)
                else -> key
            }
        }
        return getString(R.string.colors_format, localized.joinToString(", "))
    }

    fun playSelectAnim(img: ImageView) {
        val sX = ObjectAnimator.ofFloat(img, "scaleX", 1f, 0.9f, 1f).setDuration(180)
        val sY = ObjectAnimator.ofFloat(img, "scaleY", 1f, 0.9f, 1f).setDuration(180)
        val a = ObjectAnimator.ofFloat(img, "alpha", 1f, 0.85f, 1f).setDuration(180)
        AnimatorSet().apply { playTogether(sX, sY, a); start() }
    }

    fun showUnselectDialog(product: Product) {
        val view = layoutInflater.inflate(R.layout.dialog_unselect, null)
        val img = view.findViewById<ImageView>(R.id.dialogProductImage)
        val title = view.findViewById<TextView>(R.id.dialogProductTitle)
        val msg = view.findViewById<TextView>(R.id.dialogMessage)
        val btnKeep = view.findViewById<Button>(R.id.btnKeep)
        val btnRemove = view.findViewById<Button>(R.id.btnRemove)

        img.setImageResource(product.imageRes)
        title.text = product.title
        msg.text = getString(R.string.dialog_remove_message, product.title)

        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_remove_title))
            .setView(view)
            .setCancelable(true)
            .create()

        btnKeep.setOnClickListener { dialog.dismiss() }
        btnRemove.setOnClickListener {
            adapter.unselect(product.id)
            Cart.remove(product)
            updateCheckoutButton()
            dialog.dismiss()
        }

        dialog.show()
    }

    fun updateCheckoutButton() {
        val btn = findViewById<Button>(R.id.btnCheckout)
        val count = Cart.all().size
        btn.text = if (count == 0) getString(R.string.checkout)
        else "${getString(R.string.checkout)} ($count)"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        initViews()
        initData()
        initRecycler()
        initFilters()
        initLogoAnimation()
        initCheckoutButton()
    }

    fun initViews() {
        recycler = findViewById(R.id.recyclerProducts)
        switchNike = findViewById(R.id.switchNike)
        spinnerSort = findViewById(R.id.spinnerSort)
        seekMaxPrice = findViewById(R.id.seekMaxPrice)
        tvMaxPriceValue = findViewById(R.id.tvMaxPriceValue)
    }

    fun initData() {
        allProducts.clear()
        allProducts += listOf(
            Product("p1",getString(R.string.air_jordan_1_mid_banned_2020),
                109.99, getString(R.string.sample_size),
                R.drawable.air_jordan_1_mid_metallic_red_product_removebg_preview,
                listOf("Red","Black","White")),
            Product("p2",getString(R.string.air_jordan_1_mid_white_black_royal),
                139.99,getString(R.string.sample_size),
                R.drawable.air_jordan_1_mid_white_black_royal_product_removebg_preview,
                listOf("Blue","Black","White")),
            Product("p3",getString(R.string.air_jordan_1_retro_high_og_dark_marina_blue),
                119.99,getString(R.string.sample_size),
                R.drawable.air_jordan_1_retro_high_og_dark_marina_blue_product_removebg_preview,
                listOf("Blue","Black","White")),
            Product("p4",getString(R.string.nike_air_force_1_ultra_flyknit_low_vapor_green),
                249.99,getString(R.string.sample_size),
                R.drawable.nike_air_force_1_ultra_flyknit_low_vapor_green_removebg_preview,
                listOf("Green","Black","White")),
            Product("p5",getString(R.string.nike_dunk_high_game_royal),
                199.99,getString(R.string.sample_size),
                R.drawable.nike_dunk_high_game_royal_product_removebg_preview,
                listOf("Black","White")),
            Product("p6",getString(R.string.new_balance_327_moonbeam_classic_burgundy),
                224.99,getString(R.string.sample_size3),
                R.drawable.new_balance_327_moonbeam_classic_burgundy_product_removebg_preview,
                listOf("Red","White")),
            Product("p7",getString(R.string.new_balance_550_white_green),
                149.99,getString(R.string.sample_size3),
                R.drawable.new_balance_550_white_green_product_removebg_preview,
                listOf("Green","White")),
            Product("p8",getString(R.string.adidas_samba_og_cloud_white_core_black),
                299.99,getString(R.string.sample_size2),
                R.drawable.adidas_samba_og_cloud_white_core_black_product_removebg_preview,
                listOf("Black","White")),
            Product("p9",getString(R.string.adidas_ultra_boost_10_dna_grey),
                399.99,getString(R.string.sample_size2),
                R.drawable.adidas_ultra_boost_10_dna_grey_product_removebg_preview,
                listOf("Grey","White"))
        )
        filteredProducts = allProducts.toMutableList()
    }

    fun initRecycler() {
        recycler = findViewById(R.id.recyclerProducts)
        recycler.layoutManager = LinearLayoutManager(this)

        adapter = ProductAdapter(
            items = filteredProducts,
            buildColorsText = ::buildColorsText,
            onItemClick = { imageView, product ->
                val wasSelected = adapter.isSelected(product.id)
                if (wasSelected) {
                    playSelectAnim(imageView)
                } else {
                    adapter.select(product.id)
                    Cart.add(product)
                    playSelectAnim(imageView)
                    updateCheckoutButton()
                }
            },
            onItemLongClick = { _, product ->
                if (adapter.isSelected(product.id)) showUnselectDialog(product)
            }
        )
        recycler.adapter = adapter
    }

    @SuppressLint("UseSwitchCompatOrMaterialCode")
    fun initFilters() {
        val sortOptions = listOf(
            getString(R.string.price_up),
            getString(R.string.price_down),
            getString(R.string.title)
        )
        spinnerSort.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, sortOptions)

        val initialPriceText = getString(R.string.max_price_label) + ": 500"
        tvMaxPriceValue.text = initialPriceText

        switchNike.setOnCheckedChangeListener { _, _ ->
            onNikeSwitchChanged()
        }
        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long
            ) {
                onSortSelected()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
        seekMaxPrice.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                onMaxPriceChanged()
            }
            override fun onStartTrackingTouch(sb: SeekBar?) {}
            override fun onStopTrackingTouch(sb: SeekBar?) {}
        })

        applyFilters()
    }

    fun applyFilters() {

        val nikeOnly = switchNike.isChecked
        val maxPrice = seekMaxPrice.progress.toDouble()
        val priceText = getString(R.string.max_price_label) + ": " + seekMaxPrice.progress
        tvMaxPriceValue.text = priceText

        filteredProducts = allProducts
            .filter { if (nikeOnly) it.title.contains(getString(R.string.nike), true) else true }
            .filter { it.price <= maxPrice }
            .toMutableList()

        when (spinnerSort.selectedItem as String) {
            getString(R.string.price_up) -> filteredProducts.sortBy { it.price }
            getString(R.string.price_down) -> filteredProducts.sortByDescending { it.price }
            getString(R.string.title) -> filteredProducts.sortBy { it.title.lowercase() }
        }

        adapter.updateData(filteredProducts)
    }

    fun onNikeSwitchChanged() {
        applyFilters()
    }

    fun onSortSelected() {
        applyFilters()
    }

    fun onMaxPriceChanged() {
        applyFilters()
    }

    fun initLogoAnimation() {
        val logo = findViewById<ImageButton>(R.id.logo)
        logo.setOnClickListener {
            recycler.smoothScrollToPosition(0)
            val rotate = ObjectAnimator.ofFloat(logo, "rotationX", 0f, 360f).setDuration(400)
            val alpha = ObjectAnimator.ofFloat(logo, "alpha", 1f, 0.5f, 1f).setDuration(800)
            AnimatorSet().apply { playSequentially(alpha, rotate); start() }
        }
    }

    fun initCheckoutButton() {
        updateCheckoutButton()
        findViewById<Button>(R.id.btnCheckout).setOnClickListener {
            if (Cart.all().isEmpty()) {
                Toast.makeText(this, getString(R.string.empty_cart), Toast.LENGTH_SHORT).show()
            } else {
                checkoutLauncher.launch(Intent(this, CheckoutActivity::class.java))
            }
        }
    }
}