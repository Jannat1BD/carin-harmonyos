package com.lifesensegroup.carin.manager;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.support.v4.app.ActivityCompat;
import android.telephony.TelephonyManager;
import android.util.Log;
import android.widget.Toast;

import com.lifesensegroup.carin.BuildConfig;
import com.lifesensegroup.carin.model.DataTransfer;
import com.lifesensegroup.carin.model.Logs;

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

public class DataManagerJava {

    private Realm realm;
    private ArrayList<DataTransfer> dataTransferList;
    private static Context context;
    private String newLogs;

    public DataManagerJava(Context context) {
        this.context = context;
        dataSendCheck();
    }

    private void dataSendCheck() {
        realm = Realm.getInstance(context);
        dataTransferList = new ArrayList(realm.where(DataTransfer.class).findAll());

        if (dataTransferList.isEmpty())
        {
            insertDate();
        }

        else
        {

            if (finishedTerm())
            {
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
        DataTransfer lastDate = dataTransferList.get(dataTransferList.size() - 1);
        return lastDate;
    }

    private boolean finishedTerm() {
        DataTransfer lastDateString = sortAndReturnLast();
        try {
            Date lastDate = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ENGLISH).parse(lastDateString.getDate());
            Date currentDate = Calendar.getInstance().getTime();
            long interval = currentDate.getTime() - lastDate.getTime();
            float days = (interval / (1000 * 60 * 60 * 24));
            if (days <= 7)
            {
                newLogs = getLogsData().toString();

                if(!lastDateString.getLogs().equalsIgnoreCase(newLogs))
                {
                    insertDate();
                    return true;
                }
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
            new HttpAsyncTask().execute("https://34.246.164.227/api/v1/logs", jsonObject.toString());
            Log.i("sehaenviadoooooo","sehaenviado");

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

                Log.i("jsonInit", params[1]);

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
                Log.d("InputStream error", e.getLocalizedMessage());
            }
            return result;
        }

        protected void onPostExecute(String response) {
            Log.d("Server response", response);
            try {
                JSONObject jsonArray = new JSONObject(response);
                if(jsonArray.has("status") && jsonArray.getString("status").equals("success")) Toast.makeText(context, "Log sended successfully", Toast.LENGTH_SHORT).show();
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
        Log.i("contexto", realm.toString());
        ArrayList<Logs> logs = new ArrayList(realm.where(Logs.class).findAll());
        Log.i("loslogs",logs.toString());
        JSONArray jsonArray = new JSONArray();
        for (int i = 0; i < logs.size(); i++) {
            try {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("type", logs.get(i).getType());
                jsonObject.put("value", logs.get(i).getValue());
                jsonObject.put("date", logs.get(i).getDate());
                jsonObject.put("extra_info", logs.get(i).getExtraInfo());

                jsonArray.put(jsonObject);
            } catch (JSONException e) {
                Log.d("getLogsData", "ERROR" + logs.size());
                e.printStackTrace();
            }
        }
        return jsonArray;
    }

    private static JSONObject getUserData(){
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("email", "test11@test.com");
            jsonObject.put("name", "testName");
            jsonObject.put("surname", "testSurname");
            jsonObject.put("country", "testCountry");
            jsonObject.put("age", 18);
            jsonObject.put("weight", 70);
            jsonObject.put("length", 186);
            jsonObject.put("children", 2);
            jsonObject.put("urine_loss_period", "2");
            jsonObject.put("life_impact", "3");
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
        String uuid = "";
        TelephonyManager tManager = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            return "";
        }
        if (tManager != null) {
            //uuid = tManager.getDeviceId();
        }
        return uuid;
    }
}
