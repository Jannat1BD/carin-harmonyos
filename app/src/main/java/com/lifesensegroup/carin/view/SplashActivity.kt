package com.lifesensegroup.carin.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.uiThread

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        doAsync {
            // I create DBEntry for app_installed or app_updated, if necessary
            if (!Utils.checkIfAppFirstTimeInstalled()){
                Utils.checkIfAppUpdated()
            }
            Thread.sleep(2000)

            uiThread {
                if (SettingsManager.instance.get(Setting.BooleanType.HasDoneLogin)){
                    if (Utils.getUnansweredQuestions().isNotEmpty()){
                        startActivity<QuestionsActivity>()
                    } else {
                        var sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType);
                        if (sensorStr == "PRO")
                            startActivity<Home>()
                        else
                            startActivity<ExercisesActivity>()
                    }
                } else {
                    startActivity<IntroActivity>()
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        finish()
    }
}