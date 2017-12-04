package com.lifesensegroup.carin.view;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.preference.PreferenceManager;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.util.Pair;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.CycleManager;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Date;
import java.util.Observable;
import java.util.Observer;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Realm;

public class Settings extends AppCompatActivity implements Observer{

    @BindView(R.id.tvSensorConnectionStatus) TextView sensorConnectionStatus;
    @BindView(R.id.tvSyncTime) TextView tvSyncTime;
    @BindView(R.id.stopMeasureMask) FrameLayout stopMeasureMask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        ButterKnife.bind(this);

        // FRA: Made Settings as an observer of SensorManager
        SensorManager.getInstance().addObserver(this);

        switch(SettingsManager.getInstance().getNotificationsFilter()){
            case NotificationsManager.NONE:
                findViewById(R.id.chkNoNotifs).setVisibility(View.VISIBLE);
                break;
            case NotificationsManager.REMINDER:
                findViewById(R.id.chkReminders).setVisibility(View.VISIBLE);
                break;
            case NotificationsManager.NOTIFICATION:
                findViewById(R.id.chkAllNotifs).setVisibility(View.VISIBLE);
                break;
            default:
                Log.d("Notifications", "Unknown notifications filter!");
                break;
        }
        overrideFonts(this, findViewById(android.R.id.content));
    }

    @Override
    protected void onStart() {
        super.onStart();
        SensorManager.getInstance().setDelegate(this);
        boolean conn = SensorManager.getInstance().isConnected();
        updateSyncStatus(conn);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if(SettingsManager.getInstance().getCurrentCycle() != 0) {
            if (CycleManager.getInstance().isMeasuring(getApplicationContext())) {
                stopMeasureMask.setVisibility(View.GONE);
            } else {
                stopMeasureMask.setVisibility(View.VISIBLE);
            }
        } else {
            stopMeasureMask.setVisibility(View.VISIBLE);
        }
    }

    private void overrideFonts(final Context context, final View v) {
        try {
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    if(child.getId() != R.id.appBar)
                        overrideFonts(context, child);
                }
            } else if (v instanceof TextView) {
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Medium.otf"));
            }
        } catch (Exception e) {
        }
    }

    public void exitTapped(View view) {
        finish();
    }

    public void sendSummary(View view) throws IOException {
        String state = Environment.getExternalStorageState();
        if (!Environment.MEDIA_MOUNTED.equals(state)) {
            Toast.makeText(this, "External Storage is not available, please unplug the USB cable from your smartphone", Toast.LENGTH_LONG).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("*/*");
        String csv = DBManager.getInstance().exportDataToCsv(getApplicationContext());
        if(!SettingsManager.getInstance().getEmail().equals("")) {
            String[] recipients = {SettingsManager.getInstance().getEmail()};
            intent.putExtra(Intent.EXTRA_EMAIL, recipients);
        }
        String emailSubject = getResources().getString(R.string.email_subject);
        intent.putExtra(Intent.EXTRA_SUBJECT, emailSubject);
        String appName = getResources().getString(R.string.app_full_name);
        File publicDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), appName);
        publicDir.mkdirs();
        String attachmentName = getResources().getString(R.string.email_attachment_name);
        File attachment = new File(publicDir, attachmentName);
        attachment.createNewFile();
        FileOutputStream outputStream = new FileOutputStream(attachment);
        outputStream.write(csv.getBytes());
        outputStream.close();
        Uri attachmentUri = Uri.fromFile(attachment);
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

    public void allNotifsTapped(View view){
        ImageView checkBox = (ImageView) findViewById(R.id.chkAllNotifs);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().setNotificationsFilter(NotificationsManager.NOTIFICATION);
        }
    }

    public void remindersTapped(View view){
        ImageView checkBox = (ImageView) findViewById(R.id.chkReminders);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().setNotificationsFilter(NotificationsManager.REMINDER);
        }
    }

    public void noNotifsTapped(View view){
        ImageView checkBox = (ImageView) findViewById(R.id.chkNoNotifs);
        if (!(checkBox.getVisibility() == View.VISIBLE)) {
            clearCheckBoxes();
            checkBox.setVisibility(View.VISIBLE);
            SettingsManager.getInstance().setNotificationsFilter(NotificationsManager.NONE);
        }
    }

    public void restartLastCycleTapped(View view){
        // Use the Builder class for convenient dialog construction
        Pair<Cycle, Realm> res = DBManager.getInstance().getLastCycle(getApplicationContext());
        if(res.first != null) {
            if (res.first.isFinished()) {
                Toast.makeText(this, "The current cycle has already ended", Toast.LENGTH_LONG).show();
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage("Are you sure you want to restart the last cycle?")
                        .setPositiveButton(R.string.restart, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                NotificationsManager.getInstance().cancelAllAlarms(getApplicationContext());
                                CycleManager.getInstance().restartLastCycle(getApplicationContext());
                                Log.d("Notif", "day set to 1");
                                SettingsManager.getInstance().setCycleDay(1);
                                Log.d("Notif", "schedule");

                                //NotificationsManager.getInstance().scheduleNotificationsForWeek(getApplicationContext());
                            }
                        })
                        .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // User cancelled the dialog
                            }
                        });
                builder.create().show();
            }
        }else{
            Toast.makeText(Settings.this, "You have not started any Cycle yet", Toast.LENGTH_LONG).show();
        }
        res.second.close();
    }

    public void stopCurrentCycle(View view){
        Pair<Cycle, Realm> res = DBManager.getInstance().getLastCycle(getApplicationContext());
        if(res.first != null) {
            if (res.first.isFinished()) {
                Toast.makeText(this, R.string.no_measuring, Toast.LENGTH_LONG).show();
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage(R.string.stop_measure_confirmation)
                        .setPositiveButton(R.string.stop, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {

                                int currentCycleNumber = SettingsManager.getInstance().getCurrentCycle();
                                Realm realm = Realm.getInstance(getApplicationContext());
                                realm.beginTransaction();
                                Cycle currentCycle = realm.where(Cycle.class).equalTo("number", currentCycleNumber).findFirst();
                                currentCycle.removeFromRealm();
                                realm.commitTransaction();
                                SettingsManager.getInstance().decreaseCurrentCycle();

                                // FRA: Canceling the notifications of the new system
                                // I cancel them all, because with the new system the two types of notifications come together
                                NotificationsManager.getInstance().cancelAllAlarms(getApplicationContext());

                                stopMeasureMask.setVisibility(View.VISIBLE);
                            }
                        })
                        .setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // User cancelled the dialog
                            }
                        });
                builder.create().show();
            }
        }else{
            Toast.makeText(this, R.string.no_measuring, Toast.LENGTH_LONG).show();
        }
        res.second.close();
    }

    /*
    public void syncTapped(View view){
        SensorManager.getInstance().reLink(this);
    }
    */

    // FRA: When 'connected' changes status
    @Override
    public void update(Observable observable, Object data) {
        boolean conn = SensorManager.getInstance().isConnected();
        updateSyncStatus(conn);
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

    private void updateSyncStatus(boolean conn){
        sensorConnectionStatus.setText(conn ? R.string.carinSensorConnected : R.string.carinSensorNotConnected);
        //updateSyncTime(conn);
    }

    public void aboutTapped(View view) {
        Intent i = new Intent(getBaseContext(), About.class);
        startActivity(i);
    }
}
