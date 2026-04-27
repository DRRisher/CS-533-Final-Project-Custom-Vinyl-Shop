package com.example.customvinalsshop.view

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.customvinalsshop.R
import com.example.customvinalsshop.model.Vinyl
import com.example.customvinalsshop.viewmodel.ShopViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: ShopViewModel
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var vinylAdapter: VinylAdapter

    private var userEmail: String = ""
    private var isAdmin: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        userEmail = intent.getStringExtra("user_email") ?: ""
        isAdmin = intent.getBooleanExtra("is_admin", false)

        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application)).get(ShopViewModel::class.java)

        // --- Bind Views ---
        drawerLayout = findViewById(R.id.drawerLayout)
        val menuFab = findViewById<FloatingActionButton>(R.id.menuFab)
        val addVinylFab = findViewById<FloatingActionButton>(R.id.addVinylFab)
        val userEmailText = findViewById<TextView>(R.id.userEmailTextView)
        val vinylRecycler = findViewById<RecyclerView>(R.id.vinylRecyclerView)
        val noVinylsText = findViewById<TextView>(R.id.noVinylsText)

        userEmailText.text = if (isAdmin) "Super Admin" else userEmail

        if (isAdmin) {
            addVinylFab.visibility = View.VISIBLE
            findViewById<TextView>(R.id.navCart).visibility = View.GONE
        }

        // --- Adapters ---
        vinylAdapter = VinylAdapter(emptyList()) { vinyl ->
            if (!isAdmin) {
                showAddToCartDialog(vinyl)
            }
        }

        vinylRecycler.layoutManager = LinearLayoutManager(this)
        vinylRecycler.adapter = vinylAdapter
        vinylRecycler.isNestedScrollingEnabled = false

        // --- Observe LiveData ---
        viewModel.vinyls.observe(this, Observer { vinyls ->
            vinylAdapter.updateData(vinyls)
            noVinylsText.visibility = if (vinyls.isEmpty()) View.VISIBLE else View.GONE
        })

        // --- FABs ---
        menuFab.setOnClickListener { drawerLayout.openDrawer(Gravity.END) }
        
        addVinylFab.setOnClickListener {
            showAddVinylDialog()
        }

        // --- Drawer nav items ---
        findViewById<TextView>(R.id.navCart).setOnClickListener {
            drawerLayout.closeDrawers()
            showCartDialog()
        }
        
        findViewById<TextView>(R.id.navLogout).setOnClickListener {
            drawerLayout.closeDrawers()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        viewModel.loadVinyls()
        if (!isAdmin) {
            viewModel.loadCartItems(userEmail)
        }
    }

    private fun showAddToCartDialog(vinyl: Vinyl) {
        AlertDialog.Builder(this)
            .setTitle("Add to Cart")
            .setMessage("Do you want to add '${vinyl.title}' to your cart?")
            .setPositiveButton("Add") { _, _ ->
                viewModel.addToCart(userEmail, vinyl.id)
                Toast.makeText(this, "Added to cart!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAddVinylDialog() {
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(60, 30, 60, 0)

        val titleInput = EditText(this)
        titleInput.hint = "Title (e.g. Abbey Road)"
        
        val artistInput = EditText(this)
        artistInput.hint = "Artist (e.g. The Beatles)"
        
        val priceInput = EditText(this)
        priceInput.hint = "Price (e.g. 19.99)"
        priceInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

        container.addView(titleInput)
        container.addView(artistInput)
        container.addView(priceInput)

        AlertDialog.Builder(this)
            .setTitle("Add New Vinyl")
            .setView(container)
            .setPositiveButton("Add") { _, _ ->
                val title = titleInput.text.toString()
                val artist = artistInput.text.toString()
                val price = priceInput.text.toString().toDoubleOrNull()
                
                if (title.isNotEmpty() && artist.isNotEmpty() && price != null) {
                    viewModel.addVinyl(title, artist, price)
                    Toast.makeText(this, "Vinyl added successfully!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Please fill out all fields correctly.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showCartDialog() {
        val cartItems = viewModel.cartItems.value ?: emptyList()
        val allVinyls = viewModel.vinyls.value ?: emptyList()

        if (cartItems.isEmpty()) {
            Toast.makeText(this, "Your cart is empty.", Toast.LENGTH_SHORT).show()
            return
        }

        val vinylsMap = allVinyls.associateBy { it.id }
        
        val container = LinearLayout(this)
        container.orientation = LinearLayout.VERTICAL
        container.setPadding(30, 30, 30, 30)

        val recyclerView = RecyclerView(this)
        recyclerView.layoutManager = LinearLayoutManager(this)
        val adapter = CartAdapter(cartItems, vinylsMap)
        recyclerView.adapter = adapter
        
        // Calculate Total
        val totalAmount = cartItems.sumOf { item ->
            val vPrice = vinylsMap[item.vinylId]?.price ?: 0.0
            vPrice * item.quantity
        }
        
        val totalText = TextView(this)
        totalText.text = "Total: $${String.format("%.2f", totalAmount)}"
        totalText.textSize = 20f
        totalText.setPadding(0, 30, 0, 0)
        totalText.gravity = Gravity.END
        
        container.addView(recyclerView)
        container.addView(totalText)

        AlertDialog.Builder(this)
            .setTitle("My Cart")
            .setView(container)
            .setPositiveButton("Checkout") { _, _ ->
                viewModel.checkout(userEmail)
                Toast.makeText(this, "Checkout complete! Thank you.", Toast.LENGTH_LONG).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}