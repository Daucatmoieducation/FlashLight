package com.flash.disco.flashdiscolight.ui.model

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.flash.disco.flashdiscolight.ui.fragment.IntroFragment1
import com.flash.disco.flashdiscolight.ui.fragment.IntroFragment2
import com.flash.disco.flashdiscolight.ui.fragment.IntroFragment3


class IntroPagerAdapter(fragmentActivity: FragmentActivity):FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 3
    override fun createFragment(position: Int): Fragment {
        return when (position){
            0-> IntroFragment1()
            1-> IntroFragment2()
            2-> IntroFragment3()
            else -> IntroFragment1()
        }
    }
}