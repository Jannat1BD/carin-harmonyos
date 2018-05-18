package com.lifesensegroup.carin.model;

import java.util.Date;

import io.realm.RealmObject;

/**
 * Created by equipo16 on 12/04/18.
 */

public class DBLog extends RealmObject {
    private String type;
    private int value;
    private String date;
    private String extraInfo;

    public DBLog() {
    }

    public DBLog(String type, int value, String date, String extraInfo) {
        this.type = type;
        this.value = value;
        this.date = date;
        this.extraInfo = extraInfo;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getExtraInfo() {
        return extraInfo;
    }

    public void setExtraInfo(String extraInfo) {
        this.extraInfo = extraInfo;
    }

//    @Override
//    public String toString() {
//        return  "{type: '" + type + '\'' +
//                ", value: " + value +
//                ", date: '" + date + '\'' +
//                ", extra_info: '" + extra_info + '\'' +
//                '}';
//    }
}
