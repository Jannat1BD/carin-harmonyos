package com.lifesensegroup.carin.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.support.design.widget.FloatingActionButton;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AlertDialog;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.crashlytics.android.Crashlytics;
import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.model.Leak;
import com.lifesensegroup.carin.util.DBEntryType;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.DataManager;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.util.Broadcast;
import com.lifesensegroup.carin.util.Setting;
import com.lifesensegroup.carin.util.Utils;

import java.util.Date;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.fabric.sdk.android.Fabric;
import io.realm.Sort;


public class Home extends AppCompatActivity {
    private static final String TAG = "Home";
    /**
     * PROGRESS DEMO MODE that animates the progress at the start of the Home screen
     */
    private final static boolean PROGRESS_DEMO = false;

    /**
     * VIDEO DEMO MODE that allows you to go to video section even if you haven't the sensor
     */
    private final static boolean VIDEO_DEMO = false;

    /**
     * FAB UNLOCKED to freely create cycles without waiting for their end
     */
    private final static boolean FAB_UNLOCKED = false;

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    // Donut chart
    @BindView(R.id.progressDonut)
    ProgressBar progressChart;
    @BindView(R.id.tvProgressString)
    TextView progressString;
    @BindView(R.id.imgCarinLogo)
    AppCompatImageView carinLogo;

    // Buttons
    @BindView(R.id.btnMeasure)
    AppCompatImageButton measureButton;
    @BindView(R.id.btnCalendar)
    AppCompatImageButton calendarButton;
    @BindView(R.id.btnExercise)
    AppCompatImageButton exerciseButton;
    @BindView(R.id.btnAddDrink)
    AppCompatImageButton addDrinkButton;
    @BindView(R.id.btnSettings)
    AppCompatImageButton btnSettings;
    @BindView(R.id.btnTutorial)
    AppCompatImageButton btnTutorial;

    //@BindView(R.id.fabToolbarLayout) FABToolbarLayout fabLayout;
    @BindView(R.id.fabStartMeasure)
    FloatingActionButton fabStartMeasure;
    @BindView(R.id.tvProgressInfoPercentage)
    TextView progressPercentage;
    @BindView(R.id.mask)
    View mask;
    @BindView(R.id.imgConnected)
    AppCompatImageView imgConnected;
    private boolean isGerneral;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Fabric.with(this, new Crashlytics());
        setContentView(R.layout.activity_home);

        ButterKnife.bind(this);

        Utils.INSTANCE.askForAccessCoarseLocationPermission(this);

        if (!SensorManager.getInstance().bluetoothManagerIsInitialized()) {
            SensorManager.getInstance().init(getApplicationContext());
        }

        NotificationsManager.getInstance().init(getApplicationContext());

        if (SettingsManager.getInstance().get(Setting.BooleanType.IsBuildingLeak)) {
            SettingsManager.getInstance().decreaseExpectedEvent();
            SettingsManager.getInstance().set(Setting.BooleanType.IsBuildingLeak, false);
        }

        if (!SettingsManager.getInstance().get(Setting.BooleanType.HasDoneFirstConfiguration)) {
            showDoFirstConfigurationAlert();
        }

        setButtonsListeners();
    }

    private void setButtonsListeners() {
        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Home.this, Settings.class);
                startActivity(i);
            }
        });

        btnTutorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Home.this, VideoTutorials.class);
                startActivity(i);
            }
        });

        addDrinkButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (CycleManager.instance.isMeasuring()) {
                    Intent i = new Intent(Home.this, AddDrink.class);
                    startActivity(i);
                } else {
                    AlertDialog dialog = new AlertDialog.Builder(Home.this).create();
                    dialog.setTitle(getResources().getText(R.string.not_yet));
                    dialog.setMessage(getResources().getText(R.string.log_drinks_while_measuring));
                    dialog.setButton(DialogInterface.BUTTON_POSITIVE, getResources().getText(R.string.got_it), new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            dialog.dismiss();
                        }
                    });
                    dialog.show();
                }
            }
        });

        measureButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Home.this, Measure.class);
                startActivity(i);
            }
        });

        calendarButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Home.this, CycleCalendar.class);
                startActivity(i);
            }
        });

        exerciseButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkIsMeasuringDayFinished();

//                if(!((SettingsManager.getInstance().get(Setting.StringType.SensorName)).equals("") || VIDEO_DEMO)){
//                ConnectivityManager cm = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
//                NetworkInfo netInfo = cm.getActiveNetworkInfo();
//                //should check null because in air plane mode it will be null
//                if (netInfo != null && netInfo.isConnected()) {
//                    Intent i = new Intent(Home.this, Exercise.class);
//                    startActivity(i);
//                } else {
//                    Toast.makeText(Home.this, R.string.noInternetConnection, Toast.LENGTH_LONG).show();
//                }
//                } else {
//                    Toast.makeText(Home.this, getString(R.string.linkSensor), Toast.LENGTH_LONG).show();
//                }
            }
        });
    }

    Long duration1;
    Long duration2_3;
    String fibres;
    boolean isLeaked;

    private void checkIsMeasuringDayFinished() {
        Cycle lastFinishedCycle = DBManager.instance.getLastFinishedCycle(); //last finished cycle
        if (lastFinishedCycle != null) {
            if (lastFinishedCycle.isFinished()) { //is cycle finished
                if (!((SettingsManager.getInstance().get(Setting.StringType.SensorName)).equals("") || VIDEO_DEMO)) {
                    int finishedCycleNum = lastFinishedCycle.getNumber(); //finished cycle number
                    if (finishedCycleNum != 7 && ProfileManager.instance.getIntFor(ProfileManager.InfoType.Weight) < 100) {
                        if (lastFinishedCycle.getLeaks().size() > 0) { //leaks detected
                            isLeaked = true;
                            isGerneral = false;
                            List<Leak> leakList = lastFinishedCycle.getLeaks();
                            for (Leak leak : leakList) {
                                if (leak.getActivity() >= 0 && leak.getActivity() <= 2) { //Activity 1
                                    duration1 = duration1 + (DBManager.Companion.getWetTimeFor(leak));
                                } else {//Activity 2_3
                                    duration2_3 = duration1 + (DBManager.Companion.getWetTimeFor(leak));
                                }
                            }
                            if (duration1 < duration2_3) { //fast fibres
                                fibres = "Fast";
                            }
                            if (duration1 > duration2_3) { //slow fibres
                                fibres = "Slow";
                            } else { //both fibres
                                fibres = "Both";
                            }

                        } else { //no leaks detected
                            isGerneral = true;
                            isLeaked = false;
                        }
                        Intent i = new Intent(Home.this, PersionlizedExercise.class);
                        i.putExtra("general", isGerneral);
                        i.putExtra("measuring_day", finishedCycleNum);
                        i.putExtra("fibres_type", fibres);
                        i.putExtra("is_leak_detected", isLeaked);
                        startActivity(i);
                    } else {
                        Toast.makeText(Home.this, getString(R.string.weight_more_than_hundred), Toast.LENGTH_LONG).show();
                    }
                } else {
                    Toast.makeText(Home.this, getString(R.string.linkSensor), Toast.LENGTH_LONG).show();
                }
            }
        } else {
            Intent i = new Intent(Home.this, PersionlizedExercise.class);
            i.putExtra("general", true);
            i.putExtra("is_leak_detected", false);
            i.putExtra("measuring_day", 0);
            startActivity(i);
        }
    }



    private void showDoFirstConfigurationAlert() {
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
    protected void onStart() {
        super.onStart();
        // TODO disable when not testing Database! (to avoid fake logs)
        DataManager.instance.shouldSendLogsToDB();
    }

    @Override
    protected void onResume() {
        super.onResume();

        setConnectionStatusBroadcastReceiver();
        checkSensorConnectivity();

        CycleManager.instance.finishCyclesIfNeeded(); //if cycle has done then finish that cycle

        // FRA: I set the charts in a default state -> if it's your first time on the start screen there's no data to show
        if (!SettingsManager.getInstance().get(Setting.BooleanType.HasEverMeasured)) {
            setProgressChartDefault();
            setButtonsDisabled();
            mask.setVisibility(View.VISIBLE);
            mask.setEnabled(true);
        } else {
            setProgressChart();
        }
        setFabVisibility();

        SensorManager.getInstance().setSensorCommunication(this);
    }

    @Override
    protected void onPause() {
        super.onPause();

        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
    }

    // FRA: Floating Action Button made visible or not depending on the state of the current cycle (if a cycle is running, you can't start a new one)
    // FRA: Note: You must set the whole fabLayout visibility, if you set just the fab visibility some problems occur
    private void setFabVisibility() {
        /////
        if (FAB_UNLOCKED) {
            fabStartMeasure.show();
            return;
        }
        /////

        if (SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber) != 0) {
            if (CycleManager.instance.isMeasuring()) {
                fabStartMeasure.hide();
            } else {
                fabStartMeasure.show();
            }
        } else {
            fabStartMeasure.show();
        }
    }

    private void setProgressChartDefault() {
        progressChart.setProgress(0);
    }

    private void setButtonsDisabled() {
        measureButton.setEnabled(false);
        calendarButton.setEnabled(false);
        exerciseButton.setEnabled(false);
        addDrinkButton.setEnabled(false);
    }

    // Setting the value of the charts. Dimensions, colors and animationMode are set in the xml.
    // PS: Animation mode doesn't change anything in this case, I think it changes the filling mode when you have an array of values, not just one
    private void setProgressChart() {
        /////
        if (PROGRESS_DEMO) {
            setAnimatedProgress(0, 100);
            return;
        }
        /////

        Cycle lastFinishedCycle = DBManager.instance.getLastFinishedCycle();

        Log.e(TAG, "setProgressChart: " + lastFinishedCycle);
        if (lastFinishedCycle != null && lastFinishedCycle.getNumber() >= 2) {
            Log.e(TAG, "setProgressChart: " + lastFinishedCycle.isFinished() + "--->>" + lastFinishedCycle.getNumber());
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
    }

    public void setButtonsEnabled() {
        measureButton.setEnabled(true);
        calendarButton.setEnabled(true);
        exerciseButton.setEnabled(true);
        addDrinkButton.setEnabled(true);
    }

    public void exerciseTapped(View view) {
//        if(!((SettingsManager.getInstance().get(Setting.StringType.SensorName)).equals("") || VIDEO_DEMO)){
        ConnectivityManager cm = (ConnectivityManager) getApplicationContext().getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        //should check null because in air plane mode it will be null
        if (netInfo != null && netInfo.isConnected()) {
            Intent i = new Intent(getBaseContext(), Exercise.class);
            startActivity(i);
        } else {
            Toast.makeText(Home.this, R.string.noInternetConnection, Toast.LENGTH_LONG).show();
        }
//        } else {
//            Toast.makeText(Home.this, this.getString(R.string.linkSensor), Toast.LENGTH_LONG).show();
//        }
    }

    public void startMeasure() {
        if (SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber) != 0) {
            DBManager.instance.updateProgressForLastCycle();
        }
        SettingsManager.getInstance().increaseLastCycleNumber();
        int measuringDayNumber = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);
        DBManager.instance.createCycle(measuringDayNumber, new Date());
        DBManager.instance.createDBEntry(DBEntryType.MeasuringDayStarted, measuringDayNumber, new Date(), "");
        SettingsManager.getInstance().set(Setting.IntType.ExpectedEvent, 1);

        NotificationsManager.getInstance().scheduleMeasureDayNotifications(getApplicationContext());
        NotificationsManager.getInstance().scheduleDailyNotifications(getApplicationContext());

        if (!SettingsManager.getInstance().get(Setting.BooleanType.HasEverMeasured)) {
            SettingsManager.getInstance().set(Setting.BooleanType.HasEverMeasured, true);
            setButtonsEnabled();
            mask.setVisibility(View.INVISIBLE);
        }

        fabStartMeasure.hide();

        setProgressChart();

        SensorManager.getInstance().setSensorCommunication(this);
    }

    public void calendarTapped(View view) {
        Intent i = new Intent(this, CycleCalendar.class);
        startActivity(i);
    }

    // FRA: For demo mode
    private void setAnimatedProgress(final int startProgress, final int endProgress) {
        progressChart.setProgress(startProgress);
        progressPercentage.setText(String.valueOf(startProgress) + "%");

        final Handler handler = new Handler();

        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                int step = startProgress;
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                while (step < endProgress) {
                    step += 1;
                    final int newStep = step;
                    handler.post(new Runnable() {
                        @Override
                        public void run() {
                            progressChart.setProgress(newStep);
                            progressPercentage.setText(String.valueOf(newStep) + "%");
                        }
                    });
                    try {
                        Thread.sleep(80);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
        thread.start();
    }

    private void setConnectionStatusBroadcastReceiver() {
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

    private void checkSensorConnectivity() {
        if (SensorManager.getInstance().isConnected()) {
            imgConnected.setVisibility(View.VISIBLE);
        } else {
            imgConnected.setVisibility(View.INVISIBLE);
        }
    }

    public void fabTapped(View view) {
        AlertDialog dialog = new AlertDialog.Builder(this).create();
        dialog.setMessage(getResources().getText(R.string.start_measuring));
        dialog.setButton(DialogInterface.BUTTON_POSITIVE, getResources().getText(R.string.start), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                startMeasure();
            }
        });
        dialog.setButton(DialogInterface.BUTTON_NEGATIVE, getResources().getText(R.string.cancel), new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                dialog.dismiss();
            }
        });
        dialog.setCancelable(false);
        dialog.show();
    }
}
