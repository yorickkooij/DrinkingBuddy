package com.example.drinkingbuddy.complication

import android.content.ComponentName
import android.graphics.Color
import android.graphics.drawable.Icon
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.ShortTextComplicationData
import androidx.wear.watchface.complications.data.ComplicationText
import androidx.wear.watchface.complications.datasource.ComplicationDataSourceService
import androidx.wear.watchface.complications.datasource.ComplicationRequest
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
            val color = when {
                bac > 0.5f -> Color.parseColor("#FF4081")
                bac > 0.2f -> Color.parseColor("#F39C12")
                else -> Color.parseColor("#2ECC71")
            }
            val bacText = "$bac‰"
            val data = ShortTextComplicationData.Builder(
                text = ComplicationText.plainText(bacText),
                contentDescription = ComplicationText.plainText("Blood alcohol concentration")
            ).setTitle(null)
             .setTextColor(color)
             .build()
            listener.onComplicationData(data)
        }
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return ShortTextComplicationData.Builder(
            text = ComplicationText.plainText("0.00‰"),
            contentDescription = ComplicationText.plainText("Blood alcohol concentration")
        ).build()
    }
}
