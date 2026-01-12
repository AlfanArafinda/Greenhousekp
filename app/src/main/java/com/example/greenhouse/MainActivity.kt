package com.example.greenhouse

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import info.mqtt.android.service.MqttAndroidClient
import org.eclipse.paho.client.mqttv3.IMqttActionListener
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.IMqttToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var mqttClient: MqttAndroidClient

    private lateinit var o1: View
    private lateinit var o2: View
    private lateinit var o3: View
    private lateinit var o4: View
    private lateinit var tvSuhu: TextView
    private lateinit var btnHistory: View
    private lateinit var btnChart: View


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        o1 = findViewById(R.id.overlay1)
        o2 = findViewById(R.id.overlay2)
        o3 = findViewById(R.id.overlay3)
        o4 = findViewById(R.id.overlay4)
        tvSuhu = findViewById(R.id.tvSuhu)

        btnHistory = findViewById(R.id.btnHistory)
        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        btnChart = findViewById(R.id.btnChart)
        btnChart.setOnClickListener {
            startActivity(Intent(this, ChartActivity::class.java))
        }

        setupMQTT()
    }

    // ================= MQTT =================
    private fun setupMQTT() {
        val serverURI = "tcp://broker.hivemq.com:1883"
        mqttClient = MqttAndroidClient(this, serverURI, "AndroidGreenhouse")

        mqttClient.connect().setActionCallback(object : IMqttActionListener {
            override fun onSuccess(asyncActionToken: IMqttToken?) {
                mqttClient.subscribe("greenhouse/luxmap", 0)
                Log.d("MQTT", "Connected & Subscribed")
            }

            override fun onFailure(asyncActionToken: IMqttToken?, exception: Throwable?) {
                Log.e("MQTT", "Connection failed")
            }
        })

        mqttClient.setCallback(object : MqttCallback {
            override fun connectionLost(cause: Throwable?) {
                Log.e("MQTT", "Connection lost")
            }

            override fun messageArrived(topic: String?, message: MqttMessage?) {
                message?.toString()?.let {
                    processJsonData(it)
                }
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) {}
        })
    }

    // ================= JSON PARSER =================
    private fun processJsonData(data: String) {
        try {
            val json = JSONObject(data)

            val s1 = json.optInt("sensor1", 0)
            val s2 = json.optInt("sensor2", 0)
            val s3 = json.optInt("sensor3", 0)
            val s4 = json.optInt("sensor4", 0)
            val suhu = json.optDouble("suhu", 0.0)

            runOnUiThread {
                o1.setBackgroundColor(getColorFromLux(s1))
                o2.setBackgroundColor(getColorFromLux(s2))
                o3.setBackgroundColor(getColorFromLux(s3))
                o4.setBackgroundColor(getColorFromLux(s4))

                tvSuhu.text = String.format("%.1f °C", suhu)
            }

        } catch (e: Exception) {
            Log.e("MQTT", "JSON parse error: ${e.message}")
        }
    }

    // ================= COLOR MAPPING =================
    private fun getColorFromLux(lux: Int): Int {
        return when (lux) {
            in 0..500     -> Color.parseColor("#805E35B1")
            in 501..1500  -> Color.parseColor("#803949AB")
            in 1501..2500 -> Color.parseColor("#804CAF50")
            in 2501..3500 -> Color.parseColor("#80ff1d9d")
            in 3501..5500 -> Color.parseColor("#80F44336")
            in 5501..7500 -> Color.parseColor("#80FF9800")
            in 7501..9500 -> Color.parseColor("#80FFEB3B")
            else          -> Color.parseColor("#80b0fffa")
        }
    }
}
