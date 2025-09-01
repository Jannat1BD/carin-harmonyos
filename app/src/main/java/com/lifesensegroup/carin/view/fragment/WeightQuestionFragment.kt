package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.FragmentWeightQuestionBinding
import com.lifesensegroup.carin.enumeration.ProfileInfo
import com.lifesensegroup.carin.enumeration.WeightUnit
import com.lifesensegroup.carin.manager.ProfileManager
import com.lifesensegroup.carin.model.Appl
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.NextButtonDelegate
import com.lifesensegroup.carin.view.QuestionDelegate
import net.yslibrary.android.keyboardvisibilityevent.KeyboardVisibilityEvent

class WeightQuestionFragment : Fragment(), QuestionDelegate {

    override var nextButtonDelegate: NextButtonDelegate? = null

    private var weightFieldFilled = false

    private var _binding: FragmentWeightQuestionBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWeightQuestionBinding.inflate(inflater, container, false)

        val txtWeight = binding.txtWeight
        val spinnerWeightUnit = binding.spinnerWeightUnit

        // Restore saved weight
        ProfileManager.instance.get(ProfileInfo.IntType.Weight).takeIf { it != 0 }?.let { weight ->
            txtWeight.setText(weight.toString())
            weightFieldFilled = true
        }

        // Watch input changes
        txtWeight.addTextChangedListener(object : TextWatcher {
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun afterTextChanged(s: Editable) {
                if (s.toString() == "0") {
                    s.delete(0, 1)
                }
                weightFieldFilled = s.isNotEmpty()
                setNextButton()
            }
        })

        // Hide keyboard when losing focus
        txtWeight.onFocusChangeListener = View.OnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                Utils.hideKeyboard(v)
            }
        }

        // Hide keyboard when closed
        KeyboardVisibilityEvent.setEventListener(requireActivity()) { isOpen ->
            if (!isOpen) {
                txtWeight.clearFocus()
            }
        }

        setNextButton()

        // Setup spinner adapter
        val arrayAdapter = ArrayAdapter.createFromResource(
            Appl.context(),
            R.array.weight_units,
            android.R.layout.simple_spinner_item
        )
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerWeightUnit.adapter = arrayAdapter

        return binding.root
    }

    override fun saveSetting() {
        var weight = binding.txtWeight.text.toString().toIntOrNull() ?: 0

        if (binding.spinnerWeightUnit.selectedItemPosition != WeightUnit.Kg.ordinal) {
            WeightUnit.from(binding.spinnerWeightUnit.selectedItemPosition)?.let { weightUnit ->
                weight = Utils.convert(weight, weightUnit, WeightUnit.Kg)
            }
        }

        ProfileManager.instance.set(ProfileInfo.IntType.Weight, weight)
    }

    override fun setNextButton() {
        nextButtonDelegate?.setNextButtonStatus(weightFieldFilled)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
