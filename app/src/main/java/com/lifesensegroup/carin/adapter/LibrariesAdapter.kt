package com.lifesensegroup.carin.adapter

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.recyclerview.widget.RecyclerView
import android.view.LayoutInflater
import android.view.ViewGroup
import com.lifesensegroup.carin.databinding.CellLibraryBinding
import com.lifesensegroup.carin.model.Library

class LibrariesAdapter(
    private val context: Context,
    private val librariesList: List<Library>
) : RecyclerView.Adapter<LibrariesAdapter.MyViewHolder>() {

    override fun getItemCount(): Int = librariesList.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyViewHolder {
        val binding = CellLibraryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MyViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        val library = librariesList[position]

        holder.binding.tvName.text = library.name
        holder.binding.btnLink.setOnClickListener {
            val uri = Uri.parse(library.link)
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }
        holder.binding.tvCopyright.text = library.copyright
        holder.binding.tvLicense.text = library.license
    }

    class MyViewHolder(val binding: CellLibraryBinding) : RecyclerView.ViewHolder(binding.root)
}
