package com.lifesensegroup.carin.model

data class PersonalizedVideoExercise (
        val code: String,
        val title: String,
        val link: String,
        val thumb: String,
        override val week: Int
) : VideoExercise()