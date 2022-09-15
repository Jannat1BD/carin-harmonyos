package com.lifesensegroup.carin.enumeration

import androidx.annotation.ColorRes
import androidx.annotation.StringRes
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.Appl

enum class Sentiment(val score: Int, @StringRes private val string: Int, @StringRes private val description: Int, @ColorRes private val colour: Int) {
    VeryDissatisfied(1, R.string.sentiment_1, R.string.sentiment_1_description, R.color.rating_sentiment_1),
    Dissatisfied(2, R.string.sentiment_2, R.string.sentiment_2_description, R.color.rating_sentiment_2),
    Neutral(3, R.string.sentiment_3, R.string.sentiment_3_description, R.color.rating_sentiment_3),
    Satisfied(4, R.string.sentiment_4, R.string.sentiment_4_description, R.color.rating_sentiment_4),
    VerySatisfied(5, R.string.sentiment_5, R.string.sentiment_5_description, R.color.rating_sentiment_5);

    fun getString() : String {
        return Appl.context().resources.getString(this.string)
    }

    fun getDescription() : String {
        return Appl.context().resources.getString(this.description)
    }

    fun getColour() : Int {
        return Appl.context().resources.getColor(this.colour)
    }

    companion object {
        fun from(score: Int): Sentiment? {
            return values().find { it.score == score }
        }
    }
}