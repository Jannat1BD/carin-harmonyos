package com.lsg.carin.view;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.github.fafaldo.fabtoolbar.widget.FABToolbarLayout;
import com.lsg.carin.R;
import com.lsg.carin.manager.CycleManager;
import com.lsg.carin.manager.DBManager;
import com.lsg.carin.manager.NotificationsManager;
import com.lsg.carin.manager.SensorManager;
import com.lsg.carin.manager.SettingsManager;
import com.lsg.carin.model.Cycle;
import com.txusballesteros.widgets.FitChart;

import java.util.Calendar;
import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Realm;


public class Home extends AppCompatActivity{

    private final int REQUEST_COARSE_LOCATION_PERMISSIONS = 001;
    private final int REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 002;

    private final float alphaBtnDisabled = 0.3f;
    private final float alphaBtnEnabled = 1f;

    // Donut charts
    @BindView(R.id.progressDonut) FitChart progressChart;

    // Charts icons
    @BindView(R.id.imgCarinLogo) ImageView carinLogo;
    @BindView(R.id.imgUnderwearIcon) ImageView underwearIcon;
    @BindView(R.id.imgCalendarIcon) ImageView calendarIcon;
    @BindView(R.id.imgPlayIcon) ImageView playIcon;
    @BindView(R.id.imgCupIcon) ImageView cupIcon;

    // Charts data
    @BindView(R.id.tvProgressValue) TextView progressValue;
    @BindView(R.id.tvPercentageSymbol) TextView percentageSymbol;
    @BindView(R.id.tvProgressString) TextView progressString;

    // Buttons
    @BindView(R.id.btnLeaks) Button leaksButton;
    @BindView(R.id.btnCalendar) Button calendarButton;
    @BindView(R.id.btnExercise) Button exerciseButton;
    @BindView(R.id.btnAddDrink) Button addDrinkButton;

    // Fab to toolbar
    @BindView(R.id.fabToolbarLayout) FABToolbarLayout fabLayout;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        int permissionCheck = ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION);
        if(permissionCheck != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(Home.this,
                    new String[]{
                            Manifest.permission.ACCESS_COARSE_LOCATION},
                    REQUEST_COARSE_LOCATION_PERMISSIONS);
        }
        permissionCheck = ContextCompat.checkSelfPermission(this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if(permissionCheck != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(Home.this,
                    new String[]{
                            Manifest.permission.WRITE_EXTERNAL_STORAGE},
                    REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS);
        }
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        SensorManager.getInstance().setDelegate(this);
        SettingsManager.getInstance().initPrefs(getApplicationContext());
        NotificationsManager.getInstance().init(getApplicationContext());
        NotificationsManager.getInstance().init(getApplicationContext());
        if(SettingsManager.getInstance().isBuildingLeak()){
            SettingsManager.getInstance().increaseExpectedEvent(-1);
            SettingsManager.getInstance().setBuildingLeak(false);
        }
        if(SettingsManager.getInstance().isFirstUse()){
            // Todo FRA: Change to Intro.class when the Intro ViewPager is completed
            Intent i = new Intent(getBaseContext(), Intro.class);
            startActivity(i);
        }

        ButterKnife.bind(this);

        overrideFonts(this, findViewById(android.R.id.content));

    }

    @Override
    protected void onStart() {
        super.onStart();
        SensorManager.getInstance().setDelegate(this);

        Pair<Cycle, Realm> res = DBManager.getInstance().getCurrentCycle(getApplicationContext());
        if(res.first != null) {
            if (!res.first.isFinished())
                SensorManager.getInstance().startSync(this);
        }
    }

    @Override
    protected void onResume(){
        super.onResume();

        CycleManager.getInstance().checkCyclesStatus(getApplicationContext());

        // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
        if(SettingsManager.getInstance().getCurrentCycle() == 0) {
            setProgressChartDefault();
            setButtonsDefault();
        }
        else {
            setProgressChart();
            setButtons();
        }
        setFabVisibility();
    }


    // FRA: Floating Action Button made visible or not depending on the state of the current cycle (if a cycle is running, you can't start a new one)
    // FRA: Note: You must set the whole fabLayout visibility, if you set just the fab visibility some problems occur
    private void setFabVisibility() {
        /*
        //fabLayout.setVisibility(View.GONE);
        Pair<Cycle, Realm> res = DBManager.getInstance().getCurrentCycle(getApplicationContext());
        if(res.first != null) {
            //long cycleDate = res.first.getDateLong();
            //long dateNow = new Date().getTime();
            //long timeDifference = dateNow - cycleDate;
            //if (timeDifference > 1000*60*60*24*CycleManager.getInstance().getDaysPerCycle()) {
            if(res.first.isFinished()){
                // Show new cycle button
                fabLayout.setVisibility(View.VISIBLE);
            } else {
                // Hide new cycle button
                fabLayout.setVisibility(View.GONE);
            }
        }else{
            // Show new cycle button
            fabLayout.setVisibility(View.VISIBLE);
        }
        res.second.close();
        */

        fabLayout.setVisibility(View.GONE);
        if(SettingsManager.getInstance().getCurrentCycle() != 0) {
            if (CycleManager.getInstance().isCurrentWeekFinished(getApplicationContext()))
                fabLayout.setVisibility(View.VISIBLE);
        } else
            fabLayout.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SensorManager.getInstance().unregisterReceiver();
    }

    private void setProgressChartDefault() {
        progressChart.setMaxValue(100);
        progressChart.setValue(0);
        progressValue.setVisibility(View.GONE);
        percentageSymbol.setVisibility(View.GONE);
        progressString.setText(R.string.Progress);
        progressChart.setAlpha(alphaBtnDisabled);
        progressString.setAlpha(alphaBtnDisabled);
        carinLogo.setAlpha(alphaBtnDisabled);
    }

    private void setButtonsDefault(){
        // Leaks
        leaksButton.setEnabled(false);
        underwearIcon.setAlpha(alphaBtnDisabled);

        // Calendar
        calendarButton.setEnabled(false);
        calendarIcon.setAlpha(alphaBtnDisabled);

        // Exercise
        exerciseButton.setEnabled(false);
        playIcon.setAlpha(alphaBtnDisabled);

        // Add drink
        addDrinkButton.setEnabled(false);
        cupIcon.setAlpha(alphaBtnDisabled);
    }

    // Setting the value of the charts. Dimensions, colors and animationMode are set in the xml.
    // PS: Animation mode doesn't change anything in this case, I think it changes the filling mode when you have an array of values, not just one
    private void setProgressChart() {

        progressValue.setVisibility(View.GONE);
        percentageSymbol.setVisibility(View.GONE);
        progressString.setText(R.string.Progress);
        progressChart.setMaxValue(100);
        progressChart.setAlpha(alphaBtnEnabled);
        progressString.setAlpha(alphaBtnEnabled);
        carinLogo.setAlpha(alphaBtnEnabled);
        // FRA: Just to draw a small colored dot, instead of leaving the circle completely empty
        progressChart.setValue(0.01f);
        // FRA: I can get the progress only after the first cycle is finished. Before, the progress doesn't exist.
        if(SettingsManager.getInstance().getCurrentCycle() > 1) {
            // FRA: Also, I have to wait for the cycle to finish before showing the progress, otherwise I'd have a progress that goes down during the day -> confusing and not good for the user
            Cycle lastFinishedCycle = DBManager.getInstance().getLastFinishedCycle(getApplicationContext());
            Log.d("LastFinishedCycleNo: ", String.valueOf(lastFinishedCycle.getNumber()));

            progressChart.setMaxValue(100);
            progressValue.setVisibility(View.VISIBLE);
            percentageSymbol.setVisibility(View.VISIBLE);
            progressString.setText(R.string.progress);
            int lastFinishedCycleProgress = lastFinishedCycle.getProgress();
            //int currentCycleProgress = DBManager.getInstance().getProgressForCurrentCycle(getContext());
            Log.d("Progress", String.valueOf(lastFinishedCycleProgress));
            progressValue.setText(String.valueOf(lastFinishedCycleProgress));
            if (lastFinishedCycleProgress != 0) {
                progressChart.setValue(lastFinishedCycleProgress);
            } else {
                progressChart.setValue(0.01f);
            }
        }
    }

    public void setButtons(){
        // Leaks
        underwearIcon.setAlpha(alphaBtnEnabled);
        leaksButton.setEnabled(true);

        // Calendar
        calendarIcon.setAlpha(alphaBtnEnabled);
        calendarButton.setEnabled(true);

        // Exercise
        playIcon.setAlpha(alphaBtnEnabled);
        exerciseButton.setEnabled(true);

        // AddDrink
        cupIcon.setAlpha(alphaBtnEnabled);
        addDrinkButton.setEnabled(true);
    }

    private void overrideFonts(final Context context, final View v) {
        try {
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    overrideFonts(context, child);
                }
            } else if (v instanceof TextView) {
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public void exerciseTapped(View view) {
        if(!SettingsManager.getInstance().isSensorEverLinked()){
            Toast.makeText(Home.this, this.getString(R.string.linkSensor), Toast.LENGTH_LONG).show();
        }else {
            ConnectivityManager cm = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo netInfo = cm.getActiveNetworkInfo();
            //should check null because in air plane mode it will be null
            if(netInfo != null && netInfo.isConnected()){
                Intent i = new Intent(getBaseContext(), Exercise.class);
                startActivity(i);
            }else{
                Toast.makeText(Home.this, R.string.noInternetConnection, Toast.LENGTH_LONG).show();
            }
        }
    }

    public void settingsTapped(View view) {
        Intent i = new Intent(getBaseContext(), Settings.class);
        startActivity(i);
    }

    public void measureTapped(View view) {
        Intent i = new Intent(getBaseContext(), Measure.class);
        startActivity(i);
    }

    public void addDrinkTapped(View view) {
        Intent i = new Intent(getBaseContext(), AddDrink.class);
        //i.putExtra("row", position);
        startActivity(i);
    }

    public void startNewCycle(View view){
        Calendar now = Calendar.getInstance();
        int time[] = {now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH), now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)};
        long dateNowLong = new Date().getTime();
        if(SettingsManager.getInstance().getCurrentCycle() != 0)
            DBManager.getInstance().updateProgressForCurrentCycle(getApplicationContext());
        SettingsManager.getInstance().increaseCurrentCycle();
        SettingsManager.getInstance().setCycleDay(1);
        DBManager.getInstance().createCycle(SettingsManager.getInstance().getCurrentCycle(), time, dateNowLong, getApplicationContext()).second.close();

        // todo FRA: commented for testing the new alarm system, thereunder
/*
        if(!SettingsManager.getInstance().getEverMeasured()) {
            SettingsManager.getInstance().setEverMeasured(true);
            NotificationsManager.getInstance().scheduleDailyNotifications(getApplicationContext());
        }
        NotificationsManager.getInstance().scheduleMeasureDayNotifications(getApplicationContext());
*/

        NotificationsManager.getInstance().scheduleMeasureDayNotifications(getApplicationContext());
        NotificationsManager.getInstance().scheduleDailyNotifications(getApplicationContext());

        fabLayout.hide();
        fabLayout.setVisibility(View.GONE);


        setProgressChart();
        setButtons();
    }

    public void coachTapped(View view) {
        Intent i = new Intent(getBaseContext(), Coach.class);
        startActivity(i);
    }

    public void showToolbar(View view){
        fabLayout.show();
    }

    public void hideToolbar(View view) {
        fabLayout.hide();
    }

    public void calendarTapped(View view) {
        Intent i = new Intent(getBaseContext(), CycleCalendar.class);
        startActivity(i);
    }

    @Override
    protected void onPause() {
        super.onPause();

        if(fabLayout.isToolbar()){
            fabLayout.hide();
        }
    }
}
