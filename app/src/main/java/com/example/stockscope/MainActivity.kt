package com.example.stockscope

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

//data class thta holds the specific data for TWELVE DATA API (recycler)
data class StockData(
    val symbol: String, //Symbol like NVDA standing for nvidia
    val name: String, //name of stock like above example
    val price: String, //The price at the end of the day
    val change: String //price of stock change over time
)

class MainActivity : AppCompatActivity() {
     private lateinit var rvStocks: RecyclerView
    private lateinit var adapter: StockAdapter
    private lateinit var stocks: MutableList<StockData>

    //api_key for when using url
    //I did not do it through hdiing it, so just the key in there. MAKE SURE TO DELETE/NOTCOMMIT
    private val apiKey = "ENTER_THE_API_KEY"
    //the list of stocks/tickers to query
    private val list = listOf("AMD", "PLTR", "AAPL", "NVDA", "GOOGL", "MSFT", "AMZN", "TSLA"/*You guys can change it if you want*/)

    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        stocks = mutableListOf()
        rvStocks = findViewById(R.id.watchlist_recycler_view)
        rvStocks.layoutManager = LinearLayoutManager(this)
        adapter = StockAdapter()
        rvStocks.adapter = adapter

        fetchStocks()
    }
    fun fetchStocks() {
        CoroutineScope(Dispatchers.IO).launch {
            val client = OkHttpClient()
            val stockList = mutableListOf<StockData>()
            for (ticker in list) {
                try {
                    val url = "https://api.twelvedata.com/quote?symbol=$ticker&apikey=$apiKey"
                    val request = Request.Builder().url(url).build()

                    val response = client.newCall(request).execute()
                    if (response.isSuccessful) {
                        //extracts json format after the okh3 dependency
                        val jsonString = response.body!!.string()
                        val json = JSONObject(jsonString)

                        //looks through json retrieved and checks data model
                        if (json.has("symbol")) {
                            val stock = StockData(
                                symbol = json.getString("symbol"),
                                name = json.getString("name"),
                                price = json.getString("close"),
                                change = json.getString("change")
                            )
                            stockList.add(stock)
                        }
                    }
                } catch (e: Exception) {
                    Log.d("API Error", "Error with API", e)
                }
            }
            //This part of code helps update the UI on main thread/makes the recycler view work
            withContext(Dispatchers.Main) {
                    adapter.update(stockList)
                }
       }
    }

    
}
