package com.lifesensegroup.carin.view;

import android.Manifest;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.ContactsContract;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.github.fafaldo.fabtoolbar.widget.FABToolbarLayout;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.DataManager;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.util.Broadcast;
import com.lifesensegroup.carin.util.Utils;

import java.util.Calendar;
import java.util.Date;

import butterknife.BindView;
import butterknife.ButterKnife;


public class Home extends AppCompatActivity{

    // PROGRESS DEMO MODE that animates the progress at the start of the Home screen
    private boolean PROGRESS_DEMO = false;

    // VIDEO DEMO MODE that alllows you to go to video section even if you haven't the sensor
    private boolean VIDEO_DEMO = false;

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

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
    @BindView(R.id.imgConnected) AppCompatImageView imgConnected;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        ButterKnife.bind(this);

        //Utils.askForAccessCoarseLocationPermission(this);
        Utils.INSTANCE.askForAccessCoarseLocationPermission(this);

        if(!SensorManager.getInstance().bluetoothManagerIsInitialized()){
            SensorManager.getInstance().init(getApplicationContext());
        }

        NotificationsManager.getInstance().init(getApplicationContext());

        // FRA: I initialize the prefs if I don't pass through the SplashScreen, where they are normally initialized
        // That happens when I launch the Home directly after pressing a notification
        if(!SettingsManager.getInstance().arePrefsInitialized()){
            SettingsManager.getInstance().initPrefs(getApplicationContext());
        }

        if(!ProfileManager.Companion.getInstance().areProfilePrefsInitialised()){
            ProfileManager.Companion.getInstance().initPrefs(getApplicationContext());
        }

        if(SettingsManager.getInstance().isBuildingLeak()){
            SettingsManager.getInstance().increaseExpectedEvent(-1);
            SettingsManager.getInstance().setBuildingLeak(false);
        }

        if(!SettingsManager.getInstance().hasDoneFirstConfiguration()) {
            showDoFirstConfigurationAlert();
        }

        // TODO Enable when database ready
        isPermissionGranted();
    }

    private void showDoFirstConfigurationAlert(){
        AlertDialog dialog = new AlertDialog.Builder(this).create();
        dialog.setTitle(R.string.do_first_configuration_title);
        dialog.setMessage(getText(R.string.do_first_configuration_message));
        dialog.setButton(DialogInterface.BUTTON_POSITIVE, getText(R.string.got_it), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                Intent i = new Intent(Home.this, IntroActivity.class);
                finish();
                startActivity(i);
            }
        });
        dialog.show();
    }

    @Override
    protected void onResume(){
        super.onResume();

        setConnectionStatusBroadcastReceiver();
        checkSensorConnectivity();

        CycleManager.getInstance().checkCyclesStatus(getApplicationContext());

        // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
        if(!SettingsManager.getInstance().hasEverMeasured()) {
            setProgressChartDefault();
            setButtonsDisabled();
            mask.setVisibility(View.VISIBLE);
            mask.setEnabled(true);
        } else {
            setProgressChart();
        }
        setFabVisibility();

        SensorManager.getInstance().setSensorCommunication(this);

        // TODO Enable when database ready
        new DataManager(getApplicationContext());
    }

    @Override
    protected void onPause() {
        super.onPause();

        if(fabLayout.isToolbar()){
            fabLayout.hide();
        }

        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
    }

    public boolean isPermissionGranted() {
        if (Build.VERSION.SDK_INT >= 23) {
            if (checkSelfPermission(android.Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED) {
                return true;
            } else {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_PHONE_STATE}, 2);
                return false;
            }
        } else return true;
    }

    // FRA: Floating Action Button made visible or not depending on the state of the current cycle (if a cycle is running, you can't start a new one)
    // FRA: Note: You must set the whole fabLayout visibility, if you set just the fab visibility some problems occur
    private void setFabVisibility() {

        if(SettingsManager.getInstance().getLastCycleNumber() != 0) {
            if (CycleManager.getInstance().isMeasuring(getApplicationContext())) {
                fabLayout.setVisibility(View.GONE);
            } else {
                fabLayout.setVisibility(View.VISIBLE);
            }
        } else {
            fabLayout.setVisibility(View.VISIBLE);
        }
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

    public void exerciseTapped(View view) {
        if(!SettingsManager.getInstance().getSensorName().equals("") || VIDEO_DEMO){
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

    public void startMeasure(View view){
        Calendar now = Calendar.getInstance();
        int time[] = {now.get(Calendar.YEAR), now.get(Calendar.MONTH), now.get(Calendar.DAY_OF_MONTH), now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE)};
        long dateNowLong = new Date().getTime();
        if(SettingsManager.getInstance().getLastCycleNumber() != 0)
            DBManager.getInstance().updateProgressForCurrentCycle(getApplicationContext());
        SettingsManager.getInstance().increaseCycleNumber();
        DBManager.getInstance().createCycle(SettingsManager.getInstance().getLastCycleNumber(), time, dateNowLong, getApplicationContext()).second.close();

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

        SensorManager.getInstance().setSensorCommunication(this);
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

    // FRA: For demo mode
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
