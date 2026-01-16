package com.lifesensegroup.carin.model

import org.json.JSONObject

class VideoExercise(
    val code: String,
    val title: String,
    val description: String = "", // Default empty
    val week: Int = 1 // Default week 1
) : ListEntity {

    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }

    // SUPER SIMPLE factory method
    companion object {
        fun fromJson(json: JSONObject): VideoExercise {
            return try {
                VideoExercise(
                    code = json.optString("code", ""),
                    title = json.optString("title", "Untitled"),
                    description = json.optString("description", ""),
                    week = 1 // Hardcode week 1 for now
                )
            } catch (e: Exception) {
                // If anything fails, return a safe object
                VideoExercise(
                    code = "error",
                    title = "Error",
                    description = "",
                    week = 1
                )
            }
        }
    }

    override fun toString(): String {
        return "VideoExercise(code='$code', title='$title')"
    }
}