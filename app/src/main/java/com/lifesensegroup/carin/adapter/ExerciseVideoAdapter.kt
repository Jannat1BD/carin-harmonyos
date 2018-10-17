package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.ConnectivityManager
import android.os.AsyncTask
import android.support.v7.widget.AppCompatImageButton
import android.support.v7.widget.AppCompatImageView
import android.support.v7.widget.RecyclerView
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.Toast
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.App
import com.lifesensegroup.carin.model.VideoExercise
import com.lifesensegroup.carin.view.VideoPlayer
import kotlinx.android.synthetic.main.cell_video.view.*
import java.io.IOException
import java.net.MalformedURLException
import java.net.URL

class ExerciseVideoAdapter(val context: Context, val videosList: List<VideoExercise>) : RecyclerView.Adapter<ExerciseVideoAdapter.MyViewHolder>() {

    override fun getItemCount(): Int {
        return videosList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_video, parent, false)
        return MyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val video = videosList[position]
        var url: URL? = null
        try {
            url = URL(video.thumb)
        } catch (e: MalformedURLException) {
            Log.e("Error", "Malformed URL")
            e.printStackTrace()
        }

        val params = GetThumbParams(holder.image, url!!, video.link!!, video.title!!, video.number!!, holder.btnPlay,context)
        GetThumbTask().execute(params)
        holder.description.text = video.description
        holder.duration.text = video.duration
        holder.title.text = video.title
        holder.seeMore.setOnClickListener {
            val expanded: Boolean
            if ( holder.description.visibility == View.GONE) {
                holder.description.visibility = View.VISIBLE
                expanded = true
            } else {
                holder.description.visibility = View.GONE
                expanded = false
            }
            val arrowDownRes = R.drawable.ic_keyboard_arrow_down_black_24dp
            val arrowUpRes = R.drawable.ic_keyboard_arrow_up_black_24dp

            if (expanded!!)
                holder.seeMore.setImageResource(arrowUpRes)
            else
                holder.seeMore.setImageResource(arrowDownRes)
        }
        holder.btnPlay.setOnClickListener {
            val cm = App.context().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val netInfo = cm.activeNetworkInfo
            if (netInfo != null && netInfo.isConnected) {
                val i = Intent(context.applicationContext, VideoPlayer::class.java)
                i.putExtra("uri", video.link)
                context.startActivity(i)
            } else {
                Toast.makeText(context, R.string.noInternetConnection, Toast.LENGTH_LONG).show()
            }
        }
    }

    inner class GetThumbParams(var view: AppCompatImageView, var url: URL, var link: String, var title: String, var number: Int, var btnPlay: AppCompatImageButton, var context: Context) {
        var bitmap: Bitmap? = null
    }

    class GetThumbTask : AsyncTask<GetThumbParams, Void, GetThumbParams>() {

        override fun doInBackground(vararg params: GetThumbParams?): GetThumbParams? {
            try {
                val bmp = BitmapFactory.decodeStream(params[0]!!.url.openConnection().getInputStream())
                params[0]!!.bitmap = bmp
            } catch (e: IOException) {
                e.printStackTrace()
            }

            return params[0]
        }

        override fun onPostExecute(result: GetThumbParams?) {
            super.onPostExecute(result)
            val view = result?.view
            val link = result?.link
            val number = result?.number
            val title = result?.title
            view?.setImageBitmap(result.bitmap)
            result?.btnPlay?.setOnClickListener {
                val cm = App.context().getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val netInfo = cm.activeNetworkInfo
                if (netInfo != null && netInfo.isConnected) {
                    val i = Intent(result.context.getApplicationContext(), VideoPlayer::class.java)
                    i.putExtra("uri", link)
                    i.putExtra("number", number)
                    i.putExtra("title", title)
                    i.putExtra("exercise", true)
                    result.context.startActivity(i)
                } else {
                    Toast.makeText(result.context, R.string.noInternetConnection, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val description = view.lblDescription
        val image = view.imgThumb
        val btnPlay = view.btnPlay
        val duration = view.lblDuration
        val title = view.lblTitle
        val seeMore = view.arrowDetails
    }
}

