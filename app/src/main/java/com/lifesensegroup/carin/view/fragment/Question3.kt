package com.lifesensegroup.carin.view.fragment

import android.graphics.Color
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.AppCompatButton
import android.support.v7.widget.AppCompatImageView
import android.support.v7.widget.AppCompatTextView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_question3.view.*

class Question3 : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    var choiceMade = false

    private lateinit var leakDuring : HashMap<ProfileManager.LeakDuring, Boolean>

    private lateinit var answersViews : Array<View>

    private lateinit var imgSleeping: AppCompatImageView
    private lateinit var imgSneezing: AppCompatImageView
    private lateinit var imgExercising: AppCompatImageView
    private lateinit var imgStayingStill: AppCompatImageView

    private lateinit var tvSleeping: AppCompatTextView
    private lateinit var tvSneezing: AppCompatTextView
    private lateinit var tvExercising: AppCompatTextView
    private lateinit var tvStayingStill: AppCompatTextView

    private lateinit var btnSleeping: AppCompatButton
    private lateinit var btnSneezing: AppCompatButton
    private lateinit var btnExercising: AppCompatButton
    private lateinit var btnStayingStill: AppCompatButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question3, container, false)

        answersViews = arrayOf(view.layoutSleeping, view.layoutSneezing, view.layoutExercising, view.layoutStayingStill)

        initLeakDuring()
        initUIElements(view)
        setButtonsAction()

        setNextButton()

        return view
    }

    private fun initLeakDuring(){
        leakDuring = HashMap()
        leakDuring[(ProfileManager.LeakDuring.Sleeping)] = false
        leakDuring[(ProfileManager.LeakDuring.Sneezing)] = false
        leakDuring[(ProfileManager.LeakDuring.Exercising)] = false
        leakDuring[(ProfileManager.LeakDuring.StayingStill)] = false
    }

    private fun initUIElements(view: View){
        imgSleeping = view.findViewById(R.id.imgSleeping)
        imgSneezing = view.findViewById(R.id.imgSneezing)
        imgExercising = view.findViewById(R.id.imgExercising)
        imgStayingStill = view.findViewById(R.id.imgStayingStill)

        tvSleeping = view.findViewById(R.id.tvSleeping)
        tvSneezing = view.findViewById(R.id.tvSneezing)
        tvExercising = view.findViewById(R.id.tvExercising)
        tvStayingStill = view.findViewById(R.id.tvStayingStill)

        btnSleeping = view.findViewById(R.id.btnSleeping)
        btnSneezing = view.findViewById(R.id.btnSneezing)
        btnExercising = view.findViewById(R.id.btnExercising)
        btnStayingStill = view.findViewById(R.id.btnStayingStill)
    }

    private fun setButtonsAction(){
        val onChoicePressedListener = View.OnClickListener{
            (it.tag as String?)?.let {
                try {
                    val tag = it.toInt()
                    val newStatus = !leakDuring[ProfileManager.LeakDuring.values()[tag]]!!
                    leakDuring[ProfileManager.LeakDuring.values()[tag]] = newStatus
                    checkIfChoiceMade()
                    setStatusColor(tag, newStatus)
                    setNextButton()
                } catch (e: NumberFormatException){
                    e.printStackTrace()
                }

            }
        }

        btnSleeping.setOnClickListener(onChoicePressedListener)
        btnSneezing.setOnClickListener(onChoicePressedListener)
        btnExercising.setOnClickListener(onChoicePressedListener)
        btnStayingStill.setOnClickListener(onChoicePressedListener)
    }

    private fun setStatusColor(tag: Int, status: Boolean){
        val newColor = if (status) resources.getColor(R.color.lifesense_light_purple_alpha0_3) else Color.TRANSPARENT
        answersViews[tag].setBackgroundColor(newColor)
    }

    private fun checkIfChoiceMade(){
        for (item in leakDuring){
            if (item.value){
                choiceMade = true
                return
            }
            choiceMade = false
        }
    }

    override fun setNextButton() {
        nextButtonDelegate?.let{
            it.setNextButtonStatus(choiceMade)
        }
    }

    override fun saveSetting() {

    }
}