package com.lifesensegroup.carin.adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.support.v7.widget.AppCompatImageButton;
import android.support.v7.widget.AppCompatImageView;
import android.support.v7.widget.AppCompatTextView;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.model.App;
import com.lifesensegroup.carin.model.BasicVideoExercise;
import com.lifesensegroup.carin.view.Exercise;
import com.lifesensegroup.carin.view.VideoPlayer;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;

/**
 * Created by Enric Mayas Márquez on 12/01/16.
 * Copyright (C) 2016 Zinc
 */

public class VideoAdapter extends ArrayAdapter {

    private Context context;
    private int resourceVideo;
    private int resourceHeader;
    private ArrayList<Object> objects;

    public VideoAdapter(Context context, int resourceVideo, int resourceHeader, ArrayList<Object> objects) {
        super(context, resourceVideo, objects);
        this.context=context;
        this.resourceHeader = resourceHeader;
        this.resourceVideo = resourceVideo;
        this.objects=objects;
    }

    @Override
    public int getViewTypeCount() {
        return 2; // The number of distinct view types the getView() will return.
    }

    @Override
    public int getItemViewType(int position) {
        if (getItem(position) instanceof String){
            return 0;
        }else{
            return 1;
        }
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        final LayoutInflater inflater = ((Activity) context).getLayoutInflater();
        Object item = getItem(position);
        if(getItemViewType(position) == 0){
            convertView = inflater.inflate(resourceHeader, parent, false);
            String headerCell = (String) item;
            ((TextView) convertView.findViewById(R.id.lblCycleText)).setText(headerCell);
        }else {
            convertView = inflater.inflate(resourceVideo, parent, false);
            URL url = null;
            BasicVideoExercise video = (BasicVideoExercise) item;
            try {
                url = new URL(video.getThumb());
            } catch (MalformedURLException e) {
                Log.e("Error","Malformed URL");
                e.printStackTrace();
            }
            AppCompatImageView image = convertView.findViewById(R.id.imgThumb);
            AppCompatImageButton btnPlay = convertView.findViewById(R.id.btnPlay);
            GetThumbParams params = new GetThumbParams(image, url, video.getLink(), video.getTitle(), video.getNumber(), btnPlay);
            new GetThumbTask().execute(params);
            AppCompatTextView description = convertView.findViewById(R.id.lblDescription);
            description.setText(video.getDescription());
            AppCompatTextView duration = convertView.findViewById(R.id.lblDuration);
            duration.setText(video.getDuration());
            AppCompatTextView title = convertView.findViewById(R.id.lblTitle);
            title.setText(video.getTitle());
            AppCompatImageButton seeMore = convertView.findViewById(R.id.arrowDetails);
            seeMore.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View arg0) {
                    Exercise activity = (Exercise) context;
                    //activity.arrowTapped((ImageButton) arg0);
                }
            });
        }
        return convertView;
    }

    private class GetThumbParams{
        public Bitmap bitmap;
        public AppCompatImageView view;
        public URL url;
        public String link;
        public String title;
        public int number;
        public AppCompatImageButton btnPlay;


        public GetThumbParams(AppCompatImageView view, URL url, String link, String title, int number, AppCompatImageButton btnPlay) {
            this.view = view;
            this.url = url;
            this.link = link;
            this.title = title;
            this.number = number;
            this.btnPlay = btnPlay;
        }
    }

    private class GetThumbTask extends AsyncTask<GetThumbParams, Void, GetThumbParams> {
        protected GetThumbParams doInBackground(GetThumbParams... params) {
            try {
                Bitmap bmp = BitmapFactory.decodeStream(params[0].url.openConnection().getInputStream());
                params[0].bitmap = bmp;
            } catch (IOException e) {
                e.printStackTrace();
            }
            return params[0];
        }

        protected void onPostExecute(GetThumbParams result) {
            AppCompatImageView view = result.view;
            final String link = result.link;
            final int number = result.number;
            final String title = result.title;
            view.setImageBitmap(result.bitmap);
            result.btnPlay.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View arg0) {
                    ConnectivityManager cm = (ConnectivityManager) App.Companion.context().getSystemService(Context.CONNECTIVITY_SERVICE);
                    NetworkInfo netInfo = cm.getActiveNetworkInfo();
                    if(netInfo != null && netInfo.isConnected()) {
                        Intent i = new Intent(context.getApplicationContext(), VideoPlayer.class);
                        i.putExtra("uri", link);
                        i.putExtra("number", number);
                        i.putExtra("title", title);
                        i.putExtra("exercise", true);
                        context.startActivity(i);
                    } else {
                        Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show();
                    }
                }
            });
        }
    }
}
