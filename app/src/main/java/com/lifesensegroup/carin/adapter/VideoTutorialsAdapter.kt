/*package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.res.ColorStateList
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatTextView
import com.google.android.material.button.MaterialButton
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.VideoTutorial
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.VideoPlayer
import kotlinx.android.synthetic.main.cell_tutorial_video.view.*
//import org.jetbrains.anko.startActivity

class VideoTutorialsAdapter(val context: Context, private val videoTutorialsList: List<VideoTutorial>) : RecyclerView.Adapter<VideoTutorialsAdapter.MyViewHolder>(){

    override fun getItemCount(): Int {
        return videoTutorialsList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_tutorial_video, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val video = videoTutorialsList[position]

        holder.tvNumber.text = "${video.number}."
        holder.tvTitle.text = video.title
        holder.btnPlay.setOnClickListener {
            if(Utils.isConnectedToInternet()) {
                context.startActivity<VideoPlayer>("uri" to video.link)
            } else {
                Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
            }
        }
        holder.btnPlay.rippleColor = ColorStateList.valueOf(context.resources.getColor(R.color.lightViolet))
    }

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumber: AppCompatTextView = view.tvNumber
        val tvTitle: AppCompatTextView = view.tvTitle
        val btnPlay: MaterialButton = view.btnPlay
    }
}*/


package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.VideoTutorial
import com.lifesensegroup.carin.util.Utils
import com.lifesensegroup.carin.view.VideoPlayer
//import kotlinx.android.synthetic.main.cell_tutorial_video.view.*

class VideoTutorialsAdapter(
    private val context: Context,
    private val videoTutorialsList: List<VideoTutorial>
) : RecyclerView.Adapter<VideoTutorialsAdapter.MyViewHolder>() {

    override fun getItemCount(): Int {
        return videoTutorialsList.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_tutorial_video, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val video = videoTutorialsList[position]

        holder.tvNumber.text = "${video.number}."
        holder.tvTitle.text = video.title
        holder.btnPlay.setOnClickListener {
            if (Utils.isConnectedToInternet(context)) {
                // Create an Intent to start the VideoPlayer activity
                val intent = Intent(context, VideoPlayer::class.java)
                intent.putExtra("uri", video.link)
                context.startActivity(intent)
            } else {
                Toast.makeText(context, R.string.internet_connection_required, Toast.LENGTH_LONG).show()
            }
        }
        holder.btnPlay.rippleColor =
            ColorStateList.valueOf(context.resources.getColor(R.color.lightViolet, null))
    }

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNumber: AppCompatTextView = view.findViewById(R.id.tvNumber)
        val tvTitle: AppCompatTextView = view.findViewById(R.id.tvTitle)
        val btnPlay: MaterialButton = view.findViewById(R.id.btnPlay)
    }
}
