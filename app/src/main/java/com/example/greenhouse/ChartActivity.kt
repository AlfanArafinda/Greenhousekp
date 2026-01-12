package com.example.greenhouse

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.*
import okhttp3.*
import org.json.JSONArray
import java.io.IOException

class ChartActivity : AppCompatActivity() {

    private lateinit var chartLux: LineChart
    private lateinit var chartSuhu: LineChart

    private val client = OkHttpClient()
    private val baseUrl = "http://10.139.54.1/get_history.php"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_chart_activity)

        chartLux = findViewById(R.id.chartLux)
        chartSuhu = findViewById(R.id.chartSuhu)

        loadChartData()
    }

    // ================= LOAD DATA =================
    private fun loadChartData() {
        val request = Request.Builder().url(baseUrl).build()

        client.newCall(request).enqueue(object : Callback {

            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    Toast.makeText(this@ChartActivity, "Gagal ambil data", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val body = response.body?.string() ?: return

                try {
                    val jsonArray = JSONArray(body)

                    val lux1 = ArrayList<Entry>()
                    val lux2 = ArrayList<Entry>()
                    val lux3 = ArrayList<Entry>()
                    val lux4 = ArrayList<Entry>()
                    val suhuEntries = ArrayList<Entry>()

                    for (i in 0 until jsonArray.length()) {
                        val obj = jsonArray.getJSONObject(i)

                        lux1.add(Entry(i.toFloat(), obj.getString("sensor1").toFloat()))
                        lux2.add(Entry(i.toFloat(), obj.getString("sensor2").toFloat()))
                        lux3.add(Entry(i.toFloat(), obj.getString("sensor3").toFloat()))
                        lux4.add(Entry(i.toFloat(), obj.getString("sensor4").toFloat()))
                        suhuEntries.add(Entry(i.toFloat(), obj.getString("suhu").toFloat()))
                    }

                    runOnUiThread {
                        setupLuxChart(lux1, lux2, lux3, lux4)
                        setupSuhuChart(suhuEntries)
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        })
    }

    // ================= GRAFIK LUX =================
    private fun setupLuxChart(
        s1: List<Entry>,
        s2: List<Entry>,
        s3: List<Entry>,
        s4: List<Entry>
    ) {
        val ds1 = LineDataSet(s1, "Sensor 1")
        val ds2 = LineDataSet(s2, "Sensor 2")
        val ds3 = LineDataSet(s3, "Sensor 3")
        val ds4 = LineDataSet(s4, "Sensor 4")

        listOf(ds1, ds2, ds3, ds4).forEach {
            it.lineWidth = 2f
            it.circleRadius = 3f
            it.setDrawValues(false)
        }

        ds1.color = android.graphics.Color.RED
        ds2.color = android.graphics.Color.BLUE
        ds3.color = android.graphics.Color.GREEN
        ds4.color = android.graphics.Color.MAGENTA

        chartLux.data = LineData(ds1, ds2, ds3, ds4)

        // ===== BATAS AXIS LUX =====
        chartLux.axisLeft.apply {
            axisMinimum = 0f
            axisMaximum = 25000f
            granularity = 5000f
        }
        chartLux.axisRight.isEnabled = false

        chartLux.description.text = "Grafik Lux TSL (0 – 25.000)"
        chartLux.invalidate()
    }

    // ================= GRAFIK SUHU =================
    private fun setupSuhuChart(entries: List<Entry>) {
        val ds = LineDataSet(entries, "Suhu (°C)")
        ds.lineWidth = 2.5f
        ds.circleRadius = 4f
        ds.color = android.graphics.Color.parseColor("#FF5722")
        ds.setDrawValues(false)

        chartSuhu.data = LineData(ds)

        // ===== BATAS AXIS SUHU =====
        chartSuhu.axisLeft.apply {
            axisMinimum = 0f
            axisMaximum = 60f
            granularity = 10f
        }
        chartSuhu.axisRight.isEnabled = false

        chartSuhu.description.text = "Grafik Suhu (0 – 60 °C)"
        chartSuhu.invalidate()
    }
}
