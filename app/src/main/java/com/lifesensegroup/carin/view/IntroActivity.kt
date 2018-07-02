package com.lifesensegroup.carin.view

import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.CompoundButton

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.IntroSwipeAdapterNew
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_intro_new.*

import java.util.Timer
import java.util.TimerTask

/**
 * Use only for debug
 * (especially to test if the app works without data added through the first questions)
 */
private const val SKIP_QUESTIONS = false

class IntroActivity : AppCompatActivity() {

    internal var introSwipeAdapter: IntroSwipeAdapterNew? = null
    private var counter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro_new)

        introSwipeAdapter = IntroSwipeAdapterNew(supportFragmentManager, this)
        introViewPager.adapter = introSwipeAdapter

        txtEmail.imeOptions = EditorInfo.IME_ACTION_DONE
        txtEmail.onFocusChangeListener = View.OnFocusChangeListener{ v, hasFocus ->  
            if (!hasFocus){
                Utils.hideKeyboard(v)
            }
        }

        checkSwitchStatus(false)

        btnStart.setOnClickListener {
            SettingsManager.instance.set(Setting.StringType.Email, txtEmail.text.toString())

            val i = if (!SKIP_QUESTIONS)
                Intent(this, QuestionsActivity::class.java)
            else
                Intent(this, Home::class.java)

            startActivity(i)
        }

        tvTermsAndConditions.setOnClickListener {
            startActivity(Intent(this@IntroActivity, TermsAndConditions::class.java))
        }

        tvPrivacyPolicy.setOnClickListener {
            startActivity(Intent(this@IntroActivity, PrivacyPolicy::class.java))
        }

        val onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { _, _ ->
            checkSwitchStatus(switchTerms.isChecked && switchPrivacyPolicy.isChecked)
        }
        switchTerms.setOnCheckedChangeListener(onCheckedChangeListener)
        switchPrivacyPolicy.setOnCheckedChangeListener(onCheckedChangeListener)

        val timer = Timer()
        timer.scheduleAtFixedRate(ScrollTimerTask(), 2200, 2200)
    }

    private inner class ScrollTimerTask : TimerTask() {
        override fun run() {
            this@IntroActivity.runOnUiThread {
                if (introSwipeAdapter != null) {
                    val pageToShow = ++counter % introSwipeAdapter!!.count
                    introViewPager.currentItem = pageToShow
                }
            }
        }
    }

    private fun checkSwitchStatus(enabled: Boolean){
        btnStart.isEnabled = enabled
        btnStart.alpha = if (enabled) 1f else 0.3f
    }

    override fun onDestroy() {
        super.onDestroy()

        SettingsManager.instance.set(Setting.IntType.NotificationFilter, 2)
    }
}
