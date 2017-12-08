package com.lifesensegroup.carin.view;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.lifesensegroup.carin.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Francesco on 07/12/2017.
 */

public class DeviceCellAdapter extends BaseAdapter {

    private Context context;
    private List<DeviceCell> devicesList = new ArrayList<>();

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

        return view;
    }

    public void addDevice(DeviceCell deviceCell){
        devicesList.add(deviceCell);
        notifyDataSetChanged();
    }

    public void clearList(){
        devicesList.clear();
        notifyDataSetChanged();
    }

}
