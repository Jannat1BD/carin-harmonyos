package com.lifesensegroup.carin.enumeration

object VideoExerciseIntervals {

    interface WeekStandardVideo {
        val week: Int
        val videos: Array<Int>
    }

    interface WeekPersonalizedVideo {
        val week: Int
        val videos: Array<String>
    }

    enum class StandardVideo(override val week: Int, override val videos: Array<Int>) : WeekStandardVideo {
        Week1(1, arrayOf(1, 2, 3, 4, 5, 6, 7)),
        Week2(2, arrayOf(8, 9, 10, 11)),
        Week3(3, arrayOf(12, 13)),
        Week4(4, arrayOf(14, 15, 16)),
        Week5(5, arrayOf(17, 18)),
        Week6(6, arrayOf(19, 20)),
        Week7(7, arrayOf(21, 22)),
        Week8(8, arrayOf(23, 24))
    }

    object PersonalizedVideo {
        enum class Slow(override val week: Int, override val videos: Array<String>) : WeekPersonalizedVideo {
            Week2(2, arrayOf("1.1", "1.2", "1.3")),
            Week3(3, arrayOf("3.1.1s", "3.1.2s")),
            Week4(4, arrayOf("3.2s", "3.3s")),
            Week5(5, arrayOf("3.4s", "3.5s")),
            Week6(6, arrayOf("4.2s")),
            Week7(7, arrayOf("4.3s", "4.4s")),
            Week8(8, arrayOf("4.5s"))
        }
        enum class Fast(override val week: Int, override val videos: Array<String>) : WeekPersonalizedVideo {
            Week2(2, arrayOf("1.1")),
            Week3(3, arrayOf("2.1", "2.2")),
            Week4(4, arrayOf("3.1.1f", "3.1.2f")),
            Week5(5, arrayOf("3.2f", "3.3f")),
            Week6(6, arrayOf("3.4f", "3.5f")),
            Week7(7, arrayOf("5.1f", "5.2f")),
            Week8(8, arrayOf("5.3f", "5.4f"))
        }
    }
}