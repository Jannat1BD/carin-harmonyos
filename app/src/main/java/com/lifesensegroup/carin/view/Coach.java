package com.lifesensegroup.carin.view;

import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.support.v4.app.Fragment;
import android.support.v7.app.AppCompatActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.Spinner;
import android.widget.TextView;

import com.lifesensegroup.carin.R;
import com.lifesensegroup.carin.manager.SensorManager;
import com.lifesensegroup.carin.manager.SettingsManager;
import com.lifesensegroup.carin.view.fragments.FragmentWeek1;
import com.lifesensegroup.carin.view.fragments.FragmentWeek2;
import com.lifesensegroup.carin.view.fragments.FragmentWeek3;
import com.lifesensegroup.carin.view.fragments.FragmentWeek4;
import com.lifesensegroup.carin.view.fragments.FragmentWeek5;
import com.lifesensegroup.carin.view.fragments.FragmentWeek6;
import com.lifesensegroup.carin.view.fragments.FragmentWeek7;

import butterknife.BindArray;
import butterknife.BindView;
import butterknife.ButterKnife;

public class Coach extends AppCompatActivity {

    @BindView(R.id.frameForFragment) FrameLayout frameGuide;
    @BindView(R.id.spinnerWeeks) Spinner spinner;
    @BindArray(R.array.weeks) String[] weeksMenu;
    private int currentWeek;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_coach);
        ButterKnife.bind(this);

        currentWeek = SettingsManager.getInstance().getLastCycleNumber();
        spinner.setAdapter(new CoachSpinnerAdapter(this, android.R.layout.simple_spinner_item, weeksMenu));

        if(currentWeek != 0) {
            setCoachByWeek(currentWeek);
            spinner.setSelection(currentWeek-1, true);
            // FRA: I set as bold the dropdown item for the current week when the menu is closed
            if(spinner.getSelectedItemPosition() == currentWeek-1){
                ((TextView)spinner.getSelectedView()).setTypeface(null, Typeface.BOLD);
            }
        }

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int position, long id) {

                if(position == currentWeek-1){
                    ((TextView) adapterView.getChildAt(position)).setTypeface(null, Typeface.BOLD);
                }

                int weekNumber = position + 1;
                (findViewById(R.id.frameForFragment)).setVisibility(View.VISIBLE);
                setCoachByWeek(weekNumber);
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        overrideFonts(this, findViewById(R.id.tvCoachTitle));
    }

    public void exitTapped(View view) {
        finish();
    }

    @Override
    protected void onStart() {
        super.onStart();
        SensorManager.getInstance().setDelegate(this);
    }

    private void overrideFonts(final Context context, final View v) {
        try {
            if (v instanceof ViewGroup) {
                ViewGroup vg = (ViewGroup) v;
                for (int i = 0; i < vg.getChildCount(); i++) {
                    View child = vg.getChildAt(i);
                    overrideFonts(context, child);
                }
            } else if (v instanceof TextView) {
                ((TextView) v).setTypeface(Typeface.createFromAsset(context.getAssets(), "fonts/FuturaStd-Bold.otf"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void settingsTapped(View view) {
        Intent i = new Intent(getBaseContext(), Settings.class);
        startActivity(i);
    }

    private void setCoachByWeek(int number) {

        switch (number){
            case 1:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek1()).commit();
                break;
            case 2:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek2()).commit();
                break;
            case 3:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek3()).commit();
                break;
            case 4:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek4()).commit();
                break;
            case 5:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek5()).commit();
                break;
            case 6:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek6()).commit();
                break;
            case 7:
                getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, new FragmentWeek7()).commit();
                break;
            default:
                Log.d("Error", "Invalid week number to load the fragment");
                break;
        }
        // FRA: This way allows to set the right fragment using the path string, so there's no need to use a large switch block
        // The fragment must have the same pattern tvName of the string hereunder: "FragmentWeek[number]"

        /*
        String fragmentWeekPath = "com.lsg.carin.view.fragments.FragmentWeek" + number;
        Class<?> fragment;
        try {
            fragment = Class.forName(fragmentWeekPath);
            getSupportFragmentManager().beginTransaction().replace(R.id.frameForFragment, (Fragment) fragment.newInstance()).commit();
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            (findViewById(R.id.frameForFragment)).setVisibility(View.GONE);
        } catch (InstantiationException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        */
    }


    private class CoachSpinnerAdapter extends ArrayAdapter<String>{

        private CoachSpinnerAdapter(Context context, int textViewResourceId, String[] objects) {
            super(context, textViewResourceId, objects);
        }

        @Override
        public View getDropDownView(int position, View cnvtView, ViewGroup prnt){

            this.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

            View spinnerview = super.getDropDownView(position, cnvtView, prnt);
            TextView tvSpinner = (TextView) spinnerview;

            if ((getResources().getConfiguration().screenLayout &
                    Configuration.SCREENLAYOUT_SIZE_MASK) ==
                    Configuration.SCREENLAYOUT_SIZE_XLARGE) {
                tvSpinner.setTextSize(24);
            } else {
                tvSpinner.setTextSize(16);
            }

            if(position == currentWeek-1){
                tvSpinner.setTypeface(Typeface.DEFAULT_BOLD);
            }

            // FRA: I take the number of the selected week in the spinner, getting the last char of the string: so the LAST CHAR HAS TO BE A NUMBER, in order to work
            /*
            String selectedWeek = spinner.getItemAtPosition(spinner.getSelectedItemPosition()).toString();
            int weekInt = Integer.valueOf(selectedWeek.substring(selectedWeek.length()-1));
            if(position == weekInt-1)
                tvSpinner.setBackgroundColor(getResources().getColor(R.color.specialKey));
            */


            // FRA: This is the method if I want to get the tvName of the fragment, instead of the selected item string in the spinner

            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.frameForFragment);
            if(currentFragment != null){
                String fragmentName = currentFragment.getClass().getSimpleName();
                int fragmentNumber;
                try{
                    fragmentNumber = Integer.valueOf(fragmentName.substring(fragmentName.length()-1));
                    if(position == fragmentNumber-1)
                        tvSpinner.setBackgroundColor(getResources().getColor(R.color.lightGrey));
                }catch (Exception e){
                    e.printStackTrace();
                }
            }
            return tvSpinner;
        }
    }
}
