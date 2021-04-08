package com.lifesensegroup.carin.behaviour

import android.util.Log
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.view.Home
import com.lifesensegroup.carin.view.IntroActivity
import io.realm.Realm
import io.realm.RealmConfiguration
import kotlinx.android.synthetic.main.activity_intro.view.*
import org.junit.Assert
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class RegisterEmailTesting {
    private lateinit var realmTest: Realm

    @Rule
    @JvmField
    var activityRule: ActivityScenarioRule<IntroActivity>
            = ActivityScenarioRule(IntroActivity::class.java)

    @Before
    @Throws(Exception::class)
    fun setUp() {
        val config = RealmConfiguration.Builder().inMemory().name("test-realm").build()
        realmTest = Realm.getInstance(config)
    }

    @Test
    fun trying_email_and_terms_privacy() {
        val email_address = "test@test.nl"
        onView(withId(R.id.txtEmail)).perform(click(), typeText(email_address), closeSoftKeyboard())
        onView(withId(R.id.switchTerms)).perform(swipeRight())
        onView(withId(R.id.switchPrivacyPolicy)).perform(swipeRight())
        onView(withId(R.id.btnStart)).perform(click())
        Assert.assertEquals(email_address, SettingsManager.instance.get(Setting.StringType.Email))
        Log.i("EmailPrint", "Received email is: " + SettingsManager.instance.get(Setting.StringType.Email))
    }
}