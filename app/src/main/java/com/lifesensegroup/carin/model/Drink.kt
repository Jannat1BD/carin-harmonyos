/*
 * Created by Francesco Narese on 11/06/18 14:15
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:15
 */

package com.lifesensegroup.carin.model

//import com.vicpin.krealmextensions.AutoIncrementPK
//import io.realm.RealmObject
//import io.realm.annotations.PrimaryKey
//import io.realm.annotations.RealmClass
import java.util.*

//@RealmClass
//@AutoIncrementPK
//open class Drink (
    //var type: String? = null,
   // var quantity: Int? = null,
    //var date: Date? = null,
    //var cycleNumber: Int? = null
//) : RealmObject(){
  //  @PrimaryKey var id: Long? = null
//}

data class Drink(
    var id: Long? = null, // You can manage this manually or through another database
    var type: String? = null,
    var quantity: Int? = null,
    var date: Date? = null,
    var cycleNumber: Int? = null
)