package com.lifesensegroup.carin.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.AppCompatImageView
import androidx.appcompat.widget.AppCompatTextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.lifesensegroup.carin.R
import com.lifesensegroup.carin.model.DrinkUIComponent
import com.lifesensegroup.carin.view.AddDrinkActivityNew
import kotlinx.android.synthetic.main.drink_ui_component.view.*
import org.jetbrains.anko.sdk25.coroutines.onClick

class DrinksAdapter(private val context: Context, private val drinks: List<DrinkUIComponent>) : RecyclerView.Adapter<DrinksAdapter.DrinkViewHolder>() {

    inner class DrinkViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgDrink: AppCompatImageView = view.imgDrink
        val tvDrink: AppCompatTextView = view.tvDrink
        val btnDrink: MaterialButton = view.btnDrink
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) : DrinkViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.drink_ui_component, parent, false)
        view.minimumHeight = parent.measuredHeight / 2
        return DrinkViewHolder(view)
    }

    override fun getItemCount(): Int {
        return drinks.count()
    }

    override fun onBindViewHolder(holder: DrinkViewHolder, position: Int) {
        val drink = drinks[position]

        holder.imgDrink.setImageResource(drink.imageRes)
        holder.tvDrink.text = drink.type.getName()
        holder.btnDrink.onClick {
            (context as? AddDrinkActivityNew)?.set(drink.type)
        }
    }


}