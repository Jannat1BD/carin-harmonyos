package com.lifesensegroup.carin.view.fragment

import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageButton
import androidx.fragment.app.DialogFragment
import com.lifesensegroup.carin.R
import kotlinx.android.synthetic.main.fragment_quality_of_life.view.*

class QualityofLifeFragment : DialogFragment() {

    private var sentimentImageButtons = listOf<AppCompatImageButton>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.fragment_quality_of_life, container, false)

        createSentimentImageViewList(view)
        resetSentimentColours()

        return view
    }

    private fun createSentimentImageViewList(view: View) {
        sentimentImageButtons = listOf(
                view.imgBtnVDis,
                view.imgBtnDis,
                view.imgBtnNeu,
                view.imgBtnSat,
                view.imgBtnVSat
        )
    }

    private fun resetSentimentColours(){
        for (button in sentimentImageButtons){
            button.imageTintList = ColorStateList.valueOf(resources.getColor(R.color.grey))
        }
    }

}