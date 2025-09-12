package com.example.drinkingbuddy

import android.Manifest
import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.annotation.RequiresPermission
import androidx.work.Worker
import androidx.work.WorkerParameters
import javax.inject.Inject

class VibrationWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : Worker(appContext, workerParams) {

    @Inject lateinit var vibrator: Vibrator

    @RequiresPermission(Manifest.permission.VIBRATE)
    override fun doWork(): Result {
        vibrator.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
        return Result.success()
    }
}