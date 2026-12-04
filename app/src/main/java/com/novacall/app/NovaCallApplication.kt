package com.novacall.app

import android.app.Application
import androidx.hilt.lifecycle.HiltViewModel
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NovaCallApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        // Initialize any global components here
        // Initialize DataStore, Room, etc.
    }
}