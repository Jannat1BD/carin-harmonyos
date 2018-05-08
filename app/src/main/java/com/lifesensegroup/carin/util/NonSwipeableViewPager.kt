package com.lifesensegroup.carin.util

import android.content.Context
import android.support.v4.view.ViewPager
import android.view.MotionEvent

class NonSwipeableViewPager(context: Context) : ViewPager(context) {

    var swipePagingEnabled: Boolean = true

    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        return swipePagingEnabled && super.onTouchEvent(ev)
    }

    override fun onInterceptTouchEvent(ev: MotionEvent?): Boolean {
        return swipePagingEnabled && super.onInterceptTouchEvent(ev)
    }
}