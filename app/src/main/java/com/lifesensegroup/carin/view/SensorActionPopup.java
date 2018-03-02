package com.lifesensegroup.carin.view;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.AppCompatTextView;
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

        ButterKnife.bind(this);
    }
}
