package com.lifesensegroup.carin.utils;

import android.content.Context;
import android.graphics.Typeface;
import android.support.v7.widget.AppCompatTextView;
import android.util.AttributeSet;

/**
 * Created by Enric Mayas Márquez on 11/02/16.
 * Copyright (C) 2016 Zinc
 */
public class FuturaHeavyTextView extends AppCompatTextView {

    public FuturaHeavyTextView(Context context, AttributeSet attrs, int defStyle) {
        super(context, attrs, defStyle);
        init();
    }

    public FuturaHeavyTextView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public FuturaHeavyTextView(Context context) {
        super(context);
        init();
    }

    private void init() {
        if (!isInEditMode()) {
            Typeface tf = Typeface.createFromAsset(getContext().getAssets(), "fonts/FuturaStd-Heavy.otf");
            setTypeface(tf);
        }
    }

}
