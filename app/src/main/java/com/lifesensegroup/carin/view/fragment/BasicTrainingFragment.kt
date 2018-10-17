package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.BasicVideoExercise
import kotlinx.android.synthetic.main.fragment_video_exercises.view.*

class BasicTrainingFragment : Fragment() {

    var videosList = ArrayList<BasicVideoExercise>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = LayoutInflater.from(context).inflate(R.layout.cell_basic_exercise_video, container, false)
        view.recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        return view
    }
}