package com.example.greenhouse

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import okhttp3.*
import org.json.JSONArray
import java.io.IOException

class HistoryActivity : AppCompatActivity() {

    private lateinit var recyclerHistory: RecyclerView
    private lateinit var adapter: HistoryAdapter
    private val listHistory = mutableListOf<HistoryModel>()
    private lateinit var btnBack: ImageView
    private lateinit var btnRefresh: ImageButton

    private val client = OkHttpClient()
    private val baseUrl = "http://10.139.54.1/get_history.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        recyclerHistory = findViewById(R.id.recyclerHistory)
        btnBack = findViewById(R.id.btnBack)
        btnRefresh = findViewById(R.id.btnRefresh)

        recyclerHistory.layoutManager = LinearLayoutManager(this)
        adapter = HistoryAdapter(listHistory)  // mutableListOf → langsung aman
        recyclerHistory.adapter = adapter

        loadHistory()

        btnBack.setOnClickListener {
            finish()
        }

        btnRefresh.setOnClickListener {
            loadHistory()
        }
    }

    private fun loadHistory() {
        listHistory.clear()
        adapter.notifyDataSetChanged()

        val request = Request.Builder().url(baseUrl).build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@HistoryActivity, "Gagal koneksi server", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string()
                if (!body.isNullOrEmpty()) {
                    runOnUiThread {
                        try {
                            val jsonArray = JSONArray(body)

                            if (jsonArray.length() == 0) {
                                Toast.makeText(this@HistoryActivity, "Data history kosong", Toast.LENGTH_LONG).show()
                                return@runOnUiThread
                            }

                            for (i in 0 until jsonArray.length()) {
                                val obj = jsonArray.getJSONObject(i)
                                listHistory.add(
                                    HistoryModel(
                                        sensor1 = obj.getString("sensor1"),
                                        sensor2 = obj.getString("sensor2"),
                                        sensor3 = obj.getString("sensor3"),
                                        sensor4 = obj.getString("sensor4"),
                                        suhu = obj.getString("suhu"),
                                        waktu = obj.getString("waktu")
                                    )
                                )
                            }

                            adapter.notifyDataSetChanged()
                            Toast.makeText(this@HistoryActivity, "Berhasil memuat ${listHistory.size} data", Toast.LENGTH_SHORT).show()

                        } catch (e: Exception) {
                            e.printStackTrace()
                            Toast.makeText(this@HistoryActivity, "Error parsing data", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        })
    }
}