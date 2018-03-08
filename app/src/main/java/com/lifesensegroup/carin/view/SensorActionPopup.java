package com.lifesensegroup.carin.view;

import android.content.Intent;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.AppCompatTextView;
import android.util.DisplayMetrics;
import android.widget.ProgressBar;

import com.lifesensegroup.carin.R;

import butterknife.BindView;
import butterknife.ButterKnife;

public class SensorActionPopup extends AppCompatActivity {

    @BindView(R.id.actionProgressBar) ProgressBar actionProgressBar;
    @BindView(R.id.tvActionName) AppCompatTextView tvActionName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_action_popup);

        setWindowSize();

        ButterKnife.bind(this);

        Intent i = getIntent();
        String actionName = i.getStringExtra("actionName");
        tvActionName.setText(actionName);
    }

    private void setWindowSize(){
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        int width = dm.widthPixels;
        int height = dm.heightPixels;

        getWindow().setLayout((int)(width*.7), (int)(width*.7));
    }
}
