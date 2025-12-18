package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*

@Entity
data class Leak(
    @Id var id: Long = 0,
    var activity: Int? = null,
    var cycleNumber: Int,
    var startDate: Date? = null,
    var endDate: Date? = null
) {
    fun getDuration(): Long? {
        // Use local variables to avoid smart cast issues
        val localStartDate = startDate
        val localEndDate = endDate

        return if (localStartDate != null && localEndDate != null) {
            localEndDate.time - localStartDate.time
        } else {
            null
        }
    }
}