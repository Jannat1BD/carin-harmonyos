package com.lifesensegroup.carin.view

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.manager.VideoDownloadManager
import com.lifesensegroup.carin.enumeration.Setting


class ExercisesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Create simple layout programmatically
        val scrollView = ScrollView(this).apply {
            isFillViewport = true
        }

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
        }

        scrollView.addView(mainLayout)
        setContentView(scrollView)

        Log.d("ExercisesActivity", "=== EXERCISES ACTIVITY ===")

        // Clear any existing watched videos data (optional)
        clearWatchedVideosData()

        // Add title
        val title = TextView(this).apply {
            text = "Exercise Videos"
            textSize = 24f
            setPadding(0, 0, 0, 32)
        }
        mainLayout.addView(title)

        // Add description
        val desc = TextView(this).apply {
            text = "All videos are available immediately. Click any video to play."
            textSize = 16f
            setPadding(0, 0, 0, 32)
        }
        mainLayout.addView(desc)

        // Add Week 1 videos
        addVideoSection(mainLayout, "Week 1 Videos", getWeek1Videos())

        // Add Week 2 videos
        addVideoSection(mainLayout, "Week 2 Videos", getWeek2Videos())

        // Add Week 3 videos
        addVideoSection(mainLayout, "Week 3 Videos", getWeek3Videos())

        // Add Week 4 videos
        addVideoSection(mainLayout, "Week 4 Videos", getWeek4Videos())

        // Add Week 5 videos
        addVideoSection(mainLayout, "Week 5 Videos", getWeek5Videos())

        // Add Week 6 videos
        addVideoSection(mainLayout, "Week 6 Videos", getWeek6Videos())

        // Add Week 7 videos
        addVideoSection(mainLayout, "Week 7 Videos", getWeek7Videos())

        // Add Week 8 videos
        addVideoSection(mainLayout, "Week 8 Videos", getWeek8Videos())

        // Add Personalised videos section
        addPersonalisedVideos(mainLayout)

        // Add TEST VIDEO button at the end
        addTestVideoButton(mainLayout)
    }

    private fun addVideoSection(parent: LinearLayout, sectionTitle: String, videoCodes: List<String>) {
        if (videoCodes.isEmpty()) return

        // Section title
        val title = TextView(this).apply {
            text = sectionTitle
            textSize = 20f
            setPadding(0, 24, 0, 16)
        }
        parent.addView(title)

        // Add video buttons
        videoCodes.forEach { videoCode ->
            val button = Button(this).apply {
                text = "Exercise $videoCode"
                isEnabled = true  // Always enabled
                alpha = 1.0f      // Fully visible, not blurred

                setOnClickListener {
                    launchVideo(videoCode, "Exercise $videoCode")
                }

                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 8, 0, 8)
                }
            }
            parent.addView(button)
        }
    }

    private fun addPersonalisedVideos(parent: LinearLayout) {
        val personalisedVideos = listOf(
            "1.1", "1.2", "1.3", "1.4", "2.1", "2.2", "3.1.1s", "3.1.1f",
            "3.1.2s", "3.1.2f", "3.2s", "3.2f", "3.3s", "3.3f", "3.4s", "3.4f",
            "3.5s", "3.5f", "4.2", "4.3", "4.4", "4.5", "5.1", "5.2", "5.3", "5.4"
        )

        if (personalisedVideos.isNotEmpty()) {
            val title = TextView(this).apply {
                text = "Personalised Videos"
                textSize = 20f
                setPadding(0, 24, 0, 16)
            }
            parent.addView(title)

            // Create horizontal scroll for personalised videos
            val scrollView = HorizontalScrollView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            val horizontalLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, 0, 0, 16)
            }

            personalisedVideos.forEach { videoCode ->
                val button = Button(this).apply {
                    text = videoCode
                    isEnabled = true
                    alpha = 1.0f

                    setOnClickListener {
                        launchVideo(videoCode, "Personalised $videoCode")
                    }

                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    ).apply {
                        setMargins(0, 0, 8, 0)
                    }
                }
                horizontalLayout.addView(button)
            }

            scrollView.addView(horizontalLayout)
            parent.addView(scrollView)
        }
    }

    private fun addTestVideoButton(parent: LinearLayout) {
        val divider = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                2
            ).apply {
                setMargins(0, 32, 0, 32)
            }
            setBackgroundColor(resources.getColor(android.R.color.darker_gray))
        }
        parent.addView(divider)

        val testButton = Button(this).apply {
            text = "TEST VIDEO 1"
            isEnabled = true
            alpha = 1.0f

            setOnClickListener {
                launchVideo("test1", "Test Video 1")
            }

            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 16, 0, 16)
            }
        }
        parent.addView(testButton)
    }

    private fun getWeek1Videos() = listOf("1", "2", "3", "4", "5", "6", "7")
    private fun getWeek2Videos() = listOf("8", "9", "10", "11")
    private fun getWeek3Videos() = listOf("12", "13")
    private fun getWeek4Videos() = listOf("14", "15", "16")
    private fun getWeek5Videos() = listOf("17", "18")
    private fun getWeek6Videos() = listOf("19", "20")
    private fun getWeek7Videos() = listOf("21", "22")
    private fun getWeek8Videos() = listOf("23", "24")

    private fun launchVideo(videoCode: String, title: String) {
        Log.d("ExercisesActivity", "Launching video: $videoCode - $title")

        // Check if video exists
        val hasVideo = VideoDownloadManager.instance.hasVideo(videoCode)
        Log.d("ExercisesActivity", "Video '$videoCode' exists: $hasVideo")

        if (!hasVideo) {
            Log.e("ExercisesActivity", "Video '$videoCode' not found!")
            // Show error toast
            android.widget.Toast.makeText(this, "Video '$videoCode' not available", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, VideoPlayer::class.java)
        intent.putExtra("video_code", videoCode)
        intent.putExtra("title", title)
        intent.putExtra("exercise", true)
        startActivity(intent)
    }

    private fun clearWatchedVideosData() {
        // Clear any existing watched videos tracking
        SettingsManager.instance.set(Setting.StringType.VideosWatched, "")
        Log.d("ExercisesActivity", "Cleared watched videos data")
    }
}

// Add this class if not exists
class HorizontalScrollView(context: android.content.Context) : android.widget.HorizontalScrollView(context) {
    init {
        isHorizontalScrollBarEnabled = true
    }
}