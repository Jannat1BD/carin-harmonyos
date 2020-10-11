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


class ProgressActivity : AppCompatActivity() {

    private lateinit var webView: WebView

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
    }
}