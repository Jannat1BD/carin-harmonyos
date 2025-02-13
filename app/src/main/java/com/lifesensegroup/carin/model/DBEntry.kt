/*
 * Created by Francesco Narese on 11/06/18 14:11
 * Copyright (c) 2018 LifeSense Group. All rights reserved.
 *
 * Last modified on 11/06/18 14:11
 */

package com.lifesensegroup.carin.model

//import com.vicpin.krealmextensions.AutoIncrementPK
//import io.realm.RealmObject
//import io.realm.annotations.PrimaryKey
//import io.realm.annotations.RealmClass
import java.util.*

//@RealmClass
//@AutoIncrementPK
//open class DBEntry(
open class DBEntry(
        var type: String? = null,
        var value: Int? = null,
        var date: Date? = null,
        var extraInfo: String? = null,
//) : RealmObject()
//{
   // @PrimaryKey var id: Long? = null
//}
    var id: Long? = null
)