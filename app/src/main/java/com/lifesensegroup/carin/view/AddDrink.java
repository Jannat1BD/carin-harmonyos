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
import android.support.v7.widget.AppCompatEditText;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RelativeLayout;
import android.widget.Spinner;
import android.widget.TimePicker;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.util.DBEntryType;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.util.Broadcast;
import com.lifesensegroup.carin.util.Setting;
import com.lifesensegroup.carin.util.Utils;

import java.util.Calendar;
import java.util.Date;

public class AddDrink extends AppCompatActivity {

    private String drinkTapped = "";

    private View viewTapped;

    //private AppCompatTextView tvDrinkQuantity;

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private AppCompatImageView imgConnected;

    private AppCompatImageButton btnClose;

    private AppCompatButton btnEnter;

    private AppCompatButton btnCoffee, btnTea, btnCarbonated, btnAlcohol, btnNonCarbonated, btnWater;
    private RelativeLayout coffeeLayout, teaLayout, carbonatedLayout, alcoholLayout, nonCarbonatedLayout, waterlayout;

    private TimePicker datePicker;
    private Spinner spinnerVolumeUnit;
    private AppCompatEditText txtDrinkQuantity;
    private static final String TAG = "AddDrink";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_drink);

        datePicker = findViewById(R.id.drinkDate);
        //tvDrinkQuantity = findViewById(R.id.tvDrinkQuantity);
        txtDrinkQuantity = findViewById(R.id.txtDrinkQuantity);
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

        datePicker.setIs24HourView(true);
        datePicker.setDescendantFocusability(TimePicker.FOCUS_BLOCK_DESCENDANTS);

        spinnerVolumeUnit = findViewById(R.id.spinnerVolumeUnit);

        setSpinnerVolumeUnit();

        setButtonsListeners();

        txtDrinkQuantity.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                if(!hasFocus){
                    Utils.INSTANCE.hideKeyboard(v);
                }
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

    private void setSpinnerVolumeUnit(){
        ArrayAdapter arrayAdapter = ArrayAdapter.createFromResource(this, R.array.liquid_volume_units_spinner, R.layout.custom_spinner);
        spinnerVolumeUnit.setAdapter(arrayAdapter);
        spinnerVolumeUnit.setSelection(SettingsManager.getInstance().get(Setting.IntType.FavouriteLiquidVolumeUnit));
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

        /*
        tvDrinkQuantity.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showKeyboard();
            }
        });
        */
    }

    private void clearAllDrinks(){
        drinkTapped = "";
        if(viewTapped != null) {
            viewTapped.setBackgroundColor(Color.WHITE);
        }
        //InputMethodManager imm = (InputMethodManager)getSystemService(Context.INPUT_METHOD_SERVICE);
        //imm.hideSoftInputFromWindow(tvDrinkQuantity.getWindowToken(), 0);
    }

    public void coffeeTapped() {
        clearAllDrinks();
        drinkTapped = "Coffee";
        coffeeLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = coffeeLayout;
    }
    public void teaTapped() {
        clearAllDrinks();
        drinkTapped = "Tea";
        teaLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = teaLayout;
    }
    public void carbonatedTapped() {
        clearAllDrinks();
        drinkTapped = "Carbonated";
        carbonatedLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = carbonatedLayout;
    }
    public void alcoholTapped() {
        clearAllDrinks();
        drinkTapped = "Alcohol";
        alcoholLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = alcoholLayout;
    }
    public void nonCarbonatedTapped() {
        clearAllDrinks();
        drinkTapped = "NonCarbonated";
        nonCarbonatedLayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = nonCarbonatedLayout;
    }
    public void waterTapped() {
        clearAllDrinks();
        drinkTapped = "Water";
        waterlayout.setBackgroundColor(Color.parseColor("#FFE5E5E5"));
        viewTapped = waterlayout;
    }

    public void enterTapped() {
        String message = "";
        String input = txtDrinkQuantity.getText().toString();
        Cycle cycle = DBManager.instance.getLastCycle();
        if(cycle == null) return;
        boolean cycleFinished = cycle.isFinished();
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

        if(cycleFinished){ //if last cycle is finished
            message = "The Cycle has already finished, only drinks entered during an active Cycle will appear in the Measure section";
            duration = Toast.LENGTH_LONG;
        }

        if(!message.equals("")) { //for showing toast(common method of toast)
            Context context = getApplicationContext();
            CharSequence text = message;

            Toast toast = Toast.makeText(context, text, duration);
            toast.show();
        }else{ //drink type and amount is entered by user
            int currentCycle = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber); //current cycle number
            if(currentCycle != 0){
                String quantityText = txtDrinkQuantity.getText().toString();
                int quantity = Integer.parseInt(quantityText);

                // I convert the quantity to ML unit
                // IMPORTANT: Keep the same order in the array string for the spinner and in the LiquidVolumeUnit map
                quantity = Utils.INSTANCE.convertLiquidVolumeToMlFrom(Utils.LiquidVolumeUnit.values()[spinnerVolumeUnit.getSelectedItemPosition()], quantity);

                //by default set current time into select time
                Calendar now = Calendar.getInstance();
                now.set(Calendar.HOUR_OF_DAY, datePicker.getCurrentHour());
                now.set(Calendar.MINUTE, datePicker.getCurrentMinute());
                Date dateNow = now.getTime();

                Log.e(TAG, "enterTapped: "+dateNow+"--->>"+DBManager.instance.getLastCycle().getNumber() );
                Log.e(TAG, "enterTapped: "+DBManager.instance.getLastCycle().getStartDate()+"--->>"+DBManager.instance.getLastCycle().getEndDate() );
                
                // FRA: It checks if you're adding a drink in a hour after the start of the current cycle
                if(dateNow.after(DBManager.instance.getLastCycle().getStartDate())){ //get last cycle start date time (if today date is gretater than lastcycle start date)
                    Log.e(TAG, "enterTapped: add drink to Last cycle" );
                    DBManager.instance.addDrinkToLastCycle(drinkTapped, quantity, dateNow); //add drink to last cycle
                    //save value into main dbentry table
                    DBManager.instance.createDBEntry(DBEntryType.Drink, quantity, dateNow, "Type: " + drinkTapped + " - Day: " + String.valueOf(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber)));
                }
                //set volume unit type into spinner(saving last selected spinner value into enum)
                SettingsManager.getInstance().set(Setting.IntType.FavouriteLiquidVolumeUnit, spinnerVolumeUnit.getSelectedItemPosition());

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
        String viewId = getResources().getResourceName(view.getId());
        try {
            int number = Integer.valueOf(viewId.substring(viewId.length() - 1));
            String textToDisplay = txtDrinkQuantity.getText().toString() + number;
            txtDrinkQuantity.setText(textToDisplay);
        } catch (Exception e){
            e.printStackTrace();
            Log.d("Key number", "Key's id must have a digit at the end");
        }
    }

    public void specialKeyTapped(View view){
        switch (view.getId()){
            case R.id.keyboardDelete:
                if(txtDrinkQuantity.getText().length() > 0)
                    txtDrinkQuantity.setText(txtDrinkQuantity.getText().subSequence(0, txtDrinkQuantity.getText().length()-1));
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
