package com.lifesensegroup.carin.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.widget.ListView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.ScatterChart;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.ScatterData;
import com.github.mikephil.charting.data.ScatterDataSet;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.github.mikephil.charting.interfaces.datasets.IScatterDataSet;
import com.github.mikephil.charting.utils.Utils;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.ChartAdapter;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.model.CycleDay;
import com.lifesensegroup.carin.model.Drink;
import com.lifesensegroup.carin.model.Leak;
import com.lifesensegroup.carin.model.MeasureCell;
import com.lifesensegroup.carin.util.Broadcast;

import java.util.ArrayList;
import java.util.Calendar;

import io.realm.Realm;
import io.realm.RealmList;
import io.realm.RealmResults;
import io.realm.Sort;

public class Measure extends AppCompatActivity {

    private BarChart drinksChart;
    private ScatterChart leaksChart;
    private ScatterChart activityChart;

    private AppCompatImageView imgConnected;

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private AppCompatImageButton btnClose, btnSettings;

    // Butterknife gives error here, why?
    /*
    @BindView(R.id.chtDrinks) BarChart drinksChart;
    @BindView(R.id.chtLeaks) ScatterChart leaksChart;
    @BindView(R.id.chtActivity) ScatterChart activityChart;
    */
    private static ArrayList<MeasureCell> cells;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_measure);

        drinksChart = findViewById(R.id.chtDrinks);
        leaksChart = findViewById(R.id.chtLeaks);
        activityChart = findViewById(R.id.chtActivity);
        imgConnected = findViewById(R.id.imgConnected);
        btnClose = findViewById(R.id.btnClose);
        btnSettings = findViewById(R.id.btnSettings);
        // Butterknife gives error here, why?
        // ButterKnife.bind(this);
        cells = new ArrayList<>();
        Utils.init(this);
        loadCharts();

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Measure.this, Settings.class);
                startActivity(i);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        setConnectionStatusBroadcastReceiver();
        checkSensorConnectivity();
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
    }

    protected void populateList(ArrayList<MeasureCell> cells){
        ChartAdapter adapter = new ChartAdapter(this, R.layout.cell_measure, cells);
        ListView cellList = (ListView) findViewById(R.id.cycleMeasureList);
        cellList.setAdapter(adapter);
    }

    //Load the charts for the 1st day of the cycle
    private void loadCharts(){
        //chartsView.backgroundColor = UIColor(white: 0.95, alpha: 1.0)
        //chartsView.contentSize.width = 2164 //1062
                //chartsView.contentSize.height = 200
                //chartsView.scrollEnabled = true
                //drinksChart.bounds = chartsView.bounds
                // drinksChart.frame.size.width = chartsView.frame.width
                //chartsView.setContentOffset(CGPoint.init(x: 1062, y: 200), animated: true)
        Pair<RealmResults<Cycle>, Realm> res = DBManager.getInstance().getCycles(false, getApplicationContext());
        RealmResults<Cycle> cycles = res.first.sort("number", Sort.DESCENDING);
        for(Cycle cycle: cycles) {
            MeasureCell cell = new MeasureCell();
            cell.setCycleNumber(cycle.getNumber());
            loadDrinksChart(cycle, cell);
            loadLeaksCharts(cycle, cell);
            cells.add(cell);
        }
        populateList(cells);
        res.second.close();
    }

    //Loads the chart regarding the drinks
    private void loadDrinksChart(Cycle cycle, MeasureCell cell) {
        //Define the values of the x axis, ranging from 0 to the number of quarters of hour in a day
        int numSteps = 24 * 4 * CycleManager.getInstance().getDaysPerCycle();
        int[] xVals = new int[numSteps+1];
        for (int i = 0; i <= numSteps; i++) {
            xVals[i] = i;
        }
        String[] stringVals = new String[numSteps+1];
        for (int i : xVals) {
            stringVals[i] = String.valueOf(i);
        }

        ArrayList<CycleDay> cycleDays = cell.getCycleDays();

        //Creates the sets, each used for a different type of drink
        ArrayList<IBarDataSet> dataSets = new ArrayList<>();
        BarDataSet waterSet = null;
        BarDataSet alcoholSet = null;
        BarDataSet carbonatedSet = null;
        BarDataSet coffeeSet = null;
        BarDataSet teaSet = null;
        BarDataSet nonCarbonatedSet = null;

        if (cycle.getDrinks().size() > 0) {
            RealmList<Drink> drinks = cycle.getDrinks();
            Calendar drinkDate = Calendar.getInstance();
            Calendar cycleDate = CycleManager.getInstance().getCycleDate(getApplicationContext(), cycle, false);
            /*cycleDate.set(Calendar.YEAR, cycle.getYear());
            cycleDate.set(Calendar.MONTH, cycle.getMonth());
            cycleDate.set(Calendar.DAY_OF_MONTH, cycle.getDay());
            cycleDate.set(Calendar.HOUR_OF_DAY, cycle.getHour());
            cycleDate.set(Calendar.MINUTE, cycle.getMinute());*/
            for (Drink drink : drinks) {
                drinkDate.set(Calendar.YEAR, drink.getYear());
                drinkDate.set(Calendar.MONTH, drink.getMonth());
                drinkDate.set(Calendar.DAY_OF_MONTH, drink.getDay());
                drinkDate.set(Calendar.HOUR_OF_DAY, drink.getHour());
                drinkDate.set(Calendar.MINUTE, drink.getMinute());
                int interval = (int) ((drinkDate.getTimeInMillis() - cycleDate.getTimeInMillis()) / 1000);
                interval = (interval/60)/15;
                int drinkDay = drink.getCycleDay();
                BarEntry entry;
                switch (drink.getType()) {
                    case "Tea":
                        int quantity = drink.getQuantity();
                        cycleDays.get(drinkDay).increaseNumTea();
                        cycleDays.get(drinkDay).increaseTeaQuantity(quantity);
                        entry = new BarEntry(quantity, interval);
                        if (teaSet != null) {
                            teaSet.addEntry(entry);
                        } else {
                            ArrayList<BarEntry> entries = new ArrayList<>();
                            entries.add(entry);
                            teaSet = new BarDataSet(entries, "");
                            teaSet.setDrawValues(false);
                        }
                        break;
                    case "Water":
                        quantity = drink.getQuantity();
                        cycleDays.get(drinkDay).increaseNumWater();
                        cycleDays.get(drinkDay).increaseWaterQuantity(quantity);
                        entry = new BarEntry(quantity, interval);
                        if (waterSet != null) {
                            waterSet.addEntry(entry);
                        } else {
                            ArrayList<BarEntry> entries = new ArrayList<>();
                            entries.add(entry);
                            waterSet = new BarDataSet(entries, "");
                            waterSet.setDrawValues(false);
                        }
                        break;
                    case "Alcohol":
                        quantity = drink.getQuantity();
                        cycleDays.get(drinkDay).increaseNumAlcohol();
                        cycleDays.get(drinkDay).increaseAlcoholQuantity(quantity);
                        entry = new BarEntry(quantity, interval);
                        if (alcoholSet != null) {
                            alcoholSet.addEntry(entry);
                        } else {
                            ArrayList<BarEntry> entries = new ArrayList<>();
                            entries.add(entry);
                            alcoholSet = new BarDataSet(entries, "");
                            alcoholSet.setDrawValues(false);
                        }
                        break;
                    case "Carbonated":
                        quantity = drink.getQuantity();
                        cycleDays.get(drinkDay).increaseNumCarbonated();
                        cycleDays.get(drinkDay).increaseCarbonatedQuantity(quantity);
                        entry = new BarEntry(quantity, interval);
                        if (carbonatedSet != null) {
                            carbonatedSet.addEntry(entry);
                        } else {
                            ArrayList<BarEntry> entries = new ArrayList<>();
                            entries.add(entry);
                            carbonatedSet = new BarDataSet(entries, "");
                            carbonatedSet.setDrawValues(false);
                        }
                        break;
                    case "NonCarbonated":
                        quantity = drink.getQuantity();
                        cycleDays.get(drinkDay).increaseNumNonCarbonated();
                        cycleDays.get(drinkDay).increaseNonCarbonatedQuantity(quantity);
                        entry = new BarEntry(quantity, interval);
                        if (nonCarbonatedSet != null) {
                            nonCarbonatedSet.addEntry(entry);
                        } else {
                            ArrayList<BarEntry> entries = new ArrayList<>();
                            entries.add(entry);
                            nonCarbonatedSet = new BarDataSet(entries, "");
                            nonCarbonatedSet.setDrawValues(false);
                        }
                        break;
                    case "Coffee":
                        quantity = drink.getQuantity();
                        cycleDays.get(drinkDay).increaseNumCoffee();
                        cycleDays.get(drinkDay).increaseCoffeeQuantity(quantity);
                        entry = new BarEntry(quantity, interval);
                        if (coffeeSet != null) {
                            coffeeSet.addEntry(entry);
                        } else {
                            ArrayList<BarEntry> entries = new ArrayList<>();
                            entries.add(entry);
                            coffeeSet = new BarDataSet(entries, "");
                            coffeeSet.setDrawValues(false);
                        }
                        break;
                    default:
                        Log.e("Charts", "Unknown drink type found!");
                        break;
                }
            }

            //let barSpacing: CGFloat = 10
            float barSpacing = 00f;

            if (waterSet != null) {
                dataSets.add(waterSet);
                //waterSet.setColor(R.color.lifesense_water);
                //set.barSpace = barSpacing
                waterSet.setColor(Color.rgb(141,170,175));
                waterSet.setBarSpacePercent(barSpacing);
            }
            if (teaSet != null) {
                dataSets.add(teaSet);
                //teaSet.setColor(R.color.lifesense_tea);
                teaSet.setColor(Color.rgb(83,74,84));
                teaSet.setBarSpacePercent(barSpacing);
            }
            if (carbonatedSet != null) {
                dataSets.add(carbonatedSet);
                //carbonatedSet.setColor(R.color.lifesense_carbonated);
                carbonatedSet.setColor(Color.rgb(91, 88, 91));
                carbonatedSet.setBarSpacePercent(barSpacing);
            }
            if (nonCarbonatedSet != null) {
                dataSets.add(nonCarbonatedSet);
                //nonCarbonatedSet.setColor(R.color.lifesense_nonCarbonated);
                nonCarbonatedSet.setColor(Color.rgb(103,35,102));
                nonCarbonatedSet.setBarSpacePercent(barSpacing);
            }
            if (alcoholSet != null) {
                dataSets.add(alcoholSet);
                //alcoholSet.setColor(R.color.lifesense_alcohol);
                alcoholSet.setColor(Color.rgb(186,82,119));
                alcoholSet.setBarSpacePercent(barSpacing);
            }
            if (coffeeSet != null) {
                dataSets.add(coffeeSet);
                //coffeeSet.setColor(R.color.lifesense_coffee);
                coffeeSet.setColor(Color.rgb(88,51,91));
                coffeeSet.setBarSpacePercent(barSpacing);
            }

            BarData drinksData = new BarData(stringVals, dataSets);
            cell.setDrinksData(drinksData);

            cell.setCycleDays(cycleDays);
        }
    }

    private void loadLeaksCharts(Cycle cycle, MeasureCell cell) {
        //Define the values of the x axis, ranging from 0 to the number of quarters of hour in a day
        int numSteps = 24 * 4 * CycleManager.getInstance().getDaysPerCycle();
        int[] xVals = new int[numSteps+1];
        for (int i = 0; i <= numSteps; i++) {
            xVals[i] = i;
        }
        String[] stringVals = new String[numSteps+1];
        for (int i : xVals) {
            stringVals[i] = String.valueOf(i);
        }

        //Creates the sets, each used for a different type of drink
        ArrayList<IScatterDataSet> dataSets = new ArrayList<>();
        ScatterDataSet firstDropsSet = null;
        ScatterDataSet fullLeakSet = null;

        ArrayList<IScatterDataSet> activitySets = new ArrayList<>();
        ScatterDataSet activitySet = null;
        ScatterDataSet noActivitySet = null;
        
        ArrayList<CycleDay> cycleDays = cell.getCycleDays();

        float lowValue = 1.0f;
        float midValue = 2.0f;
        float highValue = 3.0f;

        if (cycle.getLeaks().size() > 0) {
            RealmList<Leak> leaks = cycle.getLeaks();
            Calendar leakDate = Calendar.getInstance();
            Calendar cycleDate = CycleManager.getInstance().getCycleDate(getApplicationContext(), cycle, false);
            /*cycleDate.set(Calendar.YEAR, cycle.getYear());
            cycleDate.set(Calendar.MONTH, cycle.getMonth());
            cycleDate.set(Calendar.DAY_OF_MONTH, cycle.getDay());
            cycleDate.set(Calendar.HOUR_OF_DAY, cycle.getHour());
            cycleDate.set(Calendar.MINUTE, cycle.getMinute());*/
            for (Leak leak : leaks) {
                leakDate.set(Calendar.YEAR, leak.getYear());
                leakDate.set(Calendar.MONTH, leak.getMonth());
                leakDate.set(Calendar.DAY_OF_MONTH, leak.getDay());
                leakDate.set(Calendar.HOUR_OF_DAY, leak.getHour());
                leakDate.set(Calendar.MINUTE, leak.getMinute());
                CycleDay cycleDay = cycleDays.get(leak.getCycleDay());
                cell.increaseNumLeaks();
                //// FRA: Added this to increase the number of the specific type of leak
                if(leak.isFirstDrops()){
                    cell.increaseNumDroplets();
                }
                else{
                    cell.increaseNumTrickles();
                }
                ////
                int interval = (int) ((leakDate.getTimeInMillis() - cycleDate.getTimeInMillis()) / 1000);
                interval = (interval / 60) / 15;
                Entry entry = new Entry(1.0f, interval);
                if (leak.isFirstDrops()) {
                    cycleDay.increaseNumFirstDrops();
                    if (firstDropsSet != null) {
                        firstDropsSet.addEntry(entry);
                    } else {
                        ArrayList<Entry> entries = new ArrayList<>();
                        entries.add(entry);
                        firstDropsSet = new ScatterDataSet(entries, "");
                        firstDropsSet.setDrawValues(false);
                    }
                } else {
                    cycleDay.increaseNumFullLeaks();
                    if (fullLeakSet != null) {
                        fullLeakSet.addEntry(entry);
                    } else {
                        ArrayList<Entry> entries = new ArrayList<>();
                        entries.add(entry);
                        fullLeakSet = new ScatterDataSet(entries, "");
                        fullLeakSet.setDrawValues(false);
                    }
                }
                if(leak.getActivity() >= 0 && leak.getActivity() <= 2) {
                    ArrayList<Entry> lowEntries = new ArrayList<>();
                    ArrayList<Entry> highEntries = new ArrayList<>();
                    lowEntries.add(new Entry(midValue, interval));
                    lowEntries.add(new Entry(highValue, interval));
                    highEntries.add(new Entry(lowValue, interval));
                    if (activitySet != null) {
                        for (Entry aux_entry : highEntries) {
                            activitySet.addEntry(aux_entry);
                        }
                    } else {
                        activitySet = new ScatterDataSet(highEntries, "");
                        activitySet.setDrawValues(false);
                    }
                    if (noActivitySet != null) {
                        for (Entry aux_entry : lowEntries) {
                            noActivitySet.addEntry(aux_entry);
                        }
                    } else {
                        noActivitySet = new ScatterDataSet(lowEntries, "");
                        noActivitySet.setDrawValues(false);
                    }
                }else if(leak.getActivity() > 40) {
                    ArrayList<Entry> highEntries = new ArrayList<>();
                    highEntries.add(new Entry(midValue, interval));
                    highEntries.add(new Entry(lowValue, interval));
                    highEntries.add(new Entry(highValue, interval));
                    if (activitySet != null) {
                        for (Entry aux_entry : highEntries) {
                            activitySet.addEntry(aux_entry);
                        }
                    } else {
                        activitySet = new ScatterDataSet(highEntries, "");
                        activitySet.setDrawValues(false);
                    }
                }else{
                    ArrayList<Entry> lowEntries = new ArrayList<>();
                    ArrayList<Entry> highEntries = new ArrayList<>();
                    highEntries.add(new Entry(midValue, interval));
                    lowEntries.add(new Entry(highValue, interval));
                    highEntries.add(new Entry(lowValue, interval));
                    if (activitySet != null) {
                        for (Entry aux_entry : highEntries) {
                            activitySet.addEntry(aux_entry);
                        }
                    } else {
                        activitySet = new ScatterDataSet(highEntries, "");
                        activitySet.setDrawValues(false);
                    }
                    if (noActivitySet != null) {
                        for (Entry aux_entry : lowEntries) {
                            noActivitySet.addEntry(aux_entry);
                        }
                    } else {
                        noActivitySet = new ScatterDataSet(lowEntries, "");
                        noActivitySet.setDrawValues(false);
                    }
                }
            }

            //let barSpacing: CGFloat = 10
            float barSpacing = 0f;
            if (firstDropsSet != null) {
                dataSets.add(firstDropsSet);
                firstDropsSet.setScatterShape(ScatterChart.ScatterShape.HALFDROP);
                firstDropsSet.setColor(R.color.lifesense_light_green);
                //firstDropsSet.setBarSpacePercent(barSpacing);
            }
            if (fullLeakSet != null) {
                dataSets.add(fullLeakSet);
                fullLeakSet.setScatterShape(ScatterChart.ScatterShape.DROP);
                //set.barSpace = barSpacing
                int i = R.color.lifesense_dark_green;
                fullLeakSet.setColor(R.color.lifesense_dark_green);
                //fullLeakSet.setBarSpacePercent(barSpacing);
            }


            float activityBarSize = 12.0f;
            if (noActivitySet != null) {
                activitySets.add(noActivitySet);
                // carbonatedSet.setColor(R.color.lifesense_carbonated);
                noActivitySet.setColor(Color.rgb(209, 209, 209));
                noActivitySet.setScatterShapeSize(activityBarSize);
            }
            if (activitySet != null) {
                activitySets.add(activitySet);
                //nonCarbonatedSet.setColor(R.color.lifesense_nonCarbonated);
                activitySet.setColor(Color.rgb(99,51,84));
                activitySet.setScatterShapeSize(activityBarSize);
            }

            ScatterData leaksData = new ScatterData(stringVals, dataSets);
            ScatterData activityData = new ScatterData(stringVals, activitySets);

            cell.setLeaksData(leaksData);
            cell.setActivityData(activityData);
        }

    }

    private void setConnectionStatusBroadcastReceiver(){
        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                checkSensorConnectivity();
            }
        };
        intentFilter = new IntentFilter();
        intentFilter.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name());
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver, intentFilter);
    }

    private void checkSensorConnectivity(){
        if(SensorManager.getInstance().isConnected()){
            imgConnected.setVisibility(View.VISIBLE);
        } else {
            imgConnected.setVisibility(View.INVISIBLE);
        }
    }
}
