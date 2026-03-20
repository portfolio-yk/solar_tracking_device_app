package com.practice.a2023_maker

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.Nullable
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintSet.Motion
import java.util.Timer
import java.util.TimerTask
import kotlin.concurrent.timer


class MainActivity : AppCompatActivity() {
    private val REQUEST_ENABLE_BT = 10 // 블루투스 활성화 상태
    private lateinit var arduinoBluetoothAdapter: ArduinoBluetoothAdapter// 블루투스 어댑터
    private var bluetoothAdapter: BluetoothAdapter? = null


    var sunOnOffStatus = false
    var bluetoothOnOffStatus = false

    val isMove
        get() = !sunOnOffStatus && bluetoothOnOffStatus

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val decorView = window.decorView
        val uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        decorView.systemUiVisibility = uiOptions


        val sunOnOffBtn = findViewById<ImageView>(R.id.sunOnOff)
        val bluetoothOnOffBtn = findViewById<ImageView>(R.id.bluetoothOnOff)
        val leftBtn = findViewById<ImageView>(R.id.left_arrow)
        val rightBtn = findViewById<ImageView>(R.id.right_arrow)
        val bluetoothStatusText = findViewById<TextView>(R.id.bluetoothStatusText)

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        arduinoBluetoothAdapter =  ArduinoBluetoothAdapter(this, bluetoothAdapter!!)

        if(!arduinoBluetoothAdapter.isSupported()) { // 디바이스가 블루투스를 지원하지 않을 때
             AlertDialog.Builder(this)
                 .setMessage("블루투스 지원하지 않음.")
                 .setPositiveButton("확인", DialogInterface.OnClickListener{ _, _ ->
                     finish()
                 })
                 .create()
                 .show()
        }

        else { // 디바이스가 블루투스를 지원 할 때
            if(arduinoBluetoothAdapter.isEnabled()) { // 블루투스가 활성화 상태 (기기에 블루투스가 켜져있음)
                arduinoBluetoothAdapter.openBlueToothDialog { deviceName ->
                    bluetoothOnOffBtn.setImageResource(R.drawable.bluetooth_on)
                    bluetoothOnOffStatus = true
                    bluetoothStatusText.text = "Bluetooth 연결됨: ${deviceName}"
                    if(isMove) {
                        leftBtn.setImageResource(R.drawable.left_arrow_on)
                        rightBtn.setImageResource(R.drawable.right_arrow_on)
                    }
                }
            }
            else {
                // 블루투스가 비 활성화 상태 (기기에 블루투스가 꺼져있음)
                // 블루투스를 활성화 하기 위한 다이얼로그 출력
                intent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
                // 선택한 값이 onActivityResult 함수에서 콜백된다.
                startActivityForResult(intent, REQUEST_ENABLE_BT);
            }
        }



        sunOnOffBtn.setOnClickListener {
            if(bluetoothOnOffStatus) {
                if(!sunOnOffStatus) {
                    sunOnOffStatus = true
                    sunOnOffBtn.setImageResource(R.drawable.on)
                    leftBtn.setImageResource(R.drawable.left_arrow_off)
                    rightBtn.setImageResource(R.drawable.right_arrow_off)
                    arduinoBluetoothAdapter.sendData("1")
                } else {
                    sunOnOffStatus = false
                    sunOnOffBtn.setImageResource(R.drawable.off)
                    leftBtn.setImageResource(R.drawable.left_arrow_on)
                    rightBtn.setImageResource(R.drawable.right_arrow_on)
                    arduinoBluetoothAdapter.sendData("0")
                }
            }
        }
        bluetoothOnOffBtn.setOnClickListener {
            if(!bluetoothOnOffStatus) {
                arduinoBluetoothAdapter.openBlueToothDialog { deviceName ->
                    bluetoothOnOffBtn.setImageResource(R.drawable.bluetooth_on)
                    bluetoothOnOffStatus = true
                }
            } else {
                arduinoBluetoothAdapter.disconnect()
                bluetoothOnOffBtn.setImageResource(R.drawable.bluetooth_off)
                bluetoothOnOffStatus = false
                bluetoothStatusText.text = "Bluetooth 연결 안됨"
            }
        }


        val handler = Handler(Looper.getMainLooper())
        val runnableCode = object : Runnable {
            override fun run() {
                // 여기에 반복적으로 실행하고 싶은 함수를 넣어주세요.
                Log.d("ARDUINO", "DOWN")
                arduinoBluetoothAdapter.sendData("2")
                // 함수를 지속적으로 실행하기 위해 자기 자신을 다시 호출합니다.
                handler.postDelayed(this, 500) // 500밀리초마다 실행
            }
        }
        val runnableCode2 = object : Runnable {
            override fun run() {
                // 여기에 반복적으로 실행하고 싶은 함수를 넣어주세요.
                Log.d("ARDUINO", "DOWN2")
                arduinoBluetoothAdapter.sendData("3")
                // 함수를 지속적으로 실행하기 위해 자기 자신을 다시 호출합니다.
                handler.postDelayed(this, 500) // 500밀리초마다 실행
            }
        }
        leftBtn.setOnTouchListener { view, motionEvent ->
            if(isMove) {
                when (motionEvent.action) {
                    MotionEvent.ACTION_DOWN -> {
                        handler.post(runnableCode) // 핸들러 시작

                    }

                    MotionEvent.ACTION_UP -> {
                        handler.removeCallbacks(runnableCode) // 핸들러 중지
                        Log.d("ARDUINO", "Up")
                    }
                }
            }
            true
        }


        rightBtn.setOnTouchListener { view, motionEvent ->
            if(isMove) {
                when (motionEvent.action) {
                    MotionEvent.ACTION_DOWN -> {
                        handler.post(runnableCode2) // 핸들러 시작
                    }
                    MotionEvent.ACTION_UP -> {
                        handler.removeCallbacks(runnableCode2) // 핸들러 중지
                        Log.d("ARDUINO", "Up2")
                    }
                }
            }
            true
        }



    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, @Nullable data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_ENABLE_BT -> if (resultCode == RESULT_OK) {
                // 블루투스 기능을 켰을 때
            }
        }
    }

}