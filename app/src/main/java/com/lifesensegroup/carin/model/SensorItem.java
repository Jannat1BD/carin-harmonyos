package com.lifesensegroup.carin.model;


import android.support.v7.widget.AppCompatButton;

/**
 * Created by Francesco on 07/12/2017.
 */

public class SensorItem {

    private String sensorName, sensorMacAddress;
    private AppCompatButton blinkButton;
    private boolean isSelected;

    public SensorItem(String deviceName, String deviceMacAddress){

        this.sensorName = deviceName;
        this.sensorMacAddress = deviceMacAddress;
    }

    public String getSensorName() {
        return sensorName;
    }

    public void setSensorName(String sensorName) {
        this.sensorName = sensorName;
    }

    public String getSensorMacAddress() {
        return sensorMacAddress;
    }

    public void setSensorMacAddress(String sensorMacAddress) {
        this.sensorMacAddress = sensorMacAddress;
    }

    public AppCompatButton getBlinkButton() {
        return blinkButton;
    }

    public void setBlinkButton(AppCompatButton blinkButton) {
        this.blinkButton = blinkButton;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}
