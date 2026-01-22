package com.lifesensegroup.carin.manager
import java.io.*
import android.content.Context
import com.lifesensegroup.carin.model.Appl
import android.util.Log

class VideoDownloadManager {

    companion object {
        @JvmStatic
        lateinit var instance: VideoDownloadManager
            private set

        @JvmStatic
        fun initialize() {
            instance = VideoDownloadManager()
        }
    }

    // ==================== CLEAN VIDEO MAPPING ====================
    // Match EXACTLY with your JSON codes
    private val videoMapping = mapOf(
        // ============ STANDARD EXERCISES ============
        "1" to "zh-tw_-_1.1_introduction_to_your_pelvic_floor_muscles_v1 (360p).mp4",
        "2" to "zh-tw_-_1.2_feel_your_pelvic_floor_muscles_v1 (360p).mp4",
        "3" to "zh-tw_-_1.3_how_to_contract_your_pelvic_floor_muscles_v1 (360p).mp4",
        "4" to "zh-tw_-_1.4_how_to_contract_your_pelvic_floor_muscles_v1 (360p).mp4",
        "5" to "zh-tw_-_1.5_how_to_contract_your_pelvic_floor_muscles_v1 (360p).mp4",
        "6" to "zh-tw_-_1.6_how_to_contract_your_pelvic_floor_muscles_in_daily_life (360p).mp4",
        "7" to "zh-tw_-_1.7_how_to_contract_your_pelvic_floor_muscles_in_daily_life_v1 (360p).mp4",
        "8" to "zh-tw_-_2.8_coordination_of_the_pelvic_floor_muscles_v1 (360p).mp4",
        "9" to "zh-tw_-_2.9_contract_and_coordinate_v1 (360p).mp4",
        "10" to "zh-tw_-_2.10_contract_and_coordinate_v1 (360p).mp4",
       // "11" to "zh-tw_-_3.12_coordination_of_your_pelvic_floor_muscles_v1 (360p).mp4",
        "12" to "zh-tw_-_3.13_coordination_of_your_pelvic_floor_muscles_v1 (360p).mp4",
        "13" to "zh-tw_-_4.15_coordination_of_your_pelvic_floor_muscles_v1 (360p).mp4",
        //"14" to "zh-tw_-_5.17_strengthen_your_pelvic_floor_muscles_v1 (360p).mp4",
        "15" to "zh-tw_-_5.18_strengthen_your_pelvic_floor_muscles_v1 (360p).mp4",
       // "16" to "zh-tw_-_5.19_strengthen_your_pelvic_floor_muscles_v1 (360p).mp4",
        "17" to "zh-tw_-_6.21_strengthen_your_pelvic_floor_muscles_w8 (360p).mp4",
        "18" to "zh-tw_-_6.22_strengthen_your_pelvic_floor_muscles_w8 (360p).mp4",
        "19" to "zh-tw_-_7.23_strengthen_the_pelvic_floor_muscles_w8 (360p).mp4",
       "20" to "zh-tw_-_7.24_strengthen_your_pelvic_floor_muscles_w8 (360p).mp4",
        "21" to "zh-tw_-_6.21_strengthen_your_pelvic_floor_muscles_w8 (360p).mp4",
        "22" to "zh-tw_-_6.22_strengthen_your_pelvic_floor_muscles_w8 (360p).mp4",
        "23" to "zh-tw_-_7.23_strengthen_the_pelvic_floor_muscles_w8 (360p).mp4",
        "24" to "zh-tw_-_7.24_strengthen_your_pelvic_floor_muscles_w8 (360p).mp4",

        // ============ PERSONALISED EXERCISES ============
        // These MUST match your zh-TW_personalised_exercises.json codes
        "1.1" to "zh-tw_-_1.1_-_belly_breathing_v1 (360p).mp4",
        "1.2" to "zh-tw_-_1.2_-_daily_life_pt_1_v1 (360p).mp4",
        "1.3" to "zh-tw_-_1.3_-_daily_life_pt_2_v1 (360p).mp4",
        "1.4" to "zh-tw_-_1.4_-_good_posture_v1 (360p).mp4",
        "2.1" to "zh-tw_-_2.1_-_standing_v1 (360p).mp4",
        "2.2" to "zh-tw_-_2.2_-_standing_and_sitting_v1 (360p).mp4",
        "3.1.1s" to "zh-tw_-_3.1.1s_-_alternating_knee_lift_(slow)_v1 (360p).mp4",
        "3.1.1f" to "zh-tw_-_3.1.1f_-_alternating_knee_lift_(fast)_v1 (360p).mp4",
        "3.1.2s" to "zh-tw_-_3.1.2s_-_lift_and_circle_(slow)_v1 (360p).mp4",
        "3.1.2f" to "zh-tw_-_3.1.2f_-_alternating_knee_lift_(fast)_v1 (360p).mp4",
        "3.2s" to "zh-tw_-_3.2s_-_alternating_arm_lift_(slow)_v1 (360p).mp4",
        "3.2f" to "zh-tw_-_3.2f_-_alternating_arm_lift_(fast)_v1 (360p).mp4",
        "3.3s" to "zh-tw_-_3.3s_-_alternating_leg_extention_(slow)_v1 (360p).mp4",
        "3.3f" to "zh-tw_-_3.3f_-_alternating_leg_extensions_(fast)_v1 (360p).mp4",
        "3.4s" to "zh-tw_-_3.4s_-_pressure_(slow)_v1 (360p).mp4",
        "3.4f" to "zh-tw_-_3.4f_-_pressure_(fast)_v1 (360p).mp4",
        "3.5s" to "zh-tw_-_3.5s_-_pressure_pt_2_(slow)_v1 (360p).mp4",
        "3.5f" to "zh-tw_-_3.5f_-_pressure_pt_2_(fast)_v1 (360p).mp4",
       // "4.2" to "zh-tw_-_4.2_-_alternating_leg_movement_v1 (360p).mp4",
        "4.3" to "zh-tw_-_4.3_-_belly_position_tense_pelvic_floor_v1 (360p).mp4",
       // "4.4" to "zh-tw_-_4.4_-_alternating_calf_lift_v1 (360p).mp4",
       // "4.5" to "zh-tw_-_4.5_-_side_abdominals_knee_lift_v1 (360p).mp4",
        "5.1" to "zh-tw_-_5.1_-_pulse_v1 (360p).mp4",
        "5.2" to "zh-tw_-_5.2_-_daily_life_pt_3_v1 (360p).mp4",
        "5.3" to "zh-tw_-_5.3_-_jump_v1 (360p).mp4",
        "5.4" to "zh-tw_-_5.4_-_side_jump_v1 (360p).mp4"
    )

    /**
     * Get video filename for a code
     */
    fun getVideoFilename(videoCode: String): String? = videoMapping[videoCode]

    /**
     * Check if video exists in assets
     */
    fun hasVideo(videoCode: String): Boolean {
        val filename = getVideoFilename(videoCode) ?: return false
        return try {
            val context = Appl.context()
            val inputStream = context.assets.open("videos/$filename")
            val available = inputStream.available()
            inputStream.close()
            println("✅ VideoDownloadManager: Video '$videoCode' -> '$filename' exists ($available bytes)")
            true
        } catch (e: Exception) {
            println("❌ VideoDownloadManager: Video '$videoCode' -> '$filename' NOT FOUND: ${e.message}")
            false
        }
    }


    /**
     * Get video file URI for Huawei Video Kit
     * This copies asset to temp file and returns file:// URI
     */
    fun getVideoFileUri(videoCode: String, context: Context): String? {
        return try {
            val filename = getVideoFilename(videoCode) ?: return null
            val assetPath = "videos/$filename"

            // Check if file exists in assets
            val inputStream = context.assets.open(assetPath)
            val fileSize = inputStream.available()
            inputStream.close()

            if (fileSize == 0) {
                println("ERROR: Video '$videoCode' is empty")
                return null
            }

            // Create temp file in cache
            val cacheDir = context.cacheDir
            val tempFile = File(cacheDir, filename)

            // Copy if not already copied
            if (!tempFile.exists() || tempFile.length() != fileSize.toLong()) {
                val assetStream = context.assets.open(assetPath)
                val fileStream = FileOutputStream(tempFile)
                assetStream.copyTo(fileStream)
                assetStream.close()
                fileStream.close()

                println("DEBUG: Copied '$videoCode' to ${tempFile.absolutePath}")
            }

            "file://${tempFile.absolutePath}"

        } catch (e: Exception) {
            println("ERROR: Failed to get video URI for '$videoCode': ${e.message}")
            null
        }
    }

    /**
     * Get all available video codes
     */
    fun getAllVideoCodes(): List<String> = videoMapping.keys.toList()

    /**
     * Debug: Print all video mappings
     */
    fun printAllMappings() {
        println("=== VIDEO MAPPINGS DEBUG ===")
        videoMapping.forEach { (code, filename) ->
            val exists = hasVideo(code)
            println("${if (exists) "✓" else "✗"} $code -> $filename")
        }
        println("===========================")
    }

    fun debugListAssets() {
        try {
            val context = Appl.context()
            Log.d("VideoDownloadManager", "=== DEBUG: LISTING ASSETS IN VIDEOS FOLDER ===")
            val files = context.assets.list("videos")
            if (files != null && files.isNotEmpty()) {
                Log.d("VideoDownloadManager", "Found ${files.size} files:")
                files.forEachIndexed { index, file ->
                    Log.d("VideoDownloadManager", "  $index: $file")
                }
            } else {
                Log.d("VideoDownloadManager", "No files found in assets/videos/")
            }
            Log.d("VideoDownloadManager", "==========================================")
        } catch (e: Exception) {
            Log.e("VideoDownloadManager", "ERROR listing assets: ${e.message}")
        }
    }

}