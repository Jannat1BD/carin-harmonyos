/*
 * Created by Francesco Narese on 11/06/18 14:21
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:21
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.DBManager
import com.vicpin.krealmextensions.AutoIncrementPK
import com.vicpin.krealmextensions.save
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

//    fun getDuration(): Long? {
//        return endDate?.let { end ->
//            startDate?.let { start ->
//                end.time - start.time
//            }
//        }
//    }

    fun getDuration(): Long? {
        var duration: Long? = null
        startDate?.let { start ->
            endDate?.let { end ->
                duration = end.time - start.time
            } ?: run {
                DBManager.instance.getCycle(cycleNumber!!)?.let { cycle ->
                    if (cycle.isFinished) {
                        val leaks = DBManager.instance.getLeaksForCycle(cycle)
                        val index = leaks.indexOfFirst { it.id == this.id }
                        duration = if (index == leaks.count()-1) { // if it's last leak of cycle
                            val endDate = cycle.getEndDate()
                            endDate!!.time - start.time
                        } else { // if it's not the last leak of cycle
                            val nextLeak = leaks[index+1]
                            val endDate = nextLeak.startDate
                            endDate!!.time - start.time
                        }
                    } else {
                        duration = null
                    }
                }
            }
        }
        return duration
    }
}