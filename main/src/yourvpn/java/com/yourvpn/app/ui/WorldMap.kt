package com.yourvpn.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

fun countryName(cc: String): String = if (cc.length == 2) java.util.Locale("", cc).getDisplayCountry(java.util.Locale.ENGLISH) else cc

// Land as ovals: longitude, latitude, x radius, y radius (degrees)
private val LAND = listOf(
    intArrayOf(-105, 52, 42, 18), intArrayOf(-98, 33, 20, 12), intArrayOf(-150, 64, 15, 7), intArrayOf(-42, 73, 17, 10),
    intArrayOf(-60, -10, 21, 18), intArrayOf(-65, -36, 9, 18), intArrayOf(12, 50, 22, 12), intArrayOf(20, 8, 27, 24),
    intArrayOf(25, -20, 14, 15), intArrayOf(90, 55, 65, 20), intArrayOf(48, 27, 16, 13), intArrayOf(78, 22, 10, 14),
    intArrayOf(108, 28, 17, 15), intArrayOf(115, -2, 17, 6), intArrayOf(134, -25, 19, 12), intArrayOf(139, 37, 4, 7),
)

private val SPOT = mapOf(
    "JP" to (138 to 36), "KR" to (128 to 36), "US" to (-98 to 39), "CA" to (-106 to 56), "GB" to (-2 to 54), "DE" to (10 to 51),
    "FR" to (2 to 47), "TH" to (101 to 15), "VN" to (106 to 16), "RU" to (90 to 60), "IN" to (79 to 22), "BD" to (90 to 24),
    "AU" to (134 to -25), "RO" to (25 to 46), "ID" to (113 to -2), "TW" to (121 to 24), "CN" to (104 to 35), "SG" to (104 to 1),
    "NL" to (5 to 52), "PL" to (19 to 52), "UA" to (31 to 49), "BR" to (-52 to -10), "AR" to (-64 to -34), "ZA" to (24 to -29),
)

@Composable
fun WorldMap(cc: String, label: String) {
    val inf = rememberInfiniteTransition(label = "map")
    val pulse by inf.animateFloat(0f, 1f, infiniteRepeatable(tween(1600)), label = "p")
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(2.5f)) {
            fun at(lon: Float, lat: Float) = Offset((lon + 180f) / 360f * size.width, (80f - lat) / 140f * size.height)
            for (lat in 76 downTo -56 step 4) for (lon in -178..178 step 4) {
                val land = LAND.any { val x = (lon - it[0]).toFloat() / it[2]; val y = (lat - it[1]).toFloat() / it[3]; x * x + y * y <= 1f }
                if (land) drawCircle(C.dim.copy(alpha = .55f), size.width / 260f, at(lon.toFloat(), lat.toFloat()))
            }
            SPOT[cc]?.let {
                val p = at(it.first.toFloat(), it.second.toFloat())
                drawCircle(C.green2.copy(alpha = 1f - pulse), 6.dp.toPx() + 16.dp.toPx() * pulse, p)
                drawCircle(C.green1, 5.dp.toPx(), p)
            }
        }
        Text(label, color = C.mute, fontSize = 12.sp)
    }
}
