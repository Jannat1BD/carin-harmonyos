package com.lifesensegroup.carin.view;

import android.content.Intent;
import android.support.design.widget.TabLayout;
import android.support.v4.app.FragmentActivity;
import android.support.v4.view.ViewPager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.IntroSwipeAdapter;
import com.lifesensegroup.carin.manager.NotificationsManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.util.Setting;

import butterknife.BindView;
import butterknife.ButterKnife;

public class Intro extends FragmentActivity {

    @BindView(R.id.introViewPager) ViewPager viewPager;
    @BindView(R.id.tabDots) TabLayout tabDots;
    @BindView(R.id.btnStart) Button startButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);
        ButterKnife.bind(this);

        IntroSwipeAdapter introSwipeAdapter = new IntroSwipeAdapter(getSupportFragmentManager());
        viewPager.setAdapter(introSwipeAdapter);
        tabDots.setupWithViewPager(viewPager, true);
    }

    public void startTapped(View view){
        SettingsManager.getInstance().set(Setting.IntType.NotificationFilter, NotificationsManager.ALL_NOTIFICATIONS);
        Intent i = new Intent(getBaseContext(), ConnectNewSensor.class);
        i.putExtra("COMING_FROM_INTRO", true);
        // FRA: When you go to the Home, this flag clears all the activities from the stack.
        // This way you can't go back to the starting config with the back key after landing to the home.
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        finish();
        startActivity(i);
    }
}
