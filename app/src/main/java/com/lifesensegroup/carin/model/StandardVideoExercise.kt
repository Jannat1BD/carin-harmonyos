/*
 * Created by Francesco Narese on 08/06/18 15:21
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 08/06/18 15:21
 */

package com.lifesensegroup.carin.model

data class StandardVideoExercise (
    val number: Int,
    val title: String,
    val duration: String,
    val description: String,
    val thumb: String,
    val link: String,
    val cycle: Int
) : VideoExercise()