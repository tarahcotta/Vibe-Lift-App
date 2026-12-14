package com.example

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

/**
 * Debug builds aren't installed from Play, so Play Integrity can't attest them.
 * The debug provider prints a token to Logcat ("DebugAppCheckProvider: Enter this debug secret...");
 * register it in Firebase console > Security > App Check > Apps > Manage debug tokens.
 */
object AppCheckProvider {
    fun factory(): AppCheckProviderFactory = DebugAppCheckProviderFactory.getInstance()
}
