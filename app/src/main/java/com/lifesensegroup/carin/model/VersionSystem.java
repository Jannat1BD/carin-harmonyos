package com.lifesensegroup.carin.model;

import io.realm.RealmObject;

public class VersionSystem extends RealmObject {
    private int app_version_code, sensor_fw_version;
    private String app_version_name;

    public int getApp_version_code() {
        return app_version_code;
    }

    public void setApp_version_code(int app_version_code) {
        this.app_version_code = app_version_code;
    }

    public String getApp_version_name() {
        return app_version_name;
    }

    public void setApp_version_name(String app_version_name) {
        this.app_version_name = app_version_name;
    }

    public int getSensor_fw_version() {
        return sensor_fw_version;
    }

    public void setSensor_fw_version(int sensor_fw_version) {
        this.sensor_fw_version = sensor_fw_version;
    }

//    @Override
//    public String toString() {
//        return "{app_version_code: " + app_version_code +
//                ", app_version_name: '" + app_version_name + '\'' +
//                ", sensor_fw_version: " + sensor_fw_version + '}';
//    }
}
