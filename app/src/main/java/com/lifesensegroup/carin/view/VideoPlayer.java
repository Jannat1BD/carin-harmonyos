package com.lifesensegroup.carin.view;

import android.app.ProgressDialog;
import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;
import android.util.Log;
import android.widget.MediaController;
import android.widget.VideoView;

import com.lifesensegroup.carin.R;

public class VideoPlayer extends AppCompatActivity {

    private ProgressDialog progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_video_player);
        Intent i = getIntent();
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





    /*@Override
    public void onBackPressed() {
        finish();
    }*/
}
