package com.lifesensegroup.carin.model

import java.util.*

data class Leak(
    var id: Long? = null,
    var activity: Int? = null,
    var cycleNumber: Int? = null,
    var startDate: Date? = null,
    var endDate: Date? = null
) {
    // Calculate duration without DB access
    fun getDuration(): Long? {
        return if (startDate != null && endDate != null) {
            endDate!!.time - startDate!!.time
        } else {
            null // No duration if dates are missing
        }
    }

    // Remove database dependency
    fun getCycle(): Cycle? {
        return null // Returning null since we are not using a database
    }
}
