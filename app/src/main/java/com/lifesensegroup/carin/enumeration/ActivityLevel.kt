package com.lifesensegroup.carin.enumeration

enum class ActivityLevel(val min: Int?, val max: Int?) {
    Low(null, 10),
    Medium(11, 100),
    High(101, null);

    companion object {
        fun isLow(activity: Int) : Boolean {
            return (activity <= Low.max!!)
        }
        fun isMedium(activity: Int) : Boolean {
            return (activity >= Medium.min!! && activity <= Medium.max!!)
        }
        fun isHigh(activity: Int) : Boolean {
            return (activity >= High.min!!)
        }
    }
}
