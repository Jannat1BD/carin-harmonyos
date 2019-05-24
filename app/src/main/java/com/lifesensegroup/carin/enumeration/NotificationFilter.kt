package com.lifesensegroup.carin.enumeration

enum class NotificationFilter(val intValue: Int) {
    NONE(0),
    MEASURING_DAY(1),
    ALL(2);

    companion object {
        fun from(value: Int) = values().first { it.intValue == value }
    }
}