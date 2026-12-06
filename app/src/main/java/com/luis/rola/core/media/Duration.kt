package com.luis.rola.core.media

/** «m:ss», o «h:mm:ss» desde una hora. */
fun formatDuration(ms: Long): String {
    val s = ms.coerceAtLeast(0) / 1000
    val h = s / 3600
    val mm = s % 3600 / 60
    val ss = (s % 60).toString().padStart(2, '0')
    return if (h > 0) "$h:${mm.toString().padStart(2, '0')}:$ss" else "$mm:$ss"
}

/** Duración total (DEC-34): se redondea una sola vez al minuto, nunca menos de «1 min»; «N h» o «N h M min» desde una hora. */
fun formatTotal(ms: Long): String {
    val min = ((ms.coerceAtLeast(0) + 30_000) / 60_000).coerceAtLeast(1)
    val h = min / 60
    val m = min % 60
    return when {
        h == 0L -> "$m min"
        m == 0L -> "$h h"
        else -> "$h h $m min"
    }
}
