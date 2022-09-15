package com.lifesensegroup.carin.enumeration

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.Appl

enum class License {
    Apache, MIT;

    fun getText() : String {
        return when (this) {
            Apache -> Appl.context().resources.getString(R.string.apache_license)
            MIT -> Appl.context().resources.getString(R.string.mit_license)
        }
    }
}