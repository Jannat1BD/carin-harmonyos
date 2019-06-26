package com.lifesensegroup.carin.enumeration

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App

enum class Sentiment(val score: Int, val string: String, val description: String) {
    VeryDissatisfied(1, App.context().resources.getString(R.string.sentiment_1), App.context().resources.getString(R.string.sentiment_1_description)),
    Dissatisfied(2, App.context().resources.getString(R.string.sentiment_2), App.context().resources.getString(R.string.sentiment_2_description)),
    Neutral(3, App.context().resources.getString(R.string.sentiment_3), App.context().resources.getString(R.string.sentiment_3_description)),
    Satisfied(4, App.context().resources.getString(R.string.sentiment_4), App.context().resources.getString(R.string.sentiment_4_description)),
    VerySatisfied(5, App.context().resources.getString(R.string.sentiment_5), App.context().resources.getString(R.string.sentiment_5_description))
}