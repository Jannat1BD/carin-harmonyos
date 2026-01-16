package com.lifesensegroup.carin.model

class VideoExercise(
    val code: String,
    val title: String,
    val description: String,
    val week: Int
) : ListEntity {

    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }

    // Simple toString for debugging
    override fun toString(): String {
        return "VideoExercise(code='$code', title='$title', week=$week)"
    }
}