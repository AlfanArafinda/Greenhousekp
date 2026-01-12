package com.example.greenhouse

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(private val list: MutableList<HistoryModel>) :
    RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvWaktu: TextView = itemView.findViewById(R.id.tvWaktu)
        val tvSensor1: TextView = itemView.findViewById(R.id.tvSensor1)
        val tvSensor2: TextView = itemView.findViewById(R.id.tvSensor2)
        val tvSensor3: TextView = itemView.findViewById(R.id.tvSensor3)
        val tvSensor4: TextView = itemView.findViewById(R.id.tvSensor4)
        val tvSuhu: TextView = itemView.findViewById(R.id.tvSuhu)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]
        holder.tvWaktu.text = data.waktu
        holder.tvSensor1.text = "Sensor 1: ${data.sensor1} lux"
        holder.tvSensor2.text = "Sensor 2: ${data.sensor2} lux"
        holder.tvSensor3.text = "Sensor 3: ${data.sensor3} lux"
        holder.tvSensor4.text = "Sensor 4: ${data.sensor4} lux"
        holder.tvSuhu.text = "Suhu: ${data.suhu}°C"
    }

    override fun getItemCount(): Int = list.size
}