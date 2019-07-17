package com.lifesensegroup.carin.view.fragment

import android.content.DialogInterface
import android.content.res.ColorStateList
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.DialogFragment
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.enumeration.DBEntryType
import com.lifesensegroup.carin.enumeration.Sentiment
import com.lifesensegroup.carin.enumeration.Setting
import com.lifesensegroup.carin.manager.DBManager
import com.lifesensegroup.carin.manager.SettingsManager
import kotlinx.android.synthetic.main.fragment_quality_of_life.view.*
import java.util.*

class QualityOfLifeFragment(private val atTheStartOfTheProgram: Boolean) : DialogFragment() {

    private data class SentimentComponent(val imgBtn: AppCompatImageButton, val sentiment: Sentiment)

    private lateinit var layoutView: View
    private lateinit var sentimentDate: Date

    private var sentimentComponentsList = listOf<SentimentComponent>()
    private var sentimentScore = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        layoutView = inflater.inflate(R.layout.fragment_quality_of_life, container, false)

        dialog.setCanceledOnTouchOutside(false)

        createSentimentComponentsList()
        resetSentimentColours()
        setButtonsListeners()

        layoutView.tvQuestion.text = if(atTheStartOfTheProgram){
            resources.getString(R.string.rate_condition_question_start)
        } else {
            resources.getString(R.string.rate_condition_question_end)
        }

        layoutView.btnEnter.isEnabled = false

        return layoutView
    }

    private fun setButtonsListeners() {
        for (button in sentimentComponentsList.map { it.imgBtn }) {
            button.setOnClickListener {
                resetSentimentColours()
                //(it as? AppCompatImageButton)?.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.lifesense_dark_purple))
                sentimentComponentsList.find { component ->
                    component.imgBtn == it
                }?.let { foundComponent ->
                    sentimentScore = foundComponent.sentiment.score
                    layoutView.tvSentimentLabel.text = foundComponent.sentiment.getString()
                    layoutView.tvSentimentLabelDescription.text = foundComponent.sentiment.getDescription()
                    foundComponent.imgBtn.imageTintList = ColorStateList.valueOf(foundComponent.sentiment.getColour())
                }

                layoutView.btnEnter.isEnabled = sentimentScore != 0

                Log.d("Score", sentimentScore.toString())
            }
        }
        layoutView.btnEnter.setOnClickListener {
            //DBManager.instance.createDBEntry(DBEntryType.Sentiment, sentimentScore, Date(), Sentiment.from(sentimentScore)?.string ?: "")
            dismiss()
        }
    }

    override fun onDismiss(dialog: DialogInterface?) {
        super.onDismiss(dialog)

        if (atTheStartOfTheProgram) {
            SettingsManager.instance.set(Setting.BooleanType.DidShowQualityOfLifeDialogStart, true)
            DBManager.instance.createDBEntry(DBEntryType.SentimentStart, sentimentScore, Date(), Sentiment.from(sentimentScore)?.getString() ?: "")
        } else {
            SettingsManager.instance.set(Setting.BooleanType.DidShowQualityOfLifeDialogEnd, true)
            DBManager.instance.createDBEntry(DBEntryType.SentimentEnd, sentimentScore, Date(), Sentiment.from(sentimentScore)?.getString() ?: "")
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

    override fun setCancelable(cancelable: Boolean) {
        super.setCancelable(false)
    }

}