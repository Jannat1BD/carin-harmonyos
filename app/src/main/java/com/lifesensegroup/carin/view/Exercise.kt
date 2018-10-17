package com.lifesensegroup.carin.view

import android.annotation.SuppressLint
import android.app.ProgressDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.AsyncTask
import android.os.Bundle
import android.support.v4.content.LocalBroadcastManager
import android.support.v7.app.AppCompatActivity
import android.support.v7.widget.DividerItemDecoration
import android.support.v7.widget.LinearLayoutManager
import android.util.JsonReader
import android.util.Log
import android.view.View
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.ExerciseVideoAdapter
import com.lifesensegroup.carin.enumeration.Broadcast
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.SensorManager
import com.lifesensegroup.carin.model.VideoExercise
import kotlinx.android.synthetic.main.activity_exercise.*
import java.io.IOException
import java.io.InputStream
import java.io.InputStreamReader
import java.util.ArrayList

/**
 * Created by Asmita_Tecocraft on 8/18/2018.
 */
class Exercise : AppCompatActivity(), View.OnClickListener {


    var progress: ProgressDialog? = null
     var broadcastReceiver: BroadcastReceiver? = null
     var intentFilter: IntentFilter? = null


     lateinit var type_fibres: String //type of fibres(Fast,Slow,Both(Fast/Slow))
     var isLeaked: Boolean = false //you have a leak while...
     var measuringDay:Int = 0
     lateinit var exerciseJsonUrl: String

     var videoList = ArrayList<VideoExercise>() //all video list from json
     var exerciseVideoList = ArrayList<VideoExercise>() //exercise video list that is shown to user based on measuring day & leaked of fibers
     var personalisedCodeList: MutableList<String> = ArrayList() //personalised video list based on type of fibres

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercise)
        init()
    }

    private fun init() {
        btnClose.setOnClickListener(this)
        btnSettings.setOnClickListener(this)
        intentData()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnClose -> {
                finish()
            }
            R.id.btnSettings -> {
                val i = Intent(this@Exercise, Settings::class.java)
                startActivity(i)
            }
        }
    }

    private fun intentData() {
        val intent = intent
        measuringDay = intent.getIntExtra("measuring_day", 0) //completed measuring day
        isLeaked = intent.getBooleanExtra("is_leak_detected", false)
        if (!isLeaked) { //1. first time app install & 2. fast slow fibres no leak detected (Basic Videos Json)
            //get type of fibres that is saved into internal database during the first configuration question
            type_fibres = ProfileManager.instance.get(ProfileInfo.StringType.TargetFibers)

            if (type_fibres == "Slow") {
                exerciseJsonUrl = "EN_standard_exercise_videos_slow.json"
            } else if (type_fibres == "Fast") {
                exerciseJsonUrl = "EN_standard_exercise_videos_fast.json"
            } else {
                exerciseJsonUrl = "en_standard_exercise_general.json"
//                exerciseJsonUrl = "EN_standard_exercise_videos_general.json"
//                exerciseJsonUrl = "EN_standard_exercise_videos_fast.json"
            }
            ParseBasicVideosTask(exerciseJsonUrl).execute()

        } else { //leaked detected (Personalised video Json)
            //get type of fibres based on leaks detected
            type_fibres = intent.getStringExtra("fibres_type")
            ParsePersonalisedVideosTask("EN_personalised_exercises.json").execute()
        }
    }

    @SuppressLint("StaticFieldLeak")
    inner class ParseBasicVideosTask(val exerciseVideosUri: String) : AsyncTask<Void, Void, ArrayList<VideoExercise>>() {
        override fun onPreExecute() {
            super.onPreExecute()
            showLoading(true)
        }
        override fun doInBackground(vararg params: Void?):ArrayList<VideoExercise> {
            var inputStream: InputStream? = null
            try {
                Log.e("======>>> ",exerciseVideosUri)
                inputStream = assets.open(exerciseVideosUri)
                Log.e("======>>>11 ",inputStream.toString())
            } catch (e: IOException) {
                Log.e("======>>>22 ",e.toString()+" ----->> "+e.message.toString())
                e.printStackTrace()
            }

            try {
                val videoReader = InputStreamReader(inputStream!!, "UTF-8")
                val videoJsonReader = JsonReader(videoReader)
                videoJsonReader.beginArray()
                // FRA: Removed video limitation due to the current user cycle
                val cycleNumber = 0
                while (videoJsonReader.hasNext()) {
                    videoJsonReader.beginObject()
                    val video = VideoExercise()
                    while (videoJsonReader.hasNext()) {
                        val name = videoJsonReader.nextName()
                        when (name) {
                            "number" -> video.number = videoJsonReader.nextInt()
                            "title" -> video.title = videoJsonReader.nextString()
                            "description" -> video.description = videoJsonReader.nextString()
                            "thumb" -> video.thumb = videoJsonReader.nextString()
                            "duration" -> video.duration = videoJsonReader.nextString()
                            "cycle" -> video.cycle = videoJsonReader.nextInt()
                            "link" -> video.link = videoJsonReader.nextString()
                            else -> println("Non-existent JSON field!")
                        }

                    }
                    videoJsonReader.endObject()
                    videoList.add(video)

                }
                videoJsonReader.endArray()

                if (measuringDay != 0) {
                    when (measuringDay) {
                        1 -> exerciseVideoList = BasicVideo(8, 11, videoList)
                        2 -> exerciseVideoList = BasicVideo(12, 13, videoList)
                        3 -> exerciseVideoList = BasicVideo(14, 16, videoList)
                        4 -> exerciseVideoList = BasicVideo(17, 18, videoList)
                        5 -> exerciseVideoList = BasicVideo(19, 20, videoList)
                        6 -> exerciseVideoList = BasicVideo(21, 22, videoList)
                        7 -> exerciseVideoList = BasicVideo(23, 24, videoList)
                        else -> println("Non-existent JSON field!")
                    }
                } else {
                    exerciseVideoList = BasicVideo(1, 7, videoList)
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }

            return exerciseVideoList
        }

        override fun onPostExecute(result: ArrayList<VideoExercise>?) {
            super.onPostExecute(result)
            showLoading(false)
            populateList(result)

        }

    }

    private fun BasicVideo(start: Int, size: Int, videoList: ArrayList<VideoExercise>): ArrayList<VideoExercise> {
        for (i in start - 1 until size) {
            exerciseVideoList.add(videoList[i])
        }
        return exerciseVideoList
    }


    @SuppressLint("StaticFieldLeak")
    inner class ParsePersonalisedVideosTask(val exerciseVideosUri: String) : AsyncTask<Void, Void, ArrayList<VideoExercise>>() {
        override fun onPreExecute() {
            super.onPreExecute()
            showLoading(true)
        }
        override fun doInBackground(vararg params: Void?):ArrayList<VideoExercise> {
            var inputStream: InputStream? = null
            try {
                inputStream = assets.open(exerciseVideosUri)
            } catch (e: IOException) {
                e.printStackTrace()
            }

            try {
                val videoReader = InputStreamReader(inputStream!!, "UTF-8")
                val videoJsonReader = JsonReader(videoReader)
                videoJsonReader.beginArray()
                // FRA: Removed video limitation due to the current user cycle
                val cycleNumber = 0
                while (videoJsonReader.hasNext()) {
                    videoJsonReader.beginObject()
                    val video = VideoExercise()
                    while (videoJsonReader.hasNext()) {
                        val name = videoJsonReader.nextName()
                        //                        Log.e(TAG, "doInBackground: "+name+"-->>"+video.getNumber());
                        when (name) {
                            "number" -> video.number = videoJsonReader.nextInt()
                            "title" -> video.title = videoJsonReader.nextString()
                            "code_name" -> video.code_name = videoJsonReader.nextString()
                            "thumb" -> video.thumb = videoJsonReader.nextString()
                            "link" -> video.link = videoJsonReader.nextString()
                            else -> println("Non-existent JSON field!")
                        }
                    }
                    videoJsonReader.endObject()

                    videoList.add(video)

                }
                videoJsonReader.endArray()

                if (measuringDay != 0) {
                    when (measuringDay) {
                        1 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.firstPersonalisedFibres(type_fibres), videoList)
                        2 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.secondPersonalisedFibres(type_fibres), videoList)
                        3 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.thirdPersonalisedFibres(type_fibres), videoList)
                        4 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.fourthPersonalisedFibres(type_fibres), videoList)
                        5 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.fifthPersonalisedFibres(type_fibres), videoList)
                        6 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.sixthPersonalisedFibres(type_fibres), videoList)
                        7 -> exerciseVideoList = personalisedVideoList(PersonalisedVideo.instance.seventhPersonalisedFibres(type_fibres), videoList)
                        else -> println("Non-existent JSON field!")
                    }
                }
            } catch (e: IOException) {
                e.printStackTrace()
            }

            return exerciseVideoList
        }

        override fun onPostExecute(result: ArrayList<VideoExercise>?) {
            super.onPostExecute(result)
            showLoading(false)
            populateList(result)

        }

    }

    private fun populateList(videosList: ArrayList<VideoExercise>?) {
        if (!videosList?.isEmpty()!!) {
            rvExercise.layoutManager = LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false)
            rvExercise.addItemDecoration(DividerItemDecoration(rvExercise.context, LinearLayoutManager.VERTICAL))
            rvExercise.adapter = ExerciseVideoAdapter(this, videosList)


        } else {
            rvExercise.visibility = View.GONE
            showServerErrorMessage()
        }
    }

    private fun showServerErrorMessage() {
        tvServerError.visibility=View.VISIBLE
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            progress = ProgressDialog(this)
            progress?.setTitle("")
            progress?.setMessage(resources.getText(R.string.retrieving_exercises))
            progress?.show()
        } else {
            progress?.dismiss()
        }
    }

    private fun personalisedVideoList(dayCodenameList: List<String>, videoList: ArrayList<VideoExercise>): ArrayList<VideoExercise> {
        for (i in videoList.indices) {
            for (i1 in dayCodenameList.indices) {
                if (dayCodenameList.get(i1) == videoList[i].code_name) {
                    exerciseVideoList.add(videoList[i])
                }
            }
        }
        return exerciseVideoList
    }






    private fun setConnectionStatusBroadcastReceiver() {
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                checkSensorConnectivity()
            }
        }
        intentFilter = IntentFilter()
        intentFilter!!.addAction(Broadcast.CONNECTION_STATUS_CHANGED.name)
        LocalBroadcastManager.getInstance(this).registerReceiver(broadcastReceiver as BroadcastReceiver, intentFilter!!)
    }

    private fun checkSensorConnectivity() {
        if (SensorManager.getInstance().isConnected) {
            imgConnected.visibility = View.VISIBLE
        } else {
            imgConnected.visibility = View.INVISIBLE
        }
    }

    override fun onResume() {
        super.onResume()
        setConnectionStatusBroadcastReceiver()
        checkSensorConnectivity()
    }

    override fun onPause() {
        super.onPause()
        broadcastReceiver?.let { LocalBroadcastManager.getInstance(this).unregisterReceiver(it) }
    }
}


