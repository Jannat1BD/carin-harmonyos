package com.lifesensegroup.carin.util;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.widget.Toast;

import com.lifesensegroup.carin.R;

import java.text.DateFormat;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Utils {

    public final int REQUEST_COARSE_LOCATION_PERMISSIONS = 1;
    public final int REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS = 2;

    public final SimpleDateFormat dateFormatYMD = new SimpleDateFormat("yyyy-MM-dd");

    public void askForAccessCoarseLocationPermission(Activity activity){

        int permissionCheck = ContextCompat.checkSelfPermission(activity,
                Manifest.permission.ACCESS_COARSE_LOCATION);
        if(permissionCheck != PackageManager.PERMISSION_GRANTED){
            Toast.makeText(activity, R.string.access_coarse_location_permission_reason, Toast.LENGTH_LONG).show();
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.ACCESS_COARSE_LOCATION}, REQUEST_COARSE_LOCATION_PERMISSIONS);
        }
    }

    public void askForWriteExternalStoragePermission(Activity activity){
        int permissionCheck = ContextCompat.checkSelfPermission(activity,
                Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if(permissionCheck != PackageManager.PERMISSION_GRANTED){
            Toast.makeText(activity, R.string.write_external_storage_permission_reason, Toast.LENGTH_LONG).show();
            ActivityCompat.requestPermissions(activity, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_WRITE_EXTERNAL_STORAGE_PERMISSIONS);
        }
    }
}
