package com.flash.disco.flashdiscolight.service
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraManager
import android.icu.util.Calendar
import android.media.AudioManager
import android.os.BatteryManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.telephony.PhoneStateListener
import android.telephony.TelephonyCallback
import android.telephony.TelephonyManager
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.flash.disco.flashdiscolight.utils.FlashSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.logging.SimpleFormatter

class FlashMonitorService : Service() {
    companion object{
        var isRunning = false
    }

    private lateinit var handler: Handler
    private var isPhoneRinging=false

    private var isBlinking = false
    private var blinkJob: Job? = null

    private val context = this@FlashMonitorService


    override fun onCreate() {
        super.onCreate()
        handler= Handler(Looper.getMainLooper())
        startForegroundNotification()
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun isBlinkTimeRange(): Boolean{
        val startTime= FlashSettings.getTime(context,"timeStart")
        val endTime= FlashSettings.getTime(context,"timeEnd")
        if(startTime.isEmpty()||endTime.isEmpty()) return false
        val formatter= SimpleDateFormat("HH:mm",Locale.getDefault())
        val nowCalendar= Calendar.getInstance()
        val nowStr=formatter.format(nowCalendar.time)

        val now=formatter.parse(nowStr)
        val start=formatter.parse(startTime)
        val end=formatter.parse(endTime)

        return if (start.before(end)) {
            now.after(start) && now.before(end)
        } else {
            now.after(start) || now.before(end)
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if(!isRunning){
            isRunning=true

            flashAlertOnCall()
            flashByTimeRange()
        }
        return START_STICKY
    }

    private val checkConditionRunnable= object : Runnable {
        override fun run() {

            val incomingPhoneOn= FlashSettings.get(context,"incoming")
            val vibrateOn= FlashSettings.get(context,"vibrate")
            val muteOn= FlashSettings.get(context,"mute")
            val batteryOn= FlashSettings.get(context,"battery")

            val flashOn=FlashSettings.getValue(context,"FlashOn")
            val flashOff=FlashSettings.getValue(context,"FlashOff")

            val audioManager=getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val ringMode=audioManager.ringerMode
            val isVibrate=ringMode==AudioManager.RINGER_MODE_VIBRATE && vibrateOn
            val isSilent=ringMode==AudioManager.RINGER_MODE_SILENT && muteOn
            val batteryManager=getSystemService(Context.BATTERY_SERVICE) as BatteryManager
            val batteryLevel=batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)

            val shouldBlink=(incomingPhoneOn && isPhoneRinging) || (batteryOn && batteryLevel<20) || isVibrate || isSilent

            if(shouldBlink){
                startBlinking(flashOn.toLong(),flashOff.toLong())
            }
            else {
                stopBlinking()
            }
            handler.postDelayed(this,1000)
        }
    }

    private fun flashAlertOnCall(){
        val telephonyManager=getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        val phoneStateListener=object:PhoneStateListener() {
            override fun onCallStateChanged(state: Int, incomingNumber: String?) {

                isPhoneRinging=(state== TelephonyManager.CALL_STATE_RINGING)

                when(state){
                    TelephonyManager.CALL_STATE_RINGING->{
                        handler.post(checkConditionRunnable)
                    }
                    TelephonyManager.CALL_STATE_IDLE,TelephonyManager.CALL_STATE_OFFHOOK->{
                        isPhoneRinging=false
                        handler.removeCallbacks (checkConditionRunnable)
                        stopBlinking()
                    }
                }
            }
        }

        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
            telephonyManager.registerTelephonyCallback(mainExecutor, object : TelephonyCallback(), TelephonyCallback.CallStateListener{
                override fun onCallStateChanged(state: Int) {

                    isPhoneRinging=(state== TelephonyManager.CALL_STATE_RINGING)

                    when(state){
                        TelephonyManager.CALL_STATE_RINGING->{
                            handler.post(checkConditionRunnable)
                        }
                        TelephonyManager.CALL_STATE_IDLE,TelephonyManager.CALL_STATE_OFFHOOK->{
                            isPhoneRinging=false
                            handler.removeCallbacks (checkConditionRunnable)
                            stopBlinking()
                        }
                    }
                }
            })
        }

        else{
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
        }
    }

    @RequiresApi(Build.VERSION_CODES.N)
    private fun flashByTimeRange() {
        handler.post(object : Runnable {
            override fun run() {
                val allDayOn = FlashSettings.get(context, "allDay")
                val flashOn = FlashSettings.getValue(context, "FlashOn")
                val flashOff = FlashSettings.getValue(context, "FlashOff")

                val shouldBlink = allDayOn && isBlinkTimeRange()

                if (shouldBlink) {
                    startBlinking(flashOn.toLong(), flashOff.toLong())
                } else {
                    stopBlinking()
                }

                handler.postDelayed(this, 1000)
            }
        })
    }

    fun startBlinking(flashOnDuration: Long, flashOffDuration: Long) {
        stopBlinking()
        isBlinking = true

        val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.first()

        blinkJob = CoroutineScope(Dispatchers.Default).launch {
            try {
                while (isBlinking) {
                    cameraManager.setTorchMode(cameraId, true)
                    delay(flashOnDuration)
                    cameraManager.setTorchMode(cameraId, false)
                    delay(flashOffDuration)
                }
            } catch (e: CameraAccessException) {
                e.printStackTrace()
            }
        }
    }

    fun stopBlinking() {
        isBlinking = false
        blinkJob?.cancel()

        try {
            val cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val cameraId = cameraManager.cameraIdList.first()
            cameraManager.setTorchMode(cameraId, false)
        } catch (e: CameraAccessException) {
            e.printStackTrace()
        }
    }

    private fun startForegroundNotification(){
        val channelId="flash_monitor_channel"
        if(Build.VERSION.SDK_INT>= Build.VERSION_CODES.O){
            val channel =NotificationChannel(channelId,"Flash Monitor",NotificationManager.IMPORTANCE_DEFAULT)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }

        val notification= NotificationCompat.Builder(this,channelId).setContentTitle("Flash Monitor").setContentText("Monitoring flash").build()
        startForeground(1,notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning=false
        handler.removeCallbacks(checkConditionRunnable)
        stopBlinking()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

}