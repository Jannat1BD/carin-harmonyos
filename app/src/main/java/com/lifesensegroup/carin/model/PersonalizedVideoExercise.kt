package com.lifesensegroup.carin.model

data class PersonalizedVideoExercise (
        val number: Int,
        val title: String,
        val code_name: String,
        val thumb: String,
        val link: String,
        override val week: Int
) : VideoExercise()