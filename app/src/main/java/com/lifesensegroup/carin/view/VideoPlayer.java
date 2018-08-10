package com.lifesensegroup.carin.view;

import android.app.ProgressDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.widget.MediaController;
import android.widget.VideoView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.enumeration.DBEntryType;
import com.lifesensegroup.carin.manager.DBManager;

import java.util.Date;

public class VideoPlayer extends AppCompatActivity {

    final private int MINIMUM_SECS_FOR_DBENTRY = 15;

    private ProgressDialog progress;

    private Date openedVideoDate;
    private int videoNumber;
    private String videoTitle;

    private boolean isVideoExercise;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);
        openedVideoDate = new Date();
        Intent i = getIntent();
        videoNumber = i.getIntExtra("number", 0);
        videoTitle = i.getStringExtra("title");
        isVideoExercise = i.getBooleanExtra("exercise", false);
        openVideo(i.getStringExtra("uri"));
    }


    public void openVideo(String link){
        showLoading(true);
        VideoView view = findViewById(R.id.videoView);
        MediaController controller = new MediaController(this);
        controller.setAnchorView(view);
        controller.setMediaPlayer(view);
        view.setMediaController(controller);
        view.setVideoURI(Uri.parse(link));
        view.start();
        view.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
            @Override
            public void onPrepared(MediaPlayer mp) {
                showLoading(false);
            }
        });
    }

    private void showLoading(Boolean show){
        if(show){
            progress = new ProgressDialog(this);
            progress.setTitle("");
            progress.setMessage(getResources().getText(R.string.loading_video));
            progress.show();
        }else{
            progress.dismiss();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (isVideoExercise) {
            long videoWatchedTime = (new Date().getTime() - openedVideoDate.getTime()) / 1000;
            if (videoWatchedTime >= MINIMUM_SECS_FOR_DBENTRY) {
                DBManager.instance.createDBEntry(DBEntryType.Video, videoNumber, openedVideoDate, videoTitle);
            }
        }
    }

    /*@Override
    public void onBackPressed() {
        finish();
    }*/
}
