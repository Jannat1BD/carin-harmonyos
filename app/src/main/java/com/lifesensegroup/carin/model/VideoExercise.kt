package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.util.ListEntity
import com.lifesensegroup.carin.util.ListEntityEnum

open class VideoExercise : ListEntity {
    open val level: Int = 0
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }
}