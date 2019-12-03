/*
 * Created by Francesco Narese on 11/06/18 14:21
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:21
 */

package com.lifesensegroup.carin.model

import com.vicpin.krealmextensions.AutoIncrementPK
import io.realm.RealmObject
import io.realm.annotations.PrimaryKey
import io.realm.annotations.RealmClass
import java.util.*

@RealmClass
@AutoIncrementPK
open class Leak  (
        var activity: Int? = null,
        var cycleNumber: Int? = null,
        var startDate: Date? = null,
        var endDate: Date? = null
) : RealmObject() {
    @PrimaryKey var id: Long? = null

    fun getDuration(): Long? {
        return endDate?.let { end ->
            startDate?.let { start ->
                end.time - start.time
            }
        }
    }
}