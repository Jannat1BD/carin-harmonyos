package com.lifesensegroup.carin.view;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.support.constraint.ConstraintLayout;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageView;
import android.support.v7.widget.AppCompatTextView;
import android.util.Pair;
import android.view.View;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.DBManager;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.model.Cycle;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import butterknife.BindView;
import butterknife.ButterKnife;
import io.realm.Realm;

/**
 * Created by Francesco on 10/10/2017.
 */

public class SettingsNew extends AppCompatActivity {

    @BindView(R.id.imgBigSensor) AppCompatImageView bigSensor;
    @BindView(R.id.stopCycleLayout) ConstraintLayout stopCycleLayout;
    @BindView(R.id.imgStop) AppCompatImageView imgStopCycle;
    @BindView(R.id.tvStopMeasure) AppCompatTextView tvStopCycle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_settings_new);

        ButterKnife.bind(this);

        setStopCurrentCycleButtonStatus();
    }

    @Override
    protected void onStart() {
        super.onStart();

        boolean conn = SensorManager.getInstance().isConnected();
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
        String appName = getResources().getString(R.string.app_short_name);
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

    public void aboutTapped(View view) {
        Intent i = new Intent(getBaseContext(), About.class);
        startActivity(i);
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

    private void setStopCurrentCycleButtonStatus(){
        Pair<Cycle, Realm> res = DBManager.getInstance().getLastCycle(getApplicationContext());
        if(res.first != null) {
            if (res.first.isFinished()) {
                imgStopCycle.setAlpha(0.26f);
                tvStopCycle.setAlpha(0.26f);
                stopCycleLayout.setClickable(false);
            }
        } else {
            imgStopCycle.setAlpha(0.26f);
            tvStopCycle.setAlpha(0.26f);
            stopCycleLayout.setClickable(false);
        }
    }

    public void exitTapped(View view) {
        finish();
    }
}
