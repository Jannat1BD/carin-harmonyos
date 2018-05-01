package com.lifesensegroup.carin.util;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.os.AsyncTask;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.content.res.ResourcesCompat;
import android.support.v4.widget.TextViewCompat;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.model.App;

import java.lang.reflect.Array;
import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import java.util.TimerTask;

public class Utils {

    public static final int REQUEST_COARSE_LOCATION_PERMISSIONS = 1;
    public static final int REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 2;

    public static final SimpleDateFormat dateFormatYMD = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
    public static final SimpleDateFormat dateFormatYMDhms = new SimpleDateFormat("yyyy-MM-dd-HHmmss", Locale.getDefault());

    public static void askForAccessCoarseLocationPermission(final Activity activity){
        if(ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED){
            AlertDialog dialog = new AlertDialog.Builder(activity).create();

            dialog.setMessage(activity.getResources().getText(R.string.access_coarse_location_permission_reason));
            dialog.setButton(DialogInterface.BUTTON_POSITIVE, activity.getResources().getText(R.string.got_it), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_COARSE_LOCATION_PERMISSIONS);
                }
            });
            dialog.show();
        }
    }

    public static void askForWriteExternalStoragePermission(final Activity activity){
        if(ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED){
            AlertDialog dialog = new AlertDialog.Builder(activity).create();

            dialog.setMessage(activity.getResources().getText(R.string.write_external_storage_permission_reason));
            dialog.setButton(DialogInterface.BUTTON_POSITIVE, activity.getResources().getText(R.string.got_it), new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS);
                }
            });
            dialog.show();
        }
    }

}
