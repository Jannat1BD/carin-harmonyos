package com.lifesensegroup.carin.view.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.DialogFragment
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.databinding.FragmentQualityOfLifeBinding
import com.lifesensegroup.carin.enumeration.Sentiment
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.SettingsManager
import java.util.*

class QualityOfLifeFragment(private val atTheStartOfTheProgram: Boolean) : DialogFragment() {

    private data class SentimentComponent(val imgBtn: AppCompatImageButton, val sentiment: Sentiment)

    private var _binding: FragmentQualityOfLifeBinding? = null
    private val binding get() = _binding!!

    private var sentimentComponentsList = listOf<SentimentComponent>()
    private var sentimentScore = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentQualityOfLifeBinding.inflate(inflater, container, false)

        dialog?.setCanceledOnTouchOutside(false)

        createSentimentComponentsList()
        resetSentimentColours()
        setButtonsListeners()

        binding.tvQuestion.text = if (atTheStartOfTheProgram) {
            getString(R.string.rate_condition_question_start)
        } else {
            getString(R.string.rate_condition_question_end)
        }

        binding.btnEnter.isEnabled = false
        binding.tvSentimentLabelDescription.text = ""

        return binding.root
    }

    private fun setButtonsListeners() {
        for (button in sentimentComponentsList.map { it.imgBtn }) {
            button.setOnClickListener {
                resetSentimentColours()
                sentimentComponentsList.find { component ->
                    component.imgBtn == it
                }?.let { foundComponent ->
                    sentimentScore = foundComponent.sentiment.score
                    binding.tvSentimentLabel.text = foundComponent.sentiment.getString()
                    binding.tvSentimentLabelDescription.text = foundComponent.sentiment.getDescription()
                    foundComponent.imgBtn.imageTintList = ColorStateList.valueOf(foundComponent.sentiment.getColour())
                }

                binding.btnEnter.isEnabled = sentimentScore != 0

                Log.d("Score", sentimentScore.toString())
            }
        }
        binding.btnEnter.setOnClickListener {
            saveAnswer()
            dismiss()
        }
    }

    private fun saveAnswer() {
        if (atTheStartOfTheProgram) {
            SettingsManager.instance.set(Setting.BooleanType.DidShowQualityOfLifeDialogStart, true)
        } else {
            SettingsManager.instance.set(Setting.BooleanType.DidShowQualityOfLifeDialogEnd, true)
        }
    }

    private fun createSentimentComponentsList() {
        sentimentComponentsList = listOf(
            SentimentComponent(binding.imgBtnVDis, Sentiment.VeryDissatisfied),
            SentimentComponent(binding.imgBtnDis, Sentiment.Dissatisfied),
            SentimentComponent(binding.imgBtnNeu, Sentiment.Neutral),
            SentimentComponent(binding.imgBtnSat, Sentiment.Satisfied),
            SentimentComponent(binding.imgBtnVSat, Sentiment.VerySatisfied)
        )
    }

    private fun resetSentimentColours() {
        for (button in sentimentComponentsList.map { it.imgBtn }) {
            button.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.grey226))
        }
    }

    override fun setCancelable(cancelable: Boolean) {
        super.setCancelable(false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
