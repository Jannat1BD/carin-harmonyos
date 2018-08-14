package com.lifesensegroup.carin.view.fragment

import android.graphics.Color
import android.os.Bundle
import android.support.v4.app.Fragment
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

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question3, container, false)

        answersViews = arrayOf(view.layoutSleeping, view.layoutSneezing, view.layoutExercising, view.layoutStayingStill)

        initLeakDuring()
        setButtonsAction(view)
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

    private fun setButtonsAction(view: View){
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

        view.btnSleeping.setOnClickListener(onChoicePressedListener)
        view.btnSneezing.setOnClickListener(onChoicePressedListener)
        view.btnExercising.setOnClickListener(onChoicePressedListener)
        view.btnStayingStill.setOnClickListener(onChoicePressedListener)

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
        ProfileManager.instance.set(ProfileManager.UrineLossPeriod(leakDuring).toString(), ProfileManager.InfoType.UrineLossPeriod)

        val fibers = ProfileManager.instance.calculateFibersType(leakDuring)
        if (fibers.slow && fibers.fast){
            ProfileManager.instance.set(ProfileManager.TargetFibersValues.Both.name, ProfileManager.InfoType.TargetFibers)
        } else {
            if (fibers.slow){
                ProfileManager.instance.set(ProfileManager.TargetFibersValues.Slow.name, ProfileManager.InfoType.TargetFibers)
            } else {
                ProfileManager.instance.set(ProfileManager.TargetFibersValues.Fast.name, ProfileManager.InfoType.TargetFibers)
            }
        }
    }
}