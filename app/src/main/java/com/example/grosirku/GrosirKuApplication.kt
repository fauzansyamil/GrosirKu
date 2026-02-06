package com.example.grosirku

import android.app.Application
import androidx.multidex.MultiDexApplication

/**
 * Custom Application class for GrosirKu
 * Extends MultiDexApplication to support more than 65k methods
 */
class GrosirKuApplication : MultiDexApplication() {

    override fun onCreate() {
        super.onCreate()
        // Application initialization code if needed
    }
}
