package com.lifesensegroup.carin.manager;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Base64;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.lifesensegroup.carin.model.Post;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.TimeZone;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * Created by Enric Mayas Márquez on 24/03/16.
 * Copyright (C) 2016 Zinc
 */
public class MDLManager extends BroadcastReceiver{
    private static MDLManager ourInstance = new MDLManager();

    public static MDLManager getInstance() {
        return ourInstance;
    }

    @Override
    public void onReceive(final Context context, final Intent intent) {
//        final ConnectivityManager connMgr = (ConnectivityManager) context
//                .getSystemService(Context.CONNECTIVITY_SERVICE);
//
//        final android.net.NetworkInfo wifi = connMgr
//                .getNetworkInfo(ConnectivityManager.TYPE_WIFI);
//
//        final android.net.NetworkInfo mobile = connMgr
//                .getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

//        if (wifi.isAvailable() || mobile.isAvailable()) {

        // TODO fra: disabled
        /*
        if(isOnline(context)){
            Log.d("Volley", "Internet available, starting posts...");
            dispatchPosts(context);
//            DBLog.d("Network Available ", "Flag No 1");
        }
        */
    }

    public void dispatchPosts(Context context){
        if(!isOnline(context)){
            Log.d("Volley", "State is offline, won't dispatch posts");
            return;
        }
        Realm realm = Realm.getDefaultInstance();
        realm.beginTransaction();
        RealmResults<Post> pendingPosts = realm.where(Post.class).findAll();
        for(int i = pendingPosts.size() - 1; i >= 0; i--){
            if(isOnline(context)){
                postData(context, pendingPosts.get(i).getType(), pendingPosts.get(i).getQuantity(), pendingPosts.get(i).getDate());
                pendingPosts.get(i).removeFromRealm();
            }else{
                Log.d("Volley", "Went offline while dispatching posts");
                break;
            }
        }
        realm.commitTransaction();
    }

    public void postData(Context applicationContext, String type, float quantity, String timestamp){
        // Instantiate the RequestQueue
        RequestQueue queue = Volley.newRequestQueue(applicationContext);
        String url ="https://app.lifesense-group.com/nl/api/v1/measurements/";
        url += type + "/";
//        url += "18,3/";
        url += String.valueOf(quantity).replace('.', ',') + "/";
        url += timestamp;

        Log.d("Volley", "URL: " + url);

        // Request a string response from the provided URL.
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Display the first 500 characters of the response string.
                        Log.d("Volley","Response is: " + response);
                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Log.d("Volley", "That didn't work! Error: " + error.getMessage());
            }
        }){
            @Override
             public Map<String, String> getParams(){
                //Add headers
                Map<String,String> params = new HashMap<String, String>();
                return params;
            }
            @Override
            public Map<String, String> getHeaders(){
                Map<String,String> params = new HashMap<String, String>();
                // Removed this line if you dont need it or Use application/json
                //params.put("Content-Type", "application/x-www-form-urlencoded");
                params.put("Content-Type", "multipart/form-data");
                //Test account
//                params.put("X-ECOACHING-EMAIL",getBase64("test1@mydailylifestyle.com"));
//                params.put("X-ECOACHING-PASSWORD",getBase64("test123"));
                params.put("X-ECOACHING-EMAIL",getBase64(SettingsManager.getInstance().getEmail()));
                params.put("X-ECOACHING-PASSWORD",getBase64(SettingsManager.getInstance().getPassword()));
                return params;
            }
        };
        stringRequest.setShouldCache(false);
        // Add the request to the RequestQueue.
        queue.add(stringRequest);
    }

    private String getBase64(String source){
        Log.d("Volley", Base64.encodeToString(source.getBytes(),Base64.URL_SAFE| Base64.NO_WRAP));
        return Base64.encodeToString(source.getBytes(),Base64.URL_SAFE| Base64.NO_WRAP);
    }

    public String getDate(Date date){
        TimeZone tz = TimeZone.getDefault();
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mmZ");
        df.setTimeZone(tz);
        String nowAsISO = df.format(date);
        Log.d("Volley", nowAsISO);
        return nowAsISO;
    }

    public String getDate2(Date date){
        TimeZone tz = TimeZone.getDefault();
        DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");
        df.setTimeZone(tz);
        String nowAsISO = df.format(date);
        return nowAsISO;
    }

    private boolean isOnline(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        //should check null because in air plan mode it will be null
        return (netInfo != null && netInfo.isConnected());
    }
}
