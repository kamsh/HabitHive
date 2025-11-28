package com.kamsh.habithive.util

import android.util.Log

object Logger {
    private const val TAG = "HabitHive"
    
    fun d(message: String) = Log.d(TAG, message)
    fun i(message: String) = Log.i(TAG, message)
    fun w(message: String) = Log.w(TAG, message)
    fun e(message: String, throwable: Throwable? = null) = Log.e(TAG, message, throwable)
}