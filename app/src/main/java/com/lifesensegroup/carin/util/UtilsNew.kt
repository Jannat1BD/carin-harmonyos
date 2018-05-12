package com.lifesensegroup.carin.util

object UtilsNew {

    enum class WeightUnit(value: String){
        Kg("Kg"),
        Lbs("lbs")
    }

    private const val kgLbsConversion: Double = 0.45359237

    fun convert(value: Int, targetUnit: WeightUnit) : Int {
        when(targetUnit){
            WeightUnit.Kg -> return (value * kgLbsConversion).toInt()
            WeightUnit.Lbs -> return (value / kgLbsConversion).toInt()
        }
    }
}