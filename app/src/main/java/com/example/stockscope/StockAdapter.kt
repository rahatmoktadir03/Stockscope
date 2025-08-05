package com.example.stockscope

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class StockAdapter: RecyclerView.Adapter<StockAdapter.ViewHolder>() {
    private val stocks = mutableListOf<StockData>()

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ticker: TextView = itemView.findViewById(R.id.stock_ticker)
        val company: TextView = itemView.findViewById(R.id.company_name)
        val close: TextView = itemView.findViewById(R.id.stock_price)
        val change: TextView = itemView.findViewById(R.id.stock_change)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.list_item_stock, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = stocks.size

    //Updating the information for data class
    @SuppressLint("ResourceType")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stock = stocks[position]

        holder.ticker.text = stock.symbol
        holder.company.text = stock.name
        holder.close.text = "$${stock.price}"
        holder.change.text = "${stock.change}%"
    }

    fun update(newStocks: List<StockData>) {
        stocks.clear()
        stocks.addAll(newStocks)
        notifyDataSetChanged()
    }

}
