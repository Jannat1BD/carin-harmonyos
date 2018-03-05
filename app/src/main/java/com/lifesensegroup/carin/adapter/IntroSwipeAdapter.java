package com.lifesensegroup.carin.adapter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentPagerAdapter;
import android.util.Log;

import com.lifesensegroup.carin.view.fragments.Intro1Feel;
import com.lifesensegroup.carin.view.fragments.Intro2Train;
import com.lifesensegroup.carin.view.fragments.Intro3Measure;

/**
 * Created by Francesco on 08/08/2017.
 */

public class IntroSwipeAdapter extends FragmentPagerAdapter {

    public IntroSwipeAdapter(FragmentManager fm) {super(fm);}

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new Intro1Feel();
            case 1:
                return new Intro2Train();
            case 2:
                return new Intro3Measure();
            default:
                Log.d("Error", "Invalid intro fragment");
                return null;
        }
    }

    @Override
    public int getCount() {
        return 3;
    }
}
