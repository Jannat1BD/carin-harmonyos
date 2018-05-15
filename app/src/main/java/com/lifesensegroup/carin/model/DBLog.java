package com.lifesensegroup.carin.model;

import io.realm.RealmObject;

/**
 * Created by equipo16 on 12/04/18.
 */

public class DBLog extends RealmObject {
    private String type, date, extra_info;
    private int value;

    public DBLog() {
    }

    public DBLog(String type, int value, String date, String extra_info) {
        this.type = type;
        this.value = value;
        this.date = date;
        this.extra_info = extra_info;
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

    public String getExtra_info() {
        return extra_info;
    }

    public void setExtra_info(String extra_info) {
        this.extra_info = extra_info;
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
