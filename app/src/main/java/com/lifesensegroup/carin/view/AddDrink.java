package com.lifesensegroup.carin.view;

/**
 * Created by Enric Mayas Márquez on 12/01/16.
 * Copyright (C) 2016 Zinc
 */

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatButton;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.support.v7.widget.AppCompatTextView;
import android.util.Log;
import android.util.Pair;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.App;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.util.Broadcast;

import java.util.Calendar;
import java.util.Date;

import io.realm.Realm;

public class AddDrink extends AppCompatActivity {

    private boolean coffeeTapped = false;
    private boolean teaTapped = false;
    private boolean carbonatedTapped = false;
    private boolean alcoholTapped = false;
    private boolean nonCarbonatedTapped = false;
    private boolean waterTapped = false;

    private String drinkTapped = "";

    private View viewTapped;

    private AppCompatTextView tvDrinkQuantity;

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private AppCompatImageView imgConnected;

    private AppCompatImageButton btnClose;

    private AppCompatButton btnEnter;

    private AppCompatButton btnCoffee, btnTea, btnCarbonated, btnAlcohol, btnNonCarbonated, btnWater;
    private RelativeLayout coffeeLayout, teaLayout, carbonatedLayout, alcoholLayout, nonCarbonatedLayout, waterlayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_drink);

        ((TimePicker) findViewById(R.id.drinkDate)).setIs24HourView(true);
        ((TimePicker) findViewById(R.id.drinkDate)).setDescendantFocusability(TimePicker.FOCUS_BLOCK_DESCENDANTS);
        tvDrinkQuantity = findViewById(R.id.tvDrinkQuantity);
        imgConnected = findViewById(R.id.imgConnected);

        btnClose = findViewById(R.id.btnClose);
        btnEnter = findViewById(R.id.btnEnter);

        btnCoffee = findViewById(R.id.btnCoffee);
        btnTea = findViewById(R.id.btnTea);
        btnCarbonated = findViewById(R.id.btnCarbonated);
        btnAlcohol = findViewById(R.id.btnAlcohol);
        btnNonCarbonated = findViewById(R.id.btnNonCarbonated);
        btnWater = findViewById(R.id.btnWater);

        coffeeLayout = findViewById(R.id.coffeeLayout);
        teaLayout = findViewById(R.id.teaLayout);
        carbonatedLayout = findViewById(R.id.carbonatedLayout);
        alcoholLayout = findViewById(R.id.alcoholLayout);
        nonCarbonatedLayout = findViewById(R.id.nonCarbonatedLayout);
        waterlayout = findViewById(R.id.waterLayout);

        setButtonsListeners();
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

    private void setButtonsListeners(){
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnCoffee.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                coffeeTapped();
            }
        });

        btnTea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                teaTapped();
            }
        });

        btnCarbonated.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                carbonatedTapped();
            }
        });

        btnAlcohol.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                alcoholTapped();
            }
        });

        btnNonCarbonated.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nonCarbonatedTapped();
            }
        });

        btnWater.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                waterTapped();
            }
        });

        btnEnter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enterTapped();
            }
        });

        tvDrinkQuantity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showKeyboard();
            }
        });
    }

    private void clearAllDrinks(){
        coffeeTapped = false;
        teaTapped = false;
        carbonatedTapped = false;
        alcoholTapped = false;
        nonCarbonatedTapped = false;
        waterTapped = false;
        drinkTapped = "";
        if(viewTapped != null) {
            viewTapped.setBackgroundColor(Color.WHITE);
        }
        InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(tvDrinkQuantity.getWindowToken(), 0);
    }

    public void coffeeTapped() {
        clearAllDrinks();
        coffeeTapped = true;
        drinkTapped = "Coffee";
        coffeeLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = coffeeLayout;
    }
    public void teaTapped() {
        clearAllDrinks();
        teaTapped = true;
        drinkTapped = "Tea";
        teaLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = teaLayout;
    }
    public void carbonatedTapped() {
        clearAllDrinks();
        carbonatedTapped = true;
        drinkTapped = "Carbonated";
        carbonatedLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = carbonatedLayout;
    }
    public void alcoholTapped() {
        clearAllDrinks();
        alcoholTapped = true;
        drinkTapped = "Alcohol";
        alcoholLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = alcoholLayout;
    }
    public void nonCarbonatedTapped() {
        clearAllDrinks();
        nonCarbonatedTapped = true;
        drinkTapped = "NonCarbonated";
        nonCarbonatedLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = nonCarbonatedLayout;
    }
    public void waterTapped() {
        clearAllDrinks();
        waterTapped = true;
        drinkTapped = "Water";
        waterlayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = waterlayout;
    }

    public void enterTapped() {
        String message = "";
        String input = tvDrinkQuantity.getText().toString();
        Pair<Cycle, Realm> res = DBManager.getInstance().getLastCycle(getApplicationContext());
        boolean cycleFinished = res.first.isFinished();
        res.second.close();
        int duration = Toast.LENGTH_SHORT;
        if(!input.equals("")){
            try {
                int quantity = Integer.valueOf(input);
                if(quantity <= 0) {
                    message = getString(R.string.noQuantity);
                }
            }catch(NumberFormatException error){
                message = getString(R.string.noQuantity);
            }
        }else{
            message = getString(R.string.noQuantity);
        }

        if(viewTapped == null) {
            message = getString(R.string.noType);
        }

        if(cycleFinished){
            message = "The Cycle has already finished, only drinks entered during an active Cycle will appear in the Measure section";
            duration = Toast.LENGTH_LONG;
        }

        if(!message.equals("")) {
            Context context = getApplicationContext();
            CharSequence text = message;

            Toast toast = Toast.makeText(context, text, duration);
            toast.show();
        }else{
            int currentCycle = SettingsManager.getInstance().getLastCycleNumber();
            if(currentCycle != 0){
                Calendar now = Calendar.getInstance();
                TimePicker timePicker = findViewById(R.id.drinkDate);
                int[] time = {now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH), timePicker.getCurrentHour(), timePicker.getCurrentMinute()};
                TextView quantityField = findViewById(R.id.tvDrinkQuantity);
                String quantityText = quantityField.getText().toString();
                int quantity = Integer.parseInt(quantityText);

                now.set(Calendar.HOUR_OF_DAY, timePicker.getCurrentHour());
                now.set(Calendar.MINUTE, timePicker.getCurrentMinute());
                // FRA: It checks if you're adding a drink in a hour after the start of the current cycle
                if(now.getTimeInMillis() > CycleManager.getInstance().getCurrentCycleDate(getApplicationContext(), false).getTimeInMillis()) {
                    //Date date = new Date(now.getTimeInMillis());
                    DBManager.getInstance().addDrinkToLastCycle(getApplicationContext(), drinkTapped, time, quantity);
                    DBManager.getInstance().createLog("drink", quantity, new Date(), "Type: " + drinkTapped + " - Day: " + SettingsManager.getInstance().getLastCycleNumber());
                    /*
                    DBManager.getInstance().createPost(postQuantity, date, "drink_quant", getApplicationContext());
                    switch(drinkTapped){
                        case "Coffee":
                            postQuantity = 1.0f;
                            break;
                        case "Carbonated":
                            postQuantity = 2.0f;
                            break;
                        case "NonCarbonated":
                            postQuantity = 3.0f;
                            break;
                        case "Tea":
                            postQuantity = 4.0f;
                            break;
                        case "Alcohol":
                            postQuantity = 5.0f;
                            break;
                        case "Water":
                            postQuantity = 6.0f;
                            break;
                        default:
                            postQuantity = 0.0f;
                            break;
                    }
                    //DBManager.getInstance().createPost(postQuantity, date, "drink_type", getApplicationContext());

                    */
                }
                finish();
            }
        }
    }

    public void settingsTapped(View view) {
        Intent i = new Intent(getBaseContext(), Settings.class);
        startActivity(i);
    }

    public void showKeyboard(){
        View keyboardView = findViewById(R.id.lytKeyboard);
        LayoutInflater inflater = this.getLayoutInflater();
        inflater.inflate(getResources().getLayout(R.layout.add_drinks_keyboard), (ViewGroup) keyboardView);
        keyboardView.setVisibility(View.VISIBLE);
    }

    public void numberTapped(View view){
        TextView quantity = findViewById(R.id.tvDrinkQuantity);
        String viewId = getResources().getResourceName(view.getId());
        try {
            int number = Integer.valueOf(viewId.substring(viewId.length() - 1));
            String textToDisplay = quantity.getText().toString() + number;
            quantity.setText(textToDisplay);
        } catch (Exception e){
            e.printStackTrace();
            Log.d("Key number", "Key's id must have a digit at the end");
        }
    }

    public void specialKeyTapped(View view){
        TextView quantity = findViewById(R.id.tvDrinkQuantity);
        switch (view.getId()){
            case R.id.keyboardDelete:
                if(quantity.getText().length() > 0)
                    quantity.setText(quantity.getText().subSequence(0, quantity.getText().length()-1));
                break;
            case R.id.keyboardDone:
                findViewById(R.id.lytKeyboard).setVisibility(View.GONE);
                break;
            default:
                Log.d("Keyboard", "Unknown key pressed!");
                break;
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
