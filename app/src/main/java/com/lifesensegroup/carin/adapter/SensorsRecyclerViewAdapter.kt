package com.lifesensegroup.carin.adapter

import android.bluetooth.BluetoothDevice
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.SensorItemBinding
import com.lifesensegroup.carin.interfaces.SensorBlinkerDelegate
import com.lifesensegroup.carin.manager.SensorBlinkingManager
import com.lifesensegroup.carin.model.SensorItem
import com.lifesensegroup.carin.view.PairNewSensor

class SensorsRecyclerViewAdapter(
    private val context: Context
) : RecyclerView.Adapter<SensorsRecyclerViewAdapter.SensorItemViewHolder>() {

    private var sensorsList = mutableListOf<SensorItem>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SensorItemViewHolder {
        val binding = SensorItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return SensorItemViewHolder(binding)
    }

    override fun onBindViewHolder(holder: SensorItemViewHolder, position: Int) {
        val sensorItem = sensorsList[position]
        val device = sensorItem.device

        holder.binding.tvSensorName.text = device.name
        holder.binding.tvSensorMacAddress.text = device.address

        if (sensorItem.isSelected) {
            holder.binding.root.setBackgroundColor(context.resources.getColor(R.color.grey226))
            holder.binding.btnBlink.visibility = android.view.View.VISIBLE
        } else {
            holder.binding.root.background = null
            holder.binding.btnBlink.visibility = android.view.View.GONE
        }

        holder.binding.btnBlink.setOnClickListener {
            (context as? SensorBlinkerDelegate)?.let {
                SensorBlinkingManager.getInstance(it).blink(device)
            }
        }

        holder.binding.root.setOnClickListener {
            resetSelection()
            sensorItem.isSelected = true
            notifyDataSetChanged()

            (context as? PairNewSensor)?.enableConnectButton()
        }
    }

    override fun getItemCount(): Int = sensorsList.size

    private fun resetSelection() {
        for (item in sensorsList) {
            item.isSelected = false
        }
    }

    fun setSensors(sensors: Set<BluetoothDevice>) {
        clearList()
        val newSensorsList = sensors.map { SensorItem(it) }
        sensorsList.addAll(newSensorsList)
        notifyDataSetChanged()
    }

    private fun clearList() {
        sensorsList.clear()
        notifyDataSetChanged()
    }

    fun getSensorsList(): List<SensorItem> = sensorsList

    class SensorItemViewHolder(val binding: SensorItemBinding) : RecyclerView.ViewHolder(binding.root)
}
