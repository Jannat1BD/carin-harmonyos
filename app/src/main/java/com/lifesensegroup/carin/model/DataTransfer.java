package com.lifesensegroup.carin.model;

import io.realm.RealmObject;

public class DataTransfer extends RealmObject {
    private String date;
    private String logs;

    public String getLogs() {
        return logs;
    }

    public void setLogs(String logs) {
        this.logs = logs;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

}