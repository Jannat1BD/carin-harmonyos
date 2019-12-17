package com.lifesensegroup.carin.adapter

import android.bluetooth.BluetoothDevice
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.interfaces.SensorActionDelegate
import com.lifesensegroup.carin.manager.SensorBlinking.SensorBlinkingManager
import com.lifesensegroup.carin.model.SensorItem
import com.lifesensegroup.carin.view.PairNewSensor
import kotlinx.android.synthetic.main.sensor_item.view.*
import kotlinx.android.synthetic.main.sensor_item.view.tvSensorMacAddress
import org.jetbrains.anko.sdk25.coroutines.onClick

class SensorsRecyclerViewAdapter(val context: Context) : RecyclerView.Adapter<SensorsRecyclerViewAdapter.SensorItemViewHolder>() {

    private var sensorsList = mutableListOf<SensorItem>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SensorItemViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.sensor_item, parent, false)
        return SensorItemViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: SensorItemViewHolder, position: Int) {
        val sensorItem = sensorsList[position]
        holder.tvName.text = sensorItem.name
        holder.tvAddress.text = sensorItem.macAddress

        if (sensorsList[position].isSelected) {
            holder.itemView.setBackgroundColor(context.resources.getColor(R.color.grey226))
            holder.btnBlink.visibility = View.VISIBLE
        } else {
            holder.itemView.background = null
            holder.btnBlink.visibility = View.GONE
        }

        holder.btnBlink.onClick {
            (context as? SensorActionDelegate)?.let {
                SensorBlinkingManager.getInstance(it).blinkSensor(sensorItem.macAddress)
            }

//            SensorManager.getInstance().sensorAction = SensorAction.BLINK
//            SensorManager.getInstance().blinkSensor(context, SensorManager.getInstance().getSensorWith(sensorItem.macAddress))
        }

        holder.itemView.onClick {
            resetSelection()
            sensorItem.isSelected = true
            notifyDataSetChanged()

            (context as? PairNewSensor)?.enableConnectButton()
        }
    }

    override fun getItemCount(): Int {
        return sensorsList.count()
    }

    private fun resetSelection() {
        for (item in sensorsList) {
            item.isSelected = false
        }
    }

    fun setSensors(sensors: Set<BluetoothDevice>) {
        clearList()
        val newSensorsList = sensors.map { SensorItem(it.name, it.address) } as MutableList<SensorItem>
        sensorsList.addAll(newSensorsList)
        notifyDataSetChanged()
    }

    fun clearList() {
        sensorsList.clear()
        notifyDataSetChanged()
    }

    fun getSensorsList() : List<SensorItem> {
        return sensorsList
    }

    class SensorItemViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: AppCompatTextView = view.tvSensorName
        val tvAddress: AppCompatTextView = view.tvSensorMacAddress
        val btnBlink: AppCompatButton = view.btnBlink
    }
}