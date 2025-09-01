package com.lifesensegroup.carin.view

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.app.Activity
import android.graphics.Color
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import androidx.core.graphics.ColorUtils
import com.lifesensegroup.carin.R
//import kotlinx.android.synthetic.main.activity_popup_window.*
import com.lifesensegroup.carin.databinding.ActivityPopupWindowBinding

class PopupActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPopupWindowBinding

    private var popupTitle = ""
    private var popupText = ""
    private var popupButton = ""
    private var popupButtonCancel = ""
    private var darkStatusBar = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(0, 0)
        binding = ActivityPopupWindowBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get the data
        val bundle = intent.extras
        popupTitle = bundle?.getString("popuptitle", "Title") ?: ""
        popupText = bundle?.getString("popuptext", "Text") ?: ""
        popupButton = bundle?.getString("popupbtn", "Button") ?: ""
        popupButtonCancel = bundle?.getString("popupbtnCancel", "Button") ?: ""
        darkStatusBar = bundle?.getBoolean("darkstatusbar", false) ?: false

        // Set the data
        binding.popupWindowTitle.text = popupTitle
        binding.popupWindowText.text = popupText
        binding.popupWindowButton.text = popupButton
        binding.popupWindowButtonCancel.text = popupButtonCancel

        // Status bar
        if (Build.VERSION.SDK_INT in 19..20) {
            setWindowFlag(this, true)
        }
        if (Build.VERSION.SDK_INT >= 19) {
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        }
        if (Build.VERSION.SDK_INT >= 21) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (darkStatusBar) {
                    window.decorView.systemUiVisibility =
                        View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                }
                window.statusBarColor = Color.TRANSPARENT
                setWindowFlag(this, false)
            }
        }

        // Background fade animation
        val alphaColor = ColorUtils.setAlphaComponent(Color.parseColor("#000000"), 100)
        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), Color.TRANSPARENT, alphaColor)
        colorAnimation.duration = 500
        colorAnimation.addUpdateListener { animator ->
            binding.popupWindowBackground.setBackgroundColor(animator.animatedValue as Int)
        }
        colorAnimation.start()

        // Popup fade animation
        binding.popupWindowViewWithBorder.alpha = 0f
        binding.popupWindowViewWithBorder.animate()
            .alpha(1f)
            .setDuration(500)
            .setInterpolator(DecelerateInterpolator())
            .start()

        // Button listeners
        binding.popupWindowButtonCancel.setOnClickListener { onBackPressed() }
        binding.popupWindowButton.setOnClickListener { onOkPressed() }
    }

    fun onOkPressed() {
        intent.putExtra("ActivityResult", "<Data to return>")
        setResult(RESULT_OK, intent)
        finish()
    }

    override fun onBackPressed() {
        val alphaColor = ColorUtils.setAlphaComponent(Color.parseColor("#000000"), 100)
        val colorAnimation = ValueAnimator.ofObject(ArgbEvaluator(), alphaColor, Color.TRANSPARENT)
        colorAnimation.duration = 500
        colorAnimation.addUpdateListener { animator ->
            binding.popupWindowBackground.setBackgroundColor(animator.animatedValue as Int)
        }
        binding.popupWindowViewWithBorder.animate()
            .alpha(0f)
            .setDuration(500)
            .setInterpolator(DecelerateInterpolator())
            .start()

        colorAnimation.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                finish()
                overridePendingTransition(0, 0)
            }
        })
        colorAnimation.start()
    }

    private fun setWindowFlag(activity: Activity, on: Boolean) {
        val win = activity.window
        val winParams = win.attributes
        if (on) {
            winParams.flags = winParams.flags or WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS
        } else {
            winParams.flags = winParams.flags and WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS.inv()
        }
        win.attributes = winParams
    }
}
