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
import com.lifesensegroup.carin.enumeration.Sentiment
import kotlinx.android.synthetic.main.fragment_quality_of_life.*
import kotlinx.android.synthetic.main.fragment_quality_of_life.view.*

class QualityOfLifeFragment : DialogFragment() {

    private data class SentimentComponent(val imgBtn: AppCompatImageButton, val sentiment: Sentiment)

    private lateinit var layoutView: View

    private var sentimentComponentsList = listOf<SentimentComponent>()
    private var sentimentScore = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        layoutView = inflater.inflate(R.layout.fragment_quality_of_life, container, false)

        createSentimentComponentsList()
        resetSentimentColours()
        setButtonsListeners()

        return layoutView
    }

    private fun setButtonsListeners() {
        layoutView.btnEnter.setOnClickListener {dismiss()}

        for (button in sentimentComponentsList.map { it.imgBtn }) {
            button.setOnClickListener {
                resetSentimentColours()
                (it as? AppCompatImageButton)?.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.lifesense_dark_purple))
                sentimentComponentsList.find { component ->
                    component.imgBtn == it
                }?.let { foundComponent ->
                    sentimentScore = foundComponent.sentiment.score
                    layoutView.tvSentimentLabel.text = foundComponent.sentiment.string
                    layoutView.tvSentimentLabelDescription.text = foundComponent.sentiment.description
                }


                Log.d("Score", sentimentScore.toString())
            }
        }
    }

    private fun createSentimentComponentsList() {
        sentimentComponentsList = listOf(
                SentimentComponent(layoutView.imgBtnVDis, Sentiment.VeryDissatisfied),
                SentimentComponent(layoutView.imgBtnDis, Sentiment.Dissatisfied),
                SentimentComponent(layoutView.imgBtnNeu, Sentiment.Neutral),
                SentimentComponent(layoutView.imgBtnSat, Sentiment.Satisfied),
                SentimentComponent(layoutView.imgBtnVSat, Sentiment.VerySatisfied)
                )
    }

    private fun resetSentimentColours(){
        for (button in sentimentComponentsList.map { it.imgBtn }){
            button.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.grey226))
        }
    }

}