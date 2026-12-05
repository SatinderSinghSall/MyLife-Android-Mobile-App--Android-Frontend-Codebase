package com.mylife.app.core.network

object ApiConfig {

    // Android emulator accessing backend on your Windows computer
//    const val BASE_URL = "http://10.0.2.2:5000/api/v1/"
    const val BASE_URL = "https://my-life-android-mobile-app-backend.vercel.app/api/v1/"

    const val CONNECT_TIMEOUT = 30L
    const val READ_TIMEOUT = 30L
    const val WRITE_TIMEOUT = 30L
}
