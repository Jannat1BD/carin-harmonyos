/*
 * Created by Francesco Narese on 11/06/18 09:40
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 09:40
 */

package com.lifesensegroup.carin.model

import com.lifesensegroup.carin.manager.CycleManager
import com.lifesensegroup.carin.manager.ProgressManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.sumByLong
//import com.vicpin.krealmextensions.query
//import io.realm.RealmObject
//import io.realm.annotations.PrimaryKey
//import io.realm.annotations.RealmClass
import java.util.*

// @RealmClass
//open class Cycle (
      //  @PrimaryKey var number: Int? = null,
      //  var startDate: Date? = null
      //  ) : RealmObject() {
   // var isFinished = false

  //fun getEndDate() : Date? {
      //  return startDate?.let { start ->
      //      Date(start.time + Utils.MILLIS_IN_A_DAY * CycleManager.DAYS_PER_CYCLE)
     //   }
  //  }

   // fun getDrinks() : List<Drink> {
      //  return Drink().query { equalTo("cycleNumber", number) }.sortedBy { it.date }
   // }

  //  fun getLeaks() : List<Leak> {
     //   return Leak().query { equalTo("cycleNumber", number) }.sortedBy { it.startDate }
  //  }

   // fun getWetTime(): Long {
   //     return getLeaks().sumByLong { it.getDuration() ?: 0 }
  //  }

  //  fun getProgress(): Int {
     //   return ProgressManager.instance.calculateProgressFor(this)
  //  }
//}
  data class Cycle(
      var number: Int? = null,
      var startDate: Date? = null,
      var isFinished: Boolean = false
  ) {
      fun getEndDate(): Date? {
          return startDate?.let { start ->
              Date(start.time + Utils.MILLIS_IN_A_DAY * CycleManager.DAYS_PER_CYCLE)
          }
      }

      // Replace these methods with your own logic if needed
      fun getDrinks(): List<Drink> {
          // Implement logic to retrieve drinks associated with this cycle
          return emptyList()
      }

      fun getLeaks(): List<Leak> {
          // Implement logic to retrieve leaks associated with this cycle
          return emptyList()
      }

      fun getWetTime(): Long {
          return getLeaks().sumByLong { it.getDuration() ?: 0 }
      }

      fun getProgress(): Int {
          return ProgressManager.instance.calculateProgressFor(this)
      }
  }