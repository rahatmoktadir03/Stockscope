package com.example.stockscope

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView

class StockAdapter: RecyclerView.Adapter<StockAdapter.ViewHolder>(), Filterable {
    private val stocks = mutableListOf<StockData>()
    private val stocksFiltered = mutableListOf<StockData>()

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

    override fun getItemCount() = stocksFiltered.size

    // Your styling improvements + proper formatting
    @SuppressLint("ResourceType")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stock = stocksFiltered[position]

        holder.ticker.text = stock.symbol
        holder.company.text = stock.name

        // Fix price formatting - always 2 decimal places
        val price = stock.price.toDoubleOrNull() ?: 0.0
        holder.close.text = "$${String.format("%.2f", price)}"

        // Fix change formatting with proper +/- signs and color coding
        val changeValue = stock.change.toDoubleOrNull() ?: 0.0
        val changeText = if (changeValue >= 0) {
            "+${String.format("%.2f", changeValue)}%"
        } else {
            "${String.format("%.2f", changeValue)}%"
        }
        holder.change.text = changeText

        // Add color coding for gains/losses
        val colorRes = if (changeValue >= 0) {
            R.color.positiveGreen
        } else {
            R.color.negativeRed
        }
        holder.change.setTextColor(ContextCompat.getColor(holder.itemView.context, colorRes))
    }

    fun update(newStocks: List<StockData>) {
        stocks.clear()
        stocks.addAll(newStocks)
        stocksFiltered.clear()
        stocksFiltered.addAll(newStocks)
        notifyDataSetChanged()
    }

    // Search filter functionality (teammate's addition)
    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val filteredList = mutableListOf<StockData>()

                if (constraint.isNullOrEmpty()) {
                    filteredList.addAll(stocks)
                } else {
                    val filterPattern = constraint.toString().lowercase().trim()
                    for (stock in stocks) {
                        if (stock.symbol.lowercase().contains(filterPattern) ||
                            stock.name.lowercase().contains(filterPattern)) {
                            filteredList.add(stock)
                        }
                    }
                }

                val results = FilterResults()
                results.values = filteredList
                return results
            }

            @SuppressLint("NotifyDataSetChanged")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                stocksFiltered.clear()
                if (results?.values != null) {
                    @Suppress("UNCHECKED_CAST")
                    stocksFiltered.addAll(results.values as List<StockData>)
                }
                notifyDataSetChanged()
            }
        }
    }
}
