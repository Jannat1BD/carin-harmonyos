package com.lifesensegroup.carin.view;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.AppCompatEditText;
import android.view.View;

import butterknife.BindView;
import butterknife.ButterKnife;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.IntroSwipeAdapterNew;
import com.lifesensegroup.carin.manager.SettingsManager;

import java.util.Timer;
import java.util.TimerTask;

public class IntroActivity extends AppCompatActivity {

    @BindView(R.id.introViewPager) ViewPager introViewPager;
    @BindView(R.id.txtEmail) AppCompatEditText txtEmail;

    IntroSwipeAdapterNew introSwipeAdapter;
    private int counter = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro_new);
        ButterKnife.bind(this);
        introSwipeAdapter = new IntroSwipeAdapterNew(getSupportFragmentManager(), this);
        introViewPager.setAdapter(introSwipeAdapter);

        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new ScrollTimerTask(), 2200, 2200);
    }

    public void startTapped(View view) {
        SettingsManager.getInstance().setEmail(txtEmail.toString());
        Intent i = new Intent(this, QuestionsActivity.class);
        startActivity(i);
    }

    private class ScrollTimerTask extends TimerTask {

        @Override
        public void run() {
            IntroActivity.this.runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    int pageToShow = ++counter % introSwipeAdapter.getCount();
                    introViewPager.setCurrentItem(pageToShow);
                }
            });
        }
    }
}
