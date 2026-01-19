/*package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id

@Entity
data class DBEntry(
    @Id var id: Long = 0,
    var key: String = "",       // NON-nullable
    var value: String? = null
)*/

package com.lifesensegroup.carin.model

import io.objectbox.annotation.Entity
import io.objectbox.annotation.Id
import java.util.*

@Entity
data class DBEntry(
    @Id var id: Long = 0,
    var type: String = "",      // NON-nullable, matches DBEntryType.value
    var value: Int = 0,         // Changed from String? to Int
    var date: Date = Date(),    // Added
    var extraInfo: String = ""  // Added
)