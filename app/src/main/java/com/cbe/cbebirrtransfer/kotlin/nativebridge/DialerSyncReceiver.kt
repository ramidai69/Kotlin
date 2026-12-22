package com.cbe.cbebirrtransfer.kotlin.nativebridge

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class DialerSyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val appCtx = context.applicationContext
        when (intent.action) {
            ACTION_DIALER_TX_SYNC, ACTION_SIM_CREDIT_SYNC -> {
                val payload = intent.getStringExtra("payload").orEmpty()
                if (payload.isNotBlank()) CallBridgeHelper.applyIncomingTxPayload(appCtx, payload)
            }
            ACTION_REQUEST_BANKING_STATE -> CallBridgeHelper.notifyStateChanged(appCtx)
            ACTION_USSD_RUNNER_SYNC -> CallBridgeHelper.saveUssdRunnerApp(appCtx, intent.getStringExtra("ussdRunnerApp"))
        }
    }

    companion object {
        const val ACTION_DIALER_TX_SYNC = "com.cbe.cbebirrdialer.TX_SYNC"
        const val ACTION_REQUEST_BANKING_STATE = "com.cbe.cbebirrdialer.REQUEST_BANKING_STATE"
        const val ACTION_SIM_CREDIT_SYNC = "com.cbe.cbebirrtransfer.alt.SIM_CREDIT_SYNC"
        const val ACTION_USSD_RUNNER_SYNC = "com.cbe.cbebirrdialer.USSD_RUNNER_SYNC"
    }
}
