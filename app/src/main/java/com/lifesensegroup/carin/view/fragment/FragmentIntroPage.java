package com.lifesensegroup.carin.view.fragment;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.support.v7.widget.AppCompatTextView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.lifesensegroup.carin.R;

public class FragmentIntroPage extends Fragment {

    AppCompatTextView tvTitle;
    String title;

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_intro_page, container, false);
        tvTitle = view.findViewById(R.id.tvTitle);
        tvTitle.setText(title);
        return view;
    }

    public void setTitle(String title){
        this.title = title;
    }
}
