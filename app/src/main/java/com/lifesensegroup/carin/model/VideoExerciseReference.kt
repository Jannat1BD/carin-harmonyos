package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

@Entity
open class VideoExerciseReference(
        @Id var id: Long = 0,     // ObjectBox requires an ID
        var code: String? = null,
        var week: Int = 0,        // Non-nullable for ObjectBox queries
        var fibers: String? = null
)
