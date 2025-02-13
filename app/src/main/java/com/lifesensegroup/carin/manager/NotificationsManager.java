package com.lifesensegroup.carin.manager;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.TaskStackBuilder;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import android.util.Log;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.enumeration.NotificationsChannel;
import com.lifesensegroup.carin.enumeration.ProfileInfo;
import com.lifesensegroup.carin.enumeration.Setting;
import com.lifesensegroup.carin.model.Appl;
import com.lifesensegroup.carin.util.Utils;
//import com.lifesensegroup.carin.view.ExercisesActivity;
import com.lifesensegroup.carin.view.Home;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;

/**
 * Created by Francesco on 10/08/2017.
 */

public class NotificationsManager extends BroadcastReceiver {

    private static Context applicationContext;
    public void init(Context applicationContext) { NotificationsManager.applicationContext = applicationContext; }
    private static final NotificationsManager ourInstance = new NotificationsManager();

    public static NotificationsManager getInstance() {
        return ourInstance;
    }

    public static final int NO_NOTIFICATIONS = 0;
    public static final int ONLY_MEASURE_DAY = 1;
    public static final int ALL_NOTIFICATIONS = 2;

    private NotificationChannel measuringDayNotificationsChannel;
    private NotificationChannel dailyNotificationsChannel;

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // TODO check if it's right
            //new SettingsManager();
        } else if (intent.hasExtra("lifesense")) {
            int requestCode = intent.getExtras().getInt("requestCode");
            int priority = (String.valueOf(requestCode)).charAt(0)-48;
            if (SettingsManager.getInstance().get(Setting.IntType.NotificationFilter) >= priority) {
                launchNotification(requestCode, priority, context);
            }
        }
    }

    public void scheduleDailyNotifications(Context context) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        Calendar time = Calendar.getInstance();
        // FRA: Here I set the hour when I want the daily notification to appear
        time.set(Calendar.HOUR_OF_DAY, 11);
        time.set(Calendar.MINUTE, 40);
        String week;

        String sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr == "PRO")


          week = "week" + String.valueOf(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber));
        else
            week = "week" + String.valueOf(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber)+1);

        try {
            JSONObject dailyNotifsJsonObj = Utils.INSTANCE.getJsonObjectByAssetUri(Appl.context().getResources().getString(R.string.daily_notifications_json_uri));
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

        String sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr == "PRO") {


            AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            Calendar time = Calendar.getInstance();
            String day = "day" + String.valueOf(SettingsManager.getInstance().get(Setting.IntType.LastCycleNumber));
            try {
                JSONObject measureDayNotifsJsonObj = Utils.INSTANCE.getJsonObjectByAssetUri(Appl.context().getResources().getString(R.string.measure_day_notifications_json_uri));
                JSONArray array = measureDayNotifsJsonObj.getJSONArray(day);
                for (int i = 0; i < array.length(); i++) {
                    JSONObject notif = array.getJSONObject(i);
                    int requestCode = notif.getInt("request_code");
                    int subNumber = String.valueOf(requestCode).charAt(2) - 48;
                    setMeasureDayAlarm(requestCode, subNumber - 1, time, alarmManager, context);
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    public void setDailyAlarm(int requestCode, int daysToAdd, Calendar time, AlarmManager alarmManager, Context context) {
        Intent i = new Intent(context, NotificationsManager.class);
        i.putExtra("requestCode", requestCode);
        i.putExtra("lifesense", true);

        PendingIntent pi;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pi =  PendingIntent.getBroadcast(context, requestCode, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        }else {
            pi = PendingIntent.getBroadcast(context, requestCode, i,  PendingIntent.FLAG_UPDATE_CURRENT);

        }


        Calendar newAlarm = (Calendar) time.clone();
        newAlarm.add(Calendar.DAY_OF_MONTH, daysToAdd);

        alarmManager.set(AlarmManager.RTC_WAKEUP, newAlarm.getTimeInMillis(), pi);
    }

    public void setMeasureDayAlarm(int requestCode, int daysToAdd, Calendar time, AlarmManager alarmManager, Context context) {
        Intent i = new Intent(context, NotificationsManager.class);
        i.putExtra("requestCode", requestCode);
        i.putExtra("lifesense", true);

        PendingIntent pi;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pi =  PendingIntent.getBroadcast(context, requestCode, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        }else {
            pi = PendingIntent.getBroadcast(context, requestCode, i,  PendingIntent.FLAG_UPDATE_CURRENT);

        }

        Calendar newAlarm = (Calendar) time.clone();
        newAlarm.add(Calendar.DAY_OF_MONTH, daysToAdd);
        alarmManager.set(AlarmManager.RTC_WAKEUP, newAlarm.getTimeInMillis(), pi);
    }

    private void launchNotification(int id, int notificationType, Context context) {
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            measuringDayNotificationsChannel = new NotificationChannel(NotificationsChannel.MEASURING_DAY_NOTIFICATIONS_CHANNEL.name(), Appl.context().getResources().getString(R.string.measuring_day_notifications_channel), NotificationManager.IMPORTANCE_DEFAULT);
            measuringDayNotificationsChannel.canShowBadge();
            dailyNotificationsChannel = new NotificationChannel(NotificationsChannel.DAILY_NOTIFICATIONS_CHANNEL.name(), Appl.context().getResources().getString(R.string.daily_notifications_channel), NotificationManager.IMPORTANCE_DEFAULT);
            dailyNotificationsChannel.canShowBadge();
        }

        String message = getNotifTextByRequestCode(id, context);

        String sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        TaskStackBuilder stackBuilder;
        if (sensorStr != "PRO") {
          //  Intent resultIntent = new Intent(context, ExercisesActivity.class);
             stackBuilder = TaskStackBuilder.create(context);
          //  stackBuilder.addParentStack(ExercisesActivity.class);
           // stackBuilder.addNextIntent(resultIntent);
        }
        else {
        Intent resultIntent = new Intent(context, Home.class);
            stackBuilder = TaskStackBuilder.create(context);
        stackBuilder.addParentStack(Home.class);
        stackBuilder.addNextIntent(resultIntent);
        }

        PendingIntent contentIntent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
              contentIntent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        }else {
            contentIntent = stackBuilder.getPendingIntent(0, PendingIntent.FLAG_UPDATE_CURRENT);

        }


        NotificationCompat.Builder mBuilder = new NotificationCompat.Builder(context)
                .setColor(context.getResources().getColor(R.color.lifesense_light_purple))
                .setContentText(message)
                .setAutoCancel(true)
                .setVibrate(new long[]{Notification.DEFAULT_VIBRATE})
                .setContentIntent(contentIntent)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(message));
        if(Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            mBuilder.setContentTitle(context.getString(R.string.app_short_name));
        }
        if (notificationType == 1){
            mBuilder.setChannelId(NotificationsChannel.MEASURING_DAY_NOTIFICATIONS_CHANNEL.name());
        } else if (notificationType == 2){
            mBuilder.setChannelId(NotificationsChannel.DAILY_NOTIFICATIONS_CHANNEL.name());
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            mBuilder.setSmallIcon(R.drawable.ic_carin_logo_2pt_white);
        } else {
            mBuilder.setSmallIcon(R.drawable.carin_logo_2pt_white);
        }

        // Sets an ID for the notification
        // Gets an instance of the NotificationManager service
        NotificationManager mNotifyMgr =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (notificationType == 1) {
                mNotifyMgr.createNotificationChannel(measuringDayNotificationsChannel);
            } else if (notificationType == 2) {
                mNotifyMgr.createNotificationChannel(dailyNotificationsChannel);
            }
        }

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
                jsonUri = Appl.context().getString(R.string.measure_day_notifications_json_uri);
                arrayType = "day";
                break;
            case 2:
                jsonUri = Appl.context().getString(R.string.daily_notifications_json_uri);
                arrayType = "week";
                break;
            default: Log.d("Error", "Notification type unknown");
        }

        try {
            String json = Utils.INSTANCE.loadJSONFromAsset(jsonUri);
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
        PendingIntent pi;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pi = PendingIntent.getBroadcast(context, requestCode, i,PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

        }else {
            pi = PendingIntent.getBroadcast(context, requestCode, i, PendingIntent.FLAG_UPDATE_CURRENT);

        }


        alarmManager.cancel(pi);
    }

    public void cancelAllAlarms(Context context) {
        cancelAllDailyNotifsAlarms(context);
        cancelAllMeasureDaysNotifsAlarms(context);
    }

    public void cancelAllDailyNotifsAlarms(Context context){
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        try {
            JSONObject dailyNotifsJsonObj = Utils.INSTANCE.getJsonObjectByAssetUri(Appl.context().getString(R.string.daily_notifications_json_uri));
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
            JSONObject measureDayNotifsJsonObj = Utils.INSTANCE.getJsonObjectByAssetUri(Appl.context().getString(R.string.measure_day_notifications_json_uri));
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
        return (type == 1 && subNumber == 2);
    }
}
