package com.lifesensegroup.carin.adapter

import android.content.Context
import android.support.v7.app.AlertDialog
import android.support.v7.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.BasicVideoExercise
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.util.customized
import com.lifesensegroup.carin.view.VideoPlayer
import com.squareup.picasso.Picasso
import org.jetbrains.anko.startActivity
import kotlinx.android.synthetic.main.cell_basic_exercise_video.view.*

class BasicVideoExercisesAdapter(val context: Context, val videoExercises: ArrayList<BasicVideoExercise>) : RecyclerView.Adapter<BasicVideoExercisesAdapter.MyViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.cell_basic_exercise_video, parent, false)
        return MyViewHolder(view)
    }

    override fun getItemCount(): Int {
        return videoExercises.count()
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val video = videoExercises[position]
        holder.tvTitle.text = video.title
        holder.btnPlay.setOnClickListener {
            if (Utils.isConnectedToInternet()){
                context.startActivity<VideoPlayer>("uri" to video.link)
            } else {
                Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
            }
        }
        holder.btnInfo.setOnClickListener {
            AlertDialog.Builder(context)
                .setMessage(video.description)
                .setPositiveButton(R.string.got_it){ dialog, _ ->
                    dialog.dismiss()
                }.show()
                .customized()
        }
        Picasso.get().load(video.thumb).into(holder.imgThumb)
    }

    inner class MyViewHolder(view: View) : RecyclerView.ViewHolder(view){
        val tvTitle = view.tvTitle
        val imgThumb = view.imgThumb
        val btnPlay = view.btnPlay
        val btnInfo = view.btnInfo
    }
}