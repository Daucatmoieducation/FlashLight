package com.flash.disco.flashdiscolight.ui

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding
import java.util.*

@Suppress("DEPRECATION")
abstract class BaseActivity<B : ViewBinding> : AppCompatActivity() {
    lateinit var binding: B

    private fun setupBackPress(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(1000
            ) {
                onBackPress()
            }
        }
    }

    @Deprecated("Deprecated in Java")
    final override fun onBackPressed() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onBackPress()
        }
        super.onBackPressed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = getViewBinding()
        setContentView(binding.root)

        setupBackPress()
        hideNavigationBar()
        setUpViews()
        observeData()
        setupAds()
    }

    override fun attachBaseContext(newBase: Context) {
//        if (AppPreferences.lang != null) {
//            val localeToSwitchTo = Locale(AppPreferences.lang!!)
//            val localeUpdatedContext: ContextWrapper =
//                ContextUtils.updateLocale(newBase, localeToSwitchTo)
//            super.attachBaseContext(localeUpdatedContext)
//        } else {
            super.attachBaseContext(newBase)
//        }
    }

    override fun onResume() {
        super.onResume()

//        if(this !is MainActivity && this !is SplashActivity && this !is LanguageActivity){
//            if(!AppPreferences.firstRun){
//                val updateConfig = getUpdateConfig()
//                if(updateConfig?.updateType == "force"){
//                    checkUpdate(updateConfig)
//                }
//            }
//        }
    }

//    protected fun checkUpdate(config: UpdateConfig){
//        val currentCode = BuildConfig.VERSION_CODE
//
//        if(currentCode < config.appVersion){
//            UpdateDialog(this).show(supportFragmentManager, "UpdateAppDialog")
//        }
//    }
//
//    protected fun getUpdateConfig(): UpdateConfig? {
//        val rawConfig = FirebaseRemoteConfig.getInstance().getString("app_update")
//        var config = AppUtils.parseConfig(rawConfig)
//        return config
//    }

    open fun onBackPress(){
        onBackPressedDispatcher.onBackPressed()
    }

    abstract fun getViewBinding(): B

    open fun setupAds() {}

    open fun setUpViews() {}

    open fun observeData() {}


    protected fun hideNavigationBar() {
        window.decorView.systemUiVisibility =
            (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN)
    }

}