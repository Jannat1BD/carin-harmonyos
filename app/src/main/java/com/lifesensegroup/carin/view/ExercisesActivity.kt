package com.lifesensegroup.carin.view

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.webkit.WebViewAssetLoader
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.VideoExercisesAdapter
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.enumeration.VideosGettingOption
import com.lifesensegroup.carin.manager.*
import com.lifesensegroup.carin.model.ButtonEntity
import com.lifesensegroup.carin.model.ListEntity
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.util.Testing
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.fragment.QualityOfLifeFragment
import kotlinx.android.synthetic.main.activity_exercises.*
import kotlinx.android.synthetic.main.activity_exercises.view.*
import org.java_websocket.WebSocketImpl
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.uiThread
import org.json.JSONObject


var s: WSserver? = null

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

    private var firstTimeOnresume = true;

    private var qualityOfLifeFragment: QualityOfLifeFragment? = null

   // class JSBridge( opr: () -> Int ){
   //     @JavascriptInterface
   //     fun processMessageInNative(message:String){
   //         //Received message from webview in native, process data
   //         if (message == "challengeButton")
   //         {
   //           //  startChallenge()
   //         }

   //     }
   // }

   // internal class JavaScriptInterface {
   //     val someString: String
   //         get() = "string"
   // }

    /** Instantiate the interface  */
    class WebAppInterface(private val exercisesClass: ExercisesActivity) {

        /** get a value from the website  */
        @JavascriptInterface
      //  fun setVal(str: String) {
      //      var a = str;

      //  }
        fun setAction(txt: String)
        {
            val obj = JSONObject(txt)
            val action = obj.getString("text")
            System.out.println("Action : $action");


            if (action=="button_pressed")
            {
                exercisesClass.startChallenge();
            }
        }
    }


    fun startOfTraining()
    {
        // this is the start of the whole training program (so day 1)
        if (  !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogStart)) {
            qualityOfLifeFragment = QualityOfLifeFragment(true)
            qualityOfLifeFragment?.show(supportFragmentManager, "qualityOfLife")
        }
        infoText("atBegin")
    }

    fun endOfTraining()
    {
       // this is the end of the whole training program

        qualityOfLifeFragment?.let {
            if (it.isVisible) {
                return
            }
        }

        if (  !SettingsManager.instance.get(Setting.BooleanType.DidShowQualityOfLifeDialogEnd)) {
            qualityOfLifeFragment = QualityOfLifeFragment(false)
            qualityOfLifeFragment?.show(supportFragmentManager, "qualityOfLife")
        }
    }

    fun displayUnlock()
    {
        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr != "PRO") {
            if (SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {  // is blank also works with Mini, sensor MAC will be filled in as "MINI"
                var value: String
                val alert = AlertDialog.Builder(this)
                alert.setTitle(getString(R.string.unlock_code))
                alert.setMessage(R.string.type_number)
                alert.setCancelable(false)


                // Set an EditText view to get user input
                // Set an EditText view to get user input
                val input = EditText(this)
                alert.setView(input)

                alert.setPositiveButton(getString(R.string.ok), DialogInterface.OnClickListener { dialog, whichButton ->
                    value = input.text.toString()
                    if (value == "8763243") {
                        SettingsManager.instance.set(Setting.StringType.SensorName, "MINI")
                        Log.d("", "Pin Value : $value")
                        return@OnClickListener
                    }
                    else
                    {
                        Toast.makeText(this, getString(R.string.wrong_code), Toast.LENGTH_SHORT).show();
                    }
                })

                alert.setNegativeButton(getString(R.string.cancel),
                        DialogInterface.OnClickListener { dialog, which ->
                            // TODO Auto-generated method stub
                            return@OnClickListener
                        })
                alert.show()
            }
        }
    }
    fun startChallenge(): Int {
        val intent = Intent(this, PopupActivity::class.java)


        intent.putExtra("popuptitle", getString(R.string.start_carin_challenge))
        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr == "MINI")
            intent.putExtra("popuptext", getString(R.string.start_carin_challenge_question))
        else
            intent.putExtra("popuptext", getString(R.string.start_training_challenge_question))
     //   intent.putExtra("popuptext",getString(R.string.Welcome_to_carin_continue)
        intent.putExtra("popupbtnCancel", getString(R.string.later))
        intent.putExtra("popupbtn", getString(R.string.ok))
        intent.putExtra("darkstatusbar", false)
        startActivityForResult(intent, 1);   // since we need the result

        return 1;
    }

     override fun onGeekEvent(txt: String) {
        System.out.println("Performing callback after synchronous Task : $txt");

         try {
             val obj = JSONObject(txt)
             val action = obj.getString("text")
             System.out.println("Action : $action");


             if (action=="button_pressed")
             {
                 startChallenge();
             }
             if (action=="connection")
             {
                 SendProgress()
             }
         }catch (e: Exception) {
             System.out.println("parsing exception  ");
         }
    }

    fun canDoChallenge(){
        var list = TrainingManager.getVideoExercises(VideosGettingOption.Current);
        var watchedVideosStringNumbers:String = SettingsManager.instance.get(Setting.StringType.VideosWatched)
        var activateChallenge = true;

        for (video in list) {
            var codeStr = "," + video.code
            if (!(codeStr in watchedVideosStringNumbers)) {
                activateChallenge = false;
            }
        }
        if (activateChallenge) {
            val jsonObject = JSONObject()
            val progress: Int = getProgress();
            jsonObject.put("activateButton", "true")  // make type:action  text:connection

            WebSocketSend(jsonObject.toString())

            wv1!!.evaluateJavascript("enableChallengeButton()",
                ValueCallback<String?> { s ->
                    Log.d("LogName", s!!) // Log is written, but s is always null
                })
        }
        else
        {
            val jsonObject = JSONObject()
            val progress: Int = getProgress();
            jsonObject.put("activateButton", "false")  // make type:action  text:connection

            wv1!!.evaluateJavascript("disableChallengeButton()",
                ValueCallback<String?> { s ->
                    Log.d("LogName", s!!) // Log is written, but s is always null
                })
            //WebSocketSend(jsonObject.toString())
        }

    }
    override fun onResume() {
        super.onResume()
        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr != "PRO") {
           // canDoChallenge()
            // nice, it seems that its called twice in the beginning. Probably a refresh from the introduction screen
            // So a hack until we found a better solution, the first time onResume is called ignore it.
            if (firstTimeOnresume)
                firstTimeOnresume = false;
            else
                displayUnlock()


            Handler(Looper.getMainLooper()).postDelayed({
                val layout = findViewById<LinearLayout>(R.id.content)   // do not show carin challenge for the pro version

                var watchedVideosStringNumbers = SettingsManager.instance.get(Setting.StringType.VideosWatched)
                //  if (challengeDone == true)
                // challenge video id = '1234'
                if (watchedVideosStringNumbers.contains(",1234", ignoreCase = true)) {
                    watchedVideosStringNumbers = watchedVideosStringNumbers.replace(",1234", "")
                    SettingsManager.instance.set(Setting.StringType.VideosWatched, watchedVideosStringNumbers) //

                    //  challengeDone = false;
                    CycleManager.instance.finishCyclesCarinMiniAndPro()
                  //  SensorManager.getInstance().startMeasureCarinMini();

                    startActivity<GeneralWebActivity>() // will takeover WS callback handler
                } else {
                    s!!.registerOnGeekEventListener(::onGeekEvent); // recover the WS callback handler
                }
                canDoChallenge()

                setWeekTitle()
                calculateExercises {
                    populateVideosLists()
                }
                SendProgress()

                //      val layout = findViewById<ConstraintLayout>(R.id.content)   // do not show carin challenge for the pro version
                layout.invalidate()
                layout.requestLayout()
             //   canDoChallenge()

            }, 1000); // Millisecond 1000 = 1 sec
        }
        else
        {
            Handler(Looper.getMainLooper()).postDelayed({
            calculateExercises {
                populateVideosLists()
            }
            val layout = findViewById<LinearLayout>(R.id.content)

            //      val layout = findViewById<ConstraintLayout>(R.id.content)   // do not show carin challenge for the pro version
            layout.invalidate()
            layout.requestLayout()
            }, 1000); // Millisecond 1000 = 1 sec
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        // If you have multiple activities returning results then you should include unique request codes for each
        if (requestCode == 1) {

            // The result code from the activity started using startActivityForResults
            if (resultCode == Activity.RESULT_OK) {

                //SensorManager.getInstance().startMeasureCarinMini();
                var link = "https://player.vimeo.com/external/456482798.hd.mp4?s=5e2a0ba6abbc1a7c04251c582d29dc97d5427d14&profile_id=174"


                //   var link = "https://player.vimeo.com/external/148888205.hd.mp4?s=69cb11bca9cf203454826ef5e84aa8ff15e96b65&profile_id=119"
                if (Utils.isConnectedToInternet()){
                    SensorManager.getInstance().startMeasureCarinMini();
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
        }
    }
    fun infoText(str:String) {

        lateinit  var intent: Intent



        if (str=="atBegin") {
            intent = Intent(this, PopupActivityIntro::class.java)
            intent.putExtra("popuptitle", getString(R.string.hello_welkom_to_carin) )
            intent.putExtra("popuptext", getString(R.string.welcome_text_carin_mini))
          //  intent.putExtra("popuptext", getString(R.string.Welcome_to_carin_continue) )
            intent.putExtra("popupbtn", getString(R.string.close))
            intent.putExtra("popupbtnCancel", "")
            intent.putExtra("darkstatusbar", false)
            startActivityForResult(intent, 1);   // since we need the result
        }
        else {
            // TODO change to GeneralWebActivity
            var intent = Intent(this, GeneralWebActivity::class.java);
            var b = Bundle();
            // for now a number to choice the website, TODO: give the whole link ??
            b.putInt("key", 1); //Your id
            intent.putExtras(b); //Put your id to your next Intent
            startActivity(intent);
       }

    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_exercises)

        setWeekTitle()
        btnClose.setOnClickListener {finish()}

        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr == "PRO") {
            val layoutWV = findViewById<WebView>(R.id.webView)   // do not show carin challenge for the pro version
            layoutWV.visibility = View.GONE
            val layoutQM = findViewById<ImageButton>(R.id.helpQuestionMark)   // do not show carin challenge for the pro version
            layoutQM.visibility = View.GONE
        }
        else
        {
            if (!Testing.AVOID_SENDING_LOGS_TO_DB) {
                DataManager.instance.shouldSendLogsToDB(this)
            }
        }

        var watchedVideosStringNumbers:String = SettingsManager.instance.get(Setting.StringType.VideosWatched)

        if (sensorStr != "PRO") {
            if (watchedVideosStringNumbers == "")
                startOfTraining();
            else {

                var end = false;
                // read cycle nr
                DBManager.instance.getLastCycle()?.let { cycle ->
                    if (cycle.number!! >= 8) {
                        end = true
                    }
                    if (end)
                      endOfTraining();
                }
            }
        }

        calculateExercises {
            populateVideosLists()
        }

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED && Build.VERSION.SDK_INT >= 23) {
            Utils.askForWriteExternalStoragePermission(this)
        }


        if (sensorStr != "PRO") {
            startWebSocket();

            Handler(Looper.getMainLooper()).postDelayed({

            wv1 = findViewById<View>(R.id.webView) as WebView

            // Setup asset loader to handle local asset paths
            val assetLoader = WebViewAssetLoader.Builder()
                .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
                .build();

            // Override WebView client, and if request is to local file, intercept and serve local
            wv1!!.webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView,
                    request: WebResourceRequest
                ): WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url);
                }
            }

            wv1!!.getSettings().setDomStorageEnabled(true);
  //          wv1!!.addJavascriptInterface(JSBridge { this.startChallenge() },"JSBridge")
            wv1!!.setWebViewClient(MyBrowser())


            val url = "file:///android_asset/index.html"
            //val url = "file:///android_asset/www/progress/index.html"
            wv1!!.getSettings().loadsImagesAutomatically = true
            wv1!!.getSettings().javaScriptEnabled = true
            wv1!!.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY)
               // wv1!!.addJavascriptInterface(JavaScriptInterface(), "jsinterface");
                wv1!!.addJavascriptInterface(WebAppInterface(this),"Android");
            wv1!!.loadUrl(url)
          //  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
          //      wv1!!.setWebContentsDebuggingEnabled(true);
         //   }

            // get reference to button
            val Questionbutton = findViewById(R.id.helpQuestionMark) as ImageButton
            Questionbutton.setOnClickListener {
                infoText("showHelp")
            }
            }, 200)
        }
    }



    private class MyBrowser : WebViewClient() {
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            view.loadUrl(url)
            return true
        }
    }

    private fun setWeekTitle() {
        if (SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()) {
        } else {
            tvExercisesTitle.text = getString(R.string.week, TrainingManager.getTrainingWeek())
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
                rvVideos.adapter = VideoExercisesAdapter(false,this@ExercisesActivity, entitiesList)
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
                s!!.setReuseAddr( true );
                s!!.start()
                println("WSserver started on port: " + s!!.getPort())
             //   s!!.broadcast("Running")
            }

        } catch (e: Exception) {
        }
    }



    private fun WebSocketSend(txt: String) {
        s?.broadcast(txt)
    }

    private fun SendProgress() {
        val jsonObject = JSONObject()
        val progress: Int = getProgress();
        jsonObject.put("progress", progress.toString())  // make type:action  text:connection

       // WebSocketSend(jsonObject.toString())

        wv1!!.evaluateJavascript("setProgress(" + progress.toString() + ")",
            ValueCallback<String?> { s ->
                Log.d("LogName", s!!) // Log is written, but s is always null
            })
    }

    private fun removedubbelsAndCount(str: String): Int{

        val strs = str.split(",").toTypedArray()
        val stringArrayCnt: MutableList<String> = ArrayList()


        strs.forEach {
            if (!(it in stringArrayCnt)){
                       stringArrayCnt.add(it)
            }
        }
        return stringArrayCnt.count() - 1 // 1 str is always there
    }


    private fun getProgress(): Int {

        var watchedVideosStringNumbers:String = SettingsManager.instance.get(Setting.StringType.VideosWatched)

        var unique = removedubbelsAndCount(watchedVideosStringNumbers);

        System.out.println("nr of videos " + unique)

        var progress:Int
         progress = unique * 2
        if (progress < 0)
            progress = 0
        if (progress > 100)
            progress = 100

        return progress;
    }






}

