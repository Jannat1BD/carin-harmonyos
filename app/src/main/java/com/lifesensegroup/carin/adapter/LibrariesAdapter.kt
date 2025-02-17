package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.appcompat.widget.AppCompatButton
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.Library
import kotlinx.android.synthetic.main.cell_library.view.*
//import org.jetbrains.anko.sdk25.coroutines.onClick

class LibrariesAdapter(val context: Context, private val librariesList: List<Library>) : RecyclerView.Adapter<LibrariesAdapter.MyViewHolder>() {

    override fun getItemCount(): Int {
        return librariesList.count()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.cell_library, parent, false)
        return MyViewHolder(view)
    }

   // override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
     //  val library = librariesList[position]

     //  holder.tvName.text = library.name
    //    //holder.btnLink.onClick {
      //      //val uri = Uri.parse(library.link)
       //     //context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
     //  holder.tvCopyright.text = library.copyright
      //  holder.tvLicense.text = library.license
  //  }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val library = librariesList[position]

        holder.tvName.text = library.name
        holder.tvCopyright.text = library.copyright
        holder.tvLicense.text = library.license

        holder.btnLink.setOnClickListener {
            val uri = Uri.parse(library.link)
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
    }


    class MyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: AppCompatTextView = view.tvName
        val btnLink: AppCompatButton = view.btnLink
        val tvCopyright: AppCompatTextView = view.tvCopyright
        val tvLicense: AppCompatTextView = view.tvLicense
    }
}