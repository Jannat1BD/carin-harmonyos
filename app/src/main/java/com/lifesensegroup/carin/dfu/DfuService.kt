package com.lifesensegroup.carin.dfu

import android.app.Activity
import com.lifesensegroup.carin.view.AboutActivity
import com.lifesensegroup.carin.view.Home
import no.nordicsemi.android.dfu.DfuBaseService

class DfuService : DfuBaseService() {
    override fun getNotificationTarget(): Class<out Activity>? {
        return AboutActivity::class.java
    }
}