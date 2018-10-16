package com.lifesensegroup.carin.enumeration

object VideoExerciseIntervals {

    enum class BasicVideo(val cycle: Int, val first: Int, val last: Int){
        Cycle1(1, 8, 11),
        Cycle2(2, 12, 13),
        Cycle3(3, 14, 16),
        Cycle4(4, 17, 18),
        Cycle5(5, 19, 20),
        Cycle6(6, 21, 22),
        Cycle7(7, 23, 24)
    }

    enum class PersonalizedVideoSlow(val level: Int, val videos: Array<String>){
        First(1, arrayOf("1.1", "1.2", "1.3")),
        Second(2, arrayOf("3.1.1s", "3.1.2s")),
        Third(3, arrayOf("1.1", "3.2s", "3.3s")),
        Fourth(4, arrayOf("3.4s", "3.5s")),
        Fifth(5, arrayOf("4.2s")),
        Sixth(6, arrayOf("4.3s", "4.4s")),
        Seventh(7, arrayOf("4.5s"))
    }

    enum class PersonalizedVideoFast(val level: Int, val videos: Array<String>){
        First(1, arrayOf("1.1")),
        Second(2, arrayOf("2.1", "2.2")),
        Third(3, arrayOf("3.1.1f", "3.1.2f")),
        Fourth(4, arrayOf("3.2f", "3.3f")),
        Fifth(5, arrayOf("3.4f", "3.5f")),
        Sixth(6, arrayOf("5.1f", "5.2f")),
        Seventh(7, arrayOf("5.3f", "5.4f"))
    }
}