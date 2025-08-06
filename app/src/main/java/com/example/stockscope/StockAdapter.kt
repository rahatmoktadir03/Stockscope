package com.example.stockscope

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

class StockAdapter : RecyclerView.Adapter<StockAdapter.ViewHolder>(), Filterable {
    private var stocksFull = mutableListOf<StockData>()
    private var stocksFiltered = mutableListOf<StockData>()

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

    @SuppressLint("ResourceType")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stock = stocksFiltered[position]

        holder.ticker.text = stock.symbol
        holder.company.text = stock.name
        holder.close.text = "$${stock.price}"

        try {
            val changeValue = stock.change.toDouble()
            holder.change.text = String.format("%.2f%%", changeValue)

            if (changeValue >= 0) {
                holder.change.setTextColor(holder.itemView.context.getColor(R.color.positiveGreen))
            } else {
                holder.change.setTextColor(holder.itemView.context.getColor(R.color.negativeRed))
            }
        } catch (e: NumberFormatException) {
            holder.change.text = stock.change
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun update(newStocks: List<StockData>) {
        stocksFull.clear()
        stocksFull.addAll(newStocks)
        stocksFiltered.clear()
        stocksFiltered.addAll(newStocks)
        notifyDataSetChanged()
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charString = constraint?.toString()?.lowercase(Locale.getDefault()) ?: ""
                val filteredList = if (charString.isEmpty()) {
                    stocksFull
                } else {
                    stocksFull.filter { stock ->
                        stock.symbol.lowercase(Locale.getDefault()).contains(charString) ||
                                stock.name.lowercase(Locale.getDefault()).contains(charString)
                    }.toMutableList()
                }
                val filterResults = FilterResults()
                filterResults.values = filteredList
                return filterResults
            }

            @SuppressLint("NotifyDataSetChanged")
            @Suppress("UNCHECKED_CAST")
            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                stocksFiltered = results?.values as? MutableList<StockData> ?: mutableListOf()
                notifyDataSetChanged()
            }
        }
    }
}
