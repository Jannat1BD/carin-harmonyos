package com.lifesensegroup.carin.adapter

import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.databinding.BindingAdapter

object BindingAdapters {

    @BindingAdapter("app:srcVector")
    fun setSrcVector(view: ImageView, @DrawableRes drawable: Int) {
        view.setImageResource(drawable)
    }
}