package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.AppCompatImageButton
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorType
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_sensor_type_question.view.*

class SensorTypeQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private var sensorSelected = false
    private var sensorType: SensorType? = null
    private lateinit var buttonsList: List<AppCompatImageButton>

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_sensor_type_question, container, false)

        buttonsList = listOf(view.btnSensor_2_0, view.btnSensor_2_1)

        view.btnSensor_2_0.tag = SensorType.V2_0.name
        view.btnSensor_2_1.tag = SensorType.V2_1.name

        ProfileManager.instance.get(ProfileInfo.StringType.SensorType).takeIf { it.isNotBlank() }?.let { sensorTypeString ->
            setButtonsImages(buttonsList.single { button ->
                button.tag == sensorTypeString
            })
            sensorSelected = true
        }

        val buttonListener = View.OnClickListener {button ->
            sensorSelected = true
            setNextButton()
            sensorType = SensorType.valueOf(button.tag.toString())
            setButtonsImages(button as AppCompatImageButton)
        }

        for (button in buttonsList){ button.setOnClickListener(buttonListener) }

        setNextButton()

        return view
    }

    private fun setButtonsImages(selectedButton: AppCompatImageButton){
        for (button in buttonsList){
            button.setImageResource(SensorType.valueOf(button.tag.toString()).defaultIconRes)
        }
        selectedButton.setImageResource(SensorType.valueOf(selectedButton.tag.toString()).filledIconRes)
    }

    override fun saveSetting() {
        sensorType?.let {
            ProfileManager.instance.set(ProfileInfo.StringType.SensorType, it.name)
        }
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(sensorSelected)
    }
}
