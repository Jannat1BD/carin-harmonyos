package com.lsg.carin.view;

import android.support.v4.app.FragmentActivity;
import android.support.v4.view.ViewPager;
import android.os.Bundle;

import com.lsg.carin.R;

import butterknife.BindView;
import butterknife.ButterKnife;

public class Intro extends FragmentActivity {

    @BindView(R.id.introViewPager) ViewPager viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro);
        ButterKnife.bind(this);

        IntroSwipeAdapter introSwipeAdapter = new IntroSwipeAdapter(getSupportFragmentManager());
        viewPager.setAdapter(introSwipeAdapter);
    }
}
