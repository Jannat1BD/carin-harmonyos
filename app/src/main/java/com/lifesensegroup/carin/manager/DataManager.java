package com.lifesensegroup.carin.manager;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.support.v4.app.ActivityCompat;
import android.telephony.TelephonyManager;
import android.widget.Toast;

import com.lifesensegroup.carin.BuildConfig;
import com.lifesensegroup.carin.model.DataTransfer;
import com.lifesensegroup.carin.model.Log;
import com.lifesensegroup.carin.view.Settings;

import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.message.BasicHeader;
import org.apache.http.protocol.HTTP;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import io.realm.Realm;

/**
 * Created by equipo16 on 13/04/18.
 */

public class DataManager {

    private Realm realm;
    private ArrayList<DataTransfer> dataTransferList;
    private static Context context;
    private String newLogs;

    public DataManager(Context context) {
        this.context = context;
        dataSendCheck();
    }

    private void dataSendCheck() {
        realm = Realm.getInstance(context);
        dataTransferList = new ArrayList(realm.where(DataTransfer.class).findAll());

        if (dataTransferList.isEmpty()){
            insertDate();
        } else {
            if (finishedTerm()){
                sendJson();
            }
        }
    }

    private void insertDate() {

        Date currentTime = Calendar.getInstance().getTime();
        DataTransfer dataTransfer = new DataTransfer();
        dataTransfer.setDate(MDLManager.getInstance().getDate2(currentTime));
        String newLogs = getLogsData().toString();
        dataTransfer.setLogs(newLogs);

        realm.beginTransaction();
        realm.copyToRealm(dataTransfer);
        realm.commitTransaction();


    }

    private DataTransfer sortAndReturnLast() {
        Collections.sort(dataTransferList, new Comparator<DataTransfer>() {
            DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm");

            @Override
            public int compare(DataTransfer o1, DataTransfer o2) {
                try {
                    return df.parse(o1.getDate()).compareTo(df.parse(o2.getDate()));
                } catch (ParseException e) {
                    throw new IllegalArgumentException(e);
                }
            }
        });
        DataTransfer lastDataTransfer = dataTransferList.get(dataTransferList.size() - 1);
        return lastDataTransfer;
    }

    private boolean finishedTerm() {
        DataTransfer lastDataTransfer = sortAndReturnLast();
        try {
            Date lastDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH).parse(lastDataTransfer.getDate());
            Date currentDate = Calendar.getInstance().getTime();
            long interval = currentDate.getTime() - lastDate.getTime();
            float days = (interval / (1000 * 60 * 60 * 24));
            // TODO fra: testing the calls to db removing min time interval
            //if(true)
            if (days <= 7)
            {
                newLogs = getLogsData().toString();

                if(!lastDataTransfer.getLogs().equalsIgnoreCase(newLogs))
                //{
                    insertDate();
                    return true;
                //}
            }
            else
            {
                realm.beginTransaction();
                realm.commitTransaction();
                realm.close();
            }

        } catch (ParseException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void trustAllCertificates() {
        try {
            TrustManager[] trustAllCerts = new TrustManager[]{
                    new X509TrustManager() {
                        public X509Certificate[] getAcceptedIssuers() {
                            X509Certificate[] myTrustedAnchors = new X509Certificate[0];
                            return myTrustedAnchors;
                        }
                        @Override
                        public void checkClientTrusted(X509Certificate[] certs, String authType) {
                        }
                        @Override
                        public void checkServerTrusted(X509Certificate[] certs, String authType) {
                        }
                    }
            };
            SSLContext sc = SSLContext.getInstance("SSL");
            sc.init(null, trustAllCerts, new SecureRandom());
            HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
            HttpsURLConnection.setDefaultHostnameVerifier(new HostnameVerifier() {
                @Override
                public boolean verify(String arg0, SSLSession arg1) {
                    return true;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sendJson() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("userId", getUUID());
            jsonObject.put("person", getUserData());
            jsonObject.put("system", getSystemData());
            jsonObject.put("logs", getLogsData());

            trustAllCertificates();
            new HttpAsyncTask().execute("https://dashboard.carinwear.com/api/v1/logs", jsonObject.toString());
            android.util.Log.i("sehaenviadoooooo","sehaenviado");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private static class HttpAsyncTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            InputStream inputStream = null;
            String result = "";
            try {
                HttpClient httpclient = new DefaultHttpClient();
                HttpPost httpPost = new HttpPost(params[0]);

                android.util.Log.i("jsonInit", params[1]);

                StringEntity se = new StringEntity(params[1]);
                se.setContentType(new BasicHeader(HTTP.CONTENT_TYPE, "application/json"));
                httpPost.setEntity(se);

                httpPost.setHeader("Accept", "application/json");
                httpPost.setHeader("Content-type", "application/json");
                httpPost.setHeader("Authorization", "Basic YXBpQGxpZmVzZW5zZS1ncm91cC5jb206Y0ByaW5Jc09uVGhlQ2xvdWQk");

                HttpResponse httpResponse = httpclient.execute(httpPost);

                inputStream = httpResponse.getEntity().getContent();
                if (inputStream != null) {
                    result = convertInputStreamToString(inputStream);
                } else result = "{\"status\":\"error\",\"data \":\"Couldn't convert response to string\"}";

            } catch (Exception e) {
                android.util.Log.d("InputStream error", e.getLocalizedMessage());
            }
            return result;
        }

        protected void onPostExecute(String response) {
            android.util.Log.d("Server response", response);
            try {
                JSONObject jsonArray = new JSONObject(response);
                if(jsonArray.has("status") && jsonArray.getString("status").equals("success")) Toast.makeText(context, "Log sent successfully", Toast.LENGTH_SHORT).show();
                else Toast.makeText(context, "Error sending logs", Toast.LENGTH_SHORT).show();
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private static String convertInputStreamToString(InputStream inputStream) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line = "";
        String result = "";
        while ((line = bufferedReader.readLine()) != null) result += line;
        inputStream.close();
        return result;
    }

    private static JSONArray getLogsData()
    {
        Realm realm = Realm.getInstance(context);
        android.util.Log.i("contexto", realm.toString());
        ArrayList<Log> logs = new ArrayList(realm.where(Log.class).findAll());
        android.util.Log.i("loslogs",logs.toString());
        JSONArray jsonArray = new JSONArray();
        for(Log log : logs){
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", log.getType());
                jsonObject.put("value", log.getValue());
                jsonObject.put("date", log.getDate());
                jsonObject.put("extra_info", log.getExtra_info());

                jsonArray.put(jsonObject);
            } catch (JSONException e) {
                android.util.Log.d("getLogsData", "ERROR" + logs.size());
                e.printStackTrace();
            }
        }
        return jsonArray;
    }

    private static JSONObject getUserData(){
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("email", SettingsManager.getInstance().getEmail());
            jsonObject.put("name", null);
            jsonObject.put("surname", null);
            jsonObject.put("country", context.getResources().getConfiguration().locale.getCountry());
            jsonObject.put("age", ProfileManager.Companion.getInstance().getIntFor(ProfileManager.InfoType.Age));
            jsonObject.put("weight", ProfileManager.Companion.getInstance().getIntFor(ProfileManager.InfoType.Weight));
            jsonObject.put("length", null);
            jsonObject.put("children", null);
            jsonObject.put("urine_loss_period", null);
            jsonObject.put("life_impact", null);
            jsonObject.put("targetFibers", null);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jsonObject;
    }

    private static JSONObject getSystemData() {
        String versionName = BuildConfig.VERSION_NAME;
        int versionCode = BuildConfig.VERSION_CODE;

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("app_version_code", versionCode);
            jsonObject.put("app_version_name", "android_" + versionName);
            jsonObject.put("sensor_fw_version", 0);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return jsonObject;
    }

    private static String getUUID() {
        // TODO fra: set this uuid for now
        return SettingsManager.getInstance().getUUID();
        
        /*
        String uuid = "";
        TelephonyManager tManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            return "";
        }
        if (tManager != null) {
            // TODO fra: replace with less critical id, or just enable it if really necessary
            //uuid = tManager.getDeviceId();
        }
        return uuid;
        */
    }
}
