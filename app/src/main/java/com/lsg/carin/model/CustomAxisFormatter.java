package com.lsg.carin.model;

import com.github.mikephil.charting.formatter.XAxisValueFormatter;
import com.github.mikephil.charting.utils.ViewPortHandler;

/**
 * Created by Enric Mayas Márquez on 27/01/16.
 * Copyright (C) 2016 Zinc
 */

public class CustomAxisFormatter implements XAxisValueFormatter{

    private int offset;

    public CustomAxisFormatter(int offset) {
        this.offset = offset;
    }

    @Override
    public String getXValue(String original, int index, ViewPortHandler viewPortHandler) {
        //Old label style: displays labels of the style 6 -- AM -- 12 -- -- 6 -- PM -- 12 -- --
        /*if((index == 0)) {
            return String.valueOf((offset/4)%12);
        }else if((index - 36 + offset) % 96 == 0){
            return "";//AM"
        }else if((index - 84 + offset) % 96 == 0){
            return "";//PM"
        }else if((index - 24 + offset) % 48 == 0){
            return "6";
        }else if((index + offset) % 48 == 0){
            if((index - 36 + offset) % 96 == 0){
                return "12AM";
            }
            else{
                return "12PM";
            }
        }else{
            return "";
        }*/

        /*
        ///// ORIGINAL //////
        //Current label style: display the starting hour of the day, and labels at 6 hour intervals
        String amPm;
        int ret;

        if((index + offset) % 96 < 48){
            amPm = "am";
        }else{
            amPm = "pm";
        }

        if (index == 0) {
            ret = (offset/4) % 12;
        }
        else if (index % 48 == 0) {
            ret = ((offset/4)) % 12;
        }
        else if (index % 24 == 0) {
            ret = ((offset/4) + 6) % 12;
        }
        else {
            return "";
        }

        if (ret == 0){
            ret = 12;
        }

        return String.valueOf(ret) + amPm;
        /////
        */

        String amPm;
        int ret;

        // FRA: 96 is the number of quarters in a day, does it mean something?
        if((index + offset) % 96 < 48){
            amPm = "am";
        }else{
            amPm = "pm";
        }

        if (index == 0) {
            ret = (offset/4) % 12;
        }
        else if (index % 48 == 0) {
            ret = ((offset/4)) % 12;
        }
        else if (index % 24 == 0) {
            ret = ((offset/4) + 6) % 12;
        }
        else {
            return "";
        }

        if (ret == 0){
            ret = 12;
        }

        return String.valueOf(ret) + amPm;

    }
}

