package top.clspd.terminalcredentialsmanager.Shared.CredentialServer

import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.Parcel
import android.util.Log
import top.clspd.terminalcredentialsmanager.Public.Client.CredentialBinder

object CredentialRequestHandler {

    fun handleRequest(context: Context, intent: Intent): Boolean {
        Log.i("CredentialRequestHandler", "Handling request, action = " + intent.action)

        if (intent.action != "top.clspd.terminalcredentialsmanager.intent.action.REQUEST_BINDER") {
            return false
        }

        val binder = intent.getBundleExtra("data")?.getBinder("binder") ?: return false
        val shellBinderInstance = CredentialBinder()
        val isBindSuccess = shellBinderInstance.bind(context.applicationContext, 4000)
        if (!isBindSuccess) {
            Log.e("CredentialRequestHandler", "Binder not received");
        }

        val data = Parcel.obtain()
        return try {
            if (isBindSuccess) data.writeStrongBinder(shellBinderInstance.binder)
            data.writeString(context.applicationInfo.sourceDir)
            binder.transact(1, data, null, IBinder.FLAG_ONEWAY)
            true
        } catch (e: Throwable) {
            e.printStackTrace()
            false
        } finally {
            data.recycle()
        }
    }
}