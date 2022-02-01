package com.lifesensegroup.carin.view

import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.TrainingManager
import org.json.JSONObject
import java.util.*


class GeneralWebActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private var nrJumps:String = "6";  // if html default changed also change this !!!!!!!!!!!!!!!!!!!!!

    private var holdTime:String = "10";   // if html default changed also change this !!!!!!!!!!!!!!!!!!!!!


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.general_webview)

        webView = findViewById(R.id.webview)

        // Setup asset loader to handle local asset paths
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build();

        // Override WebView client, and if request is to local file, intercept and serve local
        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse? {
                return assetLoader.shouldInterceptRequest(request.url);
            }
        }

     //   webView.loadUrl("https://appassets.androidplatform.net/assets/my-file.html");





        val webViewSettings = webView.settings
        // Setting this off for security. Off by default for SDK versions >= 16.
        // Setting this off for security. Off by default for SDK versions >= 16.
        webViewSettings.allowFileAccessFromFileURLs = false
        // Off by default, deprecated for SDK versions >= 30.
        // Off by default, deprecated for SDK versions >= 30.
        webViewSettings.allowUniversalAccessFromFileURLs = false
        // Keeping these off is less critical but still a good idea, especially if your app is not
        // using file:// or content:// URLs.
        // Keeping these off is less critical but still a good idea, especially if your app is not
        // using file:// or content:// URLs.
        webViewSettings.allowFileAccess = false
        webViewSettings.allowContentAccess = false
        webViewSettings.javaScriptEnabled = true
        webViewSettings.domStorageEnabled = true

       // webViewSettings.setDomStorageEnabled(true) // Open DOM storage function

   //     webViewSettings.setAppCacheMaxSize(1024 * 1024 * 8)
   //     val appCachePath: String = context.getApplicationContext().getCacheDir().getAbsolutePath()
   //     webViewSettings.setAppCachePath(appCachePath)
   //     webViewSettings.setAllowFileAccess(true) // Readable file cache

    //   webViewSettings.setAppCacheEnabled(true) //Turn on the H5(APPCache) caching function


        // Assets are hosted under http(s)://appassets.androidplatform.net/assets/... .
        // If the application's assets are in the "main/assets" folder this will read the file
        // from "main/assets/www/index.html" and load it as if it were hosted on:
        // https://appassets.androidplatform.net/assets/www/index.html

        // Assets are hosted under http(s)://appassets.androidplatform.net/assets/... .
        // If the application's assets are in the "main/assets" folder this will read the file
        // from "main/assets/www/index.html" and load it as if it were hosted on:
        // https://appassets.androidplatform.net/assets/www/index.html

        val b = intent.extras
        var value = -1 // or other values

        if (b != null) value = b.getInt("key")
        if (value == 1) {
           val cur=  Locale.getDefault().getDisplayLanguage()
           var t = "nl"
            var l = "NL"

           if ((cur == t.toString()) || (cur == l.toString()))
            {
                webView.loadUrl("https://appassets.androidplatform.net/assets/Carin App - Help Page - Carin - Pelvic Floor Train.html")
            }
            else
            {
                webView.loadUrl("https://appassets.androidplatform.net/assets/Carin App - Help Page - Carin - Pelvic Floor Train_EN.html")
            }
           }
            else {
            webView.loadUrl("https://appassets.androidplatform.net/assets/www/index.html")
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            WebView.setWebContentsDebuggingEnabled(true);
        }





   /*     webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                var  intermediate:String = ""
                if (url != null) {
                    intermediate = url
                }
                view?.loadUrl(intermediate)
                return true
            }
        }
        val b = intent.extras
        var value = -1 // or other values

        if (b != null) value = b.getInt("key")
        if (value == 1)
            webView.loadUrl("https://www.carinwear.com/pages/carin-app-help-page")
        else
            webView.loadUrl("file:///android_asset/trainingScreen.html")

    */
        s!!.registerOnGeekEventListener(::onGeekEvent);
        Handler(Looper.getMainLooper()).postDelayed({SendWeekNr()}, 1000)

    }

    override fun onResume() {
        super.onResume()
        // wait for the html websocket to be active before sending data
        Handler(Looper.getMainLooper()).postDelayed({SendActivity()}, 1000)
        Handler(Looper.getMainLooper()).postDelayed({SendLocalizedStrings()}, 800)
       // Handler(Looper.getMainLooper()).postDelayed({SendWeekNr()}, 800)
    }

    private fun WebSocketSend(txt: String) {
        s?.broadcast(txt)
    }

    private fun SendLocalizedStrings() // TODO: remove
    {

        val str = "{\n" +
                "  \"type\": \"IDtext\",\n" +
                "  \"HowDitItGoTxt\": \"How did it go ?\",\n" +
                "  \"RepetitionsTxt\":\"Please fill in how many repetitions you could do until you had a leakage\",\n" +
                "  \"JumpTxt\": \"How many jumps could you do ?\",\n" +
                "  \"HowLongTxt\" : \"How long could you hold the contraction during the squat ? \",\n" +
                "  \"LeaksDuringTxt\" : \"You have a leakage during  ?\",\n" +
                "  \"HighActivityTxt\" : \"High activity including jumping\",\n" +
                "  \"LowActivityTxt\" : \"Low activity including walking\",\n" +
                "  \"ContinueTxt\" : \"Continue\"\n" +
                "}";

        WebSocketSend(str)
    }

    private fun SendWeekNr() {
        val txt = TrainingManager.getTrainingWeek()

        val jsonObject = JSONObject()

        jsonObject.put("weeknrTxt", txt)  // make type:action  text:connection

        WebSocketSend(jsonObject.toString())
    }

    private fun SendActivity() {

        val txt =TrainingManager.slowOrFastFibers()

        val jsonObject = JSONObject()

        jsonObject.put("activity", txt)  // make type:action  text:connection

        WebSocketSend(jsonObject.toString())
    }

     fun onGeekEvent(txt: String) {
        System.out.println("progress activity  callback  : $txt");

        try {
            val obj = JSONObject(txt)
            val action = obj.getString("text")
            System.out.println("Action : $action");
            if (action == "nrJumps")  // TODO: use switch case if possible
            {
                val str = obj.getString("value")
                nrJumps = str
            }
            if (action == "holdTime")
            {
                val str = obj.getString("value")
                holdTime = str
            }

            if (action=="button_pressed")
            {
                var date = Date()
                var str = nrJumps + " , " + holdTime;
                DBManager.instance.createDBEntry(DBEntryType.ChallengeResult, 0, date, str)
                finish()
            }
            if (action == "activity")
            {
                var str = obj.getString("value")
                if (str == "highActivity")
                {
                     ProfileManager.instance.set(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod, hashMapOf(
                            LeakDuring.Sleeping to false,
                            LeakDuring.Sneezing to true,
                            LeakDuring.Exercising to true,
                            LeakDuring.StayingStill to false
                    ))
                }
                if (str == "lowActivity")
                {
                    ProfileManager.instance.set(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod, hashMapOf(
                            LeakDuring.Sleeping to true,
                            LeakDuring.Sneezing to false,
                            LeakDuring.Exercising to false,
                            LeakDuring.StayingStill to true
                    ))
                }
                if (str == "bothActivity")
                {
                    ProfileManager.instance.set(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod, hashMapOf(
                        LeakDuring.Sleeping to true,
                        LeakDuring.Sneezing to true,
                        LeakDuring.Exercising to true,
                        LeakDuring.StayingStill to true
                    ))
                }
            }

        }catch (e: Exception) {
            System.out.println("parsing exception  ");
        }
    }

}