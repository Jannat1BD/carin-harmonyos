package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.CompoundButton

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.IntroSwipeAdapter
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.util.Utils
import kotlinx.android.synthetic.main.activity_intro.*

import java.util.Timer
import java.util.TimerTask

/**
 * Use only for debug
 * (especially to test if the app works without data added through the first questions)
 */
private const val SKIP_QUESTIONS = false

class IntroActivity : AppCompatActivity() {

    internal var introSwipeAdapter: IntroSwipeAdapter? = null
    private var counter = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

        introSwipeAdapter = IntroSwipeAdapter(supportFragmentManager, this)
        introViewPager.adapter = introSwipeAdapter

        SettingsManager.instance.get(Setting.StringType.Email).takeIf { it.isNotBlank() }?.let { email ->
            txtEmail.setText(email)
        }
        txtEmail.imeOptions = EditorInfo.IME_ACTION_DONE
        txtEmail.onFocusChangeListener = View.OnFocusChangeListener{ v, hasFocus ->  
            if (!hasFocus){
                Utils.hideKeyboard(v)
            }
        }

        checkSwitchStatus(false)

        btnStart.setOnClickListener {
            SettingsManager.instance.set(Setting.StringType.Email, txtEmail.text.toString())

<<<<<<< HEAD
            val i = if (!SKIP_QUESTIONS)
                Intent(this, QuestionsActivity::class.java)
            else
                Intent(this, Home::class.java)

            startActivity(i)
=======
            if (!SKIP_QUESTIONS) {
                if (Utils.getUnansweredQuestions().isEmpty()){
                    startActivity<Home>()
                } else {
                    startActivity<QuestionsActivity>()
                }
            } else {
                startActivity<Home>()
            }
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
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

        // Receiving the command to kill herself when needed
        val broadCastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                finish()
            }
        }
        registerReceiver(broadCastReceiver, IntentFilter("finish_intro_activity"))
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
