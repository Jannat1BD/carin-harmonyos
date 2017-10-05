package com.lsg.carin.view;

import android.content.Intent;
import android.support.design.widget.TabLayout;
import android.support.v4.app.FragmentActivity;
import android.support.v4.view.ViewPager;
import android.os.Bundle;
import android.view.View;

import com.lsg.carin.R;
import com.lsg.carin.manager.SettingsManager;

import butterknife.BindView;
import butterknife.ButterKnife;

public class Intro extends FragmentActivity {

    @BindView(R.id.introViewPager) ViewPager viewPager;
    @BindView(R.id.tabDots) TabLayout tabDots;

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
        SettingsManager.getInstance().setFirstUse(false);
        Intent i = new Intent(getApplicationContext(), Home.class);
        // FRA: When you go to the Home, this flag clears all the activities from the stack. In this way you can't go back to the starting config through the softkeys after landing to the home.
        i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
    }
}
