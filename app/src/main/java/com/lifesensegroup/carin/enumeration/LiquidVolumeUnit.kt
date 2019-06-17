package com.lifesensegroup.carin.enumeration

enum class LiquidVolumeUnit(val conversionRate: Double) {
    Ml(1.0),
    FlOz(29.0);

    companion object {
        fun from(intValue: Int) = values().firstOrNull { it.ordinal == intValue }
    }
}