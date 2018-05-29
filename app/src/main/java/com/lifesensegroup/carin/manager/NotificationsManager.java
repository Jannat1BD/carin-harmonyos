package com.lifesensegroup.carin.manager;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.support.v4.app.NotificationCompat;
import android.util.Log;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.view.Home;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import java.io.IOException;
import java.io.InputStream;
import java.util.Calendar;

/**
 * Created by Francesco on 10/08/2017.
 */

public class NotificationsManager extends BroadcastReceiver {

    private static Context applicationContext;
    public void init(Context applicationContext) {
        this.applicationContext = applicationContext;
    }
    private static NotificationsManager ourInstance = new NotificationsManager();

    public static NotificationsManager getInstance() {
        return ourInstance;
    }

    private String dailyNotifsUri = "daily_notifications.json";
    private String measureDayNotifsUri = "measure_day_notifications.json";

    public static final int NO_NOTIFICATIONS = 0;
    public static final int ONLY_MEASURE_DAY = 1;
    public static final int ALL_NOTIFICATIONS = 2;


    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            SettingsManager.getInstance().initPrefs(context);
        } else if (intent.hasExtra("lifesense")) {
            int requestCode = intent.getExtras().getInt("requestCode");
            int priority = (String.valueOf(requestCode)).charAt(0)-48;
            if (SettingsManager.getInstance().getNotificationsFilter() >= priority)
                launchNotification(requestCode, context);
            // FRA: I set the cycle finished if an "End of cycle notification" arrived
            if (isEndOfCycleNotification(requestCode))
                CycleManager.getInstance().finishCurrentCycle(context);
        }
    }

    public void scheduleDailyNotifications(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Calendar time = Calendar.getInstance();
        // FRA: Here I set the hour when I want the daily notification to appear
        time.set(Calendar.HOUR_OF_DAY, 18);
        time.set(Calendar.MINUTE, 0);
        String week = "week" + SettingsManager.getInstance().getLastCycleNumber();
        try {
            JSONObject dailyNotifsJsonObj = getJsonObjectByAssetUri(dailyNotifsUri, context);
            JSONArray array = dailyNotifsJsonObj.getJSONArray(week);
            for(int i=0; i<array.length(); i++){
                JSONObject notif = array.getJSONObject(i);
                int requestCode = notif.getInt("request_code");
                int day = String.valueOf(requestCode).charAt(2)-48;
                setDailyAlarm(requestCode, day-1, time, alarmManager, context);
            }
        } catch (JSONException e){
            e.printStackTrace();
        }
    }

    public void scheduleMeasureDayNotifications(Context context){
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Calendar time = Calendar.getInstance();
        String day = "day" + SettingsManager.getInstance().getLastCycleNumber();
        try {
            JSONObject measureDayNotifsJsonObj = getJsonObjectByAssetUri(measureDayNotifsUri, context);
            JSONArray array = measureDayNotifsJsonObj.getJSONArray(day);
            for(int i=0; i<array.length(); i++){
                JSONObject notif = array.getJSONObject(i);
                int requestCode = notif.getInt("request_code");
                int subNumber = String.valueOf(requestCode).charAt(2)-48;
                setMeasureDayAlarm(requestCode, subNumber-1, time, alarmManager, context);
            }
        } catch (JSONException e){
            e.printStackTrace();
        }
    }

    public String loadJSONFromAsset(Context context, String uri){
        String json;
        try {
            InputStream is = context.getAssets().open(uri);
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            json = new String(buffer, "UTF-8");
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
        return json;
    }

    private JSONObject getJsonObjectByAssetUri(String uri, Context context) throws JSONException {
        String jsonString = loadJSONFromAsset(context, uri);
        JSONObject jsonObj = new JSONObject(jsonString);
        return jsonObj;
    }

    public void setDailyAlarm(int requestCode, int daysToAdd, Calendar time, AlarmManager alarmManager, Context context) {
        Intent i = new Intent(context, NotificationsManager.class);
        i.putExtra("requestCode", requestCode);
        i.putExtra("lifesense", true);
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode, i, PendingIntent.FLAG_UPDATE_CURRENT);
        Calendar newAlarm = (Calendar) time.clone();
        newAlarm.add(Calendar.DAY_OF_MONTH, daysToAdd);
        alarmManager.set(AlarmManager.RTC_WAKEUP, newAlarm.getTimeInMillis(), pi);
    }

    public void setMeasureDayAlarm(int requestCode, int daysToAdd, Calendar time, AlarmManager alarmManager, Context context) {
        Intent i = new Intent(context, NotificationsManager.class);
        i.putExtra("requestCode", requestCode);
        i.putExtra("lifesense", true);
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode, i, PendingIntent.FLAG_UPDATE_CURRENT);
        Calendar newAlarm = (Calendar) time.clone();
        newAlarm.add(Calendar.DAY_OF_MONTH, daysToAdd);
        alarmManager.set(AlarmManager.RTC_WAKEUP, newAlarm.getTimeInMillis(), pi);
    }

    private void launchNotification(int id, Context context) {
        String message = getNotifTextByRequestCode(id, context);

        Intent resultIntent = new Intent(context, Home.class);
        TaskStackBuilder stackBuilder = TaskStackBuilder.create(context);
        stackBuilder.addParentStack(Home.class);
        stackBuilder.addNextIntent(resultIntent);

        PendingIntent contentIntent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT);

        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                .setColor(context.getResources().getColor(R.color.lifesense_light_purple))
                .setContentTitle(context.getString(R.string.app_short_name))
                .setContentText(message)
                .setAutoCancel(true)
                .setVibrate(new long[]{Notification.DEFAULT_VIBRATE})
                .setContentIntent(contentIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            mBuilder.setSmallIcon(R.drawable.ic_carin_logo_2pt_white);
        } else {
            mBuilder.setSmallIcon(R.drawable.carin_logo_2pt_white);
        }

        // Sets an ID for the notification
        // Gets an instance of the NotificationManager service
        NotificationManager mNotifyMgr =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        // Builds the notification and issues it.
        mNotifyMgr.notify(id, mBuilder.build());
    }

    private String getNotifTextByRequestCode(int requestCode, Context context){
        String text = "";
        String arrayType = "";
        String jsonUri = "";
        String requestCodeAsString = String.valueOf(requestCode);
        int type = requestCodeAsString.charAt(0)-48;

        switch(type){
            case 1:
                jsonUri = measureDayNotifsUri;
                arrayType = "day";
                break;
            case 2:
                jsonUri = dailyNotifsUri;
                arrayType = "week";
                break;
            default: Log.d("Error", "Notification type unknown");
        }

        try {
            String json = loadJSONFromAsset(context, jsonUri);
            JSONObject obj = new JSONObject(json);
            int number = requestCodeAsString.charAt(1)-48;
            JSONArray array = obj.getJSONArray(arrayType + number);
            int subNumber = requestCodeAsString.charAt(2)-48;
            JSONObject notif = array.getJSONObject(subNumber-1);
            text = notif.getString("text");
        } catch (JSONException e){
            e.printStackTrace();
        }
        return text;
    }

    public void cancelAlarm(int requestCode, AlarmManager alarmManager, Context context) {
        Intent i = new Intent(context, NotificationsManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(context, requestCode, i, PendingIntent.FLAG_UPDATE_CURRENT);
        alarmManager.cancel(pi);
    }

    public void cancelAllAlarms(Context context) {
        cancelAllDailyNotifsAlarms(context);
        cancelAllMeasureDaysNotifsAlarms(context);
    }

    public void cancelAllDailyNotifsAlarms(Context context){
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        try {
            JSONObject dailyNotifsJsonObj = getJsonObjectByAssetUri(dailyNotifsUri, context);
            int objLength = dailyNotifsJsonObj.length();
            for(int i=1; i<=objLength; i++) {
                JSONArray array = dailyNotifsJsonObj.getJSONArray("week"+i);
                for (int j = 0; j < array.length(); j++) {
                    JSONObject notif = array.getJSONObject(j);
                    int requestCode = notif.getInt("request_code");
                    cancelAlarm(requestCode, alarmManager, context);
                }
            }
        } catch (JSONException e){
            e.printStackTrace();
        }
    }

    public void cancelAllMeasureDaysNotifsAlarms(Context context){
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        try {
            JSONObject measureDayNotifsJsonObj = getJsonObjectByAssetUri(measureDayNotifsUri, context);
            int objLength = measureDayNotifsJsonObj.length();
            for(int i=1; i<=objLength; i++) {
                JSONArray array = measureDayNotifsJsonObj.getJSONArray("day"+i);
                for (int j = 0; j < array.length(); j++) {
                    JSONObject notif = array.getJSONObject(j);
                    int requestCode = notif.getInt("request_code");
                    cancelAlarm(requestCode, alarmManager, context);
                }
            }
        } catch (JSONException e){
            e.printStackTrace();
        }
    }

    public boolean isEndOfCycleNotification(int requestCode){
        int type = (String.valueOf(requestCode)).charAt(0)-48;
        int subNumber = (String.valueOf(requestCode)).charAt(2)-48;

        // FRA: I check if the type is "Measure day" (1) and if the subnumber is "2" (that is end of measure day)
        if(type == 1 && subNumber == 2)
            return true;
        else
            return false;
    }
}
