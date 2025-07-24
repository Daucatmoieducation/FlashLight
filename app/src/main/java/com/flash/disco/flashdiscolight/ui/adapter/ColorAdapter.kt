package com.flash.disco.flashdiscolight.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.model.ColorItem

class ColorAdapter(
    private val colorList: List<ColorItem>,
    private val selectedColor: (String)-> Unit
) : RecyclerView.Adapter<ColorAdapter.ColorViewHolder>() {

    private var selectedPosition = 1

    inner class ColorViewHolder(view: View): RecyclerView.ViewHolder(view){
        val bgColor: View = view.findViewById(R.id.bg_color)
        val color: ImageView = view.findViewById(R.id.color)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColorViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_color,parent,false)
        return ColorViewHolder(view)
    }

    override fun getItemCount(): Int = colorList.size

    override fun onBindViewHolder(holder: ColorViewHolder, position: Int) {
        val color = colorList[position]
        holder.color.setImageResource(color.background)
        if (color.isClicked){
            holder.bgColor.setBackgroundResource(R.drawable.bg_color_clicked)
        }

        holder.bgColor.setBackgroundResource(
            if(position == selectedPosition) R.drawable.bg_color_clicked
            else R.color.transparent
        )

        holder.itemView.setOnClickListener {
            val currentPosition = holder.adapterPosition
            if (currentPosition == RecyclerView.NO_POSITION) return@setOnClickListener
            if (currentPosition == selectedPosition) return@setOnClickListener

            val previousPosition = selectedPosition
            selectedPosition = currentPosition

            notifyItemChanged(previousPosition,true)
            notifyItemChanged(selectedPosition,true)

            selectedColor(color.color)
        }
    }
}