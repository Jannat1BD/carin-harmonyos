package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import android.text.Editable
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.WeightUnit
import com.lifesensegroup.carin.model.App
import kotlinx.android.synthetic.main.fragment_weight_question.view.*
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent


class WeightQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private lateinit var spinnerWeightUnit: Spinner
    private lateinit var txtWeight: EditText
    private var weightFieldFilled = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_weight_question, container, false)

        txtWeight = view.txtWeight
        spinnerWeightUnit = view.spinnerWeightUnit

        ProfileManager.instance.get(ProfileInfo.IntType.Weight).takeIf { it != 0 }?.let { weight ->
            txtWeight.setText(weight.toString())
            weightFieldFilled = true
        }

        txtWeight.addTextChangedListener(
                object : TextWatcher {
                    override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}
                    override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
                    override fun afterTextChanged(s: Editable) {
                        if (s.toString() == "0") {
                            s.delete(0, 1)
                        }
                        weightFieldFilled = s.isNotEmpty()
                        setNextButton()
                    }
                }
        )

        txtWeight.onFocusChangeListener = View.OnFocusChangeListener{ v, hasFocus ->
            if (!hasFocus){
                Utils.hideKeyboard(v)
            }
        }

        KeyboardVisibilityEvent.setEventListener(this.activity) { isOpen ->
            if (!isOpen) {
                txtWeight.clearFocus()
            }
        }

        setNextButton()

        val arrayAdapter = ArrayAdapter.createFromResource(App.context(),
                R.array.weight_units, android.R.layout.simple_spinner_item)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerWeightUnit.adapter = arrayAdapter

        return view
    }

    override fun saveSetting() {
        var weight = 0
        if (txtWeight.text.toString() != ""){
            weight = txtWeight.text.toString().toInt()
        }

        if(spinnerWeightUnit.selectedItemPosition != WeightUnit.Kg.ordinal){
            WeightUnit.values().find { it.ordinal == spinnerWeightUnit.selectedItemPosition }?.let { weightUnit ->
                weight = Utils.convert(weight, weightUnit, WeightUnit.Kg)
            }
        }

        ProfileManager.instance.set(ProfileInfo.IntType.Weight, weight)
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(weightFieldFilled)
    }
}