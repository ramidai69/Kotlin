package com.cbe.cbebirrtransfer.kotlin.nativebridge

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle

class DialerStateProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val cursor = MatrixCursor(COLUMNS, 1)
        val ctx = context
        if (ctx != null) {
            cursor.addRow(
                arrayOf(
                    CallBridgeHelper.getDeviceId(ctx),
                    CallBridgeHelper.getApiBaseUrl(ctx),
                    CallBridgeHelper.getSyncSnapshotJson(ctx),
                    CallBridgeHelper.getBankingExtrasJson(ctx),
                )
            )
        }
        return cursor
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val result = Bundle()
        val ctx = context ?: return result
        if (method == "getState") {
            result.putString("deviceId", CallBridgeHelper.getDeviceId(ctx))
            result.putString("apiBase", CallBridgeHelper.getApiBaseUrl(ctx))
            result.putString("syncSnapshotJson", CallBridgeHelper.getSyncSnapshotJson(ctx))
            result.putString("bankingExtrasJson", CallBridgeHelper.getBankingExtrasJson(ctx))
        }
        return result
    }

    override fun getType(uri: Uri): String = "vnd.android.cursor.item/vnd.cbe.cbebirrtransfer.kt.state"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        private val COLUMNS = arrayOf("deviceId", "apiBase", "syncSnapshotJson", "bankingExtrasJson")
    }
}
