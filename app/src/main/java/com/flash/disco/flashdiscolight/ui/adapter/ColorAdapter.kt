package com.flash.disco.flashdiscolight.ui.adapter

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.ui.data.ColorList
import com.flash.disco.flashdiscolight.ui.model.ColorItem
import java.util.Random

class ColorAdapter(private val colors: MutableList<Int>) : RecyclerView.Adapter<ColorAdapter.ColorViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ColorAdapter.ColorViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_color, parent, false)
        return ColorViewHolder(view)
    }

    override fun onBindViewHolder(holder: ColorAdapter.ColorViewHolder, position: Int) {
        holder.bind(colors[position])

        val layoutPrams=holder.itemView.layoutParams
        val spanCount=5

        val screenWidth=holder.itemView.context.resources.displayMetrics.widthPixels
        val screenHeight=holder.itemView.context.resources.displayMetrics.heightPixels

        val itemSizeWidth=screenWidth/spanCount
        val itemSizeHeight=screenHeight/ 9

        layoutPrams.width=itemSizeWidth
        layoutPrams.height=itemSizeHeight
        holder.itemView.layoutParams=layoutPrams
    }

    override fun getItemCount(): Int {
        return colors.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun flashRandomColors(volume: Double){
        val maxCount=colors.size
        val count=((volume/10000).coerceAtMost(1.0)*maxCount).toInt().coerceAtLeast(1)

        val indicesToFlash=colors.indices.shuffled().take(count)

        indicesToFlash.forEach{index->
            colors[index]=getRandomColor()
        }
        notifyDataSetChanged()

        Handler(Looper.getMainLooper()).postDelayed({
            indicesToFlash.forEach{index->
                fadeToBlack(index)
            }
            notifyDataSetChanged()
        },200)
    }

    private fun fadeToBlack(index: Int) {
        val startColor = colors[index]
        val endColor = Color.TRANSPARENT

        val animator = ValueAnimator.ofFloat(0f, 1f)
        animator.duration = 500

        animator.addUpdateListener { animation ->
            val fraction = animation.animatedValue as Float
            val r = Color.red(startColor) + ((Color.red(endColor) - Color.red(startColor)) * fraction).toInt()
            val g = Color.green(startColor) + ((Color.green(endColor) - Color.green(startColor)) * fraction).toInt()
            val b = Color.blue(startColor) + ((Color.blue(endColor) - Color.blue(startColor)) * fraction).toInt()
            colors[index] = Color.rgb(r, g, b)
            notifyItemChanged(index)
        }

        animator.start()
    }

    inner class ColorViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView){
        private val boxView=itemView.findViewById<View>(R.id.boxView)

        fun bind(color: Int){
            boxView.setBackgroundColor(color)
        }
    }

    private fun getRandomColor(): Int{
        val colors=Color.argb(255, kotlin.random.Random.nextInt(256), kotlin.random.Random.nextInt(256), kotlin.random.Random.nextInt(256))
        return colors
    }

}