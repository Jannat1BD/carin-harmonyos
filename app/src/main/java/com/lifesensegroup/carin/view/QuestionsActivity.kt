package com.lifesensegroup.carin.view

import androidx.fragment.app.Fragment
import android.content.Intent
import androidx.viewpager.widget.ViewPager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import android.view.KeyEvent
import android.view.View
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.adapter.QuestionsPagerAdapter
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.util.disableTouch
import kotlinx.android.synthetic.main.activity_questions.*

interface QuestionDelegate {
    var nextButtonDelegate: NextButtonDelegate?
    fun setNextButton()
    fun saveSetting()
}

interface NextButtonDelegate {
    fun setNextButtonStatus(enabled: Boolean)
}

class QuestionsActivity : AppCompatActivity(), NextButtonDelegate {

    private lateinit var questions: List<Question>
    private lateinit var questionsFragments: List<Fragment>

    enum class Direction(val value: Int) {
        Back(-1), Next(+1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)

        questions = Utils.getUnansweredQuestions()
        questionsFragments = Utils.getUnansweredQuestionsFragments()

        for (questionFragment in questionsFragments) {
            (questionFragment as QuestionDelegate).nextButtonDelegate = this@QuestionsActivity
        }

        val questionsPagerAdapter = QuestionsPagerAdapter(supportFragmentManager, questionsFragments)
        viewPager.adapter = questionsPagerAdapter

        dotsTabLayout.setupWithViewPager(viewPager, true)
        dotsTabLayout.clearOnTabSelectedListeners()
        dotsTabLayout.isClickable = false

        btnBack.visibility = View.INVISIBLE

        btnBack.setOnClickListener {
            val currentQuestion = questionsPagerAdapter.getItem(viewPager.currentItem)
            (currentQuestion as QuestionDelegate).saveSetting()
            changePage(Direction.Back)
        }

        btnNext.setOnClickListener {
            val currentQuestion = questionsPagerAdapter.getItem(viewPager.currentItem)
            (currentQuestion as QuestionDelegate).saveSetting()
            changePage(Direction.Next)
        }

        viewPager.setOnTouchListener { _, _ ->
            return@setOnTouchListener true
        }

        viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
            override fun onPageSelected(position: Int) {
                (questionsPagerAdapter.getItem(position) as QuestionDelegate).nextButtonDelegate = this@QuestionsActivity
            }
        })

        showInfoDialog()

        dotsTabLayout.disableTouch()
    }

    private fun setBackArrowButton() {
        btnBack.visibility = if (viewPager.currentItem != 0) View.VISIBLE else View.INVISIBLE
    }

    private fun changePage(direction: Direction) {
        val currentPage = viewPager.currentItem
        val targetPage = currentPage + direction.value

        if (targetPage > 0) {
            val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

            // Ensure `i` is always initialized
            var i: Intent = Intent(this, Home::class.java) // Default initialization

            if (sensorStr == "PRO") {
                if (SettingsManager.instance.get(Setting.StringType.SensorAddress).isBlank()) {
                    i = Intent(this, PairNewSensor::class.java).apply {
                        putExtra(PairNewSensor.EXTRA_COMING_FROM_QUESTIONS, true)
                    }
                } else {
                    i = Intent(this, Home::class.java)
                }
            }

            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
            finish()
        }

        if (targetPage >= 0 && targetPage < viewPager.adapter!!.count) {
            viewPager.currentItem = targetPage
            ((viewPager.adapter as QuestionsPagerAdapter).getItem(targetPage) as QuestionDelegate).setNextButton()
            setBackArrowButton()
        }

        if (targetPage >= viewPager.adapter!!.count) {
            SettingsManager.instance.set(Setting.BooleanType.HasDoneLogin, true)
            SettingsManager.instance.set(Setting.BooleanType.HasDoneFirstConfiguration, true)

            setAnsweredQuestions()

            val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)

            // Ensure `i` is always initialized
            var i: Intent = Intent(this, Home::class.java) // Default initialization

            if (sensorStr == "PRO") {
                i = if (SettingsManager.instance.get(Setting.StringType.SensorAddress).isBlank()) {
                    Intent(this, PairNewSensor::class.java).apply {
                        putExtra(PairNewSensor.EXTRA_COMING_FROM_QUESTIONS, true)
                    }
                } else {
                    Intent(this, Home::class.java)
                }
            }

            val finishIntroIntent = Intent(IntroActivity.INTENT_FINISH_INTRO)
            sendBroadcast(finishIntroIntent)

            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
            finish()
        }
    }

    override fun setNextButtonStatus(enabled: Boolean) {
        btnNext.isEnabled = enabled
        btnNext.alpha = if (enabled) 1f else 0.3f
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && event?.repeatCount == 0) {
            onBackPressed()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onBackPressed() {
        if (viewPager.currentItem != 0) {
            changePage(Direction.Back)
        } else {
            super.onBackPressed()
        }
    }

    private fun setAnsweredQuestions() {
        for (questionAnswered in questions) {
            SettingsManager.instance.set(questionAnswered, true)
        }
    }

    private fun showInfoDialog() {
        val message = if (!SettingsManager.instance.get(Setting.BooleanType.HasDoneFirstConfiguration)) {
            resources.getString(R.string.answer_questions_message)
        } else {
            resources.getString(R.string.answer_more_questions_message)
        }

        AlertDialog.Builder(this)
            .setMessage(message)
            .setPositiveButton(R.string.got_it) { dialog, _ ->
                dialog?.dismiss()
            }
            .show()
            .customized()
    }
}
