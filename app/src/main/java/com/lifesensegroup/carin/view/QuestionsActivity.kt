package com.lifesensegroup.carin.view

import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.ViewPager
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.QuestionsPagerAdapter
import com.lifesensegroup.carin.databinding.ActivityQuestionsBinding
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.util.disableTouch
//import com.carin.carintrainer.challenges.ExercisesActivity
import com.lifesensegroup.carin.view.ExercisesActivity



// -------------------------
// Interfaces
// -------------------------
interface QuestionDelegate {
    var nextButtonDelegate: NextButtonDelegate?
    fun setNextButton()
    fun saveSetting()
}

interface NextButtonDelegate {
    fun setNextButtonStatus(enabled: Boolean)
}

// -------------------------
// Activity
// -------------------------
class QuestionsActivity : AppCompatActivity(), NextButtonDelegate {

    private lateinit var binding: ActivityQuestionsBinding
    private lateinit var questions: List<Question>
    private lateinit var questionsFragments: List<Fragment>

    enum class Direction(val value: Int) { Back(-1), Next(+1) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityQuestionsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Get unanswered questions
        questions = Utils.getUnansweredQuestions()
        questionsFragments = Utils.getUnansweredQuestionsFragments()

        // Assign delegate for Next button
        for (fragment in questionsFragments) {
            (fragment as QuestionDelegate).nextButtonDelegate = this
        }

        val pagerAdapter = QuestionsPagerAdapter(supportFragmentManager, questionsFragments)
        binding.viewPager.adapter = pagerAdapter

        binding.dotsTabLayout.setupWithViewPager(binding.viewPager, true)
        binding.dotsTabLayout.clearOnTabSelectedListeners()
        binding.dotsTabLayout.isClickable = false

        binding.btnBack.visibility = View.INVISIBLE

        // Button listeners
        binding.btnBack.setOnClickListener {
            val current = pagerAdapter.getItem(binding.viewPager.currentItem)
            (current as QuestionDelegate).saveSetting()
            changePage(Direction.Back)
        }

        binding.btnNext.setOnClickListener {
            val current = pagerAdapter.getItem(binding.viewPager.currentItem)
            (current as QuestionDelegate).saveSetting()
            changePage(Direction.Next)
        }

        binding.viewPager.setOnTouchListener { _, _ -> true }

        binding.viewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrollStateChanged(state: Int) {}
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
            override fun onPageSelected(position: Int) {
                (pagerAdapter.getItem(position) as QuestionDelegate).nextButtonDelegate = this@QuestionsActivity
            }
        })

        showInfoDialog()

        binding.dotsTabLayout.disableTouch()
    }

    private fun setBackArrowButton() {
        binding.btnBack.visibility = if (binding.viewPager.currentItem != 0) View.VISIBLE else View.INVISIBLE
    }

   /* private fun changePage(direction: Direction) {
        val pagerAdapter = binding.viewPager.adapter as QuestionsPagerAdapter
        val currentPage = binding.viewPager.currentItem
        val targetPage = currentPage + direction.value

        if (targetPage > 0) {
            val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
            var intent = Intent(this, Home::class.java)

            if (sensorStr == "PRO") {
               intent = if (SettingsManager.instance.get(Setting.StringType.SensorAddress).isBlank()) {
                   Intent(this, PairNewSensor::class.java).apply {
                        putExtra(PairNewSensor.EXTRA_COMING_FROM_QUESTIONS, true)
                   }
               } else {
                    Intent(this, Home::class.java)
                }
           }

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
            return
        }

        if (targetPage in 0 until pagerAdapter.count) {
            binding.viewPager.currentItem = targetPage
            (pagerAdapter.getItem(targetPage) as QuestionDelegate).setNextButton()
            setBackArrowButton()
        }

        if (targetPage >= pagerAdapter.count) {
            SettingsManager.instance.set(Setting.BooleanType.HasDoneLogin, true)
            SettingsManager.instance.set(Setting.BooleanType.HasDoneFirstConfiguration, true)

            setAnsweredQuestions()

            val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
            var intent = Intent(this, Home::class.java)

            if (sensorStr == "PRO") {
                intent = if (SettingsManager.instance.get(Setting.StringType.SensorAddress).isBlank()) {
                    Intent(this, PairNewSensor::class.java).apply {
                        putExtra(PairNewSensor.EXTRA_COMING_FROM_QUESTIONS, true)
                    }
                } else {
                    Intent(this, Home::class.java)
                }
            }

            val finishIntroIntent = Intent(IntroActivity.INTENT_FINISH_INTRO)
            sendBroadcast(finishIntroIntent)

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }*/


    private fun changePage(direction: Direction) {
        val pagerAdapter = binding.viewPager.adapter as QuestionsPagerAdapter
        val currentPage = binding.viewPager.currentItem
        val targetPage = currentPage + direction.value

        // Only move to previous/next question if within bounds
        if (targetPage in 0 until pagerAdapter.count) {
            binding.viewPager.currentItem = targetPage
            (pagerAdapter.getItem(targetPage) as QuestionDelegate).setNextButton()
            setBackArrowButton()
            return
        }

        // If all questions answered, handle navigation
        if (targetPage >= pagerAdapter.count) {
            SettingsManager.instance.set(Setting.BooleanType.HasDoneLogin, true)
            SettingsManager.instance.set(Setting.BooleanType.HasDoneFirstConfiguration, true)

            setAnsweredQuestions()

            val sensorStr = ProfileManager.instance.get(ProfileInfo.StringType.SensorType)
            val intent: Intent = when {
                sensorStr == "PRO" && SettingsManager.instance.get(Setting.StringType.SensorAddress).isBlank() ->
                    Intent(this, PairNewSensor::class.java).apply {
                        putExtra(PairNewSensor.EXTRA_COMING_FROM_QUESTIONS, true)
                    }

                sensorStr == "PRO" ->
                    Intent(this, Home::class.java)

               else -> Intent(this, ExercisesActivity::class.java)
            }

            // Tell IntroActivity to finish
            val finishIntroIntent = Intent(IntroActivity.INTENT_FINISH_INTRO)
            sendBroadcast(finishIntroIntent)

            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }


    override fun setNextButtonStatus(enabled: Boolean) {
        binding.btnNext.isEnabled = enabled
        binding.btnNext.alpha = if (enabled) 1f else 0.3f
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && event?.repeatCount == 0) {
            onBackPressed()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onBackPressed() {
        if (binding.viewPager.currentItem != 0) {
            changePage(Direction.Back)
        } else {
            super.onBackPressed()
        }
    }

    private fun setAnsweredQuestions() {
        for (question in questions) {
            SettingsManager.instance.set(question, true)
        }
    }

    private fun showInfoDialog() {
        val message = if (!SettingsManager.instance.get(Setting.BooleanType.HasDoneFirstConfiguration)) {
            getString(R.string.answer_questions_message)
        } else {
            getString(R.string.answer_more_questions_message)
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
