package com.lifesensegroup.carin.view

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.CompoundButton
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.IntroSwipeAdapter
import com.lifesensegroup.carin.databinding.ActivityIntroBinding
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.NotificationsManager
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.isEmail
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent
import java.util.*

private const val SKIP_QUESTIONS = false

class IntroActivity : AppCompatActivity() {

    companion object {
        const val INTENT_FINISH_INTRO = "finish_intro"
    }

    private lateinit var binding: ActivityIntroBinding
    internal var introSwipeAdapter: IntroSwipeAdapter? = null
    private var counter = 0
    private var broadcastReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityIntroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        introSwipeAdapter = IntroSwipeAdapter(supportFragmentManager, this)
        binding.introViewPager.adapter = introSwipeAdapter

        SettingsManager.instance.get(Setting.StringType.Email).takeIf { it.isNotBlank() }?.let { email ->
            binding.txtEmail.setText(email)
        }

        binding.txtEmail.imeOptions = EditorInfo.IME_ACTION_DONE
        binding.txtEmail.onFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                Utils.hideKeyboard(v)
                cleanEmailFromSpaces()
                binding.txtEmail.clearFocus()
            }
        }

        binding.txtEmail.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                setStartButtonStatus()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        KeyboardVisibilityEvent.setEventListener(this) { isOpen ->
            if (!isOpen) {
                cleanEmailFromSpaces()
                binding.txtEmail.clearFocus()
            }
        }

        // Disable Terms and Conditions (make it auto-checked and non-interactive)
        binding.switchTerms.isChecked = true
        binding.switchTerms.isEnabled = false

        // Disable Terms and Conditions text click
        binding.tvTermsAndConditions.isClickable = false
        binding.tvTermsAndConditions.isEnabled = false

        setStartButtonStatus()

        binding.btnStart.setOnClickListener {
            SettingsManager.instance.set(Setting.StringType.Email, binding.txtEmail.text.toString())

            if (!SKIP_QUESTIONS) {
                if (Utils.getUnansweredQuestions().isEmpty()) {
                    startActivity(Intent(this, Home::class.java))
                } else {
                    startActivity(Intent(this, QuestionsActivity::class.java))
                }
            } else {
                startActivity(Intent(this, Home::class.java))
            }
        }

        // REMOVED: Terms and Conditions click listener since it's hidden
        // binding.tvTermsAndConditions.setOnClickListener {
        //     startActivity(Intent(this, TermsAndConditions::class.java))
        // }

        binding.tvPrivacyPolicy.setOnClickListener {
            startActivity(Intent(this, PrivacyPolicy::class.java))
        }

        val onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { _, _ ->
            setStartButtonStatus()
        }
        // REMOVED: Terms switch listener since it's disabled
        // binding.switchTerms.setOnCheckedChangeListener(onCheckedChangeListener)
        binding.switchPrivacyPolicy.setOnCheckedChangeListener(onCheckedChangeListener)

        val timer = Timer()
        timer.scheduleAtFixedRate(ScrollTimerTask(), 2200, 2200)

        // --- Fixed BroadcastReceiver registration ---
        broadcastReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.action?.takeIf { it == INTENT_FINISH_INTRO }?.run { finish() }
            }
        }
        registerReceiver(
            broadcastReceiver,
            IntentFilter(INTENT_FINISH_INTRO),
            Context.RECEIVER_NOT_EXPORTED
        )
    }

    private inner class ScrollTimerTask : TimerTask() {
        override fun run() {
            this@IntroActivity.runOnUiThread {
                if (introSwipeAdapter != null) {
                    val pageToShow = ++counter % introSwipeAdapter!!.count
                    binding.introViewPager.currentItem = pageToShow
                }
            }
        }
    }

    private fun setStartButtonStatus() {
        val enabled =
            binding.txtEmail.text.toString().isEmail() &&
                    // Terms are auto-checked and disabled, so we don't need to check them
                    // binding.switchTerms.isChecked && // Removed
                    binding.switchPrivacyPolicy.isChecked
        binding.btnStart.isEnabled = enabled
        binding.btnStart.alpha = if (enabled) 1f else 0.3f
    }

    private fun cleanEmailFromSpaces() {
        binding.txtEmail.setText(binding.txtEmail.text?.toString()?.replace(" ", "") ?: "")
    }

    override fun onDestroy() {
        super.onDestroy()
        broadcastReceiver?.let { unregisterReceiver(it) }

        val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
        if (sensorStr == "PRO") {
            SettingsManager.instance.set(Setting.IntType.NotificationFilter, 2)
        } else {
            SettingsManager.instance.set(Setting.IntType.NotificationFilter, 2)
            NotificationsManager.getInstance().scheduleDailyNotifications(applicationContext)
        }
    }
}