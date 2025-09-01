package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.databinding.FragmentSensorTypeQuestionBinding
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorVersion
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate

class SensorTypeQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private var sensorSelected = false
    private var sensorType: SensorVersion? = null
    private lateinit var buttonsList: List<AppCompatImageButton>

    private var _binding: FragmentSensorTypeQuestionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSensorTypeQuestionBinding.inflate(inflater, container, false)

        buttonsList = listOf(binding.btnSensorTraining, binding.btnSensorMini, binding.btnSensorPro)

        binding.btnSensorMini.tag = SensorVersion.MINI.name
        binding.btnSensorPro.tag = SensorVersion.PRO.name
        binding.btnSensorTraining.tag = SensorVersion.TRAINING.name

        ProfileManager.instance.get(ProfileInfo.StringType.SensorType).takeIf { it.isNotBlank() }?.let { sensorTypeString ->
            setButtonsImages(buttonsList.single { button ->
                button.tag == sensorTypeString
            })
            sensorSelected = true
        }

        val buttonListener = View.OnClickListener { button ->
            sensorSelected = true
            setNextButton()
            sensorType = SensorVersion.valueOf(button.tag.toString())
            setButtonsImages(button as AppCompatImageButton)
        }

        for (button in buttonsList) {
            button.setOnClickListener(buttonListener)
        }

        setNextButton()

        return binding.root
    }

    private fun setButtonsImages(selectedButton: AppCompatImageButton) {
        for (button in buttonsList) {
            button.setImageResource(SensorVersion.valueOf(button.tag.toString()).defaultIconRes)
        }
        selectedButton.setImageResource(SensorVersion.valueOf(selectedButton.tag.toString()).filledIconRes)
    }

    override fun saveSetting() {
        sensorType?.let {
            ProfileManager.instance.set(ProfileInfo.StringType.SensorType, it.name)
        }
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(sensorSelected)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
