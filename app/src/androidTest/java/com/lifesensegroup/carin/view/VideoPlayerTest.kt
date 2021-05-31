package com.lifesensegroup.carin.view

import android.util.Log
import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.Espresso
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.intent.Intents
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.ext.junit.rules.ActivityScenarioRule
import com.lifesensegroup.carin.R
import io.realm.Realm
import io.realm.RealmConfiguration
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers
import org.hamcrest.TypeSafeMatcher
import org.junit.After
import org.junit.Test

import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule

class VideoPlayerTest {
    private lateinit var realmTest: Realm

    @Before
    @Throws(Exception::class)
    fun setUp() {
        val config = RealmConfiguration.Builder().inMemory().name("test-realm").build()
        realmTest = Realm.getInstance(config)
//        realmTest.refresh()
        Log.e("DB", "DB Started")
        try {
            Espresso.onView(ViewMatchers.withId(R.id.txtEmail)).perform(
                ViewActions.click(),
                ViewActions.typeText("test@test.nl"),
                ViewActions.closeSoftKeyboard()
            )
            Espresso.onView(ViewMatchers.withId(R.id.switchTerms)).perform(ViewActions.swipeRight())
            Espresso.onView(ViewMatchers.withId(R.id.switchPrivacyPolicy))
                .perform(ViewActions.swipeRight())
            Espresso.onView(ViewMatchers.withId(R.id.btnStart)).perform(ViewActions.click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }

        try {
            Espresso.onView(ViewMatchers.withId(R.id.imgBtnNeu)).perform(ViewActions.click())
            Espresso.onView(ViewMatchers.withId(R.id.btnEnter)).perform(ViewActions.click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }
        // SensorManager.getInstance().startMeasure() // TODO: This one was creating some of the issues

        try {
            Espresso.onView(ViewMatchers.withId(R.id.btnClose)).perform(ViewActions.click())
        }
        catch (e: java.lang.Exception)
        {
            Log.i("InitializedAlreadyException", "The app was already initialized")
        }
    }

    @After
    @Throws(java.lang.Exception::class)
    fun tearDown() {
        realmTest.close()
        Log.e("DB", "DB Closed")


    }

    @Rule
    @JvmField
    var activityRule: ActivityScenarioRule<Home>
            = ActivityScenarioRule(Home::class.java)

    @Test
    fun videoIsPlaying() {
        onView(withId(R.id.btnExercise)).perform(click())

        val appCompatButton6 = onView(
            Matchers.allOf(
                withId(R.id.btnPlay),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.rvVideos),
                        0
                    ),
                    4
                ),
                ViewMatchers.isDisplayed()
            )
        )
        appCompatButton6.perform(click())


        Intents.init();
        onView(withId(R.id.exo_pause)).perform(click());
        Intents.release();
    }

    private fun childAtPosition(
        parentMatcher: Matcher<View>, position: Int
    ): Matcher<View> {

        return object : TypeSafeMatcher<View>() {
            override fun describeTo(description: Description) {
                description.appendText("Child at position $position in parent ")
                parentMatcher.describeTo(description)
            }

            public override fun matchesSafely(view: View): Boolean {
                val parent = view.parent
                return parent is ViewGroup && parentMatcher.matches(parent)
                        && view == parent.getChildAt(position)
            }
        }
    }
}