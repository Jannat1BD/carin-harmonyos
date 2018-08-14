/*
 * Created by Francesco Narese on 27/06/18 09:42
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 27/06/18 09:42
 */

package com.lifesensegroup.carin.util

import java.text.SimpleDateFormat
import java.util.*

fun Date.convertToStringWith(dateFormat : SimpleDateFormat) : String {
    dateFormat.timeZone = TimeZone.getDefault()
    return dateFormat.format(this)
}