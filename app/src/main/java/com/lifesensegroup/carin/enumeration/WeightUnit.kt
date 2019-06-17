package com.lifesensegroup.carin.enumeration

enum class WeightUnit(val conversionRate: Double) {
    Kg(1.0),
    Lbs(0.45359237);

    companion object {
        fun from(intValue: Int) = values().firstOrNull { it.ordinal == intValue }
    }
}