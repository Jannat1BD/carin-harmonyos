package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.appcompat.widget.AppCompatImageButton
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorVersion
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import kotlinx.android.synthetic.main.fragment_sensor_type_question.view.*

class SensorTypeQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private var sensorSelected = false
    private var sensorType: SensorVersion? = null
    // private lateinit var buttonsList: List<AppCompatImageButton>
    private lateinit var carinProButton: AppCompatImageButton   // Only one button for Carin Pro

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_sensor_type_question, container, false)

        // buttonsList = listOf(view.btnSensor_training, view.btnSensor_mini, view.btnSensor_pro)
        carinProButton = view.btnSensor_mini // Reference to the Carin Pro button

        //  view.btnSensor_mini.tag = SensorVersion.MINI.name
        // view.btnSensor_pro.tag = SensorVersion.PRO.name
        // view.btnSensor_training.tag = SensorVersion.TRAINING.name
        carinProButton.tag = SensorVersion.PRO.name

        ProfileManager.instance.get(ProfileInfo.StringType.SensorType).takeIf { it.isNotBlank() }?.let { sensorTypeString ->
            //   setButtonsImages(buttonsList.single { button ->
            //     button.tag == sensorTypeString
            //  })
            if (sensorTypeString == SensorVersion.PRO.name) {
                setButtonsImages(carinProButton)
                sensorSelected = true
            }
        }


        val buttonListener = View.OnClickListener {button ->
            sensorSelected = true
            setNextButton()
            sensorType = SensorVersion.valueOf(button.tag.toString())
            setButtonsImages(button as AppCompatImageButton)
        }

        //  for (button in buttonsList){ button.setOnClickListener(buttonListener) }
        carinProButton.setOnClickListener(buttonListener)

        setNextButton()

        return view
    }

    private fun setButtonsImages(selectedButton: AppCompatImageButton){
        //for (button in buttonsList){
        //  button.setImageResource(SensorVersion.valueOf(button.tag.toString()).defaultIconRes)
        //}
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
}
