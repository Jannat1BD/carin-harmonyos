package com.lifesensegroup.carin.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.model.ButtonEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_exercises.*
import org.java_websocket.WebSocketImpl
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.uiThread
import java.util.*


private var s: WSserver? = null
private var sMessage: String? = null

//interface CallBack {                   //declare an interface with the callback methods, so you can use on more than one class and just refer to the interface
//    String methodToCallBack();
//}
interface OnGeekEventListener {
    // this can be any type of method
    fun onGeekEvent(txt: String)
}


class ExercisesActivity : AppCompatActivity() , OnGeekEventListener {

    private var videos = listOf<VideoExercise>()

    private var wv1: WebView? = null

     override fun onGeekEvent(txt: String) {
        System.out.println("Performing callback after synchronous Task : $txt");
        // perform some routine operation
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        setWeekTitle()
        btnClose.setOnClickListener {finish()}
        calculateExercises {
            populateVideosLists()
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= 23) {
            Utils.askForWriteExternalStoragePermission(this)
        }

        startWebSocket();

        wv1 = findViewById<View>(R.id.webView) as WebView
        wv1!!.getSettings().setDomStorageEnabled(true);
        wv1!!.setWebViewClient(MyBrowser())

            val url = "file:///android_asset/index.html"
            wv1!!.getSettings().loadsImagesAutomatically = true
            wv1!!.getSettings().javaScriptEnabled = true
            wv1!!.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY)
            wv1!!.loadUrl(url)

    }

    private class MyBrowser : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            view.loadUrl(url)
            return true
        }
    }

    private fun setWeekTitle() {
        if (SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
            //tvWeekTitle.height = 0
            tvWeekTitle.visibility = View.GONE
        } else {
            tvWeekTitle.text = getString(R.string.week, TrainingManager.getTrainingWeek())
        }
    }

    private fun calculateExercises(didFinish: () -> Unit){
        showLoading(true)
        doAsync {
            videos = TrainingManager.getVideoExercises(VideosGettingOption.Current)
            uiThread {
                showLoading(false)
                didFinish()
            }
        }
    }

    private fun showLoading(show: Boolean) {
        progressCircle.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun populateVideosLists(){
        showLoading(true)
        doAsync {
            val entitiesList = createEntitiesListFrom(videos)
            uiThread {
                showLoading(false)
                rvVideos.layoutManager = LinearLayoutManager(this@ExercisesActivity, RecyclerView.VERTICAL, false)
                rvVideos.adapter = VideoExercisesAdapter(this@ExercisesActivity, entitiesList)
            }
        }
    }

    private fun createEntitiesListFrom(videosList: List<VideoExercise>) : List<ListEntity> {
        val list = mutableListOf<ListEntity>()
        list.addAll(videosList)
        if (TrainingManager.getTrainingWeek() > 1) list.add(ButtonEntity())
        return list
    }

    private fun startWebSocket() {
        WebSocketImpl.DEBUG = true
        val port = 8080 // 843 flash policy port
        try {
            s = WSserver(port, this)
            s!!.registerOnGeekEventListener(::onGeekEvent);
            s!!.start()
            //
            System.out.println("WSserver started on port: " + s!!.getPort())
            s!!.broadcast("Running")
            s!!.methodToCallBack()
            val timer = Timer()
            val schedTask: TimerTask = object : TimerTask() {
                override fun run() {
                    checkWS()
                }
            }
            // schedule the task to run starting now and then every hour...
            timer.schedule(schedTask, 0L, 100 * 60)
        } catch (e: Exception) {
        }
    }


    private fun checkWS() {
        try {
            sMessage = s?.methodToCallBack()


        } catch (e: java.lang.Exception) {
            sMessage = "Error in WebSocket communication"
            // maybe sMessage was empty or null, just continue
        }
    }


    private fun WebSocketSend(txt: String) {
        s?.broadcast(txt)
    }

    private fun checkOk() {

        WebSocketSend("command finished")
        //onBackPressed();
//finish();
    }





}

