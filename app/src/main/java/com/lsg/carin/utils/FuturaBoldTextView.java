package com.lsg.carin.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.support.v7.widget.AppCompatTextView;
import android.widget.TextView;

/**
 * Created by Enric Mayas Márquez on 11/02/16.
 * Copyright (C) 2016 Zinc
 */
public class FuturaBoldTextView extends AppCompatTextView {

    public FuturaBoldTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    public FuturaBoldTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FuturaBoldTextView(Context context) {
        super(context);
        init();
    }

    private void init() {
        if (!isInEditMode()) {
            Typeface tf = Typeface.createFromAsset(getContext().getAssets(), "fonts/FuturaStd-Bold.otf");
            setTypeface(tf);
        }
    }

}
