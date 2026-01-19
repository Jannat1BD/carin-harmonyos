package com.lifesensegroup.carin.model

class VideoExercise(
    val code: String,        // e.g., "1", "2", "1.1"
    val title: String,       // e.g., "骨盆底肌群介紹"
    val description: String, // The exercise description
    val videoPath: String,   // Video filename from VideoDownloadManager
    val week: Int            // Week number
) : ListEntity {

    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }
}