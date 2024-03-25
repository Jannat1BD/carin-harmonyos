package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.SensorVersion
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate

class SensorTypeQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private var sensorSelected = false
    private var sensorType: SensorVersion? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
       // val view = inflater.inflate(R.layout.fragment_sensor_type_question, container, false)

        // Your other initialization code here...

        setNextButton()
return null
      //  return view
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
