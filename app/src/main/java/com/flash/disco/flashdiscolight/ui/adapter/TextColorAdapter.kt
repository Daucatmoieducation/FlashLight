package com.flash.disco.flashdiscolight.ui.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.model.ColorPicker
import com.skydoves.colorpickerview.ColorPickerDialog
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener

class TextColorAdapter(
    private val colors: List<ColorPicker>,
    private val onItemClick: (color: Int) -> Unit
) :
    RecyclerView.Adapter<TextColorAdapter.ViewHolder>() {

    private var currentColor: Int = 0

    private var selectedPosition = 0

    class ViewHolder(val view: View) : RecyclerView.ViewHolder(view) {
        val color: View = view.findViewById(R.id.color)
        val colorPicker: View = view.findViewById(R.id.clicked)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_color, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val color = colors[position]

        if (position != colors.size - 1)
            holder.color.setBackgroundColor(color.color)
        else
            holder.color.setBackgroundResource(R.drawable.ic_more_color)

        holder.colorPicker.setBackgroundResource(
            if (selectedPosition == position)
                R.drawable.bg_item_clicked
            else
                R.drawable.bg_item_n_clicked
        )

        holder.itemView.setOnClickListener {
            val currentPosition = holder.adapterPosition
            val previousColor = selectedPosition
            selectedPosition = currentPosition
            notifyItemChanged(previousColor, true)
            notifyItemChanged(selectedPosition, true)

            //het cuu
            if (selectedPosition != colors.size - 1) {
                currentColor = color.color
                onItemClick(currentColor)
            } else {
                DialogColorPicker(holder.itemView.context) { pickerColor ->
                    currentColor = pickerColor
                    onItemClick(pickerColor)
                }
            }
        }
    }

    private fun DialogColorPicker(context: Context, colorPicker: (Int) -> Unit) {
        ColorPickerDialog.Builder(context)
            .setTitle("ColorPickerDialog")
            .setPositiveButton("Confirm", ColorEnvelopeListener { envelope, _ ->
                val pickerColor = envelope.color
                currentColor = pickerColor
                onItemClick(pickerColor)
            })
            .setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
            .attachAlphaSlideBar(true)
            .attachBrightnessSlideBar(true)
            .setBottomSpace(12)
            .show()
    }

    override fun getItemCount(): Int = colors.size
}
