package com.lifesensegroup.carin.view;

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

        //Display the starting hour of the day, and labels at 6 hour intervals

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

    }
}

