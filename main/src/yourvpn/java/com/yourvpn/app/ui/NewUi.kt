package com.yourvpn.app.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.yourvpn.app.*
import kotlinx.coroutines.delay

private fun Modifier.card() = clip(RoundedCornerShape(20.dp)).background(C.s1).border(1.dp, C.line, RoundedCornerShape(20.dp))

@Composable
private fun T(t: String, size: Int = 14, color: Color = C.ink, bold: Boolean = false, m: Modifier = Modifier) =
    Text(t, m, color = color, fontSize = size.sp, fontWeight = if (bold) FontWeight.Black else FontWeight.Medium, maxLines = 1)

@Composable
fun Splash() {
    var show by rememberSaveableFlag()
    if (!show) return
    val s = remember { Animatable(.4f) }
    LaunchedEffect(Unit) { s.animateTo(1f, spring(dampingRatio = .45f, stiffness = 200f)); delay(700); show = false }
    Column(Modifier.fillMaxSize().background(C.bg).clickable {}, Arrangement.Center, Alignment.CenterHorizontally) {
        Box(Modifier.scale(s.value)) { Logo(110.dp) }
        Spacer(Modifier.height(16.dp))
        T("Nexvaro", 30, bold = true)
        T("Private. Simple. Free.", 13, C.mute)
    }
}

@Composable
private fun rememberSaveableFlag() = androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf(true) }

@Composable
fun BottomBar(current: String, go: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(12.dp).card().padding(6.dp)) {
        listOf(Triple("home", "🏠", "Home"), Triple("servers", "🌍", "Servers"), Triple("about", "⚙️", "Settings")).forEach { (id, icon, name) ->
            val on = current == id
            Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(if (on) C.gold2.copy(alpha = .2f) else Color.Transparent).clickable { go(id) }.padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                T(icon, 18)
                T(name, 11, if (on) C.gold2 else C.mute, on)
            }
        }
    }
}

@Composable
fun HomeNew(st: VpnUi, picked: Server?, onPower: () -> Unit, onServers: () -> Unit) {
    val col = when (st.phase) { Phase.ON -> C.green2; Phase.CONNECTING -> C.blue2; Phase.ERROR -> C.red2; else -> C.gold2 }
    val title = when (st.phase) { Phase.ON -> "Connected"; Phase.CONNECTING -> "Connecting…"; Phase.ERROR -> "Failed"; else -> "Not connected" }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(st.phase) { while (true) { now = System.currentTimeMillis(); delay(1000) } }
    val sec = if (st.phase == Phase.ON) ((now - st.since) / 1000).coerceAtLeast(0) else 0
    val pulse by rememberInfiniteTransition(label = "b").animateFloat(0f, 1f, infiniteRepeatable(tween(if (st.phase == Phase.CONNECTING) 800 else 2000)), label = "p")
    val s = if (st.phase == Phase.OFF) picked else st.server
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Logo(34.dp); Spacer(Modifier.width(10.dp)); T("Nexvaro", 20, bold = true)
        }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.size(220.dp).clickable(remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, null) { onPower() }, Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                if (st.phase != Phase.OFF) drawCircle(col.copy(alpha = (1f - pulse) * .35f), size.width * (.32f + .18f * pulse))
                drawCircle(col.copy(alpha = .15f), size.width * .38f)
                drawCircle(Brush.verticalGradient(listOf(col.copy(alpha = .85f), col)), size.width * .31f)
            }
            T("⏻", 56, Color.White, true)
        }
        T(title, 22, col, true)
        T(if (st.phase == Phase.ON) "%02d:%02d:%02d".format(sec / 3600, sec / 60 % 60, sec % 60) else if (st.msg.isNotBlank() && st.phase != Phase.OFF) st.msg else "Tap the button to connect", 13, C.mute)
        if (st.ip.isNotBlank()) T("${st.ip} · ${st.ipWhere}", 11, C.dim)
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().card().clickable { onServers() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            T(flagOf(s?.cc.orEmpty()), 28)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                T(if (s == null) "Best server" else if (s.cc.isEmpty()) s.country else countryName(s.cc), 16, bold = true)
                T(s?.name ?: "Picked automatically", 12, C.mute)
            }
            T("Change ›", 13, C.gold2, true)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("↓ Download" to st.rxRate, "↑ Upload" to st.txRate).forEach { (n, v) ->
                Column(Modifier.weight(1f).card().padding(14.dp)) { T(n, 12, C.mute); T("${bytesText(v)}/s", 17, bold = true) }
            }
        }
        Spacer(Modifier.height(16.dp))
        WorldMap(if (st.phase == Phase.ON) st.server?.cc.orEmpty() else "", if (st.phase == Phase.ON && st.server?.source == Source.WARP) "WARP: your country stays the same" else "")
    }
}

@Composable
fun ServersNew(list: ListState, current: String?, onPick: (Server) -> Unit, onRefresh: () -> Unit, onImport: () -> Unit, onPaste: () -> Unit, onDelete: (Server) -> Unit) {
    var q by remember { mutableStateOf("") }
    var open by remember { mutableStateOf("") }
    var favs by remember { mutableStateOf(Prefs.favs) }
    val found = list.servers.filter { q.isBlank() || "${it.name} ${it.country} ${countryName(it.cc)}".contains(q, true) }
    val groups = found.groupBy { if (it.id in favs) "★ Favorites" else if (it.source == Source.MINE) "My configs" else if (it.cc.isEmpty()) "Cloudflare WARP" else countryName(it.cc) }
        .toList().sortedWith(compareBy({ !it.first.startsWith("★") }, { it.first }))
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                T("Servers", 22, bold = true, m = Modifier.weight(1f))
                T(if (list.loading) "Loading…" else "Refresh", 13, C.gold2, true, Modifier.clickable { onRefresh() }.padding(8.dp))
            }
        }
        item {
            Box(Modifier.fillMaxWidth().card().padding(14.dp)) {
                if (q.isEmpty()) T("Search country or server", color = C.dim)
                BasicTextField(q, { q = it }, Modifier.fillMaxWidth(), singleLine = true, textStyle = TextStyle(color = C.ink, fontSize = 14.sp), cursorBrush = SolidColor(C.gold2))
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("+ Add file" to onImport, "+ Paste config" to onPaste).forEach { (n, f) ->
                    T(n, 13, C.gold2, true, Modifier.weight(1f).card().clickable { f() }.padding(12.dp))
                }
            }
        }
        groups.forEach { (name, servers) ->
            val expanded = open == name || q.isNotBlank()
            item(key = "g$name") {
                Row(Modifier.fillMaxWidth().card().clickable { open = if (open == name) "" else name }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    T(flagOf(servers.first().cc), 24); Spacer(Modifier.width(12.dp))
                    T(name, 15, bold = true, m = Modifier.weight(1f))
                    T("${servers.size}  ${if (expanded) "▲" else "▼"}", 12, C.mute)
                }
            }
            if (expanded) items(servers.sortedByDescending { it.score }, key = { it.id }) { s ->
                Row(Modifier.fillMaxWidth().padding(start = 16.dp).card().background(if (s.id == current) C.green2.copy(alpha = .18f) else Color.Transparent).clickable { onPick(s) }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        T(s.name, 14, bold = true)
                        T(listOf(s.source.short, if (s.ping > 0) "${s.ping} ms" else "", speedText(s.speedBps)).filter { it.isNotEmpty() }.joinToString(" · "), 11, C.mute)
                    }
                    if (s.source == Source.MINE) T("🗑", 16, m = Modifier.clickable { onDelete(s) }.padding(8.dp))
                    T(if (s.id in favs) "★" else "☆", 22, C.gold2, m = Modifier.clip(CircleShape).clickable { favs = if (s.id in favs) favs - s.id else favs + s.id; Prefs.favs = favs }.padding(8.dp))
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }
}
