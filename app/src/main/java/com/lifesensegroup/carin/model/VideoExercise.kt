package com.lifesensegroup.carin.model

class VideoExercise (
        val code: String,
        val title: String,
        val description: String,
        val link: String,
        val thumb: String,
        val week: Int
) : ListEntity {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }
}