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
import android.webkit.WebView;
import android.webkit.WebViewClient
import android.widget.Toast
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.manager.DBManager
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

     fun onGeekEvent(txt: String) {
        System.out.println("progress activity  callback  : $txt");

        try {
            val obj = JSONObject(txt)
            val action = obj.getString("text")
            System.out.println("Action : $action");
            if (action == "nrJumps")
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

        }catch (e: Exception) {
            System.out.println("parsing exception  ");
        }
    }

}