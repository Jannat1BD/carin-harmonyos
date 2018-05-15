package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.AppCompatButton
import android.support.v7.widget.AppCompatImageView
import android.support.v7.widget.AppCompatTextView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.manager.ProfileManager

class Question3 : Fragment() {

    private lateinit var leakDuring : HashMap<ProfileManager.LeakDuring, Boolean>

    private lateinit var imgSleeping: AppCompatImageView
    private lateinit var imgSneezing: AppCompatImageView
    private lateinit var imgExercising: AppCompatImageView
    private lateinit var imgStayingStill: AppCompatImageView

    private lateinit var tvSleeping: AppCompatTextView
    private lateinit var tvSneezing: AppCompatTextView
    private lateinit var tvExercising: AppCompatTextView
    private lateinit var tvStayingStill: AppCompatTextView

    private lateinit var btnSleeping: AppCompatButton
    private lateinit var btnSneezing: AppCompatButton
    private lateinit var btnExercising: AppCompatButton
    private lateinit var btnStayingStill: AppCompatButton

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        val view = inflater.inflate(R.layout.fragment_question3, container, false)

        initLeakDuring()
        initUIElements(view)
        setButtonsBehaviours()

        return view
    }

    private fun initLeakDuring(){
        leakDuring[(ProfileManager.LeakDuring.Sleeping)] = false
        leakDuring[(ProfileManager.LeakDuring.Sneezing)] = false
        leakDuring[(ProfileManager.LeakDuring.Exercising)] = false
        leakDuring[(ProfileManager.LeakDuring.StayingStill)] = false
    }

    private fun initUIElements(view: View){
        imgSleeping = view.findViewById(R.id.imgSleeping)
        imgSneezing = view.findViewById(R.id.imgSneezing)
        imgExercising = view.findViewById(R.id.imgExercising)
        imgStayingStill = view.findViewById(R.id.imgStayingStill)

        tvSleeping = view.findViewById(R.id.tvSleeping)
        tvSneezing = view.findViewById(R.id.tvSneezing)
        tvExercising = view.findViewById(R.id.tvExercising)
        tvStayingStill = view.findViewById(R.id.tvStayingStill)

        btnSleeping = view.findViewById(R.id.btnSleeping)
        btnSneezing = view.findViewById(R.id.btnSneezing)
        btnExercising = view.findViewById(R.id.btnExercising)
        btnStayingStill = view.findViewById(R.id.btnStayingStill)
    }

    private fun setButtonsBehaviours(){
        btnSleeping.setOnClickListener {
            leakDuring[ProfileManager.LeakDuring.Sleeping] = !leakDuring[ProfileManager.LeakDuring.Sleeping]!!
        }
        btnSneezing.setOnClickListener {
            leakDuring[ProfileManager.LeakDuring.Sneezing] = !leakDuring[ProfileManager.LeakDuring.Sneezing]!!
        }
        btnExercising.setOnClickListener {
            leakDuring[ProfileManager.LeakDuring.Exercising] = !leakDuring[ProfileManager.LeakDuring.Exercising]!!
        }
        btnStayingStill.setOnClickListener {
            leakDuring[ProfileManager.LeakDuring.StayingStill] = !leakDuring[ProfileManager.LeakDuring.StayingStill]!!
        }
    }

    private fun setColorForButtonsPressed(image: AppCompatImageView, text: AppCompatTextView){

    }
}