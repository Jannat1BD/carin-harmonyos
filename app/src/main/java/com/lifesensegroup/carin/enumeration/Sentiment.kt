package com.lifesensegroup.carin.enumeration

import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App

enum class Sentiment(val score: Int, val string: String, val description: String, @ColorRes private val colour: Int) {
    VeryDissatisfied(1, App.context().resources.getString(R.string.sentiment_1), App.context().resources.getString(R.string.sentiment_1_description), R.color.rating_sentiment_1),
    Dissatisfied(2, App.context().resources.getString(R.string.sentiment_2), App.context().resources.getString(R.string.sentiment_2_description), R.color.rating_sentiment_2),
    Neutral(3, App.context().resources.getString(R.string.sentiment_3), App.context().resources.getString(R.string.sentiment_3_description), R.color.rating_sentiment_3),
    Satisfied(4, App.context().resources.getString(R.string.sentiment_4), App.context().resources.getString(R.string.sentiment_4_description), R.color.rating_sentiment_4),
    VerySatisfied(5, App.context().resources.getString(R.string.sentiment_5), App.context().resources.getString(R.string.sentiment_5_description), R.color.rating_sentiment_5);

    fun getColour() : Int {
        return App.context().resources.getColor(this.colour)
    }

    companion object {
        fun from(score: Int): Sentiment? {
            return values().find { it.score == score }
        }
    }
}