package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*

@Entity
data class Leak(
    @Id var id: Long = 0,
    var activity: Int? = null,  // <-- ADD THIS BACK!
    var cycleNumber: Long? = null,
    var startDate: Date? = null,
    var endDate: Date? = null
) {
    fun getDuration(): Long? {
        return if (startDate != null && endDate != null) {
            endDate!!.time - startDate!!.time
        } else null
    }
}