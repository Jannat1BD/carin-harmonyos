package com.lifesensegroup.carin.view;

import android.os.Bundle;
import android.os.PersistableBundle;
import android.support.annotation.Nullable;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import butterknife.BindView;
import butterknife.ButterKnife;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.adapter.IntroSwipeAdapterNew;

public class IntroActivity extends AppCompatActivity {

    @BindView(R.id.introViewPager) ViewPager introViewPager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_intro_new);
        ButterKnife.bind(this);

        IntroSwipeAdapterNew introSwipeAdapter = new IntroSwipeAdapterNew(getSupportFragmentManager(), this);
        introViewPager.setAdapter(introSwipeAdapter);
        introViewPager.setCurrentItem(0, true);
    }
}
