package com.lifesensegroup.carin.model

import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import io.realm.annotations.RealmClass

@RealmClass
open class VideoExerciseReference (
        @PrimaryKey var code: String? = null,
        //var title: String? = null,
        //var description: String? = null,
        //var link: String? = null,
        //var thumb: String? = null,
        var week: Int? = null,
        var fibers: String? = null
) : RealmObject()