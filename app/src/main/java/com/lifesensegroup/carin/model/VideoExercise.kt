package com.lifesensegroup.carin.model

import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import io.realm.annotations.RealmClass

@RealmClass
open class VideoExercise (
        @PrimaryKey var code: String? = null,
        var title: String? = null,
        var description: String? = null,
        var link: String? = null,
        var thumb: String? = null,
        var week: Int? = null
) : ListEntity, RealmObject() {
    override fun type(): ListEntityEnum {
        return ListEntityEnum.Video
    }
}