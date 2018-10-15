package com.lifesensegroup.carin.view

import android.content.Intent
import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View

import com.lifesensegroup.carin.R

import com.lifesensegroup.carin.adapter.QuestionsPagerAdapter
import com.lifesensegroup.carin.manager.SettingsManager
<<<<<<< HEAD
import com.lifesensegroup.carin.util.Setting
import com.lifesensegroup.carin.view.fragment.Question1
import com.lifesensegroup.carin.view.fragment.Question2
import com.lifesensegroup.carin.view.fragment.Question3
=======
import com.lifesensegroup.carin.enumeration.Question
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
>>>>>>> master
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

    enum class Direction(val value: Int) {
        Back(-1), Next(+1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)

        val question1 = Question1()
        question1.nextButtonDelegate = this@QuestionsActivity
        val question2 = Question2()
        question2.nextButtonDelegate = this@QuestionsActivity
        val question3 = Question3()
        question3.nextButtonDelegate = this@QuestionsActivity

        val questionsArray = arrayListOf(question1, question2, question3)

        val questionsPagerAdapter = QuestionsPagerAdapter(supportFragmentManager, questionsArray)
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

        viewPager.setOnTouchListener(object: View.OnTouchListener {
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                return true
            }
        })

        viewPager.addOnPageChangeListener(object: ViewPager.OnPageChangeListener {
<<<<<<< HEAD

            override fun onPageScrollStateChanged(state: Int) {}
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
=======
<<<<<<< HEAD
            override fun onPageScrollStateChanged(state: Int) {

            }

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

            }

=======
            override fun onPageScrollStateChanged(state: Int) {}
            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {}
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
            override fun onPageSelected(position: Int) {
                (questionsPagerAdapter.getItem(position) as QuestionDelegate).nextButtonDelegate = this@QuestionsActivity
            }
        })
    }

    private fun setBackArrowButton(){
        btnBack.visibility = if (viewPager.currentItem != 0) View.VISIBLE else View.INVISIBLE
    }

    private fun changePage(direction: Direction){
        val currentPage = viewPager.currentItem
        val targetPage = currentPage + direction.value
        if (targetPage >= 0 && targetPage < viewPager.adapter!!.count) {
            viewPager.currentItem = targetPage
            ((viewPager.adapter as QuestionsPagerAdapter).getItem(targetPage) as QuestionDelegate).setNextButton()
            setBackArrowButton()
        }
        if (targetPage >= viewPager.adapter!!.count){
            SettingsManager.instance.set(Setting.BooleanType.IsFirstUse, false)
            SettingsManager.instance.set(Setting.BooleanType.HasDoneFirstConfiguration, true)
<<<<<<< HEAD

=======
<<<<<<< HEAD
            val i = Intent(this, ConnectNewSensor::class.java)
            i.putExtra("COMING_FROM_INTRO", true)
            //i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
=======
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d

            Utils.FilesLocalization.setLocalizedTutorials()

            setAnsweredQuestions()

            val i: Intent
            if (SettingsManager.instance.get(Setting.StringType.SensorAddress).isBlank()) {
                i = Intent(this, ConnectNewSensor::class.java)
                i.putExtra("COMING_FROM_INTRO", true)
            } else {
                i = Intent(this, Home::class.java)
            }

            /// I tell IntroActivity to kill herself, so if I press the soft back key I will put the app in background instead of going back to the Intro
            val finishIntroIntent = Intent("finish_intro_activity")
            sendBroadcast(finishIntroIntent)
            ///
<<<<<<< HEAD
=======
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            i.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
            finish()
            startActivity(i)
        }
    }

    override fun setNextButtonStatus(enabled: Boolean) {
        btnNext.isEnabled = enabled
        btnNext.alpha = if (enabled) 1f else 0.3f
    }
<<<<<<< HEAD

=======
<<<<<<< HEAD
=======
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && event?.repeatCount == 0){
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

    private fun setAnsweredQuestions(){
        for (questionAnswered in questions){
            SettingsManager.instance.set(questionAnswered, true)
        }
    }

    private fun showInfoDialog(){
        val message = if (!SettingsManager.instance.get(Setting.BooleanType.HasDoneFirstConfiguration)) {
            resources.getString(R.string.answer_questions_message)
        } else {
            resources.getString(R.string.answer_more_questions_message)
        }

        val alert = AlertDialog.Builder(this)
                .setMessage(message)
                .setPositiveButton(R.string.got_it, ({ dialog, _ ->
                    dialog?.dismiss()
                }))
                .show()

        alert.customized()
    }
<<<<<<< HEAD
=======
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465
>>>>>>> b84cb22786f6030e7d1c799f981c4af44f88789d
}
