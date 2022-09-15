package com.lifesensegroup.carin.view

//import android.Manifest
//import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
//import android.content.pm.PackageManager
//import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.CompoundButton
import androidx.appcompat.app.AppCompatActivity
//import androidx.core.app.ActivityCompat
//import androidx.core.content.ContextCompat
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.IntroSwipeAdapter
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.NotificationsManager
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.model.Appl.Companion.context
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.isEmail
import kotlinx.android.synthetic.main.activity_intro.*
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import org.jetbrains.anko.startActivity
import java.util.*

/**
 * Use only for debug
 * (especially to test if the app works without data added through the first questions)
 */
private const val SKIP_QUESTIONS = false

class IntroActivity : AppCompatActivity() {

    companion object {
        const val INTENT_FINISH_INTRO = "finish_intro"
    }
  //  private val activity = delegate as? Activity

    internal var introSwipeAdapter: IntroSwipeAdapter? = null
    private var counter = 0

    private var broadcastReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_intro)

//        if (Build.VERSION.SDK_INT >= 23) {
//            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
//
//            } else {
//
//                //check android12+
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
//                    //  requestMultiplePermissions.launch(arrayOf(
//                    //      Manifest.permission.BLUETOOTH_SCAN,
//                    //      Manifest.permission.BLUETOOTH_CONNECT))
//                    ActivityCompat.requestPermissions(
//                        this,
//                        arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN),
//                        1
//                    )
//
//                }
//                else {
//                    Utils.askForAccessFineLocationPermission(this)
//                }
//            }
//        }


        introSwipeAdapter = IntroSwipeAdapter(supportFragmentManager, this)
        introViewPager.adapter = introSwipeAdapter

        SettingsManager.instance.get(Setting.StringType.Email).takeIf { it.isNotBlank() }?.let { email ->
            txtEmail.setText(email)
        }
        txtEmail.imeOptions = EditorInfo.IME_ACTION_DONE
        txtEmail.onFocusChangeListener = View.OnFocusChangeListener{ v, hasFocus ->  
            if (!hasFocus){
                Utils.hideKeyboard(v)
                cleanEmailFromSpaces()
                txtEmail.clearFocus()
            }
        }

        txtEmail.addTextChangedListener(object: TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) { }
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                setStartButtonStatus()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        KeyboardVisibilityEvent.setEventListener(this) { isOpen ->
            if (!isOpen) {
                cleanEmailFromSpaces()
                txtEmail.clearFocus()
            }
        }

        setStartButtonStatus()

        btnStart.setOnClickListener {
            SettingsManager.instance.set(Setting.StringType.Email, txtEmail.text.toString())

            if (!SKIP_QUESTIONS) {
                if (Utils.getUnansweredQuestions().isEmpty()){
                    startActivity<Home>()
                } else {
                    startActivity<QuestionsActivity>()
                }
            } else {
                startActivity<Home>()
            }
        }

        tvTermsAndConditions.setOnClickListener { startActivity<TermsAndConditions>() }
        tvPrivacyPolicy.setOnClickListener { startActivity<PrivacyPolicy>() }

        val onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { _,_ ->
            setStartButtonStatus()
        }
        switchTerms.setOnCheckedChangeListener(onCheckedChangeListener)
        switchPrivacyPolicy.setOnCheckedChangeListener(onCheckedChangeListener)

        val timer = Timer()
        timer.scheduleAtFixedRate(ScrollTimerTask(), 2200, 2200)

        // Receiving the command to kill herself when needed
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let { i ->
                    i.action?.takeIf { action ->
                        action == INTENT_FINISH_INTRO
                    }?.run { finish() }
                }
            }
        }
        registerReceiver(broadcastReceiver, IntentFilter(INTENT_FINISH_INTRO))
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

    private fun setStartButtonStatus(){
        val enabled = txtEmail.text.toString().isEmail() && switchTerms.isChecked && switchPrivacyPolicy.isChecked
        btnStart.isEnabled = enabled
        btnStart.alpha = if (enabled) 1f else 0.3f
    }

    private fun cleanEmailFromSpaces() {
        txtEmail.setText(txtEmail.text?.toString()?.replace(" ", "") ?: "")
    }

    override fun onDestroy() {
        super.onDestroy()
        broadcastReceiver?.let {
            unregisterReceiver(it)
        }
        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
        if (sensorStr == "PRO") {
        SettingsManager.instance.set(Setting.IntType.NotificationFilter, 2)
        }
        else
        {
            SettingsManager.instance.set(Setting.IntType.NotificationFilter, 2)


            NotificationsManager.getInstance().scheduleDailyNotifications(context())
        }
    }
}
