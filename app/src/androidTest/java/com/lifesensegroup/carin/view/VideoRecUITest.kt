package com.lifesensegroup.carin.view


import android.view.View
import android.view.ViewGroup
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.filters.LargeTest
import androidx.test.rule.ActivityTestRule
import androidx.test.rule.GrantPermissionRule
import androidx.test.runner.AndroidJUnit4
import com.lifesensegroup.carin.R
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.Matchers.`is`
import org.hamcrest.Matchers.allOf
import org.hamcrest.TypeSafeMatcher
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@LargeTest
@RunWith(AndroidJUnit4::class)
class VideoRecUITest {

    @Rule
    @JvmField
    var mActivityTestRule = ActivityTestRule(SplashActivity::class.java)

    @Rule
    @JvmField
    var mGrantPermissionRule =
        GrantPermissionRule.grant(
            "android.permission.ACCESS_FINE_LOCATION",
            "android.permission.WRITE_EXTERNAL_STORAGE"
        )

    fun waitFor(delay: Long): ViewAction? {
        return object : ViewAction {
            override fun getConstraints(): Matcher<View> {
                return isRoot()
            }

            override fun getDescription(): String {
                return "wait for " + delay + "milliseconds"
            }

            override fun perform(uiController: UiController, view: View?) {
                uiController.loopMainThreadForAtLeast(delay)
            }
        }
    }

    @Test
    fun videoRecUITest() {
        onView(isRoot()).perform(waitFor(5000))

        val appCompatEditText = onView(
            allOf(
                withId(R.id.txtEmail),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    4
                ),
                isDisplayed()
            )
        )
        appCompatEditText.perform(replaceText("test@test.nl"), closeSoftKeyboard())

        val appCompatEditText2 = onView(
            allOf(
                withId(R.id.txtEmail), withText("test@test.nl"),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    4
                ),
                isDisplayed()
            )
        )
        appCompatEditText2.perform(pressImeActionButton())

        val switch_ = onView(
            allOf(
                withId(R.id.switchTerms),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    8
                ),
                isDisplayed()
            )
        )
        switch_.perform(click())

        val switch_2 = onView(
            allOf(
                withId(R.id.switchPrivacyPolicy),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    9
                ),
                isDisplayed()
            )
        )
        switch_2.perform(click())

        val appCompatButton = onView(
            allOf(
                withId(R.id.btnStart), withText("Get Started"),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    10
                ),
                isDisplayed()
            )
        )
        appCompatButton.perform(click())

        val materialButton = onView(
            allOf(
                withId(android.R.id.button1), withText("Got It"),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.buttonPanel),
                        0
                    ),
                    3
                )
            )
        )
        materialButton.perform(scrollTo(), click())

        val appCompatImageButton = onView(
            allOf(
                withId(R.id.btnSensor_2_1),
                childAtPosition(
                    withParent(withId(R.id.viewPager)),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton.perform(click())

        val appCompatImageButton2 = onView(
            allOf(
                withId(R.id.btnNext),
                childAtPosition(
                    allOf(
                        withId(R.id.navigationView),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            1
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton2.perform(click())

        val customEditText = onView(
            allOf(
                withClassName(`is`("android.widget.NumberPicker")), withText("2021"),
                childAtPosition(
                    allOf(
                        withClassName(`is`("android.widget.NumberPicker")),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            2
                        )
                    ),
                    0
                ),
                isDisplayed()
            )
        )
        customEditText.perform(replaceText("1998"))

        val customEditText2 = onView(
            allOf(
                withClassName(`is`("android.widget.NumberPicker")), withText("1998"),
                childAtPosition(
                    allOf(
                        withClassName(`is`("android.widget.NumberPicker")),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            2
                        )
                    ),
                    0
                ),
                isDisplayed()
            )
        )
        customEditText2.perform(closeSoftKeyboard())

        val customEditText3 = onView(
            allOf(
                withClassName(`is`("android.widget.NumberPicker")), withText("1998"),
                childAtPosition(
                    allOf(
                        withClassName(`is`("android.widget.NumberPicker")),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            2
                        )
                    ),
                    0
                ),
                isDisplayed()
            )
        )
        customEditText3.perform(pressImeActionButton())

        val appCompatImageButton3 = onView(
            allOf(
                withId(R.id.btnNext),
                childAtPosition(
                    allOf(
                        withId(R.id.navigationView),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            1
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton3.perform(click())

        val appCompatImageButton4 = onView(
            allOf(
                withId(R.id.btnNext),
                childAtPosition(
                    allOf(
                        withId(R.id.navigationView),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            1
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton4.perform(click())

        val appCompatEditText3 = onView(
            allOf(
                withId(R.id.txtWeight),
                childAtPosition(
                    withParent(withId(R.id.viewPager)),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatEditText3.perform(replaceText("55"), closeSoftKeyboard())

        val appCompatEditText4 = onView(
            allOf(
                withId(R.id.txtWeight), withText("55"),
                childAtPosition(
                    withParent(withId(R.id.viewPager)),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatEditText4.perform(pressImeActionButton())

        val appCompatImageButton5 = onView(
            allOf(
                withId(R.id.btnNext),
                childAtPosition(
                    allOf(
                        withId(R.id.navigationView),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            1
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton5.perform(click())

        val appCompatButton2 = onView(
            allOf(
                withId(R.id.btnStayingStill),
                childAtPosition(
                    allOf(
                        withId(R.id.layoutStayingStill),
                        childAtPosition(
                            withId(R.id.layoutAnswers),
                            3
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatButton2.perform(click())

        val appCompatButton3 = onView(
            allOf(
                withId(R.id.btnExercising),
                childAtPosition(
                    allOf(
                        withId(R.id.layoutExercising),
                        childAtPosition(
                            withId(R.id.layoutAnswers),
                            2
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatButton3.perform(click())

        val appCompatButton4 = onView(
            allOf(
                withId(R.id.btnSleeping),
                childAtPosition(
                    allOf(
                        withId(R.id.layoutSleeping),
                        childAtPosition(
                            withId(R.id.layoutAnswers),
                            0
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatButton4.perform(click())

        val appCompatButton5 = onView(
            allOf(
                withId(R.id.btnSneezing),
                childAtPosition(
                    allOf(
                        withId(R.id.layoutSneezing),
                        childAtPosition(
                            withId(R.id.layoutAnswers),
                            1
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatButton5.perform(click())

        val appCompatImageButton6 = onView(
            allOf(
                withId(R.id.btnNext),
                childAtPosition(
                    allOf(
                        withId(R.id.navigationView),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            1
                        )
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton6.perform(click())

        val materialButton2 = onView(
            allOf(
                withId(android.R.id.button1), withText("Got It"),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.buttonPanel),
                        0
                    ),
                    3
                )
            )
        )
        materialButton2.perform(scrollTo(), click())

        val appCompatImageButton7 = onView(
            allOf(
                withId(R.id.imgBtnNeu),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    3
                ),
                isDisplayed()
            )
        )
        appCompatImageButton7.perform(click())

        val materialButton3 = onView(
            allOf(
                withId(R.id.btnEnter), withText("Enter"),
                childAtPosition(
                    childAtPosition(
                        withId(android.R.id.content),
                        0
                    ),
                    8
                ),
                isDisplayed()
            )
        )
        materialButton3.perform(click())

        val materialButton4 = onView(
            allOf(
                withId(android.R.id.button1), withText("Got It"),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.buttonPanel),
                        0
                    ),
                    3
                )
            )
        )
        materialButton4.perform(scrollTo(), click())

        val appCompatImageButton8 = onView(
            allOf(
                withId(R.id.btnExercise),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.buttonsLayout),
                        1
                    ),
                    1
                ),
                isDisplayed()
            )
        )
        appCompatImageButton8.perform(click())

        val materialButton5 = onView(
            allOf(
                withId(android.R.id.button1), withText("Got It"),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.buttonPanel),
                        0
                    ),
                    3
                )
            )
        )
        materialButton5.perform(scrollTo(), click())

        val appCompatButton6 = onView(
            allOf(
                withId(R.id.btnPlay),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.rvVideos),
                        0
                    ),
                    4
                ),
                isDisplayed()
            )
        )
        appCompatButton6.perform(click())

        val appCompatImageButton9 = onView(
            allOf(
                withId(R.id.exo_pause), withContentDescription("Pause"),
                childAtPosition(
                    childAtPosition(
                        withClassName(`is`("android.widget.LinearLayout")),
                        0
                    ),
                    2
                ),
                isDisplayed()
            )
        )
        appCompatImageButton9.perform(click())

        val appCompatImageButton10 = onView(
            allOf(
                withId(R.id.exo_close),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.exo_controller),
                        0
                    ),
                    0
                ),
                isDisplayed()
            )
        )
        appCompatImageButton10.perform(click())

        val appCompatImageButton11 = onView(
            allOf(
                withId(R.id.btnInfo),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.rvVideos),
                        0
                    ),
                    3
                ),
                isDisplayed()
            )
        )
        appCompatImageButton11.perform(click())

        val materialButton6 = onView(
            allOf(
                withId(android.R.id.button1), withText("Got It"),
                childAtPosition(
                    childAtPosition(
                        withId(R.id.buttonPanel),
                        0
                    ),
                    3
                )
            )
        )
        materialButton6.perform(scrollTo(), click())

        val appCompatImageButton12 = onView(
            allOf(
                withId(R.id.btnClose),
                childAtPosition(
                    allOf(
                        withId(R.id.appbar),
                        childAtPosition(
                            withClassName(`is`("android.widget.LinearLayout")),
                            0
                        )
                    ),
                    0
                ),
                isDisplayed()
            )
        )
        appCompatImageButton12.perform(click())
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
