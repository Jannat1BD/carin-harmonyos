package com.carin.carintrainer.challenges

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
//import com.carin.carintrainer.R
//import com.carin.carintrainer.videoplayer.VideoPlayer

class ExercisesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    //private lateinit var exercisesAdapter: ExercisesAdapter
   // private lateinit var viewModel: ExercisesViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
       // setContentView(R.layout.activity_exercises)

     //   recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)

        //exercisesAdapter = ExercisesAdapter { exercise ->
         //   startChallenge(exercise.videoUrl)
      //  }
       // recyclerView.adapter = exercisesAdapter

     //   viewModel = ViewModelProvider(this).get(ExercisesViewModel::class.java)
      //  viewModel.exercises.observe(this, Observer { exercises ->
         //   exercisesAdapter.submitList(exercises)

    }

    private fun startChallenge(link: String) {
     //   val intent = Intent(this, VideoPlayer::class.java).apply {
          //  putExtra("uri", link)
           // putExtra("exercise", true)
           // putExtra("code", "1234")
          //  putExtra("title", "Carin Challenge")
      //  }
        startActivity(intent)
    }
}
