package com.flash.disco.flashdiscolight.ui.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.model.ColorItem

class ColorAdapter(private val colors: MutableList<Int>) : RecyclerView.Adapter<ColorAdapter.ColorViewHolder>() {



    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ColorAdapter.ColorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_color, parent, false)
        return ColorViewHolder(view)
    }

    override fun onBindViewHolder(holder: ColorAdapter.ColorViewHolder, position: Int) {
        holder.itemView.setBackgroundColor(colors[position])
    }

    override fun getItemCount(): Int {
        return colors.size
    }

    inner class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    @SuppressLint("NotifyDataSetChanged")
    fun updateColors(newColors: List<Int>) {
        colors.clear()
        colors.addAll(newColors)
        notifyDataSetChanged()
    }

}