package com.lifesensegroup.carin.enumeration

object VideoExerciseIntervals {

    interface LevelStandardVideo {
        val level: Int
        val videos: Array<Int>
    }

    interface LevelPersonalizedVideo {
        val level: Int
        val videos: Array<String>
    }

    enum class StandardVideo(override val level: Int, override val videos: Array<Int>) : LevelStandardVideo {
        Level1(1, arrayOf(1, 2, 3, 4, 5, 6, 7)),
        Level2(2, arrayOf(8, 9, 10, 11)),
        Level3(3, arrayOf(12, 13)),
        Level4(4, arrayOf(14, 15, 16)),
        Level5(5, arrayOf(17, 18)),
        Level6(6, arrayOf(19, 20)),
        Level7(7, arrayOf(21, 22)),
        Level8(8, arrayOf(23, 24))
    }

    object PersonalizedVideo {
        enum class Slow(override val level: Int, override val videos: Array<String>) : LevelPersonalizedVideo {
            Level1(1, arrayOf("1.1", "1.2", "1.3")),
            Level2(2, arrayOf("3.1.1s", "3.1.2s")),
            Level3(3, arrayOf("3.2s", "3.3s")),
            Level4(4, arrayOf("3.4s", "3.5s")),
            Level5(5, arrayOf("4.2s")),
            Level6(6, arrayOf("4.3s", "4.4s")),
            Level7(7, arrayOf("4.5s"))
        }
        enum class Fast(override val level: Int, override val videos: Array<String>) : LevelPersonalizedVideo {
            Level1(1, arrayOf("1.1")),
            Level2(2, arrayOf("2.1", "2.2")),
            Level3(3, arrayOf("3.1.1f", "3.1.2f")),
            Level4(4, arrayOf("3.2f", "3.3f")),
            Level5(5, arrayOf("3.4f", "3.5f")),
            Level6(6, arrayOf("5.1f", "5.2f")),
            Level7(7, arrayOf("5.3f", "5.4f"))
        }
    }
}