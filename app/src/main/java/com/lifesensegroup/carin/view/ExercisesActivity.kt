package com.lifesensegroup.carin.view

import android.os.AsyncTask
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.LinearLayoutManager
import android.view.View
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.VideoExerciseIntervals
import com.lifesensegroup.carin.manager.PersonalizedTrainingManager
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.model.StandardVideoExercise
import com.lifesensegroup.carin.model.PersonalizedVideoExercise
import com.lifesensegroup.carin.model.VideoExercise
import kotlinx.android.synthetic.main.activity_exercises.*
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import org.json.JSONArray
import org.json.JSONException

class ExercisesActivity : AppCompatActivity() {

    private var basicVideosList = arrayListOf<StandardVideoExercise>()
    private var personalizedVideosList = arrayListOf<PersonalizedVideoExercise>()
    private var measuringDay = 0
    private lateinit var targetFibers: ProfileManager.TargetFibersValues
    //var isLeaked: Boolean = false
    lateinit var exerciseJsonUrl: String
    private var personalizedVideosParsed = false
    private var basicVideosParsed = false


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        btnClose.setOnClickListener {finish()}
        //populateVideosLists()
        calculateExercises()
        //getIntentData()
    }

    private fun calculateExercises(){
        showLoading(true)
        doAsync {
            PersonalizedTrainingManager.calculateVideoExercises()
            uiThread {
                showLoading(false)
            }
        }
    }

    private fun getIntentData() {
        targetFibers = PersonalizedTrainingManager.calculateTargetFibers()

        if (targetFibers == ProfileManager.TargetFibersValues.Slow) {
            exerciseJsonUrl = "en_standard_exercise_videos_slow.json"
        } else if (targetFibers == ProfileManager.TargetFibersValues.Fast) {
            exerciseJsonUrl = "en_standard_exercise_videos_fast.json"
        } else {
            exerciseJsonUrl = "en_standard_exercise_videos_general.json"
        }
        //ParseBasicVideoTask(exerciseJsonUrl).execute()

        //type_fibres = intent.getStringExtra("fibres_type")
        //ParsePersonalizedVideoTask("en_personalised_exercises.json").execute()

    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }



    private fun shouldPopulateVideosLists(){
        if (personalizedVideosParsed && basicVideosParsed) {
            showLoading(false)
            populateVideosLists()
        }
    }

    private fun populateVideosLists(){
        /*
        tabLayout.setupWithViewPager(viewPager)
        val personalizedTrainingFragment = PersonalizedTrainingFragment()
        personalizedTrainingFragment.videosList = personalizedVideosList
        val basicTrainingFragment = BasicTrainingFragment()
        basicTrainingFragment.videosList = basicVideosList
        viewPager.adapter = TrainingAdapter(supportFragmentManager, arrayListOf(personalizedTrainingFragment, basicTrainingFragment), arrayListOf(resources.getString(R.string.personalized), resources.getString(R.string.basic)))
        */

        val videosList = arrayListOf<VideoExercise>(
                StandardVideoExercise(
                        2,
                        "ciao",
                        "1:2",
                        "Descrizione bella",
                        "https://i.vimeocdn.com/video/542664391_295x166.jpg",
                        "https://player.vimeo.com/external/148888205.hd.mp4?s=69cb11bca9cf203454826ef5e84aa8ff15e96b65&profile_id=113",
                        3),
                PersonalizedVideoExercise(
                        5,
                        "Ciaonissimo",
                        "codice",
                        "https://i.vimeocdn.com/video/716944297_900x510.png",
                        "https://player.vimeo.com/external/282810092.hd.mp4?s=92614c60d44d849c2d6a9e0b4afcb598c39e1a07&profile_id=175"
                )
        )

        rvVideos.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
        rvVideos.adapter = VideoExercisesAdapter(this, videosList)
    }
}

