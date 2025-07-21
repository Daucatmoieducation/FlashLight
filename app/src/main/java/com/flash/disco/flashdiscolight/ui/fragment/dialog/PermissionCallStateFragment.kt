package com.flash.disco.flashdiscolight.ui.fragment.dialog

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.flash.disco.flashdiscolight.R
import com.flash.disco.flashdiscolight.databinding.FragmentPermissionCallStateBinding
import com.flash.disco.flashdiscolight.databinding.FragmentPermissionMicroBinding
import com.flash.disco.flashdiscolight.interfaces.PermissionGrantedCallBack


class PermissionCallStateFragment : DialogFragment() {

    private lateinit var binding: FragmentPermissionCallStateBinding

    private var callback: PermissionGrantedCallBack? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is PermissionGrantedCallBack) {
            callback = context
        }
    }


    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            callback?.onPermissionGranted()
            dismiss()
        }
        else {
            dismiss()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentPermissionCallStateBinding.inflate(layoutInflater,container,false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            setBackgroundDrawableResource(android.R.color.transparent)

            attributes = attributes.apply {
                gravity = Gravity.BOTTOM
            }

        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.allowBtn.setOnClickListener {
            handleMicroPermission()
        }
    }

    private fun handleMicroPermission() {
        val permission = Manifest.permission.READ_PHONE_STATE
        when {
            ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED -> {
                Toast.makeText(requireContext(), "Đã có quyền", Toast.LENGTH_SHORT).show()
                dismiss()
            }
            shouldShowRequestPermissionRationale(permission) -> {
                dismiss()
                val dialog = PermissionFragment()
                dialog.show(requireActivity().supportFragmentManager, "PermissionDialog")
            }
            else -> {
                requestPermissionLauncher.launch(permission)
            }
        }
    }

}