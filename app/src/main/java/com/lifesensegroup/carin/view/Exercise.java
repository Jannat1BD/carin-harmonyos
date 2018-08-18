package com.lifesensegroup.carin.view;

/**
 * Created by Enric Mayas Márquez on 12/01/16.
 * Copyright (C) 2016 Zinc
 */

import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.util.JsonReader;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.VideoAdapter;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.model.VideoExercise;
import com.lifesensegroup.carin.enumeration.Broadcast;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;

public class Exercise extends AppCompatActivity {

    private ProgressDialog progress;
    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private String exerciseVideosUri;

    private List<String> supportedExercisesLanguages = Arrays.asList("en", "ja", "nl");

    @BindView(R.id.imgConnected) AppCompatImageView imgConnected;
    @BindView(R.id.btnClose) AppCompatImageButton btnClose;
    @BindView(R.id.btnSettings) AppCompatImageButton btnSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_videos);
        ButterKnife.bind(this);

        imgConnected = findViewById(R.id.imgConnected);

        btnClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnSettings.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(Exercise.this, Settings.class);
                startActivity(i);
            }
        });

        getLocalizedJsonFile();

        new ParseVideosTask().execute();
    }

    @Override
    protected void onResume() {
        super.onResume();
        setConnectionStatusBroadcastReceiver();
        checkSensorConnectivity();
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(broadcastReceiver);
    }

    private void getLocalizedJsonFile(){
        String lang = Locale.getDefault().getLanguage();
        if (supportedExercisesLanguages.contains(lang)){
            exerciseVideosUri = lang + "_standard_exercise_videos_general.json";
        } else {
            exerciseVideosUri = "en_standard_exercise_videos_general.json";
        }
    }

    protected void populateList(ArrayList<Object> videos){
        ListView videoList = findViewById(R.id.videoList);
        if(videos.size()>0) {
            VideoAdapter adapter = new VideoAdapter(this, R.layout.cell_video, R.layout.header_cycle, videos);
            videoList.setAdapter(adapter);
        }
        else {
            videoList.setVisibility(View.GONE);
            showServerErrorMessage();
        }
    }

    public void toggleArrowButton(ImageButton button, Boolean expanded){
        int arrowDownRes = R.drawable.ic_round_keyboard_arrow_down_24px;
        int arrowUpRes = R.drawable.ic_round_keyboard_arrow_up_24px;

        if(expanded)
            button.setImageResource(arrowUpRes);
        else
            button.setImageResource(arrowDownRes);
    }

    public void arrowTapped(ImageButton button){
        View cell = (View) button.getParent();
        TextView description = cell.findViewById(R.id.lblDescription);
        boolean expanded;
        if(description.getVisibility() == View.GONE) {
            description.setVisibility(View.VISIBLE);
            expanded = true;
        } else {
            description.setVisibility(View.GONE);
            expanded = false;
        }
        toggleArrowButton(button, expanded);

    }

    private void showLoading(Boolean show){
        if(show){
            progress = new ProgressDialog(this);
            progress.setTitle("");
            progress.setMessage(getResources().getText(R.string.retrieving_exercises));
            progress.show();
        }else{
            progress.dismiss();
        }
    }

    private class ParseVideosTask extends AsyncTask<Void, Void, ArrayList> {

        protected void onPreExecute(){
            showLoading(true);
        }
        protected ArrayList doInBackground(Void... params){
            ArrayList videoList = new ArrayList<>();

            InputStream inputStream = null;
            try {
                inputStream = getAssets().open(exerciseVideosUri);
            } catch (IOException e) {
                e.printStackTrace();
            }
            try {
                InputStreamReader videoReader = new InputStreamReader(inputStream, "UTF-8");
                JsonReader videoJsonReader = new JsonReader(videoReader);
                videoJsonReader.beginArray();
                // FRA: Removed video limitation due to the current user cycle
                int cycleNumber = 0;
                while(videoJsonReader.hasNext()){
                    videoJsonReader.beginObject();
                    VideoExercise video = new VideoExercise();
                    while(videoJsonReader.hasNext()){
                        String name = videoJsonReader.nextName();
                        switch(name){
                            case "number":
                                video.setNumber(videoJsonReader.nextInt());
                                break;
                            case "title":
                                video.setTitle(videoJsonReader.nextString());
                                break;
                            case "description":
                                video.setDescription(videoJsonReader.nextString());
                                break;
                            case "thumb":
                                video.setThumb(videoJsonReader.nextString());
                                break;
                            case "duration":
                                video.setDuration(videoJsonReader.nextString());
                                break;
                            case "cycle":
                                video.setCycle(videoJsonReader.nextInt());
                                break;
                            case "link":
                                video.setLink(videoJsonReader.nextString());
                                break;
                            default:
                                System.out.println("Non-existent JSON field!");
                                break;
                        }
                    }
                    videoJsonReader.endObject();

                    int videoCycle = video.getCycle();
                    //FRA: Removed video limitation due to the current user cycle
                    //if(currentCycle >= videoCycle) {
                        if(videoCycle > cycleNumber){
                            cycleNumber ++;
                            videoList.add(getString(R.string.week) + " " + cycleNumber);
                        }
                        videoList.add(video);
                    //}
                }
                videoJsonReader.endArray();
            } catch (IOException e) {
                e.printStackTrace();
            }
            return videoList;
        }

        protected void onPostExecute(ArrayList videos) {
            showLoading(false);
            populateList(videos);
        }
    }

    public void showServerErrorMessage(){
        TextView serverError = findViewById(R.id.tvServerError);
        serverError.setVisibility(View.VISIBLE);
    }

    private void setConnectionStatusBroadcastReceiver(){
        broadcastReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                checkSensorConnectivity();
            }
        };
        intentFilter = new IntentFilter();
        intentFilter.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name());
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver, intentFilter);
    }

    private void checkSensorConnectivity(){
        if(SensorManager.getInstance().isConnected()){
            imgConnected.setVisibility(View.VISIBLE);
        } else {
            imgConnected.setVisibility(View.INVISIBLE);
        }
    }
}
