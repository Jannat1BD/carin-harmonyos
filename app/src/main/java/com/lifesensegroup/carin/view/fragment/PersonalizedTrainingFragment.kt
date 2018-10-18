package com.lifesensegroup.carin.view.fragment

import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.widget.LinearLayoutManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.adapter.PersonalizedVideoExercisesAdapter
import com.lifesensegroup.carin.model.PersonalizedVideoExercise
import kotlinx.android.synthetic.main.fragment_video_exercises.view.*

class PersonalizedTrainingFragment : Fragment() {

    var videosList = ArrayList<PersonalizedVideoExercise>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = LayoutInflater.from(context).inflate(R.layout.fragment_video_exercises, container, false)

        view.recyclerView.layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
        context?.let { context ->
            view.recyclerView.adapter = PersonalizedVideoExercisesAdapter(context, videosList)
        }

        return view
    }
}