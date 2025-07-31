package com.flash.disco.flashdiscolight.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.model.LanguageItem

class LanguageAdapter(
    private val languages: List<LanguageItem>,
    private val onItemClick: (Int)->Unit
) : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {

    private var selectedPosition = -1

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgRes: ImageView = view.findViewById(R.id.flag)
        val language: TextView = view.findViewById(R.id.language)
        val radioButton: ImageView = view.findViewById(R.id.radio_button)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_language, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = languages.size

    override fun onBindViewHolder(holder: ViewHolder, @SuppressLint("RecyclerView") position: Int) {
        val language = languages[position]
        holder.imgRes.setImageResource(language.flag)
        holder.language.text = language.language
        holder.radioButton.setImageResource(
            if (selectedPosition == position)
                R.drawable.icon_radio_selected
            else
                R.drawable.ic_radio
        )

        holder.itemView.setOnClickListener {
            val currentPosition = holder.adapterPosition
            val previousPosition = selectedPosition
            selectedPosition = currentPosition
            notifyItemChanged(previousPosition,true)
            notifyItemChanged(selectedPosition,true)
            onItemClick(currentPosition)
        }


    }


}
