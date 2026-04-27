package com.example.customvinalsshop.view

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.customvinalsshop.R
import com.example.customvinalsshop.model.CartItem
import com.example.customvinalsshop.model.Vinyl

class CartAdapter(
    private var cartItems: List<CartItem>,
    private var vinylsMap: Map<Int, Vinyl>
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    class CartViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.cartItemTitle)
        val quantity: TextView = view.findViewById(R.id.cartItemQuantity)
        val price: TextView = view.findViewById(R.id.cartItemPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val item = cartItems[position]
        val vinyl = vinylsMap[item.vinylId]
        
        if (vinyl != null) {
            holder.title.text = vinyl.title
            holder.quantity.text = "x${item.quantity}"
            holder.price.text = "$${String.format("%.2f", vinyl.price * item.quantity)}"
        } else {
            holder.title.text = "Unknown Vinyl"
            holder.quantity.text = "x${item.quantity}"
            holder.price.text = "$0.00"
        }
    }

    override fun getItemCount() = cartItems.size

    fun updateData(newItems: List<CartItem>, newVinylsMap: Map<Int, Vinyl>) {
        this.cartItems = newItems
        this.vinylsMap = newVinylsMap
        notifyDataSetChanged()
    }
}
