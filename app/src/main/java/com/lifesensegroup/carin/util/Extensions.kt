/*
 * Created by Francesco Narese on 27/06/18 09:42
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 27/06/18 09:42
 */

package com.lifesensegroup.carin.util

import android.support.v4.content.res.ResourcesCompat
import android.support.v7.app.AlertDialog
import android.util.AttributeSet
import android.widget.Button
import android.widget.TextView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*
import java.util.regex.Pattern

fun Date.convertToStringWith(dateFormat : SimpleDateFormat) : String {
    dateFormat.timeZone = TimeZone.getDefault()
    return dateFormat.format(this)
}

fun String.isEmail() : Boolean {
    return Pattern.compile(
            "^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]|[\\w-]{2,}))@"
                    + "((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                    + "[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\."
                    + "([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?"
                    + "[0-9]{1,2}|25[0-5]|2[0-4][0-9]))|"
                    + "([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})$"
    ).matcher(this).matches()
}

fun AlertDialog.customized() {
    this.setCancelable(false)
    this.findViewById<TextView>(R.id.alertTitle)?.typeface = ResourcesCompat.getFont(App.context(), R.font.futura_std_heavy)
    this.findViewById<TextView>(android.R.id.message)?.let {
        it.typeface = ResourcesCompat.getFont(App.context(), R.font.futura_std_medium)
        it.setLineSpacing(0f, 1.4f)
    }
    this.getButton(AlertDialog.BUTTON_POSITIVE)?.typeface = ResourcesCompat.getFont(App.context(), R.font.futura_std_heavy)
    this.getButton(AlertDialog.BUTTON_NEGATIVE)?.typeface = ResourcesCompat.getFont(App.context(), R.font.futura_std_heavy)
    this.getButton(AlertDialog.BUTTON_NEUTRAL)?.typeface = ResourcesCompat.getFont(App.context(), R.font.futura_std_heavy)
}

fun <E> MutableCollection<E>.addIfNotExists(element: E){
    if (!this.contains(element)){
        this.add(element)
    }
}

fun <E> MutableCollection<E>.addAllIfNotExist(elements: Collection<E>) {
    for (element in elements){
        if (!this.contains(element)){
            this.add(element)
        }
    }
}

fun <E> MutableList<E>.addAllIfNotExist(elements: Collection<E>) {
    for (element in elements){
        if (!this.contains(element)){
            this.add(element)
        }
    }
}

fun JSONObject.hasValid(keys: List<String>) : Boolean {
    var isValid = true
    for (key in keys) {
        if (!this.has(key)) {
            isValid = false
        }
    }
    return isValid
}