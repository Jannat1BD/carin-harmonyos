package com.lifesensegroup.carin.enumeration

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App

enum class License {
    Apache, MIT;

    fun getText() : String {
        return when (this) {
            Apache -> App.context().resources.getString(R.string.apache_license)
            MIT -> App.context().resources.getString(R.string.mit_license)
        }
    }
}