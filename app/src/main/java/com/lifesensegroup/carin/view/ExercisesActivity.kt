package com.lifesensegroup.carin.view

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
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
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.uiThread
import org.json.JSONArray
import org.json.JSONObject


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

    private var challengeDone = false;

    private var  jArrayProgressArray: JSONArray? = null; // = new JSONArray();

    private var  jObjectType: JSONObject?  = null; //new JSONObject();

     override fun onGeekEvent(txt: String) {
        System.out.println("Performing callback after synchronous Task : $txt");

         try {
             val obj = JSONObject(txt)
             val action = obj.getString("text")
             System.out.println("Action : $action");
             if (action=="button_pressed")
             {
                 //startActivity<ProgressActivity>()
                // var link = "https://vimeo.com/456482798/c7e29e559e
                // var link = "https://player.vimeo.com/user43672141/review/456482798/ff0933bc2f&profile_id=119"
               //  var link = "https://vimeo.com/456482798/c7e29e559e"
                 var link = "https://player.vimeo.com/external/148888205.hd.mp4?s=69cb11bca9cf203454826ef5e84aa8ff15e96b65&profile_id=119"
                 if (Utils.isConnectedToInternet()){
                     this@ExercisesActivity.startActivity<VideoPlayer>(
                             "uri" to link,
                             "exercise" to true,
                             "code" to "1234",
                             "title" to "Carin Challenge"
                     )
                     challengeDone = true;
                 } else {
                     Toast.makeText(this@ExercisesActivity, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
                 }
             }
             if (action=="connection")
             {
                val jsonObject = JSONObject()
                 val  progress:Int = getProgress();
                 jsonObject.put("progress", progress.toString())  // make type:action  text:connection

                 WebSocketSend(jsonObject.toString())
             }
         }catch (e: Exception) {
             System.out.println("parsing exception  ");
         }
    }

    override fun onResume() {
        super.onResume()
        if (challengeDone == true)
        {
            challengeDone = false;
            startActivity<ProgressActivity>()
        }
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

        jArrayProgressArray = JSONArray()
        jObjectType = JSONObject()
        // put elements into the object as a key-value pair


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
                /* update the progress bar */
          //      val  progress:Int = getProgress();
          //      jObjectType!!.put("progress", progress.toString())
          //      WebSocketSend(jObjectType.toString())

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
            if (s == null) {
                s = WSserver(port, this)
                s!!.registerOnGeekEventListener(::onGeekEvent);
                s!!.start()
                System.out.println("WSserver started on port: " + s!!.getPort())
             //   s!!.broadcast("Running")
            }

        } catch (e: Exception) {
        }
    }



    private fun WebSocketSend(txt: String) {
        s?.broadcast(txt)
    }

    private fun getProgress(): Int {

        var watchedVideosStringNumbers:String = SettingsManager.instance.get(Setting.StringType.VideosWatched)
        System.out.println("nr of videos " + watchedVideosStringNumbers.length)

        return watchedVideosStringNumbers.length;
    }






}

