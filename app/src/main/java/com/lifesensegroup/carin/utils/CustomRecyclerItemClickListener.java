package com.lifesensegroup.carin.utils;

import android.content.Context;
import android.support.v7.widget.RecyclerView;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;

/**
 * Created by Francesco on 21/12/2017.
 */

public class CustomRecyclerItemClickListener implements RecyclerView.OnItemTouchListener {

    private RecyclerView.OnItemTouchListener myListener;

    interface OnItemTouchListener{
        void onItemShortTouch(View view, int position);
        void onItemLongTouch(View view, int position);
    }

    GestureDetector myGestureDetector;

    public CustomRecyclerItemClickListener(Context context, RecyclerView.OnItemTouchListener listener){
        myListener = listener;
        myGestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener()){

        };
    }

    @Override
    public boolean onInterceptTouchEvent(RecyclerView rv, MotionEvent e) {
        return false;
    }

    @Override
    public void onTouchEvent(RecyclerView rv, MotionEvent e) {

    }

    @Override
    public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {

    }
}
