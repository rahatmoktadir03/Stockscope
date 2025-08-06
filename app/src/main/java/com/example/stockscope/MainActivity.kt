package com.example.stockscope

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.stockscope.api.trending.StockApiTrending
import com.example.stockscope.api.trending.TrendingStock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject


data class StockData(
    val symbol: String,
    val name: String,
    val price: String,
    val change: String
)

class MainActivity : AppCompatActivity() {

    // --- Watchlist Section Properties ---
    private lateinit var rvStocks: RecyclerView
    private lateinit var adapter: StockAdapter
    private lateinit var searchEditText: EditText

    // API key for TwelveData API (for watchlist).
    private val twelveDataApiKey = "ENTER_THE_API_KEY"
    private val watchlistTickers = listOf("GOOGL", "AMZN", "META", "MSFT", "HOOD", "ADBE", "NFLX", "AMD")


    // --- Trending Stocks Section Properties ---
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

    // Handler for scheduling periodic updates for trending stocks
    private val trendingUpdateHandler = Handler(Looper.getMainLooper())

    // Runnable that performs the trending stock data fetch
    private val updateTrendingStockRunnable = object : Runnable {
        override fun run() {
            fetchAndDisplayTrendingStocks()
            trendingUpdateHandler.postDelayed(this, 60 * 1000L)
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

        // --- Initialize Watchlist UI and Data ---
        rvStocks = findViewById(R.id.watchlist_recycler_view)
        rvStocks.layoutManager = LinearLayoutManager(this)
        adapter = StockAdapter()
        rvStocks.adapter = adapter
        fetchWatchlistStocks()

        // --- Initialize Search Bar ---
        searchEditText = findViewById(R.id.search_edit_text)
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })


        // --- Initialize Trending Stocks UI ---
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
        trendingUpdateHandler.post(updateTrendingStockRunnable)
    }

    override fun onStop() {
        super.onStop()
        trendingUpdateHandler.removeCallbacks(updateTrendingStockRunnable)
    }

    private fun fetchWatchlistStocks() {
        CoroutineScope(Dispatchers.IO).launch {
            val client = OkHttpClient()
            val stockList = mutableListOf<StockData>()

            if (twelveDataApiKey == "ENTER_THE_API_KEY" || twelveDataApiKey.isBlank()) {
                Log.e("TwelveDataAPI", "API Key for TwelveData is not set. Please set it in MainActivity.")
                withContext(Dispatchers.Main) {
                }
                return@launch
            }

            for (ticker in watchlistTickers) {
                try {
                    val url = "https://api.twelvedata.com/quote?symbol=$ticker&apikey=$twelveDataApiKey"
                    val request = Request.Builder().url(url).build()
                    Log.d("TwelveDataAPI", "Requesting URL: $url") // Log the URL

                    val response = client.newCall(request).execute()
                    val responseBodyString = response.body?.string() // Read body once

                    if (response.isSuccessful && responseBodyString != null) {
                        Log.d("TwelveDataAPI", "Response for $ticker: $responseBodyString")
                        val json = JSONObject(responseBodyString)
                        if (json.has("symbol")) {
                            val stock = StockData(
                                symbol = json.getString("symbol"),
                                name = json.optString("name", "N/A"),
                                price = json.optString("close", "0.00"),
                                change = json.optString("change", "0.00")
                            )
                            stockList.add(stock)
                        } else {
                            Log.e("TwelveDataAPI", "API Error or malformed JSON for $ticker: $responseBodyString")
                        }
                    } else {
                        Log.e("TwelveDataAPI", "Failed to get quote for $ticker. Code: ${response.code()}, Message: ${response.message()}")
                        Log.e("TwelveDataAPI", "Response body for error: $responseBodyString")
                    }
                } catch (e: Exception) {
                    Log.e("TwelveDataAPI", "Exception fetching watchlist stock $ticker: ${e.message}", e)
                }
            }
            withContext(Dispatchers.Main) {
                adapter.update(stockList)
            }
        }
    }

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
