package com.example.stockscope

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.stockscope.api.trending.StockApiTrending
import com.example.stockscope.api.trending.TrendingStock
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    // References to the UI elements for trending stocks
    private lateinit var trendingStock1Ticker: TextView
    private lateinit var trendingStock1CompanyName: TextView
    private lateinit var trendingStock1Price: TextView
    private lateinit var trendingStock1Change: TextView

    private lateinit var trendingStock2Ticker: TextView
    private lateinit var trendingStock2CompanyName: TextView
    private lateinit var trendingStock2Price: TextView
    private lateinit var trendingStock2Change: TextView

    private lateinit var trendingStock3Ticker: TextView
    private lateinit var trendingStock3CompanyName: TextView
    private lateinit var trendingStock3Price: TextView
    private lateinit var trendingStock3Change: TextView

    // Handler for scheduling periodic updates
    private val handler = Handler(Looper.getMainLooper())

    // Runnable that performs the stock data fetch
    private val updateStockRunnable = object : Runnable {
        override fun run() {
            fetchAndDisplayTrendingStocks()
            // Reschedule the runnable to run again after 30 seconds
            handler.postDelayed(this, 1 * 1000L) // 30 seconds in milliseconds
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize UI element references for trending stocks
        val trendingStock1Container = findViewById<ConstraintLayout>(R.id.trending_stock_1)
        trendingStock1Ticker = trendingStock1Container.findViewById(R.id.trending_stock_ticker)
        trendingStock1CompanyName = trendingStock1Container.findViewById(R.id.trending_company_name)
        trendingStock1Price = trendingStock1Container.findViewById(R.id.trending_stock_price)
        trendingStock1Change = trendingStock1Container.findViewById(R.id.trending_stock_change)

        val trendingStock2Container = findViewById<ConstraintLayout>(R.id.trending_stock_2)
        trendingStock2Ticker = trendingStock2Container.findViewById(R.id.trending_stock_ticker)
        trendingStock2CompanyName = trendingStock2Container.findViewById(R.id.trending_company_name)
        trendingStock2Price = trendingStock2Container.findViewById(R.id.trending_stock_price)
        trendingStock2Change = trendingStock2Container.findViewById(R.id.trending_stock_change)

        val trendingStock3Container = findViewById<ConstraintLayout>(R.id.trending_stock_3)
        trendingStock3Ticker = trendingStock3Container.findViewById(R.id.trending_stock_ticker)
        trendingStock3CompanyName = trendingStock3Container.findViewById(R.id.trending_company_name)
        trendingStock3Price = trendingStock3Container.findViewById(R.id.trending_stock_price)
        trendingStock3Change = trendingStock3Container.findViewById(R.id.trending_stock_change)
    }

    override fun onStart() {
        super.onStart()
        // Start the periodic updates when the activity becomes visible
        handler.post(updateStockRunnable) // Post immediately, then reschedule
    }

    override fun onStop() {
        super.onStop()
        // Stop the periodic updates when the activity is no longer visible
        handler.removeCallbacks(updateStockRunnable)
    }

    /**
     * Fetches real-time stock quotes for the specified trending stocks (NVIDIA, Apple, Tesla)
     * using the StockApiTrending and updates the UI.
     */
    private fun fetchAndDisplayTrendingStocks() {
        lifecycleScope.launch {
            val trendingStocks = StockApiTrending.getTrendingStocksData()

            if (trendingStocks.isNotEmpty()) {
                if (trendingStocks.size >= 1) {
                    updateTrendingStockUI(
                        trendingStock1Ticker, trendingStock1CompanyName, trendingStock1Price, trendingStock1Change,
                        trendingStocks[0]
                    )
                }
                if (trendingStocks.size >= 2) {
                    updateTrendingStockUI(
                        trendingStock2Ticker, trendingStock2CompanyName, trendingStock2Price, trendingStock2Change,
                        trendingStocks[1]
                    )
                }
                if (trendingStocks.size >= 3) {
                    updateTrendingStockUI(
                        trendingStock3Ticker, trendingStock3CompanyName, trendingStock3Price, trendingStock3Change,
                        trendingStocks[2]
                    )
                }
            } else {
                Log.e("StockScope", "No trending stock data received or an error occurred during fetch.")
            }
        }
    }

    /**
     * Updates the UI elements for a single trending stock item.
     *
     * @param tickerTv TextView for the stock ticker symbol.
     * @param companyNameTv TextView for the full company name.
     * @param priceTv TextView for the current stock price.
     * @param changeTv TextView for the daily price and percentage change.
     * @param trendingStock The [TrendingStock] data object containing the processed stock information.
     */
    private fun updateTrendingStockUI(
        tickerTv: TextView,
        companyNameTv: TextView,
        priceTv: TextView,
        changeTv: TextView,
        trendingStock: TrendingStock
    ) {
        tickerTv.text = trendingStock.ticker
        companyNameTv.text = trendingStock.companyName
        priceTv.text = String.format("$%.2f", trendingStock.currentPrice)

        val changeText = String.format("%.2f (%.2f%%)", trendingStock.priceChange, trendingStock.percentageChange)
        changeTv.text = changeText

        if (trendingStock.priceChange >= 0) {
            changeTv.setTextColor(getColor(R.color.positiveGreen))
        } else {
            changeTv.setTextColor(getColor(R.color.negativeRed))
        }
    }
}
