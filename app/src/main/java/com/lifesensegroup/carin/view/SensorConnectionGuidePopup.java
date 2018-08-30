package com.lifesensegroup.carin.view;

import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.support.v7.widget.AppCompatTextView;
import android.util.DisplayMetrics;
import android.view.View;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.ProfileManager;
import com.lifesensegroup.carin.enumeration.ProfileInfo;
import com.lifesensegroup.carin.enumeration.SensorType;

public class SensorConnectionGuidePopup extends AppCompatActivity {

    private AppCompatTextView tvSensorConnectionGuide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_connection_guide_popup);

        tvSensorConnectionGuide = findViewById(R.id.tvSensorConnectionGuide);
        if (ProfileManager.getInstance().get(ProfileInfo.StringType.SensorType).equals(SensorType.V2_0.name())){
            tvSensorConnectionGuide.setText(R.string.sensor_connection_guide_sensor_v2_0);
        } else {
            tvSensorConnectionGuide.setText(R.string.sensor_connection_guide_sensor_v2_1);
        }

        setWindowSize();
    }

    private void setWindowSize(){
        DisplayMetrics dm = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(dm);

        int width = dm.widthPixels;
        int height = dm.heightPixels;

        getWindow().setLayout((int)(width*.9), (int)(height*.8));
    }

    public void close(View view) {
        finish();
    }
}
