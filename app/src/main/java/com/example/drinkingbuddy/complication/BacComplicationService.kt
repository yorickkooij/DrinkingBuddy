package com.example.drinkingbuddy.complication

import android.app.PendingIntent
import android.content.Intent
import android.graphics.drawable.Icon
import com.example.drinkingbuddy.R
import androidx.wear.watchface.complications.data.ComplicationData
import androidx.wear.watchface.complications.data.ComplicationType
import androidx.wear.watchface.complications.data.LongTextComplicationData
import androidx.wear.watchface.complications.data.MonochromaticImage
import androidx.wear.watchface.complications.data.MonochromaticImageComplicationData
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
    private fun iconResForBac(bac: Float): Int {
        return when {
            bac < 0.20f -> R.drawable.drink001
            bac < 0.50f -> R.drawable.drink018
            else -> R.drawable.drink036
        }
    }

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
            }
            val tapAction = PendingIntent.getActivity(
                applicationContext,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val data = when (request.complicationType) {
                ComplicationType.MONOCHROMATIC_IMAGE -> {
                    val icon = MonochromaticImage.Builder(
                        Icon.createWithResource(applicationContext, iconResForBac(bac))
                    ).build()
                    MonochromaticImageComplicationData.Builder(
                        monochromaticImage = icon,
                        contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
                    ).setTapAction(tapAction)
                        .build()
                }

                ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("BAC $bac‰").build(),
                    contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
                ).setTapAction(tapAction)
                    .build()

                else -> ShortTextComplicationData.Builder(
                    text = PlainComplicationText.Builder("$bac‰").build(),
                    contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
                ).setTitle(null)
                    .setTapAction(tapAction)
                    .build()
            }
            listener.onComplicationData(data)
        }
    }

    override fun getPreviewData(type: ComplicationType): ComplicationData? {
        return when (type) {
            ComplicationType.MONOCHROMATIC_IMAGE -> {
                val icon = MonochromaticImage.Builder(
                    Icon.createWithResource(applicationContext, R.drawable.drink001)
                ).build()
                MonochromaticImageComplicationData.Builder(
                    monochromaticImage = icon,
                    contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
                ).build()
            }

            ComplicationType.LONG_TEXT -> LongTextComplicationData.Builder(
                text = PlainComplicationText.Builder("BAC 0.00‰").build(),
                contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
            ).build()

            else -> ShortTextComplicationData.Builder(
                text = PlainComplicationText.Builder("0.00‰").build(),
                contentDescription = PlainComplicationText.Builder("Blood alcohol concentration").build()
            ).build()
        }
    }
}
