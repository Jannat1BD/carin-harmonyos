package com.lifesensegroup.carin.view

import java.util.ArrayList

/**
 * Created by Asmita_Tecocraft on 8/21/2018.
 */
class PersonalisedVideo {
    //LinkedHashSet for remove duplicate string value
    var personalisedCodeList: LinkedHashSet<String> = LinkedHashSet() //personalised video list based on type of fibres

    init {
        instance = this
    }

    companion object {
        lateinit var instance: PersonalisedVideo
    }

    fun firstPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast" || type_fibres == "Both") {
            personalisedCodeList.add("1.1")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("1.1")
            personalisedCodeList.add("1.2")
            personalisedCodeList.add("1.3")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

    fun secondPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast" || type_fibres == "Both") {
            personalisedCodeList.add("2.1")
            personalisedCodeList.add("2.2")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("3.1.1s")
            personalisedCodeList.add("3.1.2s")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

    fun thirdPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast") {
            personalisedCodeList.add("3.1.1f")
            personalisedCodeList.add("3.1.2f")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("1.1")
            personalisedCodeList.add("3.2s")
            personalisedCodeList.add("3.3s")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

    fun fourthPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast" || type_fibres == "Both") {
            personalisedCodeList.add("3.2f")
            personalisedCodeList.add("3.3f")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("3.4s")
            personalisedCodeList.add("3.5s")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

    fun fifthPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast" || type_fibres == "Both") {
            personalisedCodeList.add("3.4f")
            personalisedCodeList.add("3.5f")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("4.2s")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

    fun sixthPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast" || type_fibres == "Both") {
            personalisedCodeList.add("5.1f")
            personalisedCodeList.add("5.2f")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("4.3s")
            personalisedCodeList.add("4.4s")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

    fun seventhPersonalisedFibres(type_fibres: String): List<String> {
        if (type_fibres == "Fast" || type_fibres == "Both") {
            personalisedCodeList.add("5.3f")
            personalisedCodeList.add("5.4f")
        }
        if (type_fibres == "Slow" || type_fibres == "Both") {
            personalisedCodeList.add("4.5s")
        }
        val codeList = ArrayList<String>(personalisedCodeList)
        return codeList
    }

}