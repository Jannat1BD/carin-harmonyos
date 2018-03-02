package com.lifesensegroup.carin.view;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.model.DeviceCell;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Francesco on 21/12/2017.
 */

public class SensorsRecyclerViewAdapter extends RecyclerView.Adapter<SensorsRecyclerViewAdapter.MyViewHolder> {

    private Context context;
    private List<DeviceCell> devicesList = new ArrayList<>();

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView name, address;

        public MyViewHolder(View view){
            super(view);
            name = view.findViewById(R.id.tvSensorName);
            address = view.findViewById(R.id.tvSensorMacAddress);
        }
    }

    public SensorsRecyclerViewAdapter(Context context){
        this.context = context;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.cell_sensor, parent,false);

        //itemView.setOnTouchListener(onTouchListener);
        itemView.setOnClickListener(onClickListener);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        DeviceCell deviceCell = devicesList.get(position);
        holder.name.setText(deviceCell.getDeviceName());
        holder.address.setText(deviceCell.getDeviceMacAddress());
    }

    @Override
    public int getItemCount() {
        return devicesList.size();
    }

    public void addSensor(DeviceCell deviceCell){
        devicesList.add(deviceCell);
        notifyDataSetChanged();
    }

    public void clearList(){
        devicesList.clear();
        notifyDataSetChanged();
    }

    View.OnClickListener onClickListener = new View.OnClickListener() {
        @Override
        public void onClick(View v) {

        }
    };

    View.OnTouchListener onTouchListener = new View.OnTouchListener() {

        private long downPressTime = 0;
        long shortClickTimeOut = 400;
        long longPressTimeout = 3000;

        @Override
        public boolean onTouch(View v, MotionEvent event) {

            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                downPressTime = event.getEventTime();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                long eventDuration = event.getEventTime() - downPressTime;
                if (context instanceof ConnectNewSensor) {
                    if (eventDuration < shortClickTimeOut) {
                        ((ConnectNewSensor) context).deviceShortClick(v);
                        return true;
                    }
                    if (eventDuration > longPressTimeout) {
                        ((ConnectNewSensor) context).deviceLongPress(v);
                        return true;
                    }
                }
            }
            return false;
        }
    };
}
