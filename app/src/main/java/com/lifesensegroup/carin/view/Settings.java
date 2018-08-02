package com.lifesensegroup.carin.view;

import android.Manifest;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.support.annotation.NonNull;
import android.support.v4.content.ContextCompat;
import android.support.v4.content.FileProvider;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatButton;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.support.v7.widget.AppCompatTextView;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.util.DBEntryType;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;
import com.lifesensegroup.carin.util.Broadcast;
import com.lifesensegroup.carin.util.Setting;
import com.lifesensegroup.carin.util.Utils;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Sort;

public class Settings extends AppCompatActivity {

    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    @BindView(R.id.tvSensorConnectionStatus) AppCompatTextView tvSensorConnectionStatus;
    @BindView(R.id.tvSyncTime) AppCompatTextView tvSyncTime;
    @BindView(R.id.stopMeasureMask) FrameLayout stopMeasureMask;
    @BindView(R.id.imgConnected) AppCompatImageView imgConnected;
    @BindView(R.id.btnClose) AppCompatImageButton btnClose;
    @BindView(R.id.btnAbout) AppCompatButton btnAbout;
    @BindView(R.id.btnStopMeasure) AppCompatButton btnStopMeasure;
    @BindView(R.id.btnSendSummary) AppCompatButton btnSendSummary;
    @BindView(R.id.btnSendAllNotifs) AppCompatButton btnSendAllNotifs;
    @BindView(R.id.btnSendMeasureDayNotifs) AppCompatButton btnSendMeasureDayNotifs;
    @BindView(R.id.btnKeepItQuiet) AppCompatButton btnKeepItQuiet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        ButterKnife.bind(this);

        switch(SettingsManager.getInstance().get(Setting.IntType.NotificationFilter)){
            case NotificationsManager.NO_NOTIFICATIONS:
                findViewById(R.id.chkNoNotifs).setVisibility(View.VISIBLE);
                break;
            case NotificationsManager.ONLY_MEASURE_DAY:
                findViewById(R.id.chkReminders).setVisibility(View.VISIBLE);
                break;
            case NotificationsManager.ALL_NOTIFICATIONS:
                findViewById(R.id.chkAllNotifs).setVisibility(View.VISIBLE);
                break;
            default:
                Log.d("Notifications", "Unknown notifications filter!");
                break;
        }

        setButtonsListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();

        setConnectionStatusBroadcastReceiver();
        checkSensorConnectivity();

        if(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber) != 0) {
            if (CycleManager.instance.isMeasuring()) {
                stopMeasureMask.setVisibility(View.GONE);
            } else {
                stopMeasureMask.setVisibility(View.VISIBLE);
            }
        } else {
            stopMeasureMask.setVisibility(View.VISIBLE);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
    }

    private void sendSummary(){
        if((ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) && Build.VERSION.SDK_INT >= 23) {
            Utils.INSTANCE.askForWriteExternalStoragePermission(this);
        } else {
            try {
                saveAndSendSummary();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        //if(requestCode == Utils.REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS){
        if(requestCode == Utils.REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS){
            if((grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                try {
                    saveAndSendSummary();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void setButtonsListeners(){
        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnAbout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Settings.this, AboutActivity.class);
                startActivity(i);
            }
        });

        btnStopMeasure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                stopMeasure();
            }
        });

        btnSendSummary.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendSummary();
            }
        });

        btnSendAllNotifs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setAllNotifs();
            }
        });

        btnSendMeasureDayNotifs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setMeasureDayNotifs();
            }
        });

        btnKeepItQuiet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setKeepItQuiet();
            }
        });
    }

    private void saveAndSendSummary() throws IOException {
        String state = Environment.getExternalStorageState();
        if (!Environment.MEDIA_MOUNTED.equals(state)) {
            Toast.makeText(this, "External Storage is not available, please unplug the USB cable from your smartphone", Toast.LENGTH_LONG).show();
            return;
        }

        if (DBManager.instance.getCycles(Sort.ASCENDING).isEmpty()){
            Toast.makeText(this, R.string.no_data_to_save, Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("*/*");
        String csv = DBManager.instance.exportDataToCSV();
        if(!SettingsManager.getInstance().get(Setting.StringType.Email).equals("")) {
            String[] recipients = {SettingsManager.getInstance().get(Setting.StringType.Email)};
            intent.putExtra(Intent.EXTRA_EMAIL, recipients);
        }
        String emailSubject = getResources().getString(R.string.email_subject);
        intent.putExtra(Intent.EXTRA_SUBJECT, emailSubject);
        //File publicDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), appName);
        File publicDir = new File(Environment.getExternalStorageDirectory(), getResources().getString(R.string.app_short_name));
        if(!publicDir.exists()) {
            publicDir.mkdirs();
        }
        //String date = Utils.dateFormatYMDhms.format(new Date());
        String date = Utils.INSTANCE.getDateFormatYMDhms().format(new Date());
        String attachmentName = getResources().getString(R.string.email_attachment_name) + date + ".csv";
        File attachment = new File(publicDir, attachmentName);
        attachment.createNewFile();

        FileOutputStream outputStream = new FileOutputStream(attachment);
        outputStream.write(csv.getBytes());
        outputStream.close();

        Uri attachmentUri = FileProvider.getUriForFile(Settings.this, getPackageName() + ".provider", attachment);
        intent.putExtra(Intent.EXTRA_STREAM, attachmentUri);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, 0);
        }
    }

    private void clearCheckBoxes(){
        findViewById(R.id.chkAllNotifs).setVisibility(View.INVISIBLE);
        findViewById(R.id.chkNoNotifs).setVisibility(View.INVISIBLE);
        findViewById(R.id.chkReminders).setVisibility(View.INVISIBLE);
    }

    public void setAllNotifs(){
        ImageView checkBox = findViewById(R.id.chkAllNotifs);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().set(Setting.IntType.NotificationFilter, NotificationsManager.ALL_NOTIFICATIONS);
        }
    }

    public void setMeasureDayNotifs(){
        ImageView checkBox = findViewById(R.id.chkReminders);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().set(Setting.IntType.NotificationFilter, NotificationsManager.ONLY_MEASURE_DAY);
        }
    }

    public void setKeepItQuiet(){
        ImageView checkBox = findViewById(R.id.chkNoNotifs);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().set(Setting.IntType.NotificationFilter, NotificationsManager.NO_NOTIFICATIONS);
        }
    }

    private void stopMeasure(){
        Cycle lastCycle = DBManager.instance.getLastCycle();
        if(lastCycle != null){
            if (lastCycle.isFinished()){
                Toast.makeText(this, R.string.no_measuring, Toast.LENGTH_LONG).show();
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage(R.string.stop_measure_confirmation)
                        .setPositiveButton(R.string.stop, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {

                                int measuringDayNumber = SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber);
                                DBManager.instance.createDBEntry(DBEntryType.MeasuringDayStopped, measuringDayNumber, new Date(), "");
                                DBManager.instance.removeCycle(measuringDayNumber);
                                SettingsManager.getInstance().decreaseLastCycleNumber();

                                // FRA: Canceling the notifications of the new system
                                // I cancel them all, because with the new system the two types of notifications come together
                                NotificationsManager.getInstance().cancelAllAlarms(getApplicationContext());

                                stopMeasureMask.setVisibility(View.VISIBLE);

                                new java.util.Timer().schedule(
                                        new java.util.TimerTask() {
                                            @Override
                                            public void run() {
                                                SensorManager.getInstance().interruptCommunication();
                                            }
                                        },
                                        5000
                                );
                            }
                        })
                        .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // User cancelled the dialog
                            }
                        });
                builder.create().show();
            }
        } else {
            Toast.makeText(this, R.string.no_measuring, Toast.LENGTH_LONG).show();
        }
    }

    private String subtractTime(long previousTime){

        String timeIntervalString = "";
        long now = new Date().getTime();
        long timeInterval = now - previousTime;

        long seconds = timeInterval/1000;
        long minutes = seconds/60;
        long hours = minutes/60;
        long days = hours/24;

        return timeIntervalString;
    }

    private void updateSyncTime(boolean conn){
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        SharedPreferences.Editor editor = prefs.edit();
        boolean everLinked = prefs.getBoolean("sensorEverLinked", false);
        if(conn){
            tvSyncTime.setText(R.string.linkedSince);
            editor.putBoolean("sensorEverLinked", true);
        }else{
            tvSyncTime.setText(everLinked ? R.string.lastLinked : R.string.neverLinked);
        }
        editor.apply();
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
            tvSensorConnectionStatus.setText(R.string.carinSensorConnected);
        } else {
            imgConnected.setVisibility(View.INVISIBLE);
            tvSensorConnectionStatus.setText(R.string.carinSensorNotConnected);
        }
    }
}
