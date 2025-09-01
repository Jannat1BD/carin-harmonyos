package com.lifesensegroup.carin.view.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.FragmentLeakPeriodQuestionBinding
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.LeakDuring
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate

class LeakPeriodQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private var choiceMade = false
    private lateinit var leakDuring: HashMap<LeakDuring, Boolean>
    private lateinit var answersViews: Array<View>

    private var _binding: FragmentLeakPeriodQuestionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLeakPeriodQuestionBinding.inflate(inflater, container, false)

        answersViews = arrayOf(binding.layoutSleeping, binding.layoutSneezing, binding.layoutExercising, binding.layoutStayingStill)
        setTags()
        setLeakDuring()
        setButtonsAction()
        setNextButton()

        return binding.root
    }

    private fun setTags() {
        with(binding) {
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

    private fun setLeakDuring() {
        ProfileManager.instance.get(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod)?.let {
            leakDuring = it
            setImagesColors()
        } ?: run {
            leakDuring = hashMapOf(
                LeakDuring.Sleeping to false,
                LeakDuring.Sneezing to false,
                LeakDuring.Exercising to false,
                LeakDuring.StayingStill to false
            )
        }
        checkIfChoiceMade()
    }

    private fun setImagesColors() {
        for (item in leakDuring) {
            setStatusColorFor(item.key.action, item.value)
        }
    }

    private fun setButtonsAction() {
        val onChoicePressedListener = View.OnClickListener { button ->
            button.tag?.let { tag ->
                (tag as? String?)?.let { tagString ->
                    leakDuring[LeakDuring.values().single { it.action == tagString }]?.let { currentStatus ->
                        leakDuring[LeakDuring.values().single { it.action == tagString }] = !currentStatus
                    }
                }
            }
            setImagesColors()
            checkIfChoiceMade()
            setNextButton()
        }

        with(binding) {
            btnSleeping.setOnClickListener(onChoicePressedListener)
            btnSneezing.setOnClickListener(onChoicePressedListener)
            btnExercising.setOnClickListener(onChoicePressedListener)
            btnStayingStill.setOnClickListener(onChoicePressedListener)
        }
    }

    private fun setStatusColorFor(tag: String, status: Boolean) {
        val newColor = if (status) resources.getColor(R.color.lifesense_light_purple_alpha0_3) else Color.TRANSPARENT
        answersViews.single { it.tag == tag }.setBackgroundColor(newColor)
    }

    private fun checkIfChoiceMade() {
        choiceMade = leakDuring.values.any { it }
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(choiceMade)
    }

    override fun saveSetting() {
        ProfileManager.instance.set(ProfileInfo.HashMapStringBooleanType.UrineLossPeriod, leakDuring)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
