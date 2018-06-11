/*
 * Created by Francesco Narese on 11/06/18 14:11
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:11
 */

package com.lifesensegroup.carin.model

import io.realm.RealmObject
import java.util.*

open class DBLogKotlin(
        val type: String,
        val value: Int,
        val date: Date,
        val extraInfo: String
) : RealmObject()