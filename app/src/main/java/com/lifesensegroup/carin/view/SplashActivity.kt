package com.lifesensegroup.carin.view

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.util.Utils
import org.jetbrains.anko.doAsync
import org.jetbrains.anko.startActivity
import org.jetbrains.anko.uiThread

class SplashActivity : AppCompatActivity() {

    /**
     *  FAKE_TEST_SENSOR
     */
    private val FAKE_TEST_SENSOR = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        doAsync {
            // I remove all the logs, otherwise I would get tons of logs in the aws db,
            // because they weren't deleted in the version before
            SettingsManager.instance.get(Setting.DateType.LastTimeDidSendLogs)?.let {
                DBManager.instance.deleteAllLogs()
            }

            if (FAKE_TEST_SENSOR && SettingsManager.instance.get(Setting.StringType.SensorName).isBlank()){
                SettingsManager.instance.set(Setting.StringType.SensorName, "TEST SENSOR")
                SettingsManager.instance.set(Setting.StringType.SensorAddress, "TE:ST:SE:NS:OR:XD")
            }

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
                        startActivity<Home>()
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