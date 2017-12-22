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

public class DevicesRecyclerViewAdapter extends RecyclerView.Adapter<DevicesRecyclerViewAdapter.MyViewHolder> {

    private Context context;
    private List<DeviceCell> devicesList = new ArrayList<>();

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView name, address;

        public MyViewHolder(View view){
            super(view);
            name = view.findViewById(R.id.tvDeviceName);
            address = view.findViewById(R.id.tvDeviceMacAddress);
        }
    }

    public DevicesRecyclerViewAdapter(Context context){
        this.context = context;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.cell_device, parent,false);

        itemView.setOnTouchListener(onTouchListener);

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

    public void addDevice(DeviceCell deviceCell){
        devicesList.add(deviceCell);
        notifyDataSetChanged();
    }

    public void clearList(){
        devicesList.clear();
        notifyDataSetChanged();
    }

    View.OnTouchListener onTouchListener = new View.OnTouchListener() {

        private long downPressTime = 0;
        long longPressTimeout = 3000;

        @Override
        public boolean onTouch(View v, MotionEvent event) {

            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                downPressTime = event.getEventTime();
                return true;
            }
            if (event.getAction() == MotionEvent.ACTION_UP) {
                long eventDuration = event.getEventTime() - downPressTime;
                if (context instanceof BluetoothDevicesList) {
                    if (eventDuration < 400) {
                        ((BluetoothDevicesList) context).deviceShortClick(v);
                        return true;
                    }
                    if (eventDuration > longPressTimeout) {
                        ((BluetoothDevicesList) context).deviceLongClick(v);
                        return true;
                    }
                }
            }
            return false;
        }
    };

    /*
    RecyclerView.OnItemTouchListener onItemTouchListener = new RecyclerView.OnItemTouchListener() {

        View childOnTouchDown;
        View childOnTouchUp;

        @Override
        public boolean onInterceptTouchEvent(RecyclerView rv, MotionEvent e) {

            long longPressTimeout = 3000;

            if(e.getAction() == MotionEvent.ACTION_DOWN){
                downPressTime = e.getEventTime();
                childOnTouchDown = rv.findChildViewUnder(e.getX(), e.getY());
                return true;
            }
            if(e.getAction() == MotionEvent.ACTION_UP){
                long eventDuration = e.getEventTime() - downPressTime;
                childOnTouchUp = rv.findChildViewUnder(e.getX(), e.getY());
                if(childOnTouchUp == childOnTouchDown) {
                    if (eventDuration < 400) {
                        deviceShortClick(childOnTouchUp);
                        return true;
                    }
                    if (eventDuration > longPressTimeout) {
                        deviceLongClick(childOnTouchUp);
                        return true;
                    }
                }
            }
            return false;
        }

        @Override
        public void onTouchEvent(RecyclerView rv, MotionEvent e) {


        }

        @Override
        public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {

        }
    };
    */
}
