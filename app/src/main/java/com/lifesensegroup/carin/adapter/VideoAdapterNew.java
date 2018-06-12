package com.lifesensegroup.carin.adapter;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.view.Exercise;
import com.lifesensegroup.carin.view.VideoPlayer;
import com.lifesensegroup.carin.model.VideoExercise;

import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

/**
 * Created by Francesco on 29/08/2017.
 */

//// FRA: NOT USED AND NOT FINISHED

public class VideoAdapterNew extends RecyclerView.Adapter<VideoAdapterNew.ViewHolder> {

    private Context context;
    private List<VideoExercise> videoList;

    public VideoAdapterNew(Context context, List<VideoExercise> videoList) {
        this.context = context;
        this.videoList = videoList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.cell_video, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        VideoExercise video = videoList.get(position);

        // FRA: Setting the texts
        holder.title.setText(video.getTitle());
        holder.duration.setText(video.getDuration());
        holder.description.setText(video.getDescription());

        // FRA: Setting the image
        URL url = null;
        try {
            url = new URL(video.getThumb());
        } catch (MalformedURLException e) {
            System.out.println("Malformed URL");
            e.printStackTrace();
        }
        ImageView image = holder.image;
        ThumbParams params = new ThumbParams(image, url, video.getLink());
        new GetThumbTask().execute(params);

        holder.arrow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View arg0) {
                Exercise activity = (Exercise) context;
                activity.arrowTapped((ImageButton) arg0);
            }
        });

    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder{

        public ImageView image;
        public TextView title;
        public TextView duration;
        public TextView description;
        public ImageButton arrow;

        public ViewHolder(View itemView) {
            super(itemView);

            image = itemView.findViewById(R.id.imgThumb);
            title = itemView.findViewById(R.id.lblTitle);
            duration = itemView.findViewById(R.id.lblDuration);
            description = itemView.findViewById(R.id.lblDescription);
            arrow = itemView.findViewById(R.id.arrowDetails);
        }
    }

    private class ThumbParams{
        public Bitmap bitmap;
        public ImageView view;
        public URL url;
        public String link;

        public ThumbParams(ImageView view, URL url, String link) {
            this.view = view;
            this.url = url;
            this.link = link;
        }
    }

    private class GetThumbTask extends AsyncTask<VideoAdapterNew.ThumbParams, Void, VideoAdapterNew.ThumbParams> {
        protected VideoAdapterNew.ThumbParams doInBackground(VideoAdapterNew.ThumbParams... params) {
            try {
                Bitmap bmp = BitmapFactory.decodeStream(params[0].url.openConnection().getInputStream());
                params[0].bitmap = bmp;
            } catch (IOException e) {
                e.printStackTrace();
            }
            return params[0];
        }

        protected void onPostExecute(VideoAdapterNew.ThumbParams result) {
            ImageView view = result.view;
            final String link = result.link;
            view.setImageBitmap(result.bitmap);
            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View arg0) {
                    Intent i = new Intent(context.getApplicationContext(), VideoPlayer.class);
                    i.putExtra("uri", link);
                    context.startActivity(i);
                }
            });
        }
    }
}
