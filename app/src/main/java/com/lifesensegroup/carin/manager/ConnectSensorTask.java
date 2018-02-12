package com.lifesensegroup.carin.manager;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;
import android.widget.Toast;

import com.lifesensegroup.carin.R;

/**
 * Created by Francesco on 09/01/2018.
 */

public class ConnectSensorTask extends AsyncTask<Void, Void, Void> {

    private Context context;
    private String sensorName;
    private String sensorAddress;
    private Activity activity;

    private ProgressDialog progressDialog;
    private long startTaskTime;
    private long endTaskTime;
    private long minimumTaskDuration = 3000;

    public ConnectSensorTask(Context context, Activity activity, String sensorName, String sensorAddress){
        this.context = context;
        this.activity = activity;
        this.sensorName = sensorName;
        this.sensorAddress = sensorAddress;
    }

    @Override
    protected void onPreExecute() {
        startTaskTime = System.currentTimeMillis();
        progressDialog = new ProgressDialog(context);
        progressDialog.setMessage(context.getResources().getString(R.string.linking_sensor));
        progressDialog.setCancelable(false);
        progressDialog.setIndeterminate(true);
        progressDialog.show();
    }

    @Override
    protected Void doInBackground(Void... voids) {
        SensorManager.getInstance().reLinkNew(activity, sensorName, sensorAddress);
        endTaskTime = System.currentTimeMillis();
        return null;
    }

    @Override
    protected void onPostExecute(Void aVoid) {
        if(endTaskTime-startTaskTime < minimumTaskDuration){
            final long timeToWait = startTaskTime + minimumTaskDuration - endTaskTime;
            Thread timerThread = new Thread(){
                @Override
                public void run() {
                    try{
                        sleep(timeToWait);
                    } catch (InterruptedException e){
                        e.printStackTrace();
                    } finally {
                        if(progressDialog != null)
                            progressDialog.dismiss();
                        activity.finish();
                    }
                }
            };
            timerThread.start();
        }
        /*
        if(progressDialog != null)
            progressDialog.dismiss();
        Log.d("Sync", "FINISHED " + String.valueOf(System.currentTimeMillis()));
        */
    }
}
