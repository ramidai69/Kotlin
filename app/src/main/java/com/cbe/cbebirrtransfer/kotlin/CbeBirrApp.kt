package com.cbe.cbebirrtransfer.kotlin

import android.app.Application
import com.cbe.cbebirrtransfer.kotlin.data.LocalStore
import com.cbe.cbebirrtransfer.kotlin.nativebridge.CallBridgeHelper

class CbeBirrApp : Application() {
    lateinit var localStore: LocalStore
        private set

    override fun onCreate() {
        super.onCreate()
        localStore = LocalStore(this)
        val initial = localStore.loadState()
        CallBridgeHelper.saveDeviceMeta(this, initial.deviceId, initial.apiBaseUrl)
    }
}
