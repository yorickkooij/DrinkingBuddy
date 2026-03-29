package com.example.drinkingbuddy.complication

import android.app.PendingIntent
import android.content.Intent
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.PlainComplicationText
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationRequest
import com.example.drinkingbuddy.presentation.MainActivity
import com.example.drinkingbuddy.tile.TileServiceEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import java.math.RoundingMode

class BacComplicationService : ComplicationDataSourceService() {
    override fun onComplicationRequest(
        request: ComplicationRequest,
        listener: ComplicationRequestListener
    ) {
        runBlocking(Dispatchers.IO) {
            val entryPoint = EntryPointAccessors.fromApplication(applicationContext, TileServiceEntryPoint::class.java)
            val settingsRepository = entryPoint.settingsRepository()
            val seriesRepository = entryPoint.seriesRepository()
            val settings = settingsRepository.loadSettings()
            val series = seriesRepository.loadSeries()
            val bac = (10 * series.estimateBac(settings)).toBigDecimal().setScale(2, RoundingMode.HALF_UP).toFloat()

            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                putExtra("route", "register_drink")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val tapAction = PendingIntent.getActivity(
                applicationContext,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val data = ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("$bac‰").build(),
                contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
            ).setTitle(null)
             .setTapAction(tapAction)
             .build()
            listener.onComplicationData(data)
        }
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return ShortTextComplicationData.Builder(
            text = PlainComplicationText.Builder("0.00‰").build(),
            contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
        ).build()
    }
}
