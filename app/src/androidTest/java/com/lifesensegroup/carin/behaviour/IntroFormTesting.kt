package com.lifesensegroup.carin.behaviour

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.testing.launchFragment
import androidx.fragment.app.testing.launchFragmentInContainer
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.ViewAssertion
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.view.fragment.LeakPeriodQuestionFragment
import io.realm.Realm
import io.realm.RealmConfiguration
import org.hamcrest.Matchers.not
import org.junit.Assert
import org.junit.Before
import org.junit.Test

class IntroFormTesting {
    private lateinit var realmTest: Realm


    @Before
    @Throws(Exception::class)
    fun setUp() {
        val config = RealmConfiguration.Builder().inMemory().name("test-realm").build()
        realmTest = Realm.getInstance(config)
    }

    @Test
    fun leak_period_fragment() {
        launchFragmentInContainer<LeakPeriodQuestionFragment>()

        val inflater : LayoutInflater? = null
        val container : ViewGroup? = null
        val view = inflater?.inflate(R.layout.fragment_leak_period_question, container, false)

//        onView(withId(R.id.btnExercising)).perform(click())
        onView(withId(R.id.btnSneezing)).perform(click())
//        onView(withId(R.id.btnStayingStill)).perform(click())
        onView(withId(R.id.btnNext)).perform(click())
        Assert.assertEquals(ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod), LeakDuring.Sneezing)
    }
}