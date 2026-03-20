package com.practice.a2023_maker

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.content.Context
import android.content.pm.PackageManager
import android.os.Handler
import androidx.appcompat.app.AlertDialog
import androidx.core.app.ActivityCompat
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.nio.charset.Charset
import java.util.UUID

class ArduinoBluetoothAdapter(private var context: Context, private var bluetoothAdapter: BluetoothAdapter) {
    private var outputStream: OutputStream? = null // 블루투스에 데이터를 출력하기 위한 출력 스트림
    private var inputStream: InputStream? = null // 블루투스에 데이터를 입력하기 위한 입력 스트림
    private var workerThread: Thread? = null // 문자열 수신에 사용되는 쓰레드
    private var readBuffer: ByteArray? = null // 수신된 문자열을 저장하기 위한 버퍼
    private var readBufferPosition: Int = 0 // 버퍼 내 문자 저장 위치
    private var bluetoothSocket: BluetoothSocket? = null

    private lateinit var devices: Set<BluetoothDevice> // 블루투스 디바이스 데이터 셋

    fun isSupported() : Boolean {
        if(bluetoothAdapter == null) {
            return false
        }
        return true
    }
    fun isEnabled() : Boolean {
        if(bluetoothAdapter!!.isEnabled) {
            return true
        }
        return false
    }
    @SuppressWarnings ("MissingPermission")
    fun getBluetoothDevice(): Set<BluetoothDevice>? {
        devices = bluetoothAdapter!!.bondedDevices
        // 페어링 된 디바이스의 크기를 저장
        val pairedDeviceCount = devices.size
        // 페어링 되어있는 장치가 없는 경우
        if (pairedDeviceCount == 0) {

        }
        // 페어링 되어있는 장치가 있는 경우

        return devices
    }

    @SuppressWarnings ("MissingPermission")
    fun openBlueToothDialog(select : (deviceName: String) -> Unit) : Boolean {
        val devices : Set<BluetoothDevice> = getBluetoothDevice() ?: return false
            // 디바이스를 선택하기 위한 다이얼로그 생성
            val builder = AlertDialog.Builder(context)
            builder.setTitle("페어링 되어있는 블루투스 디바이스 목록")
            // 페어링 된 각각의 디바이스의 이름과 주소를 저장
            val list = ArrayList<String>()
            // 모든 디바이스의 이름을 리스트에 추가
            for (bluetoothDevice in devices) {
                list.add(bluetoothDevice.name)
            }
            list.add("취소")

            // List를 CharSequence 배열로 변경
            val charSequences = list.toTypedArray()

            // 해당 아이템을 눌렀을 때 호출되는 이벤트 리스너
            builder.setItems(charSequences) { dialog, which ->
                // 해당 디바이스와 연결하는 함수 호출
                connectDevice(charSequences[which])
                select(charSequences[which])
            }

            // 뒤로가기 버튼을 눌렀을 때 창이 닫히지 않도록 설정
            builder.setCancelable(false)
            // 다이얼로그 생성
            val alertDialog = builder.create()
            alertDialog.show()

        return true
    }

    fun sendData(input: String) {
        if(bluetoothSocket != null) {
            try {
                bluetoothSocket!!.outputStream.write(input.toByteArray())
            } catch(e: IOException) {
                e.printStackTrace()
            }
        }
    }

    fun disconnect() {
        if(bluetoothSocket != null) {
            try {
                bluetoothSocket!!.close()
                bluetoothSocket = null
            } catch(e : IOException) {
                e.printStackTrace()
            }
        }
    }

    @SuppressWarnings ("MissingPermission")
    fun connectDevice(deviceName: String) {
        // 페어링 된 디바이스들을 모두 탐색
        var bluetoothDevice: BluetoothDevice? = null
        for (tempDevice in devices) {
            // 사용자가 선택한 이름과 같은 디바이스로 설정하고 반복문 종료
            if (deviceName == tempDevice.name) {
                bluetoothDevice = tempDevice
                break
            }
        }
        // UUID 생성
        val uuid = UUID.fromString("00001101-0000-1000-8000-00805f9b34fb")
        // Rfcomm 채널을 통해 블루투스 디바이스와 통신하는 소켓 생성
        try {
            bluetoothSocket = bluetoothDevice!!.createRfcommSocketToServiceRecord(uuid)
            bluetoothSocket!!.connect()
            // 데이터 송,수신 스트림을 얻어옵니다.
            outputStream = bluetoothSocket?.outputStream
            inputStream = bluetoothSocket?.inputStream
            // 데이터 수신 함수 호출
            //receiveData()
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
//
//    fun receiveData() {
//        val handler = Handler()
//        // 데이터를 수신하기 위한 버퍼를 생성
//        readBufferPosition = 0
//        readBuffer = ByteArray(1024)
//
//        // 데이터를 수신하기 위한 쓰레드 생성
//        workerThread = Thread {
//            while (!Thread.currentThread().isInterrupted) {
//                try {
//                    // 데이터를 수신했는지 확인합니다.
//                    val byteAvailable = inputStream?.available()
//                    // 데이터가 수신된 경우
//                    if ((byteAvailable ?: 0) > 0) {
//                        //입력 스트림에서 바이트 단위로 읽어옵니다.
//                        val bytes = ByteArray(byteAvailable ?: 0)
//                        inputStream?.read(bytes)
//                        // 입력 스트림 바이트를 한 바이트씩 읽어옵니다.
//                        for (i in 0 until (byteAvailable ?: 0)) {
//                            val tempByte = bytes[i]
//                            // 개행문자를 기준으로 받음(한줄)
//                            if (tempByte == '\n'.toByte()) {
//                                // readBuffer 배열을 encodedBytes로 복사
//                                val encodedBytes = ByteArray(readBufferPosition)
//                                System.arraycopy(readBuffer, 0, encodedBytes, 0, encodedBytes.size)
//                                // 인코딩 된 바이트 배열을 문자열로 변환
//                                val text = String(encodedBytes, Charset.forName("US-ASCII"))
//                                readBufferPosition = 0
//                                handler.post {
//                                    // 텍스트 뷰에 출력
//                                    textViewReceive?.append(text + "\n")
//                                }
//                            } else { // 개행 문자가 아닐 경우
//                                readBuffer!![readBufferPosition++] = tempByte
//                            }
//                        }
//                    }
//                } catch (e: IOException) {
//                    e.printStackTrace()
//                }
//                try {
//                    // 1초마다 받아옴
//                    Thread.sleep(1000)
//                } catch (e: InterruptedException) {
//                    e.printStackTrace()
//                }
//            }
//        }
//        workerThread?.start()
//    }
}