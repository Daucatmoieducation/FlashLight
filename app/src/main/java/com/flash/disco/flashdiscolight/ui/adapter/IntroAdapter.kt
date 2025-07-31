package com.flash.disco.flashdiscolight.ui.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.flash.disco.flashdiscolight.ui.fragment.Intro1Fragment
import com.flash.disco.flashdiscolight.ui.fragment.Intro2Fragment
import com.flash.disco.flashdiscolight.ui.fragment.Intro3Fragment

class IntroAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> Intro1Fragment()
            1 -> Intro2Fragment()
            2 -> Intro3Fragment()
            else -> Intro1Fragment()

        }
    }

}