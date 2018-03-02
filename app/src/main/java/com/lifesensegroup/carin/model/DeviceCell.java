package com.lifesensegroup.carin.model;


/**
 * Created by Francesco on 07/12/2017.
 */

public class DeviceCell {

    private String deviceName, deviceMacAddress;
    private int id;
    private boolean isSelected;

    public DeviceCell(String deviceName, String deviceMacAddress){

        this.deviceName = deviceName;
        this.deviceMacAddress = deviceMacAddress;
    }

    public String getDeviceName() {
        return deviceName;
    }

    public void setDeviceName(String deviceName) {
        this.deviceName = deviceName;
    }

    public String getDeviceMacAddress() {
        return deviceMacAddress;
    }

    public void setDeviceMacAddress(String deviceMacAddress) {
        this.deviceMacAddress = deviceMacAddress;
    }
}
