package com.lifesensegroup.carin.adapter;

import android.content.Context;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.view.fragment.FragmentIntroPage;

public class IntroSwipeAdapterNew extends FragmentPagerAdapter {

    private Context context;

    public IntroSwipeAdapterNew(FragmentManager fm, Context context) {
        super(fm);
        this.context = context;
    }

    @Override
    public Fragment getItem(int position) {
        String text = context.getResources().getStringArray(R.array.intro_titles)[position];
        FragmentIntroPage fragmentIntroPage = new FragmentIntroPage();
        fragmentIntroPage.setTitle(text);
        return fragmentIntroPage;
    }

    @Override
    public int getCount() {
        return context.getResources().getStringArray(R.array.intro_titles).length;
    }
}
