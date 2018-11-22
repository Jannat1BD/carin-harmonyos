package com.lifesensegroup.carin.adapter;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.ScatterChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.ScatterData;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.model.MeasureCell;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.util.Utils;
import com.lifesensegroup.carin.view.CustomAxisFormatter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

/**
 * Created by Enric Mayas Márquez on 26/01/16.
 * Copyright (C) 2016 Zinc
 */
public class ChartAdapter extends ArrayAdapter {

    private Context context;
    private int resource;
    private ArrayList<MeasureCell> objects;

    public ChartAdapter(Context context, int resource, ArrayList<MeasureCell> objects) {
        super(context, resource, objects);
        this.context = context;
        this.resource = resource;
        this.objects = objects;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        final LayoutInflater inflater = ((Activity) context).getLayoutInflater();
        final View row = inflater.inflate(resource, parent, false);
        MeasureCell cell = objects.get(position);
        BarChart drinksChart = row.findViewById(R.id.chtDrinks);
        ScatterChart leaksChart = row.findViewById(R.id.chtLeaks);
        ProgressBar leaksBar = row.findViewById(R.id.prgLeaks);
        ScatterChart activityChart = row.findViewById(R.id.chtActivity);
        Cycle cycle = DBManager.instance.getCycle(objects.get(position).getCycleNumber());
        configureDrinksChart(drinksChart, cycle, objects.get(position).getDrinksData());
        configureLeaksCharts(leaksChart, activityChart, cycle, objects.get(position).getLeaksData(), objects.get(position).getActivityData());

        //Wet Time bars
        View dryBar = row.findViewById(R.id.dryTimeBar);
        View leakBar = row.findViewById(R.id.leaksTimeBar);
        //View dropletBar = row.findViewById(R.id.dropletTimeBar);
        //View trickleBar = row.findViewById(R.id.trickleTimeBar);
        long dryWeight;
        long leaksWeight;
        //long dropletWeight;
        //long trickleWeight;
        leaksWeight = (long)cycle.getWetTime() * 100 / CycleManager.MILLIS_IN_CYCLE;
        //dropletWeight =  ((long) cycle.getDropletWetTime() * 100 / CycleManager.MILLIS_IN_CYCLE);
        //trickleWeight =  ((long) cycle.getTrickleWetTime() * 100 / CycleManager.MILLIS_IN_CYCLE);
        //dryWeight = 100 - (dropletWeight + trickleWeight);
        dryWeight = 100 - leaksWeight;
        //trickleBar.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, trickleWeight));
        //dropletBar.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, dropletWeight));
        leakBar.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, leaksWeight));
        dryBar.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, dryWeight));

        TextView progress = row.findViewById(R.id.lblProgress);
        String progressPercentage;
        if(cell.getCycleNumber() == 1){
            progress.setVisibility(View.INVISIBLE);
        }
        if(cell.getCycleNumber() == SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber)){
            progressPercentage = String.valueOf(DBManager.instance.getProgressForLastCycle());
            DBManager.instance.updateProgressForLastCycle();
            if(!cycle.isFinished()){
                // FRA: Disable the line underneath in order to see the progress during the cycle. Just for test.
                progress.setVisibility(View.INVISIBLE);
            }
        }else{
            progressPercentage = String.valueOf(cycle.getProgress());
        }
        progress.setText(context.getString(R.string.progress) + " " + progressPercentage + "%");

        //Old PB
        leaksBar.setRotation(180);
        leaksBar.setMax(40);
        leaksBar.setProgress(cell.getLeaksNumber());
        ((TextView) row.findViewById(R.id.lblLeakCount)).setText(String.valueOf(cell.getLeaksNumber()));
        ((TextView) row.findViewById(R.id.txtLeaksCount)).setText(String.valueOf(cell.getLeaksNumber()));
        //((TextView) row.findViewById(R.id.txtDropletCount)).setText(String.valueOf(cell.getNumDroplets()));
        //((TextView) row.findViewById(R.id.txtTrickleCount)).setText(String.valueOf(cell.getNumTrickles()));

        if (Locale.getDefault().getLanguage().equals("ja")){
            ((TextView) row.findViewById(R.id.txtDay)).setText(String.valueOf(cell.getCycleNumber()) + context.getResources().getString(R.string.day));
        } else {
            ((TextView) row.findViewById(R.id.txtDay)).setText(context.getResources().getString(R.string.day) + " " + String.valueOf(cell.getCycleNumber()));
        }

        //((TextView) row.findViewById(R.id.txtDayNumber)).setText(String.valueOf(cell.getCycleNumber()));

        Utils.LiquidVolumeUnit myFavouriteUnit = Utils.LiquidVolumeUnit.values()[SettingsManager.getInstance().get(Setting.IntType.FavouriteLiquidVolumeUnit)];
        String myFavouriteUnitText = getContext().getResources().getStringArray(R.array.liquid_volume_units_chart)[myFavouriteUnit.ordinal()];

        // COFFEE
        ((TextView) row.findViewById(R.id.tvLblCoffee)).setText(String.valueOf(cell.getCycleDays().get(0).getNumCoffee()));
        if(cell.getCycleDays().get(0).getCoffeeQuantity() > 0){
            int coffeeQuantity = Utils.INSTANCE.convertLiquidVolumeFromMlTo(myFavouriteUnit, cell.getCycleDays().get(0).getCoffeeQuantity());
            String quantityText = coffeeQuantity + " " + myFavouriteUnitText;
            ((TextView) row.findViewById(R.id.tvCoffeeQuantity)).setText(quantityText);
        }

        // TEA
        ((TextView) row.findViewById(R.id.tvLblTea)).setText(String.valueOf(cell.getCycleDays().get(0).getNumTea()));
        if(cell.getCycleDays().get(0).getTeaQuantity() > 0) {
            int teaQuantity = Utils.INSTANCE.convertLiquidVolumeFromMlTo(myFavouriteUnit, cell.getCycleDays().get(0).getTeaQuantity());
            String quantityText = teaQuantity + " " + myFavouriteUnitText;
            ((TextView) row.findViewById(R.id.tvTeaQuantity)).setText(quantityText);
        }

        // CARBONATED
        ((TextView) row.findViewById(R.id.tvLblCarbonated)).setText(String.valueOf(cell.getCycleDays().get(0).getNumCarbonated()));
        if(cell.getCycleDays().get(0).getCarbonatedQuantity() > 0){
            int carbonatedQuantity = Utils.INSTANCE.convertLiquidVolumeFromMlTo(myFavouriteUnit, cell.getCycleDays().get(0).getCarbonatedQuantity());
            String quantityText = carbonatedQuantity + " " + myFavouriteUnitText;
            ((TextView) row.findViewById(R.id.tvCarbonatedQuantity)).setText(quantityText);
        }

        // ALCOHOL
        ((TextView) row.findViewById(R.id.tvLblAlcohol)).setText(String.valueOf(cell.getCycleDays().get(0).getNumAlcohol()));
        if(cell.getCycleDays().get(0).getAlcoholQuantity() > 0){
            int alcoholQuantity = Utils.INSTANCE.convertLiquidVolumeFromMlTo(myFavouriteUnit, cell.getCycleDays().get(0).getAlcoholQuantity());
            String quantityText = alcoholQuantity + " " + myFavouriteUnitText;
            ((TextView) row.findViewById(R.id.tvAlcoholQuantity)).setText(quantityText);
        }

        // NON CARBONATED
        ((TextView) row.findViewById(R.id.tvLblNonCarbonated)).setText(String.valueOf(cell.getCycleDays().get(0).getNumNonCarbonated()));
        if(cell.getCycleDays().get(0).getNonCarbonatedQuantity() > 0){
            int nonCarbonatedQuantity = Utils.INSTANCE.convertLiquidVolumeFromMlTo(myFavouriteUnit, cell.getCycleDays().get(0).getNonCarbonatedQuantity());
            String quantityText = nonCarbonatedQuantity + " " + myFavouriteUnitText;
            ((TextView) row.findViewById(R.id.tvNonCarbonatedQuantity)).setText(quantityText);
        }

        // WATER
        ((TextView) row.findViewById(R.id.tvLblWater)).setText(String.valueOf(cell.getCycleDays().get(0).getNumWater()));
        if(cell.getCycleDays().get(0).getWaterQuantity() > 0){
            int waterCarbonatedQuantity = Utils.INSTANCE.convertLiquidVolumeFromMlTo(myFavouriteUnit, cell.getCycleDays().get(0).getWaterQuantity());
            String quantityText = waterCarbonatedQuantity + " " + myFavouriteUnitText;
            ((TextView) row.findViewById(R.id.tvWaterQuantity)).setText(quantityText);
        }

        row.findViewById(R.id.Header).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                ViewGroup v = (ViewGroup) arg0.getParent();
                View sibling = v.getChildAt(1);
                if(sibling.getVisibility() == View.VISIBLE){
                    sibling.setVisibility(View.GONE);
                }else{
                    sibling.setVisibility(View.VISIBLE);
                }
            }
        });
        if(position == 0){
            row.findViewById(R.id.body).setVisibility(View.VISIBLE);
        }

        return row;
    }

    private void configureDrinksChart(BarChart drinksChart, Cycle cycle, BarData drinksData){
        //Configures the chart
        //drinksChart.setNoDataTextDescription("You haven't drunk anything yet");
        drinksChart.setNoDataText("");
        drinksChart.getAxisLeft().setEnabled(false);
        drinksChart.getAxisLeft().setDrawLabels(false);
        drinksChart.getAxisRight().setEnabled(false);
        drinksChart.getXAxis().setEnabled(true);
        //If there are no Leaks for this cycle, draw the x labels on the drinks chart instead
        drinksChart.getXAxis().setDrawLabels(cycle.getLeaks().isEmpty());
        drinksChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        drinksChart.setDescription("");
        drinksChart.getXAxis().setDrawGridLines(false);
        drinksChart.setDoubleTapToZoomEnabled(false);
        drinksChart.setHighlightPerDragEnabled(false);
        drinksChart.setHighlightPerTapEnabled(false);
        drinksChart.getXAxis().setLabelsToSkip(0);
        drinksChart.getLegend().setEnabled(false);
        drinksChart.setBackgroundColor(Color.argb(1, 242, 242, 242));
        drinksChart.setDrawGridBackground(false);
        drinksChart.setPinchZoom(false);
        drinksChart.setScaleXEnabled(false);
        drinksChart.setDragEnabled(false);
        drinksChart.setScaleYEnabled(false);
        //drinksChart.getAxisLeft().setSpaceTop(0f);
        //drinksChart.setVisibleXRangeMaximum(96f);
        //drinksChart.setVisibleXRangeMinimum(96f);

        //Calculates the chart offsets in terms of time to properly draw the x labels using a custom formatter
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(cycle.getStartDate());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        int offset = (int) ((cycle.getStartDate().getTime() - calendar.getTimeInMillis()) / 1000);  // seconds
        // FRA: I think that the (offset/60/15) is to get the quarter of hour: seconds->minutes->quarters
        CustomAxisFormatter formatter = new CustomAxisFormatter((offset/60)/15);
        drinksChart.getXAxis().setValueFormatter(formatter);

        //Sets the data of the chart and draws it
        drinksChart.setData(drinksData);

        //Sets limit lines to indicate the different days of the cycle.
        //let day1Line = ChartLimitLine(limit: 24 * 4 * 12, label: "CycleDay 1")
//            let day2Line = ChartLimitLine(limit: 24 * 4, label: "CycleDay 2")
//            let day3Line = ChartLimitLine(limit: 24 * 4 * 2 * 8, label: "CycleDay 3")
//            //drinksChart.xAxis.addLimitLine(day1Line)
//            drinksChart.xAxis.addLimitLine(day2Line)
//            drinksChart.xAxis.addLimitLine(day3Line)
//            drinksChart.xAxis.drawLimitLinesBehindDataEnabled = false
    }

    private void configureLeaksCharts(ScatterChart leaksChart, ScatterChart activityChart, Cycle cycle, ScatterData leaksData, ScatterData activityData) {
        //leaksChart.setNoDataTextDescription("You haven't had any leak yet");
        leaksChart.setNoDataText("");
        leaksChart.getAxisLeft().setEnabled(false);
        leaksChart.getAxisLeft().setDrawLabels(false);
        leaksChart.getAxisRight().setEnabled(false);
        leaksChart.getXAxis().setEnabled(true);
        //If there are no Leaks for this cycle, draw the x labels on the drinks chart instead
        leaksChart.getXAxis().setDrawLabels(false);
        leaksChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        leaksChart.setDescription("");
        leaksChart.getXAxis().setDrawGridLines(false);
        leaksChart.setDoubleTapToZoomEnabled(false);
        leaksChart.setHighlightPerDragEnabled(false);
        leaksChart.setHighlightPerTapEnabled(false);
        leaksChart.getXAxis().setLabelsToSkip(0);
        leaksChart.getLegend().setEnabled(false);
        leaksChart.setBackgroundColor(Color.argb(1, 242, 242, 242));
        leaksChart.setDrawGridBackground(false);
        leaksChart.setPinchZoom(false);
        leaksChart.setScaleXEnabled(false);
        leaksChart.setDragEnabled(false);
        leaksChart.setScaleYEnabled(false);
        leaksChart.getAxisLeft().setSpaceTop(50f);


        activityChart.setNoDataTextDescription("");
        activityChart.setNoDataText("");
        activityChart.getAxisLeft().setEnabled(false);
        activityChart.getAxisLeft().setDrawLabels(false);
        activityChart.getAxisRight().setEnabled(false);
        activityChart.getXAxis().setEnabled(true);
        //If there are no Leaks for this cycle, draw the x labels on the drinks chart instead
        activityChart.getXAxis().setDrawLabels(!cycle.getLeaks().isEmpty());
        activityChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        activityChart.setDescription("");
        activityChart.getXAxis().setDrawGridLines(false);
        activityChart.setDoubleTapToZoomEnabled(false);
        activityChart.setHighlightPerDragEnabled(false);
        activityChart.setHighlightPerTapEnabled(false);
        activityChart.getXAxis().setLabelsToSkip(0);
        activityChart.getLegend().setEnabled(false);
        activityChart.setBackgroundColor(Color.argb(1, 242, 242, 242));
        activityChart.setDrawGridBackground(false);
        activityChart.setPinchZoom(false);
        activityChart.setScaleXEnabled(false);
        activityChart.setDragEnabled(false);
        activityChart.setScaleYEnabled(false);
        activityChart.getAxisLeft().setSpaceTop(20f);

        //Calculates the chart offsets in terms of time to properly draw the x labels using a custom formatter
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(cycle.getStartDate());
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        int offset = (int) ((cycle.getStartDate().getTime() - calendar.getTimeInMillis()) / 1000);  // seconds
        // FRA: I think that the (offset/60/15) is to get the quarter of hour: seconds->minutes->quarters
        CustomAxisFormatter formatter = new CustomAxisFormatter((offset/60)/15);
        activityChart.getXAxis().setValueFormatter(formatter);

        //Sets the data of the chart and draws it
        leaksChart.setData(leaksData);
        activityChart.setData(activityData);
    }
}
