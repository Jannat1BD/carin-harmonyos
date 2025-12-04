package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*

@Entity
data class Drink(
    @Id var id: Long = 0,
    var type: String? = null,
    var quantity: Long? = null,     // <-- quantity as Long
    var date: Date? = null,
    //var cycleNumber: Long? = null   // <-- match Cycle.number type
    var cycleNumber: Long? = 0
)
