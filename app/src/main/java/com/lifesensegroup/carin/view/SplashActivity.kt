package com.lifesensegroup.carin.view

import android.content.Intent  // Import Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import kotlinx.coroutines.*



class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        // Start a coroutine for background work
        CoroutineScope(Dispatchers.IO).launch {
            // I create DBEntry for app_installed or app_updated, if necessary
            if (!Utils.checkIfAppFirstTimeInstalled()) {
                Utils.checkIfAppUpdated()
            }
            delay(2000) // Using delay instead of Thread.sleep

            // Switching to main thread for UI operations
            withContext(Dispatchers.Main) {
                if (SettingsManager.instance.get(Setting.BooleanType.HasDoneLogin)) {
                    if (Utils.getUnansweredQuestions().isNotEmpty()) {
                        startActivity(Intent(this@SplashActivity, QuestionsActivity::class.java))
                    } else {
                        val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
                        if (sensorStr == "PRO")
                            startActivity(Intent(this@SplashActivity, Home::class.java))
                        else
                          //  startActivity(Intent(this@SplashActivity, ExercisesActivity::class.java))
                            startActivity(Intent(this@SplashActivity, Home::class.java))
                    }
                } else {
                    startActivity(Intent(this@SplashActivity, IntroActivity::class.java))
                }
                finish()  // Close the SplashActivity
            }
        }
    }
}
