package com.example.lab4

import android.app.Application
import android.content.Context
import androidx.lifecycle.ViewModelProvider.NewInstanceFactory.Companion.instance

class MyApplication : Application() {
    init{
        instance = this
    }
    companion object{
        private var instance : MyApplication? = null
        val context
            get()=applicationContext()

        private fun applicationContext(): Context {
            return instance!!.applicationContext
        }
    }
}