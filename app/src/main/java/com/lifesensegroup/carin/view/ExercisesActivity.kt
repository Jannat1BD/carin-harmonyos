package com.lifesensegroup.carin.view

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.webkit.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.webkit.WebViewAssetLoader
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.databinding.ActivityExercisesBinding
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.ButtonEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import kotlinx.coroutines.*
import org.json.JSONObject
import java.util.*

class ExercisesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityExercisesBinding
    private var videos = listOf<VideoExercise>()
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    // Remove WebView since PRO version doesn't use it
    // private var wv1: WebView? = null

    class WebAppInterface(private val exercisesClass: ExercisesActivity) {
        @JavascriptInterface
        fun setAction(txt: String) {
            val obj = JSONObject(txt)
            val action = obj.getString("text")
            if (action == "button_pressed") {
                exercisesClass.startChallenge()
            }
        }
    }

    fun startChallenge(): Int {
        val intent = Intent(this, PopupActivity::class.java)
        intent.putExtra("popuptitle", getString(R.string.start_carin_challenge))
        intent.putExtra("popuptext", getString(R.string.start_training_challenge_question))
        intent.putExtra("popupbtnCancel", getString(R.string.later))
        intent.putExtra("popupbtn", getString(R.string.ok))
        intent.putExtra("darkstatusbar", false)
        startActivityForResult(intent, 1)
        return 1
    }

    override fun onResume() {
        super.onResume()

        Handler(Looper.getMainLooper()).postDelayed({
            setWeekTitle()
            calculateExercises {
                populateVideosLists()
            }
            // Remove SendProgress() since no WebView for PRO version

            binding.content.invalidate()
            binding.content.requestLayout()
        }, 1000)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == 1 && resultCode == RESULT_OK) {
            // Launch Carin Challenge video from local assets
            val intent = Intent(this, VideoPlayer::class.java)
            intent.putExtra("video_code", "1234")  // Carin Challenge code
            intent.putExtra("title", "Carin Challenge")
            intent.putExtra("exercise", true)
            startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityExercisesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setWeekTitle()
        binding.btnClose.setOnClickListener { finish() }

        // Remove sensor type checks - always show close button for PRO version
        // binding.btnClose is visible by default

        // Remove WebView and help button for PRO version
        binding.webView.visibility = View.GONE
        binding.helpQuestionMark.visibility = View.GONE

        calculateExercises {
            populateVideosLists()
        }

        // Remove WebView setup since PRO version doesn't use it
        // No need for WebView initialization
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel() // Cancel all coroutines when activity is destroyed
    }

   // private fun showHelpDialog() {
        //AlertDialog.Builder(this)
          //  .setTitle(getString(R.string.help))
           // .setMessage(getString(R.string.exercises_help_message))
           // .setPositiveButton(getString(R.string.ok)) { dialog, _ -> dialog.dismiss() }
          //  .show()
   // }

    private fun setWeekTitle() {
        // For PRO version, always show the week title
        binding.tvExercisesTitle.text = getString(R.string.week, TrainingManager.getTrainingWeek())
    }

    private fun calculateExercises(didFinish: () -> Unit) {
        showLoading(true)
        scope.launch {
            try {
                videos = withContext(Dispatchers.IO) {
                    TrainingManager.getVideoExercises(VideosGettingOption.Current)
                }
                didFinish()
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "Error calculating exercises: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    private fun showLoading(show: Boolean) {
        binding.progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun populateVideosLists() {
        showLoading(true)
        scope.launch {
            try {
                val entitiesList = withContext(Dispatchers.IO) {
                    createEntitiesListFrom(videos)
                }

                // Update UI on main thread
                withContext(Dispatchers.Main) {
                    binding.rvVideos.layoutManager = LinearLayoutManager(this@ExercisesActivity, RecyclerView.VERTICAL, false)
                    binding.rvVideos.adapter = VideoExercisesAdapter(false, this@ExercisesActivity, entitiesList)
                }
            } catch (e: Exception) {
                Log.e("ExercisesActivity", "Error populating videos: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    private fun createEntitiesListFrom(videosList: List<VideoExercise>): List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        list.addAll(videosList)
        if (TrainingManager.getTrainingWeek() > 1) list.add(ButtonEntity())
        return list
    }
}