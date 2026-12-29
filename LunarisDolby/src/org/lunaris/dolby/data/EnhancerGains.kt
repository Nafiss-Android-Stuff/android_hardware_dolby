/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lunaris.dolby.data

import kotlin.math.roundToInt

internal object EnhancerGains {

    const val BAND_COUNT = 20
    private const val MAX_BAND_GAIN = 150
    private const val MAX_BOOST = 60

    private const val LEGACY_BASS_MULTIPLIER = 1.4f
    private const val LEGACY_MID_MULTIPLIER = 1.3f
    private const val LEGACY_TREBLE_MULTIPLIER = 1.5f

    private val MID_BANDS = 5..13
    private val TREBLE_BANDS = 14..19

    private val BASS_CURVES = listOf(
        floatArrayOf(1.00f, 1.00f, 0.95f, 0.90f, 0.80f, 0.70f, 0.55f, 0.40f, 0.25f, 0.15f),
        floatArrayOf(1.20f, 1.15f, 1.05f, 0.90f, 0.70f, 0.55f, 0.40f, 0.25f, 0.10f, 0.05f),
        floatArrayOf(
            0.90f, 0.95f, 1.00f, 1.00f, 0.90f, 0.75f, 0.60f, 0.45f, 0.30f, 0.20f, 0.10f, 0.05f
        )
    )

    fun apply(base: IntArray, bass: Int, bassCurve: Int, mid: Int, treble: Int): IntArray {
        val curve = bassCurve(bassCurve)
        val curvePeak = curve.max()
        return IntArray(base.size) { band ->
            val bassLevel = bass * curve.getOrElse(band) { 0f } / curvePeak
            val midLevel = if (band in MID_BANDS) mid else 0
            val trebleLevel = if (band in TREBLE_BANDS) treble else 0
            val level = maxOf(bassLevel, midLevel.toFloat(), trebleLevel.toFloat())
            val boost = (level * MAX_BOOST / 100f).roundToInt()
            (base[band] + boost).coerceIn(-MAX_BAND_GAIN, MAX_BAND_GAIN)
        }
    }

    fun removeLegacyBoost(
        gains: IntArray, bass: Int, bassCurve: Int, mid: Int, treble: Int
    ): IntArray {
        val curve = bassCurve(bassCurve)
        return IntArray(gains.size) { band ->
            var boost = (bass * LEGACY_BASS_MULTIPLIER * curve.getOrElse(band) { 0f }).toInt()
            if (band in MID_BANDS) boost += (mid * LEGACY_MID_MULTIPLIER).toInt()
            if (band in TREBLE_BANDS) boost += (treble * LEGACY_TREBLE_MULTIPLIER).toInt()
            (gains[band] - boost).coerceIn(-MAX_BAND_GAIN, MAX_BAND_GAIN)
        }
    }

    private fun bassCurve(index: Int): FloatArray = BASS_CURVES.getOrElse(index) { BASS_CURVES[0] }
}
