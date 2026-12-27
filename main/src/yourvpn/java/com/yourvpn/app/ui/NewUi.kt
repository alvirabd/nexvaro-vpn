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
import kotlinx.coroutines.launch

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
private fun TabIcon(id: String, col: Color) {
    Canvas(Modifier.size(22.dp)) {
        val u = size.width / 24f
        val line = androidx.compose.ui.graphics.drawscope.Stroke(1.9f * u, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
        fun o(x: Float, y: Float) = androidx.compose.ui.geometry.Offset(x * u, y * u)
        fun path(vararg p: Pair<Int, Int>) = androidx.compose.ui.graphics.Path().apply {
            moveTo(p[0].first * u, p[0].second * u); p.drop(1).forEach { lineTo(it.first * u, it.second * u) }
        }
        when (id) {
            "home" -> {
                drawPath(path(3 to 11, 12 to 3, 21 to 11), col, style = line)
                drawPath(path(5 to 10, 5 to 21, 10 to 21, 10 to 15, 14 to 15, 14 to 21, 19 to 21, 19 to 10), col, style = line)
            }
            "servers" -> {
                drawCircle(col, 9f * u, o(12f, 12f), style = line)
                drawOval(col, o(8f, 3f), androidx.compose.ui.geometry.Size(8f * u, 18f * u), style = line)
                drawLine(col, o(3f, 12f), o(21f, 12f), line.width)
            }
            else -> listOf(6f to 15f, 12f to 8f, 18f to 14f).forEach { (y, x) ->
                drawLine(col, o(3f, y), o(21f, y), line.width, line.cap)
                drawCircle(C.s1, 2.6f * u, o(x, y))
                drawCircle(col, 2.6f * u, o(x, y), style = line)
            }
        }
    }
}

@Composable
fun BottomBar(current: String, go: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp).card().padding(vertical = 8.dp)) {
        listOf("home" to "Home", "servers" to "Servers", "about" to "Settings").forEach { (id, name) ->
            val on = current == id
            val col by androidx.compose.animation.animateColorAsState(if (on) C.gold2 else C.mute, label = "c")
            val width by androidx.compose.animation.core.animateDpAsState(if (on) 60.dp else 36.dp, label = "w")
            Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).clickable { go(id) }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(width, 32.dp).clip(CircleShape).background(if (on) C.gold2.copy(alpha = .18f) else Color.Transparent), Alignment.Center) { TabIcon(id, col) }
                Spacer(Modifier.height(3.dp))
                T(name, 11, col, on)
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
            Canvas(Modifier.size(60.dp)) {
                val w = 6.dp.toPx()
                drawArc(Color.White, -60f, 300f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(w, cap = androidx.compose.ui.graphics.StrokeCap.Round))
                drawLine(Color.White, androidx.compose.ui.geometry.Offset(size.width / 2, -w), androidx.compose.ui.geometry.Offset(size.width / 2, size.height * .42f), w, androidx.compose.ui.graphics.StrokeCap.Round)
            }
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
        Spacer(Modifier.height(10.dp))
        Tools()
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

@Composable
fun MovingBackground() {
    val t by rememberInfiniteTransition(label = "bg").animateFloat(0f, 1f, infiniteRepeatable(tween(24000, easing = LinearEasing)), label = "t")
    Canvas(Modifier.fillMaxSize()) {
        for (i in 0 until 28) {
            val x = ((i * 0.618f) % 1f) * size.width + kotlin.math.sin((t + i / 28f) * 6.283f) * 24.dp.toPx()
            val y = (1f - (t * (1 + i % 2) + i * 0.377f) % 1f) * size.height
            val r = (2 + i % 4).dp.toPx()
            val c = if (i % 3 == 0) C.blue2 else C.gold2
            drawCircle(c.copy(alpha = .08f), r * 4, androidx.compose.ui.geometry.Offset(x, y))
            drawCircle(c.copy(alpha = .3f), r / 2, androidx.compose.ui.geometry.Offset(x, y))
        }
    }
}

@Composable
fun AdBanner() {
    androidx.compose.ui.viewinterop.AndroidView(
        modifier = Modifier.fillMaxWidth().height(50.dp),
        factory = {
            com.google.android.gms.ads.AdView(it).apply {
                setAdSize(com.google.android.gms.ads.AdSize.BANNER)
                adUnitId = "ca-app-pub-3940256099942544/6300978111" // TEST ID
                loadAd(com.google.android.gms.ads.AdRequest.Builder().build())
            }
        },
        onRelease = { it.destroy() },
    )
}

@Composable
private fun Tools() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()
    var help by remember { mutableStateOf(false) }
    var minutes by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { minutes = if (Engine.stopAt > 0) ((Engine.stopAt - System.currentTimeMillis()) / 60000 + 1).toInt() else 0 }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val tools = listOf<Pair<String, () -> Unit>>(
            "Check IP" to { scope.launch(kotlinx.coroutines.Dispatchers.IO) { Engine.checkIp() }; Unit },
            (if (minutes == 0) "Timer" else "$minutes min") to {
                minutes = when (minutes) { 0 -> 30; 30 -> 60; else -> 0 }
                Engine.stopAt = if (minutes == 0) 0 else System.currentTimeMillis() + minutes * 60_000L
            },
            "Share" to {
                val i = android.content.Intent(android.content.Intent.ACTION_SEND).setType("text/plain")
                    .putExtra(android.content.Intent.EXTRA_TEXT, "Nexvaro free VPN: https://github.com/alvirabd/nexvaro-vpn")
                ctx.startActivity(android.content.Intent.createChooser(i, "Share Nexvaro"))
            },
            "Help" to { help = true },
        )
        tools.forEach { (name, run) -> T(name, 12, C.gold2, true, Modifier.weight(1f).card().clickable { run() }.padding(vertical = 12.dp, horizontal = 6.dp).wrapContentWidth()) }
    }
    if (help) androidx.compose.material3.AlertDialog(
        onDismissRequest = { help = false }, containerColor = C.s1,
        confirmButton = { androidx.compose.material3.TextButton({ help = false }) { Text("OK", color = C.gold2) } },
        title = { Text("সাহায্য", color = C.ink) },
        text = { Text("কানেক্ট না হলে: অন্য সার্ভার বা অন্য দেশ বেছে নিন।\n\nইন্টারনেট না চললে: Disconnect করে আবার Connect করুন।\n\nbKash বা ব্যাংক অ্যাপ না চললে: Settings থেকে অ্যাপটি VPN-এর বাইরে রাখুন।\n\nফ্রি সার্ভার অন্যরা চালায়, তাই গোপন তথ্য আদান-প্রদানে সতর্ক থাকুন।", color = C.ink2) },
    )
}
