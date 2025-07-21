package com.flash.disco.flashdiscolight.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.model.LanguageItem


class LanguageAdapter(
    private val languageList: List<LanguageItem>,
    private val selectedItem:(Int)->Unit
) : RecyclerView.Adapter<LanguageAdapter.LanguageViewHolder>() {

    private var selectedPosition = -1

    inner class LanguageViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val flagImage: ImageView = view.findViewById(R.id.language_flag)
        val languageText: TextView = view.findViewById(R.id.language)
        val radioButton: ImageView = view.findViewById(R.id.button_radio)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LanguageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_language, parent, false)
        return LanguageViewHolder(view)
    }

    override fun getItemCount(): Int {
        return languageList.size
    }

    override fun onBindViewHolder(holder: LanguageViewHolder, position: Int) {
        val language = languageList[position]
        holder.flagImage.setImageResource(language.flagResID)
        holder.languageText.text = language.name

        holder.radioButton.setImageResource(
            if (position == selectedPosition) R.drawable.button_radio_selected
            else R.drawable.button_radio
        )

        holder.itemView.setOnClickListener {
            val currentPosition = holder.adapterPosition
            if (currentPosition == RecyclerView.NO_POSITION) return@setOnClickListener
            if (currentPosition == selectedPosition) return@setOnClickListener

            val previousPosition = selectedPosition
            selectedPosition = currentPosition

            notifyItemChanged(previousPosition, true)
            notifyItemChanged(selectedPosition, true)

            selectedItem(selectedPosition)
        }
    }

    override fun onBindViewHolder(holder: LanguageViewHolder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isNotEmpty()) {
            holder.radioButton.setImageResource(
                if (position == selectedPosition) R.drawable.button_radio_selected
                else R.drawable.button_radio
            )
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }


}
