package com.yourvpn.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// Nexvaro ke rang: gehra raat jaisa peecha, sunehra (band), neela (jur raha), hara (mehfooz). Jamni koi nahi.
object C {
    var dark by mutableStateOf(true)
    val bg get() = if (dark) Color(0xFF070B14) else Color(0xFFF3F5FB)
    val bg2 get() = if (dark) Color(0xFF0B1222) else Color(0xFFE9ECF8)
    val s1 get() = if (dark) Color(0xFF111A2E) else Color(0xFFFFFFFF)
    val s2 get() = if (dark) Color(0xFF17223A) else Color(0xFFFFFFFF)
    val s3 get() = if (dark) Color(0xFF1E2B47) else Color(0xFFE4E8F4)
    val edge get() = if (dark) Color(0xFF05080F) else Color(0xFFC3CADD)
    val line get() = if (dark) Color(0xFF243352) else Color(0xFFD5DBEA)
    val ink get() = if (dark) Color(0xFFF4F7FF) else Color(0xFF101529)
    val ink2 get() = if (dark) Color(0xFFCBD5EA) else Color(0xFF2E3752)
    val mute get() = if (dark) Color(0xFF8D9BB8) else Color(0xFF586380)
    val dim get() = if (dark) Color(0xFF5F6E8C) else Color(0xFF7D88A3)

    val gold1 = Color(0xFFB9A4FF)
    val gold2 = Color(0xFF8B5CF6)
    val gold3 = Color(0xFF6D28D9)
    val goldEdge = Color(0xFF3B1A7A)

    val green1 = Color(0xFF4DF0B4)
    val green2 = Color(0xFF16C98A)
    val green3 = Color(0xFF0A9566)
    val greenEdge = Color(0xFF04563A)

    val blue1 = Color(0xFF7CC4FF)
    val blue2 = Color(0xFF3D94FF)
    val blue3 = Color(0xFF1F63D6)
    val blueEdge = Color(0xFF0D357A)

    val red1 = Color(0xFFFF8A94)
    val red2 = Color(0xFFFF4D5E)
    val red3 = Color(0xFFD62A3D)
    val redEdge = Color(0xFF7A1220)

    val yt = Color(0xFFFF2D2D)
    val ytEdge = Color(0xFF8E0E0E)
    val cyan = Color(0xFF2DE2E6)
}

// Har source ka apna rang
fun srcColor(s: com.yourvpn.app.Source): Color = when (s) {
    com.yourvpn.app.Source.VPNGATE -> C.blue2
    com.yourvpn.app.Source.VPNBOOK -> C.cyan
    com.yourvpn.app.Source.WARP -> C.gold2
    com.yourvpn.app.Source.MINE -> C.green2
}
