package com.lifesensegroup.carin.view

import android.app.Fragment
import android.content.Intent
import android.support.v4.view.ViewPager
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.design.widget.TabLayout
import android.support.v7.widget.AppCompatImageButton
import android.util.Log
import android.view.MotionEvent
import android.view.View

import com.lifesensegroup.carin.R

import com.lifesensegroup.carin.adapter.QuestionsPagerAdapter
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.view.fragment.Question1
import com.lifesensegroup.carin.view.fragment.Question2
import com.lifesensegroup.carin.view.fragment.Question3

interface QuestionDelegate {
    var nextButtonDelegate: NextButtonDelegate?
    fun setNextButton()
    fun saveSetting()
}

interface NextButtonDelegate {
    fun setNextButtonStatus(enabled: Boolean)
}

class QuestionsActivity : AppCompatActivity(), NextButtonDelegate {

    private lateinit var viewPager: ViewPager
    private lateinit var dotsTabLayout: TabLayout
    private lateinit var btnBack: AppCompatImageButton
    private lateinit var btnNext: AppCompatImageButton

    enum class Direction(val value: Int) {
        Back(-1), Next(+1)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_questions)

        viewPager = findViewById(R.id.viewPager)
        dotsTabLayout = findViewById(R.id.dotsTabLayout)
        btnBack = findViewById(R.id.btnBack)
        btnNext = findViewById(R.id.btnNext)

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
            override fun onPageScrollStateChanged(state: Int) {

            }

            override fun onPageScrolled(position: Int, positionOffset: Float, positionOffsetPixels: Int) {

            }

            override fun onPageSelected(position: Int) {
                Log.d("Page", position.toString())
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
            SettingsManager.getInstance().isFirstUse = false
            SettingsManager.getInstance().hasDoneFirstConfiguration(true)
            val i = Intent(this, ConnectNewSensor::class.java)
            i.putExtra("COMING_FROM_INTRO", true)
            //i.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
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
}
