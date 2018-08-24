package com.lifesensegroup.carin.view.fragment

import android.graphics.Color
import android.os.Bundle
import android.support.v4.app.Fragment
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
<<<<<<< HEAD:app/src/main/java/com/lifesensegroup/carin/view/fragment/Question3.kt
=======
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.LeakDuring
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465:app/src/main/java/com/lifesensegroup/carin/view/fragment/LeakPeriodQuestionFragment.kt
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_question3.view.*

class Question3 : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    var choiceMade = false

    private lateinit var leakDuring : HashMap<LeakDuring, Boolean>
    private lateinit var answersViews : Array<View>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question3, container, false)

        answersViews = arrayOf(view.layoutSleeping, view.layoutSneezing, view.layoutExercising, view.layoutStayingStill)
        setTags(view)

        setLeakDuring()
        setButtonsAction(view)
        setNextButton()

        return view
    }

    private fun setTags(view: View){
        with(view){
            btnSleeping.tag = LeakDuring.Sleeping.action
            btnSneezing.tag = LeakDuring.Sneezing.action
            btnExercising.tag = LeakDuring.Exercising.action
            btnStayingStill.tag = LeakDuring.StayingStill.action
            layoutSleeping.tag = LeakDuring.Sleeping.action
            layoutSneezing.tag = LeakDuring.Sneezing.action
            layoutExercising.tag = LeakDuring.Exercising.action
            layoutStayingStill.tag = LeakDuring.StayingStill.action
        }
    }

    private fun setLeakDuring(){
        ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
            leakDuring = it
            setImagesColors()
        } ?: run {
            leakDuring = hashMapOf(
                LeakDuring.Sleeping to false,
                LeakDuring.Sneezing to false,
                LeakDuring.Exercising to false,
                LeakDuring.StayingStill to false
        )}
        checkIfChoiceMade()
    }

    private fun setImagesColors(){
        for (item in leakDuring){
            setStatusColorFor(item.key.action, item.value)
        }
    }

    private fun setButtonsAction(view: View){
        val onChoicePressedListener = View.OnClickListener{button ->
            button.tag?.let { tag ->
                (tag as? String?)?.let {tagString ->
                    leakDuring[LeakDuring.values().single { it.action == tagString }]?.let { currentStatus ->
                        leakDuring[LeakDuring.values().single { it.action == tagString }] = !currentStatus
                    }
                }
            }
            setImagesColors()
            checkIfChoiceMade()
            setNextButton()
        }

        with(view){
            btnSleeping.setOnClickListener(onChoicePressedListener)
            btnSneezing.setOnClickListener(onChoicePressedListener)
            btnExercising.setOnClickListener(onChoicePressedListener)
            btnStayingStill.setOnClickListener(onChoicePressedListener)
        }
    }

    private fun setStatusColorFor(tag: String, status: Boolean){
        val newColor = if (status) resources.getColor(R.color.lifesense_light_purple_alpha0_3) else Color.TRANSPARENT
        answersViews.single {
            it.tag == tag
        }.setBackgroundColor(newColor)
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
<<<<<<< HEAD:app/src/main/java/com/lifesensegroup/carin/view/fragment/Question3.kt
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
=======
        ProfileManager.instance.set(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod, leakDuring)
>>>>>>> 6aa85bebee2eda9fe401e6851a7857d54b620465:app/src/main/java/com/lifesensegroup/carin/view/fragment/LeakPeriodQuestionFragment.kt
    }
}