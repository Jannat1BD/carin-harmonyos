package com.lifesensegroup.carin.util

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import io.objectbox.annotation.Index
import java.util.*
import com.lifesensegroup.carin.model.Cycle
import com.lifesensegroup.carin.model.Drink
import com.lifesensegroup.carin.model.Leak
import com.lifesensegroup.carin.model.DBEntry
import com.lifesensegroup.carin.model.VideoExerciseReference

// No changes needed here if model classes are annotated for ObjectBox
// Example annotations for model classes:

@Entity
data class CycleBox(
    @Id var id: Long = 0,
    var number: Int = 0,
    var startDate: Date? = null,
    var isFinished: Boolean = false
)

@Entity
data class DrinkBox(
    @Id var id: Long = 0,
    var type: String = "",
    var quantity: Long = 0, // long to allow large drink amounts
    var date: Date? = null,
    var cycleNumber: Int = 0
)

@Entity
data class LeakBox(
    @Id var id: Long = 0,
    var cycleNumber: Int = 0,
    var startDate: Date? = null,
    var endDate: Date? = null,
    var activity: Int = 0,
    var cycleDay: Int = 0
)

@Entity
data class DBEntryBox(
    @Id var id: Long = 0,
    var type: String = "",
    var value: Int = 0,
    var date: Date? = null,
    var extraInfo: String = ""
)

@Entity
data class VideoExerciseReferenceBox(
    @Id var id: Long = 0,
    @Index var week: Int = 0,
    var code: String = "",
    var title: String = "",
    var description: String = "",
    var link: String = "",
    var thumb: String = ""
)
