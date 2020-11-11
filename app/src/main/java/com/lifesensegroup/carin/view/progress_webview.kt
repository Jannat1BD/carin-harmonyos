package com.lifesensegroup.carin.view

import androidx.fragment.app.Fragment
import android.content.Intent
import androidx.viewpager.widget.ViewPager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View

import com.lifesensegroup.carin.R

import android.os.Bundle;
import android.os.Handler
import android.os.Looper
import android.webkit.WebView;
import android.webkit.WebViewClient
import android.widget.Toast
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.TrainingManager
import com.lifesensegroup.carin.util.Utils
import org.jetbrains.anko.startActivity
import org.json.JSONObject
import java.util.*


class ProgressActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    private var nrJumps:String = "6";  // if html default changed also change this !!!!!!!!!!!!!!!!!!!!!

    private var holdTime:String = "10";   // if html default changed also change this !!!!!!!!!!!!!!!!!!!!!


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.progress_webview)

        webView = findViewById(R.id.webview)
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                view?.loadUrl(url)
                return true
            }
        }
        webView.loadUrl("file:///android_asset/trainingScreen.html")
        s!!.registerOnGeekEventListener(::onGeekEvent);



    }

    override fun onResume() {
        super.onResume()
        Handler(Looper.getMainLooper()).postDelayed({SendActivity()}, 1000)
    }
    private fun WebSocketSend(txt: String) {
        s?.broadcast(txt)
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
                else
                {
                    ProfileManager.instance.set(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod, hashMapOf(
                            LeakDuring.Sleeping to true,
                            LeakDuring.Sneezing to false,
                            LeakDuring.Exercising to false,
                            LeakDuring.StayingStill to true
                    ))
                }
            }

        }catch (e: Exception) {
            System.out.println("parsing exception  ");
        }
    }

}