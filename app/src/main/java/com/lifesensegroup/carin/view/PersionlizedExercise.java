package com.lifesensegroup.carin.view;

import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v4.content.LocalBroadcastManager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.util.JsonReader;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.MeasureVideoAdapter;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.model.VideoExercise;
import com.lifesensegroup.carin.util.Broadcast;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * Created by Asmita_Tecocraft on 8/11/2018.
 */

public class PersionlizedExercise extends AppCompatActivity {
    private static final String TAG = "Exercise";
    private ProgressDialog progress;
    private BroadcastReceiver broadcastReceiver;
    private IntentFilter intentFilter;

    private String exerciseVideosUri;

    @BindView(R.id.imgConnected)
    AppCompatImageView imgConnected;
    @BindView(R.id.btnClose)
    AppCompatImageButton btnClose;
    @BindView(R.id.btnSettings)
    AppCompatImageButton btnSettings;
    ArrayList<VideoExercise> particularVideoList = new ArrayList<>();
    String type_fibres;
    boolean isLeaked;
    int measuringDay = 0;
    ArrayList<VideoExercise> videoList = new ArrayList<>();
    List<String> dayCodenameList = new ArrayList<>();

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
                Intent i = new Intent(PersionlizedExercise.this, Settings.class);
                startActivity(i);
            }
        });


        Intent intent = getIntent();
        if (intent.getBooleanExtra("general", true)) {
            type_fibres = ProfileManager.instance.getStringFor(ProfileManager.InfoType.TargetFibers);
            Log.e(TAG, "onCreate:type_fibres " + type_fibres);
        } else {
            type_fibres = intent.getStringExtra("fibres_type");
            Log.e(TAG, "onCreate:type_fibres===>>> " + type_fibres);
        }
        measuringDay = intent.getIntExtra("measuring_day", 0);
        isLeaked = intent.getBooleanExtra("is_leak_detected", false);
        Log.e(TAG, "onCreate:isLeaked " + isLeaked);
        if (!isLeaked) { //first time app install & fast slow no leak detected
            if (type_fibres.equals("Slow")) {
                Log.e(TAG, "onCreate:Slow ");
                exerciseVideosUri = "EN_standard_exercise_videos_slow.json";
                new ParseStandardVideosTask(exerciseVideosUri, 1).execute();
            } else if (type_fibres.equals("Fast")) {
                Log.e(TAG, "onCreate:Fast ");
                exerciseVideosUri = "EN_standard_exercise_videos_fast.json";
                new ParseStandardVideosTask(exerciseVideosUri, 1).execute();
            } else {
                Log.e(TAG, "onCreate:Both ");
                exerciseVideosUri = "EN_standard_exercise_videos_general.json";
                new ParseStandardVideosTask(exerciseVideosUri, 2).execute();
            }
        } else { //leaked detected (Personalized video)
            if (type_fibres.equals("Slow")) {
                Log.e(TAG, "onCreate:Slow11 ");
                new ParsePersonalizedVideosTask("EN_personalised_exercises.json").execute();
            } else if (type_fibres.equals("Fast")) {
                Log.e(TAG, "onCreate:Fast11 ");
                new ParsePersonalizedVideosTask("EN_personalised_exercises.json").execute();
            } else {
                Log.e(TAG, "onCreate:Both11 ");
                new ParsePersonalizedVideosTask("EN_personalised_exercises.json").execute();
            }

        }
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

    protected void populateList(ArrayList<VideoExercise> videos) {
        ListView videoList = findViewById(R.id.videoList);
        if (videos.size() > 0) {
            MeasureVideoAdapter adapter = new MeasureVideoAdapter(PersionlizedExercise.this, R.layout.cell_video, R.layout.header_cycle, videos);
            videoList.setAdapter(adapter);
        } else {
            videoList.setVisibility(View.GONE);
            showServerErrorMessage();
        }
    }

    public void toggleArrowButton(ImageButton button, Boolean expanded) {
        int arrowDownRes = R.drawable.ic_keyboard_arrow_down_black_24dp;
        int arrowUpRes = R.drawable.ic_keyboard_arrow_up_black_24dp;

        if (expanded)
            button.setImageResource(arrowUpRes);
        else
            button.setImageResource(arrowDownRes);
    }

    public void arrowTapped(ImageButton button) {
        View cell = (View) button.getParent();
        TextView description = cell.findViewById(R.id.lblDescription);
        boolean expanded;
        if (description.getVisibility() == View.GONE) {
            description.setVisibility(View.VISIBLE);
            expanded = true;
        } else {
            description.setVisibility(View.GONE);
            expanded = false;
        }
        toggleArrowButton(button, expanded);

    }

    private void showLoading(Boolean show) {
        if (show) {
            progress = new ProgressDialog(this);
            progress.setTitle("");
            progress.setMessage(getResources().getText(R.string.retrieving_exercises));
            progress.show();
        } else {
            progress.dismiss();
        }
    }

    //standard video
    private class ParseStandardVideosTask extends AsyncTask<Void, Void, ArrayList> {
        String exerciseVideosUri;
        int id;

        public ParseStandardVideosTask(String exerciseVideosUri, int id) {
            this.exerciseVideosUri = exerciseVideosUri;
            this.id = id;
        }

        protected void onPreExecute() {

            showLoading(true);
        }

        protected ArrayList doInBackground(Void... params) {


            InputStream inputStream = null;
            try {
                Log.e(TAG, "doInBackground: " + exerciseVideosUri);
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
                while (videoJsonReader.hasNext()) {
                    videoJsonReader.beginObject();
                    VideoExercise video = new VideoExercise();
                    while (videoJsonReader.hasNext()) {
                        String name = videoJsonReader.nextName();
//                        Log.e(TAG, "doInBackground: "+name+"-->>"+video.getNumber());
                        switch (name) {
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
                    videoList.add(video);
                    int videoCycle = video.getCycle();
                    //FRA: Removed video limitation due to the current user cycle
                    //if(currentCycle >= videoCycle) {
//                    if (videoCycle > cycleNumber) {
//                        cycleNumber++;
//                        videoList.add(getString(R.string.WEEK) + " " + cycleNumber);
//                    }


                    //}
                }
                videoJsonReader.endArray();
                for (int i = 0; i < videoList.size(); i++) {
                    Log.e(TAG, "doInBackground:=== " + videoList.get(i).getNumber());
                }
                if (measuringDay != 0) {
                    switch (measuringDay) {
                        case 1:
                            particularVideoList = getParticularVideoList(8, 11, videoList);
                            break;
                        case 2:
                            particularVideoList = getParticularVideoList(12, 13, videoList);
                            break;
                        case 3:
                            particularVideoList = getParticularVideoList(14, 16, videoList);
                            break;
                        case 4:
                            particularVideoList = getParticularVideoList(17, 18, videoList);
                            break;
                        case 5:
                            particularVideoList = getParticularVideoList(19, 20, videoList);
                            break;
                        case 6:
                            particularVideoList = getParticularVideoList(21, 22, videoList);
                            break;
                        case 7:
                            particularVideoList = getParticularVideoList(23, 24, videoList);
                            break;
                        default:
                            System.out.println("Non-existent JSON field!");
                            break;
                    }
                } else {
                    particularVideoList = getParticularVideoList(1, 7, videoList);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return particularVideoList;
        }

        protected void onPostExecute(ArrayList videos) {
            Log.e(TAG, "onPostExecute: " + id);
//            if (id == 1) { //fast or slow fibres
            showLoading(false);
            populateList(videos);
//            } else { //both fibres
//                Log.e(TAG, "onPostExecute:== " );
//                new ParseStandardVideosTask("EN_standard_exercise_videos_fast.json", 1).execute();
//            }
        }
    }

    //personalised video
    private class ParsePersonalizedVideosTask extends AsyncTask<Void, Void, ArrayList> {
        String exerciseVideosUri;

        public ParsePersonalizedVideosTask(String exerciseVideosUri) {
            this.exerciseVideosUri = exerciseVideosUri;
        }

        protected void onPreExecute() {
            showLoading(true);
        }

        protected ArrayList doInBackground(Void... params) {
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
                while (videoJsonReader.hasNext()) {
                    videoJsonReader.beginObject();
                    VideoExercise video = new VideoExercise();
                    while (videoJsonReader.hasNext()) {
                        String name = videoJsonReader.nextName();
//                        Log.e(TAG, "doInBackground: "+name+"-->>"+video.getNumber());
                        switch (name) {
                            case "number":
                                video.setNumber(videoJsonReader.nextInt());
                                break;
                            case "title":
                                video.setTitle(videoJsonReader.nextString());
                                break;
                            case "code_name":
                                video.setCode_name(videoJsonReader.nextString());
                                break;
                            case "thumb":
                                video.setThumb(videoJsonReader.nextString());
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
//                    int videoCycle = video.getCycle();
                    //FRA: Removed video limitation due to the current user cycle
                    //if(currentCycle >= videoCycle) {
//                    if (videoCycle > cycleNumber) {
//                        cycleNumber++;
//                        videoList.add(getString(R.string.WEEK) + " " + cycleNumber);
//                    }
                    videoList.add(video);
                    Log.e(TAG, "doInBackground:videoList " + videoList.size());

                    //}
                }
                videoJsonReader.endArray();

                if (measuringDay != 0) {
                    switch (measuringDay) {
                        case 1:
                            particularVideoList = getPersonalizedVideoList(add1FibresList(), videoList);
                            break;
                        case 2:
                            particularVideoList = getPersonalizedVideoList(add2FibresList(), videoList);
                            break;
                        case 3:
                            particularVideoList = getPersonalizedVideoList(add3FibresList(), videoList);
                            break;
                        case 4:
                            particularVideoList = getPersonalizedVideoList(add4FibresList(), videoList);
                            break;
                        case 5:
                            particularVideoList = getPersonalizedVideoList(add5FibresList(), videoList);
                            break;
                        case 6:
                            particularVideoList = getPersonalizedVideoList(add6FibresList(), videoList);
                            break;
                        case 7:
                            particularVideoList = getPersonalizedVideoList(add7FibresList(), videoList);
                            break;
                        default:
                            System.out.println("Non-existent JSON field!");
                            break;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            return particularVideoList;
        }

        protected void onPostExecute(ArrayList videos) {

            showLoading(false);
            populateList(videos);

        }
    }

    private ArrayList<VideoExercise> getPersonalizedVideoList(List<String> dayCodenameList, ArrayList<VideoExercise> videoList) {
        for (int i = 0; i < videoList.size(); i++) {
            for (int i1 = 0; i1 < dayCodenameList.size(); i1++) {
                Log.e(TAG, "getPersonalizedVideoList: " + dayCodenameList.get(i1) + "--->>" + videoList.get(i).getCode_name());
                if (dayCodenameList.get(i1).equals(videoList.get(i).getCode_name())) {
                    particularVideoList.add(videoList.get(i));
                }
            }
        }
        return particularVideoList;
    }

    private List<String> add1FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("1.1");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("1.1");
            dayCodenameList.add("1.2");
            dayCodenameList.add("1.3");
        } else {
            dayCodenameList.add("1.1");
            dayCodenameList.add("1.2");
            dayCodenameList.add("1.3");
        }
        return dayCodenameList;
    }

    private List<String> add2FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("2.1");
            dayCodenameList.add("2.2");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("3.1.1s");
            dayCodenameList.add("3.1.2s");
        } else {
            dayCodenameList.add("2.1");
            dayCodenameList.add("2.2");
            dayCodenameList.add("3.1.1s");
            dayCodenameList.add("3.1.2s");
        }
        return dayCodenameList;
    }


    private List<String> add3FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("3.1.1f");
            dayCodenameList.add("3.1.2f");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("3.2s");
            dayCodenameList.add("3.3s");
        } else {
            dayCodenameList.add("3.1.1f");
            dayCodenameList.add("3.1.2f");
            dayCodenameList.add("3.2s");
            dayCodenameList.add("3.3s");
        }
        return dayCodenameList;
    }

    private List<String> add4FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("3.2f");
            dayCodenameList.add("3.3f");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("3.4s");
            dayCodenameList.add("3.5s");
        } else {
            dayCodenameList.add("3.2f");
            dayCodenameList.add("3.3f");
            dayCodenameList.add("3.4s");
            dayCodenameList.add("3.5s");
        }
        return dayCodenameList;
    }

    private List<String> add5FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("3.4f");
            dayCodenameList.add("3.5f");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("4.2s");
        } else {
            dayCodenameList.add("3.4f");
            dayCodenameList.add("3.5f");
            dayCodenameList.add("4.2s");
        }
        return dayCodenameList;
    }

    private List<String> add6FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("5.1f");
            dayCodenameList.add("5.2f");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("4.3s");
            dayCodenameList.add("4.4s");
        } else {
            dayCodenameList.add("5.1f");
            dayCodenameList.add("5.2f");
            dayCodenameList.add("4.3s");
            dayCodenameList.add("4.4s");
        }
        return dayCodenameList;
    }

    private List<String> add7FibresList() {
        if (type_fibres.equals("Fast")) {
            dayCodenameList.add("5.3f");
            dayCodenameList.add("5.4f");
        } else if (type_fibres.equals("Slow")) {
            dayCodenameList.add("4.5s");
        } else {
            dayCodenameList.add("5.3f");
            dayCodenameList.add("5.4f");
            dayCodenameList.add("4.5s");
        }
        return dayCodenameList;
    }

    private ArrayList<VideoExercise> getParticularVideoList(int start, int size, ArrayList<VideoExercise> videoList) {
        Log.e(TAG, "getParticularVideoList: " + videoList.size() + "-->>" + (start - 1) + "-->>" + size);
        for (int i = (start - 1); i < size; i++) {
            Log.e(TAG, "getParticularVideoList:==== " + videoList.get(i));
            particularVideoList.add(videoList.get(i));
        }

        return particularVideoList;
    }


    private class ParseVideosTask extends AsyncTask<Void, Void, ArrayList> {

        protected void onPreExecute() {


            showLoading(true);
        }

        protected ArrayList doInBackground(Void... params) {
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
                while (videoJsonReader.hasNext()) {
                    videoJsonReader.beginObject();
                    VideoExercise video = new VideoExercise();
                    while (videoJsonReader.hasNext()) {
                        String name = videoJsonReader.nextName();
//                        Log.e(TAG, "doInBackground: "+name+"-->>"+video.getNumber());
                        switch (name) {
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
                    if (videoCycle > cycleNumber) {
                        cycleNumber++;
                        videoList.add(getString(R.string.WEEK) + " " + cycleNumber);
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


    public void showServerErrorMessage() {
        TextView serverError = findViewById(R.id.tvServerError);
        serverError.setVisibility(View.VISIBLE);
    }

    private void setConnectionStatusBroadcastReceiver() {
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

    private void checkSensorConnectivity() {
        if (SensorManager.getInstance().isConnected()) {
            imgConnected.setVisibility(View.VISIBLE);
        } else {
            imgConnected.setVisibility(View.INVISIBLE);
        }
    }
}

