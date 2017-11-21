package com.lsg.carin.view;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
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
import com.txusballesteros.widgets.AnimationMode;
import com.txusballesteros.widgets.FitChart;

import java.util.Calendar;
import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Realm;


public class Home extends AppCompatActivity{

    private final int REQUEST_COARSE_LOCATION_PERMISSIONS = 001;
    private final int REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 002;

    // PROGRESS DEMO MODE that animates the progress at the start of the Home screen
    private boolean PROGRESS_DEMO = false;

    // VIDEO DEMO MODE that alllows you to go to video section even if you haven't the sensor
    private boolean VIDEO_DEMO = false;

    // Donut chart
    @BindView(R.id.progressDonut) ProgressBar progressChart;
    @BindView(R.id.tvProgressString) TextView progressString;
    @BindView(R.id.imgCarinLogo) AppCompatImageView carinLogo;

    // Buttons
    @BindView(R.id.btnMeasure) AppCompatImageButton measureButton;
    @BindView(R.id.btnCalendar) AppCompatImageButton calendarButton;
    @BindView(R.id.btnExercise) AppCompatImageButton exerciseButton;
    @BindView(R.id.btnAddDrink) AppCompatImageButton addDrinkButton;

    @BindView(R.id.fabToolbarLayout) FABToolbarLayout fabLayout;
    @BindView(R.id.tvProgressInfoPercentage) TextView progressPercentage;
    @BindView(R.id.mask) View mask;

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

        //overrideFonts(this, findViewById(android.R.id.content));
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
        if(!SettingsManager.getInstance().hasEverMeasured()) {
            setProgressChartDefault();
            setButtonsDisabled();
            mask.setVisibility(View.VISIBLE);
            mask.setEnabled(true);
        }
        else {
            setProgressChart();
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

        if(SettingsManager.getInstance().getCurrentCycle() != 0) {
            if (CycleManager.getInstance().isMeasuring(getApplicationContext())) {
                fabLayout.setVisibility(View.GONE);
            } else {
                fabLayout.setVisibility(View.VISIBLE);
            }
        } else {
            fabLayout.setVisibility(View.VISIBLE);
        }


        /*
        fabLayout.setVisibility(View.GONE);
        if(SettingsManager.getInstance().getCurrentCycle() != 0) {
            if (CycleManager.getInstance().isCurrentWeekFinished(getApplicationContext()))
                fabLayout.setVisibility(View.VISIBLE);
        } else
            fabLayout.setVisibility(View.VISIBLE);
            }
            */
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        SensorManager.getInstance().unregisterReceiver();
    }

    private void setProgressChartDefault() {
        progressChart.setProgress(0);
    }

    private void setButtonsDisabled(){
        measureButton.setEnabled(false);
        calendarButton.setEnabled(false);
        exerciseButton.setEnabled(false);
        addDrinkButton.setEnabled(false);
    }

    // Setting the value of the charts. Dimensions, colors and animationMode are set in the xml.
    // PS: Animation mode doesn't change anything in this case, I think it changes the filling mode when you have an array of values, not just one
    private void setProgressChart() {
        if(!PROGRESS_DEMO) {
            Cycle lastFinishedCycle = DBManager.getInstance().getLastFinishedCycle(getApplicationContext());
            if (lastFinishedCycle != null && lastFinishedCycle.getNumber() >= 2) {
                int lastFinishedCycleProgress = lastFinishedCycle.getProgress();
                progressPercentage.setText(String.valueOf(lastFinishedCycleProgress) + "%");
                if (lastFinishedCycleProgress != 0) {
                    progressChart.setProgress(lastFinishedCycleProgress);
                } else {
                    progressChart.setProgress(1);
                }
            } else {
                progressPercentage.setVisibility(View.INVISIBLE);
                progressString.setText(R.string.progress_not_available);
                progressChart.setProgress(1);
            }

        } else {
            // DEMO MODE
            setAnimatedProgress(0, 100);
        }


    }

    public void setButtonsEnabled(){
        measureButton.setEnabled(true);
        calendarButton.setEnabled(true);
        exerciseButton.setEnabled(true);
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

        if(SettingsManager.getInstance().isSensorEverLinked() || VIDEO_DEMO){
            ConnectivityManager cm = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
            NetworkInfo netInfo = cm.getActiveNetworkInfo();
            //should check null because in air plane mode it will be null
            if(netInfo != null && netInfo.isConnected()){
                Intent i = new Intent(getBaseContext(), Exercise.class);
                startActivity(i);
            }else{
                Toast.makeText(Home.this, R.string.noInternetConnection, Toast.LENGTH_LONG).show();
            }
        } else {
            Toast.makeText(Home.this, this.getString(R.string.linkSensor), Toast.LENGTH_LONG).show();
        }

        /*
        if(!SettingsManager.getInstance().isSensorEverLinked() || !VIDEO_DEMO){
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
        */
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

        if(!SettingsManager.getInstance().hasEverMeasured()){
            SettingsManager.getInstance().setEverMeasured(true);
            setButtonsEnabled();
            mask.setVisibility(View.INVISIBLE);
        }

        fabLayout.hide();
        fabLayout.setVisibility(View.GONE);

        setProgressChart();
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

    private void setAnimatedProgress(final int startProgress, final int endProgress) {
        progressChart.setProgress(startProgress);
        progressPercentage.setText(String.valueOf(startProgress) + "%");

        final Handler handler = new Handler();

        Thread thread = new Thread(new Runnable(){
            @Override
            public void run() {
                int step = startProgress;
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                while(step<endProgress){
                    step += 1;
                    final int newStep = step;
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            progressChart.setProgress(newStep);
                            progressPercentage.setText(String.valueOf(newStep) + "%");
                        }
                    });
                    try{
                        Thread.sleep(80);
                    } catch (InterruptedException e){
                        e.printStackTrace();
                    }
                }
            }
        });
        thread.start();
    }

    @Override
    protected void onPause() {
        super.onPause();

        if(fabLayout.isToolbar()){
            fabLayout.hide();
        }
    }
}
