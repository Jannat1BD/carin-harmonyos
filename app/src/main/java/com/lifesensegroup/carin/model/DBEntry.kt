package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

@Entity
data class DBEntry(
    @Id var id: Long = 0,
    var key: String = "",       // NON-nullable
    var value: String? = null
)
