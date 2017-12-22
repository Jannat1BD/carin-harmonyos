package com.lifesensegroup.carin.view;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.model.DeviceCell;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Francesco on 07/12/2017.
 */

public class DeviceCellAdapter extends BaseAdapter {

    private Context context;
    private List<DeviceCell> devicesList = new ArrayList<>();
    private long downPressTime = 0;

    public DeviceCellAdapter(Context context) {
        this.context = context;
    }

    @Override
    public int getCount() {
        return devicesList.size();
    }

    @Override
    public Object getItem(int position) {
        return devicesList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {

        View view = View.inflate(context, R.layout.cell_device, null);
        TextView tvName = view.findViewById(R.id.tvDeviceName);
        TextView tvAddress = view.findViewById(R.id.tvDeviceMacAddress);

        DeviceCell device = devicesList.get(position);

        tvName.setText(device.getDeviceName());
        tvAddress.setText(device.getDeviceMacAddress());

        view.setTag(devicesList.get(position));

        view.setOnTouchListener(onTouchListener);

        return view;
    }

    private View.OnTouchListener onTouchListener = new View.OnTouchListener() {

        long longPressTimeout = 3000;

        @Override
        public boolean onTouch(View v, MotionEvent event) {

            if(event.getAction() == MotionEvent.ACTION_DOWN){
                downPressTime = event.getEventTime();
                return true;
            }
            if(event.getAction() == MotionEvent.ACTION_UP){
                long eventDuration = event.getEventTime() - downPressTime;
                if(eventDuration < 400){
                    //BluetoothDevicesList.getInstance().deviceShortClick(v);
                    return true;
                }
                if(eventDuration > longPressTimeout){
                    //BluetoothDevicesList.getInstance().deviceLongClick(v);
                    return true;
                }
            }
            return false;
        }
    };

    public void addDevice(DeviceCell deviceCell){
        devicesList.add(deviceCell);
        notifyDataSetChanged();
    }

    public void clearList(){
        devicesList.clear();
        notifyDataSetChanged();
    }

}
