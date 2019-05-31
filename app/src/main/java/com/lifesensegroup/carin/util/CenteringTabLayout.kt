package com.lifesensegroup.carin.util

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import androidx.core.view.ViewCompat
import com.google.android.material.tabs.TabLayout

class CenteringTabLayout(context: Context, attributeSet: AttributeSet) : TabLayout(context, attributeSet) {

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)

        val firstTab = (getChildAt(0) as ViewGroup).getChildAt(0)
        val lastTab = (getChildAt(0) as ViewGroup).getChildAt((getChildAt(0) as ViewGroup).childCount - 1)

        if (firstTab != null && lastTab != null) {
            ViewCompat.setPaddingRelative(
                    getChildAt(0),
                    width / 2 - firstTab.width / 2,
                    0,
                    width / 2 - lastTab.width / 2,
                    0
            )
        }
    }
}