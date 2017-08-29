package com.lsg.carin.view;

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
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.lsg.carin.R;
import com.lsg.carin.manager.CycleManager;
import com.lsg.carin.manager.DBManager;
import com.lsg.carin.manager.NotificationsManager;
import com.lsg.carin.manager.SensorManager;
import com.lsg.carin.manager.SettingsManager;
import com.lsg.carin.model.Cycle;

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

    @BindView(R.id.tvSensorConnectedOrNot) TextView tvConnectedOrNot;
    @BindView(R.id.tvSyncTime) TextView tvSyncTime;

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

    private void overrideFonts(final Context context, final View v) {
        try {
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    overrideFonts(context, child);
                }
            } else if (v instanceof TextView) {
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Medium.otf"));
            }
        } catch (Exception e) {
        }
        ((TextView)findViewById(R.id.tvSettings)).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/Futura Bold BT.ttf"));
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
        String appName = getResources().getString(R.string.app_name);
        File publicDir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS), appName);
        // FRA: commented
        //publicDir.mkdirs();
        //File attachment = File.createTempFile("CarinExerciseData", "csv");
        String attachmentName = getResources().getString(R.string.email_attachment_name);
        File attachment = new File(publicDir, attachmentName);
        // FRA: commented
        //attachment.createNewFile();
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
        Pair<Cycle, Realm> res = DBManager.getInstance().getCurrentCycle(getApplicationContext());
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
                                // ToDo FRA: Re-enable when notification for weeks are fixed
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

    public void stopCurrentMeasuringDay(View view){
        Pair<Cycle, Realm> res = DBManager.getInstance().getCurrentCycle(getApplicationContext());
        if(res.first != null) {
            if (res.first.isFinished()) {
                Toast.makeText(this, R.string.no_measuring, Toast.LENGTH_LONG).show();
            } else {
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setMessage(R.string.stop_measuring_day_confirmation)
                        .setPositiveButton(R.string.stop, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int id) {
                                // FRA: Canceling the notifications of the old system
                                /*
                                int currentCycleNumber = SettingsManager.getInstance().getCurrentCycle();
                                if(SettingsManager.getInstance().getCurrentCycle() == 1)
                                    NotificationsManager.getInstance().cancelAllAlarms(getApplicationContext());
                                else
                                    NotificationsManager.getInstance().cancelMeasureDayAlarms(currentCycleNumber, getApplicationContext());
                                Realm realm = Realm.getInstance(getApplicationContext());
                                realm.beginTransaction();
                                Cycle currentCycle = realm.where(Cycle.class).equalTo("number", currentCycleNumber).findFirst();
                                currentCycle.removeFromRealm();
                                realm.commitTransaction();
                                SettingsManager.getInstance().decreaseCurrentCycle();
                                */

                                // FRA: Canceling the notifications of the new system
                                // I cancel them all, because with the new system the two types of notifications come together
                                NotificationsManager.getInstance().cancelAllAlarms(getApplicationContext());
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

    public void syncTapped(View view){
        SensorManager.getInstance().reLink(this);
    }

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
        tvConnectedOrNot.setText(conn ? R.string.carinMeasureConnected : R.string.carinMeasureNotConnected);
        //updateSyncTime(conn);
    }

    public void aboutTapped(View view) {
        Intent i = new Intent(getBaseContext(), About.class);
        startActivity(i);
    }
}
