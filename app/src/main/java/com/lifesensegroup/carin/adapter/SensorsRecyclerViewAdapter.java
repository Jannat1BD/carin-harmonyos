package com.lifesensegroup.carin.adapter;

import android.content.Context;
import android.support.v7.widget.AppCompatButton;
import android.support.v7.widget.AppCompatTextView;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.interfaces.SensorActionDelegate;
import com.lifesensegroup.carin.manager.SensorManagerNew;
import com.lifesensegroup.carin.model.SensorItem;
import com.lifesensegroup.carin.util.SensorAction;
import com.lifesensegroup.carin.view.ConnectNewSensor;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Francesco on 21/12/2017.
 */

class SensorItemViewHolder extends RecyclerView.ViewHolder{
    public AppCompatTextView tvName, tvAddress;
    public AppCompatButton btnBlink;

    public SensorItemViewHolder(View view){
        super(view);
        tvName = view.findViewById(R.id.tvSensorName);
        tvAddress = view.findViewById(R.id.tvSensorMacAddress);
        btnBlink = view.findViewById(R.id.btnBlink);
    }
}

public class SensorsRecyclerViewAdapter extends RecyclerView.Adapter<SensorItemViewHolder> {

    private Context context;
    private List<SensorItem> sensorsList = new ArrayList<>();

    public SensorsRecyclerViewAdapter(Context context){
        this.context = context;
    }

    @Override
    public SensorItemViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.sensor_item, parent,false);
        return new SensorItemViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final SensorItemViewHolder holder, int position) {
        final SensorItem sensorItem = sensorsList.get(position);
        holder.tvName.setText(sensorItem.getSensorName());
        holder.tvAddress.setText(sensorItem.getSensorMacAddress());

        if (sensorsList.get(position).isSelected()){
            holder.itemView.setBackgroundColor(context.getResources().getColor(R.color.grey226));
            holder.btnBlink.setVisibility(View.VISIBLE);
        } else {
            holder.itemView.setBackground(null);
            holder.btnBlink.setVisibility(View.GONE);
        }

        holder.btnBlink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                SensorManagerNew.getInstance().setSensorAction(SensorAction.BLINK);
                SensorManagerNew.init(context);
                SensorManagerNew.getInstance().blinkSensor(context, SensorManagerNew.getInstance().getSensorWith(sensorItem.getSensorMacAddress()));
            }
        });

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetSelection();
                sensorItem.setSelected(true);
                notifyDataSetChanged();

                if (context instanceof ConnectNewSensor){
                    ((ConnectNewSensor) context).enableConnectButton();
                }
            }
        });
    }

    public void resetSelection(){
        for (SensorItem item : sensorsList){
            item.setSelected(false);
        }
    }

    @Override
    public int getItemCount() {
        return sensorsList.size();
    }

    public void addSensor(SensorItem deviceCell){
        sensorsList.add(deviceCell);
        notifyDataSetChanged();
    }

    public void clearList(){
        sensorsList.clear();
        notifyDataSetChanged();
    }

    public List<SensorItem> getSensorsList(){
        return sensorsList;
    }
}
