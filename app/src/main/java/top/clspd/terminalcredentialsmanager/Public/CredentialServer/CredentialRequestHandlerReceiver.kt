package top.clspd.terminalcredentialsmanager.Public.CredentialServer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import top.clspd.terminalcredentialsmanager.Shared.CredentialServer.CredentialRequestHandler

class CredentialRequestHandlerReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if ("top.clspd.terminalcredentialsmanager.intent.action.REQUEST_BINDER" == intent.action) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext

            Thread({
                try {
                    CredentialRequestHandler.handleRequest(appContext, intent)
                } catch (e: Throwable) {
                    Log.e(
                        "CredentialRequestHandlerReceiver",
                        "Failed to handle request",
                        e
                    )
                } finally {
                    pendingResult.finish()
                }
            }, "CredentialRequestHandlerWorker").start()
        }
    }
}