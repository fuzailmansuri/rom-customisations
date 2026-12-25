// Chrome style for Quick Settings and the island. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.gestures.verticalDrag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private const val M = ChromeGrid.EDGE

/** Positions in dp for a screen [w] wide and [tall] high. Sideways, the header and choices stand beside the tiles. */
class ChromeGrid(val w: Float, private val tall: Float) {
    val land = w > tall
    val top = if (land) 60f else (tall - 696f).coerceIn(56f, 104f)
    val a = if (land) top else top + 72f
    val cols = if (land) 8 else 4
    val rows = if (land) 4 else 7
    /** The header and the choices. */
    val side = if (land) 272f else w - 2 * EDGE
    val x0 = if (land) EDGE + side + 24f else EDGE
    val c = (w - EDGE - x0 - (cols - 1) * GAP) / cols
    /** A place is square, so small tiles line up with the edges of wide ones. Rows get shorter when the screen can't show them all. */
    val unit = ((tall - a - 24f - (rows - 1) * GAP) / rows).coerceIn(48f, minOf(c, 92f))
    fun option(i: Int) = tall - 24f - (3 - i) * 52f
    /** How far the tiles shrink for editing, so [used] rows stay clear of the choices. */
    fun shrink(used: Int) = if (land) 1f else ((option(0) - 16f - a) / (used * unit + (used - 1) * GAP)).coerceIn(.5f, .84f)
    fun sheet(s: Sheet): Rect {
        if (s == Sheet.Bright || s == Sheet.Vol) {
            // The big slider, with room under it for its options.
            val h = minOf(360f, tall - a - 144f); val half = if (s == Sheet.Bright) 58f else minOf(45f, (w - 2 * EDGE - 32f) / 6)
            return Rect(w / 2 - half, a + 8f, w / 2 + half, a + 8f + h)
        }
        val want = when (s) { Sheet.Media -> 526f; Sheet.Wifi -> 104f + 5 * 58f; else -> 104f + 4 * 58f }
        val room = tall - a - 16f
        // Without room for the whole player it ends under its buttons.
        val h = if (want <= room) want else if (s == Sheet.Media) minOf(room, 300f) else room
        return Rect(x0, a, if (land) x0 + 440f else w - EDGE, a + h)
    }

    companion object { const val EDGE = 24f; const val GAP = 14f }
}

/** Pull anywhere to open or close. Children that handle a drag themselves win. */
fun Modifier.panelPull(st: ChromeState): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        val q0 = st.q.value; val m0 = st.m.value
        var total = 0f
        val first = awaitVerticalTouchSlopOrCancellation(down.id) { c, _ -> if (q0 > 0f || c.position.y > down.position.y) c.consume() } ?: return@awaitEachGesture
        val sheet = st.sheet != null
        val vt = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
        if (st.card) st.expand(false)
        var last = first.position.y
        verticalDrag(first.id) { c ->
            vt.addPosition(c.uptimeMillis, c.position)
            total += (c.position.y - last) / density; last = c.position.y; c.consume()
            st.go { if (sheet) st.m.snapTo(c01(m0 - abs(total) / 260f)) else st.q.snapTo(c01(q0 + total / 380f)) }
        }
        val v = vt.calculateVelocity().y / density
        if (sheet) { if (st.m.value > .65f && abs(v) < 500f) st.keepSheet() else st.closeSheet(-abs(v) / 260f) }
        else st.openPanel(st.q.value + v / 380f * .16f > .5f, v / 380f)
    }
}

/** Entrance: each row follows the pull a touch later, then everything stops together. */
internal fun Modifier.enter(st: ChromeState, row: () -> Int, press: Anim? = null, focus: Sheet? = null) = graphicsLayer {
    compositingStrategy = CompositingStrategy.ModulateAlpha
    val r = row()
    val t = c01(st.q.value * 1.4f - r * .05f)
    val m = c01(st.m.value); val mine = focus != null && st.sheet == focus
    translationY = -(1f - t) * (40f + r * 3f).dp.toPx()
    val k = mix(.94f, 1f, t) * (press?.value ?: 1f) * if (mine) 1f else 1f - m * .05f
    scaleX = k; scaleY = k
    alpha = if (mine && st.m.value > .01f) 0f else c01(t * 1.2f) * if (st.sheet == Sheet.Bright || st.sheet == Sheet.Vol) c01(1f - m * 1.5f) else 1f - m * .8f
}

@Composable
fun ChromePanel(st: ChromeState, grid: ChromeGrid, art: ImageBitmap, time: String, date: String, levels: Map<String, Anim>) {
    val shown by remember { derivedStateOf { st.q.value > 0f } }
    val c = LocalChrome.current
    // Kept composed, so the first pull has nothing left to build.
    Box(Modifier.fillMaxSize().graphicsLayer { alpha = if (shown) 1f else 0f; compositingStrategy = CompositingStrategy.ModulateAlpha }) {
        Box(Modifier.offset(M.dp, grid.top.dp).size(grid.side.dp, 56.dp).enter(st, { 0 })) {
            // Larger text grows upwards, into the space over the clock.
            Column(Modifier.align(Alignment.BottomStart).wrapContentHeight(Alignment.Bottom, unbounded = true)) { Label(time, 34f, { c.text }, weight = FontWeight.SemiBold, spacing = -1f); Box { Label(date, 13f, { c.soft }, Modifier.graphicsLayer { alpha = 1f - c01(st.saying.value) }); Label(st.said, 13f, { c.text }, Modifier.graphicsLayer { alpha = c01(st.saying.value) }, FontWeight.SemiBold) } }
        }
        val editing by remember { derivedStateOf { st.e.value > .01f } }
        Row(Modifier.offset(M.dp, (grid.top + if (grid.land) 66f else 12f).dp).width(grid.side.dp).enter(st, { 0 }), Arrangement.spacedBy(8.dp, if (grid.land) Alignment.Start else Alignment.End)) {
            if (editing) Pill("Reset", { 0f }, Modifier.graphicsLayer { alpha = c01(st.e.value) }) { st.layout.reset() }
            Pill(if (st.edit) "Done" else "Edit", { st.e.value }) { st.setEditing(!st.edit) }
        }
        ChromeTiles(st, grid, art, levels)
        if (editing) Box(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.ModulateAlpha; alpha = c01(st.e.value); translationY = (1f - st.e.value) * 60.dp.toPx() }) {
            Choices(st, grid, grid.option(0), "corners", Corners.entries.map { it.name }, ChromeLook.corners.ordinal) { st.shape(Corners.entries[it]) }
            Choices(st, grid, grid.option(1), "finish", Finish.entries.map { it.name }, ChromeLook.finish.ordinal) { ChromeLook.finish = Finish.entries[it]; st.onChoice() }
            Choices(st, grid, grid.option(2), "motion", Feel.entries.map { it.name }, ChromeMotion.feel.ordinal) { ChromeMotion.feel = Feel.entries[it]; st.onChoice() }
        }
    }
}

private fun Modifier.glassAt(dp: Offset, radius: Dp, on: () -> Float = { 0f }): Modifier = composed {
    val d = LocalDensity.current.density
    chromeGlass({ dp * d }, radius, on)
}

@Composable
internal fun onAnim(on: Boolean): Anim {
    val a = remember { Animatable(if (on) 1f else 0f) }
    LaunchedEffect(on) { a.animateTo(if (on) 1f else 0f, ChromeMotion.follow) }
    return a
}

val Nets = mapOf(
    Sheet.Wifi to listOf("Orbit 5G" to "Connected", "Orbit" to "Saved", "Studio guest" to "Open", "Harbour Cafe" to "Password needed", "Printer 4F" to "Password needed"),
    Sheet.Bt to listOf("Earbuds" to "88% battery", "Desk speaker" to "Saved", "Car" to "Saved", "Watch" to "Saved"),
)

@Composable
private fun Pill(text: String, on: () -> Float, modifier: Modifier = Modifier, tap: () -> Unit) {
    val c = LocalChrome.current
    Box(modifier.height(44.dp).pressable(text, .93f, onTap = tap).clip(TileShape(ChromeLook.corners.share)).drawBehind { drawRect(c.text.copy(alpha = .14f)); drawRect(c.fill(size), alpha = c01(on())) }.padding(horizontal = 18.dp), Alignment.Center) {
        Label(text, 14f, { lerp(c.text, c.onText, c01(on())) }, weight = FontWeight.SemiBold)
    }
}

/** A row of choices with a thumb that slides to the one picked. */
@Composable
private fun Choices(st: ChromeState, grid: ChromeGrid, y: Float, what: String, names: List<String>, at: Int, pick: (Int) -> Unit) {
    val c = LocalChrome.current; val p = Offset(M, y); val w = grid.side; val seg = (w - 8f) / names.size
    val x = remember { Animatable(at.toFloat()) }
    LaunchedEffect(at) { x.animateTo(at.toFloat(), ChromeMotion.shape) }
    Box(Modifier.offset(p.x.dp, p.y.dp).size(w.dp, 44.dp).glassAt(p, (44f * st.cap.targetValue).dp)) {
        Box(Modifier.offset(4.dp, 4.dp).size(seg.dp, 36.dp).graphicsLayer { translationX = (x.value * seg).dp.toPx() }.clip(TileShape(ChromeLook.corners.share)).drawBehind { drawRect(c.fill(size)) })
        Row(Modifier.padding(horizontal = 4.dp).fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            names.forEachIndexed { i, n ->
                Box(Modifier.width(seg.dp).height(44.dp).semantics { selected = at == i }.pressable("$n $what", .95f) { if (at != i) { pick(i); st.buzz(Buzz.Click) } }, Alignment.Center) {
                    Label(n, 14f, { lerp(c.text, c.onText, c01(1f - abs(x.value - i))) }, weight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** One surface that grows from the tile. Its box never changes size, only its outline does. */
@Composable
fun ChromeSheet(st: ChromeState, grid: ChromeGrid, art: ImageBitmap, levels: Map<String, Anim>) {
    val kind = st.sheet ?: return
    // A tap beside it closes it, and never reaches the dimmed tiles behind.
    if (!st.closing) Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { st.closeSheet() } })
    if (kind == Sheet.Bright || kind == Sheet.Vol) { BigLevel(st, grid, kind, levels); return }
    val g = LocalGlass.current; val c = LocalChrome.current
    val id = when (kind) { Sheet.Wifi -> "wifi"; Sheet.Bt -> "bt"; else -> "media" }
    val from = remember(kind, grid) { st.layout.faceOnScreen(id) }; val to = grid.sheet(kind)
    val r0 = st.layout.radius(st.layout.tile(id), from.size); val r1 = cardCorner(80f, st.cap.targetValue) * 1.26f
    val box = Rect(minOf(from.left, to.left), minOf(from.top, to.top), maxOf(from.right, to.right), to.bottom + 24f)
    val a = from.translate(-box.left, -box.top); val z = to.translate(-box.left, -box.top)
    val lit = kind != Sheet.Media && st.on[id] == true
    fun outline(m: Float, d: Float) = Rect(mix(a.left, z.left, m) * d, mix(a.top, z.top, m) * d, mix(a.right, z.right, m) * d, mix(a.bottom, z.bottom, m) * d)
    Box(
        Modifier.offset(box.left.dp, box.top.dp).size(box.width.dp, box.height.dp)
            .graphicsLayer { val m = st.m.value; clip = true; shape = MovingShape(outline(m, density), mix(r0, r1, c01(m)) * density); alpha = c01(st.q.value * 2f - 1f)
                scaleX = mix(st.from, 1f, c01(m * 2f)); scaleY = scaleX; transformOrigin = TransformOrigin(a.center.x / box.width, a.center.y / box.height) }
            .drawWithContent {
                surface(g, c, Offset(box.left, box.top) * density)
                drawContent()
                val m = st.m.value; if (!c.solid) rim(outline(m, density), mix(r0, r1, c01(m)) * density, if (lit) c01(m * 3f) else 1f)
            }
            .then(if (st.closing) Modifier else Modifier.pointerInput(Unit) { detectTapGestures { } })
    ) { if (kind == Sheet.Media) Player(st, art, a, z) else Networks(st, kind, a, z, r0, r1) }
}

private fun Modifier.travel(st: ChromeState, x0: Float, y0: Float, x1: Float, y1: Float, k0: Float = 1f, k1: Float = 1f) = graphicsLayer {
    val m = st.m.value
    transformOrigin = TransformOrigin(0f, 0f)
    translationX = mix(x0, x1, m).dp.toPx(); translationY = mix(y0, y1, m).dp.toPx()
    scaleX = mix(k0, k1, m); scaleY = scaleX
}

private fun Modifier.arrive(st: ChromeState, from: Float) = graphicsLayer { compositingStrategy = CompositingStrategy.ModulateAlpha; val m = st.m.value; alpha = c01((m - from) / .45f); translationY = (1f - c01(m)) * -28.dp.toPx() }

@Composable
private fun Player(st: ChromeState, art: ImageBitmap, a: Rect, z: Rect) {
    val c = LocalChrome.current; val t = { c.text }; val s = { c.soft }
    // Only the tall tile already shows the line and the buttons; from a smaller one they arrive.
    val full = a.height > 100f; val drop = if (full) 14f else 18f
    fun late() = if (full) 1f else c01((st.m.value - .4f) / .4f)
    Image(art, "Close music player", Modifier.travel(st, a.left + 14f, a.top + drop, 20f, 20f, 44f / 128f).size(128.dp).pressable("Close", 1f) { st.closeSheet() }.clip(TileShape(minOf(ChromeLook.corners.share, .25f))))
    Column(Modifier.travel(st, a.left + 68f, a.top + drop + 3f, 166f, 56f, 1f, 1.28f).width(((z.width - 186f) / 1.28f).dp)) { Label("Silver Orbit", 15f, t, weight = FontWeight.SemiBold); Label("Halden and the Night Ferry", 13f, s) }
    val w0 = a.width - 28f; val w1 = z.width - 40f
    // The line keeps its thickness: only its length follows.
    Box(Modifier.graphicsLayer { val m = st.m.value; alpha = late(); transformOrigin = TransformOrigin(0f, 0f); translationX = mix(a.left + 14f, 20f, m).dp.toPx(); translationY = mix(a.top + 76f, 168f, m).dp.toPx(); scaleX = mix(w0 / w1, 1f, m) }.width(w1.dp)) { Progress(st, t, Modifier.fillMaxWidth()) }
    val gap = (a.width - 72f) / 2
    listOf("prev", "play", "next").forEachIndexed { i, k -> Box(Modifier.travel(st, a.left + 14f + i * gap, a.bottom - 54f, z.width / 2 - 30.8f + (i - 1) * 88f, 226f, 1f, 1.4f).graphicsLayer { alpha = late() }.size(44.dp).pressable(k, .82f) { st.media(k) }, Alignment.Center) { Glyph(if (k == "play" && st.playing) "pause" else k, t) } }
    Row(Modifier.offset(20.dp, 194.dp).width(w1.dp).arrive(st, .45f), Arrangement.SpaceBetween) { Label(clock(st.pos.toInt()), 12f, s); Label(clock(st.len.toInt()), 12f, s) }
    Column(Modifier.offset(20.dp, 312.dp).width(w1.dp).arrive(st, .5f)) {
        Label("Playing on", 13f, s, weight = FontWeight.SemiBold); Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Earbuds", "Desk speaker", "This phone").forEachIndexed { i, n ->
                val on = onAnim(st.output == i)
                Box(Modifier.height(44.dp).pressable(n) { st.output = i; st.buzz(Buzz.Click) }.clip(TileShape(ChromeLook.corners.share)).drawBehind { drawRect(c.text.copy(alpha = .12f)); drawRect(c.fill(size), alpha = c01(on.value)) }.padding(horizontal = 14.dp), Alignment.Center) { Label(n, 13f, { lerp(c.text, c.onText, c01(on.value)) }, weight = FontWeight.SemiBold) }
            }
        }
        Spacer(Modifier.height(14.dp)); Label("Up next", 13f, s, weight = FontWeight.SemiBold); Spacer(Modifier.height(4.dp))
        for ((n, by, d) in listOf(Triple("Low Tide Signal", "Halden and the Night Ferry", "4:02"), Triple("Glass Harbour", "Ines Varga", "3:27"))) Row(Modifier.height(50.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            Box(Modifier.size(38.dp).clip(TileShape(minOf(ChromeLook.corners.share, .28f))).drawBehind { drawRect(Brush.linearGradient(if (by[0] == 'H') listOf(Color(0xFF5D78C9), Color(0xFF0D2466)) else listOf(Color(0xFFD9D4D0), Color(0xFF6F7692)))) })
            Column(Modifier.weight(1f)) { Label(n, 15f, t, weight = FontWeight.SemiBold); Label(by, 13f, s) }; Label(d, 13f, s)
        }
    }
}

@Composable
private fun Networks(st: ChromeState, kind: Sheet, a: Rect, z: Rect, r0: Float, r1: Float) {
    val c = LocalChrome.current; val t = { c.text }; val s = { c.soft }; val id = if (kind == Sheet.Wifi) "wifi" else "bt"; val list = Nets.getValue(kind); val sel = st.net[kind] ?: 0
    // The tile keeps its own surface and colours and becomes the header; only the list is new.
    val lit = st.on[id] == true; val on = onAnim(lit); val inset = 8f
    Box(Modifier.size(z.width.dp, 96.dp).drawBehind {
        val m = st.m.value; val o = c01(on.value); val d = density
        val r = Rect(mix(a.left, inset, m) * d, mix(a.top, inset, m) * d, mix(a.right, z.width - inset, m) * d, mix(a.bottom, 84f, m) * d)
        val k = mix(r0, if (st.cap.value > .4f) 38f else r1 * .8f, c01(m)) * d; val path = Path()
        if (o < .995f) { path.smooth(r, k); drawPath(path, c.text.copy(alpha = .10f * c01(m))) }
        if (o > .005f) translate(r.left, r.top) { path.smooth(Rect(Offset.Zero, r.size), k); drawPath(path, c.fill(r.size), o) }
    })
    Row(Modifier.travel(st, a.left + if (a.width < 80f) (a.width - 24f) / 2 else 14f, a.top + (a.height - 80f) / 2, inset + 14f, 6f).size((z.width - 2 * inset - 28f).dp, 80.dp).semantics { stateDescription = if (lit) "On" else "Off" }.pressable(if (id == "wifi") "Wi-Fi" else "Bluetooth", .98f) { st.toggle(id) }, verticalAlignment = Alignment.CenterVertically) {
        Glyph(id, { lerp(c.text, c.onText, c01(on.value)) }); Spacer(Modifier.width(12.dp))
        Column(Modifier.graphicsLayer { alpha = if (a.width < 80f) c01((st.m.value - .2f) / .4f) else 1f }) { Label(if (id == "wifi") "Wi-Fi" else "Bluetooth", 15f, { lerp(c.text, c.onText, c01(on.value)) }, weight = FontWeight.SemiBold); Label(if (lit) list[sel].first else "Off", 13f, { lerp(c.soft, c.onText.copy(alpha = .75f), c01(on.value)) }) }
    }
    Column(Modifier.offset(8.dp, 92.dp).size((z.width - 16f).dp, (z.height - 96f).dp).arrive(st, .3f).then(if (z.height < 100f + list.size * 58f) Modifier.verticalScroll(rememberScrollState()) else Modifier)) {
        list.forEachIndexed { i, (n, d) ->
            val on = onAnim(i == sel)
            Row(Modifier.height(58.dp).fillMaxWidth().pressable(n, .97f) { st.net[kind] = i; if (st.on[id] != true) st.toggle(id) else st.buzz(Buzz.Click) }.clip(TileShape(minOf(ChromeLook.corners.share, .375f))).drawBehind { drawRect(c.text.copy(alpha = .14f * c01(on.value))) }.padding(horizontal = 14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Glyph(id, t); Column(Modifier.weight(1f)) { Label(n, 15f, t, weight = FontWeight.SemiBold); Label(d, 13f, s) }
                Glyph("ok", { c.text.copy(alpha = c01(on.value)) })
            }
        }
    }
}

private fun Modifier.slide(st: ChromeState, v: Anim, high: () -> Float) = pointerInput(v) {
    awaitEachGesture {
        val down = awaitFirstDown(); down.consume(); var end = false; var raw = v.value
        drag(down.id) { ch ->
            raw -= ch.positionChange().y / density / high(); ch.consume(); val x = c01(raw)
            val atEnd = x == 0f || x == 1f; if (atEnd && !end) st.buzz(Buzz.Edge); end = atEnd; raw = raw.coerceIn(-.1f, 1.1f)
            st.go { v.snapTo(x) }
        }
    }
}

/** The slider tile itself, grown to the middle of the screen, with its options around it. */
@Composable
private fun BigLevel(st: ChromeState, grid: ChromeGrid, kind: Sheet, levels: Map<String, Anim>) {
    val g = LocalGlass.current; val c = LocalChrome.current; val id = if (kind == Sheet.Bright) "bright" else "vol"; val v = levels.getValue(id)
    val tile = st.layout.tile(id); val a = remember(kind, grid) { st.layout.faceOnScreen(id) }; val z = grid.sheet(kind); val across = tile.w > tile.h
    val box = Rect(minOf(a.left, z.left), minOf(a.top, z.top), maxOf(a.right, z.right), maxOf(a.bottom, z.bottom)); val path = remember { Path() }
    fun now(m: Float) = Rect(mix(a.left, z.left, m), mix(a.top, z.top, m), mix(a.right, z.right, m), mix(a.bottom, z.bottom, m)).translate(-box.left, -box.top)
    Box(
        Modifier.offset(box.left.dp, box.top.dp).size(box.width.dp, box.height.dp)
            .graphicsLayer { alpha = c01(st.q.value * 2f - 1f); scaleX = mix(st.from, 1f, c01(st.m.value * 2f)); scaleY = scaleX; transformOrigin = TransformOrigin((a.center.x - box.left) / box.width, (a.center.y - box.top) / box.height) }
            .drawBehind {
                val m = st.m.value; val n = now(m); val d = density; val r = Rect(n.left * d, n.top * d, n.right * d, n.bottom * d); val k = r.minDimension * st.cap.value; val x = c01(v.value)
                path.smooth(r, k)
                clipPath(path) { translate(r.left, r.top) {
                    surface(g, c, Offset(box.left * d + r.left, box.top * d + r.top), r.size)
                    // A slider that lay on its side stands up as it grows.
                    val side = if (across) 1f - c01(m * 1.6f) else 0f
                    if (side < 1f) drawRect(c.fill(r.size), Offset(0f, r.height * (1 - x)), Size(r.width, r.height * x), 1f - side)
                    if (side > 0f) drawRect(c.fill(r.size), size = Size(r.width * x, r.height), alpha = side)
                } }
                if (!c.solid) rim(r, k)
            }
    ) {
        Glyph(if (kind == Sheet.Bright) "sun" else "vol", { lerp(c.text, c.onText, c01((v.value - .12f) / .06f)) }, Modifier.graphicsLayer {
            val m = st.m.value; val n = now(m); val x0 = if (across) a.left - box.left + 29f else a.center.x - box.left; val y0 = if (across) a.center.y - box.top else a.bottom - box.top - 31f
            translationX = (mix(x0, n.center.x, m) - 13f).dp.toPx(); translationY = (mix(y0, n.bottom - 40f, m) - 13f).dp.toPx(); scaleX = mix(1f, 1.35f, c01(m)); scaleY = scaleX
        }, 26.dp)
    }
    // Only the slider itself takes touches, not all the space it grew through.
    Box(Modifier.offset(z.left.dp, z.top.dp).size(z.width.dp, z.height.dp)
            .semantics { contentDescription = tile.name; progressBarRangeInfo = ProgressBarRangeInfo(v.targetValue, 0f..1f); setProgress { st.go { v.animateTo(c01(it), ChromeMotion.follow) }; true } }
            .slide(st, v) { z.height })
    if (kind == Sheet.Vol) {
        SideLevel(st, grid, "Ring", "call", levels.getValue("ring"), z, -1, onAnim(st.on["dnd"] == true))
        SideLevel(st, grid, "Alarm", "timer", levels.getValue("alarm"), z, 1, null)
    }
    Row(Modifier.offset(0.dp, (z.bottom + 20f).dp).width(grid.w.dp).arrive(st, .45f), Arrangement.spacedBy(18.dp, Alignment.CenterHorizontally)) {
        if (kind == Sheet.Bright) {
            Option(st, "Auto", "sun", st.on["auto"] == true) { st.toggle("auto") }
            Option(st, "Dark theme", "dark", st.on["dark"] == true) { st.toggle("dark") }
            Option(st, "Night light", "night", st.on["night"] == true) { st.toggle("night") }
        } else {
            Option(st, "Silent", "dnd", st.on["dnd"] == true) { st.toggle("dnd") }
            Option(st, listOf("Earbuds", "Speaker", "Phone")[st.output], listOf("buds", "cast", "vol")[st.output], true) { st.output = (st.output + 1) % 3; st.buzz(Buzz.Click) }
            Option(st, "Captions", "msg", st.on["caption"] == true) { st.toggle("caption") }
        }
    }
}

/** The other volumes. They come out from behind the first one. */
@Composable
private fun SideLevel(st: ChromeState, grid: ChromeGrid, name: String, icon: String, v: Anim, by: Rect, dir: Int, off: Anim?) {
    val g = LocalGlass.current; val c = LocalChrome.current; val step = by.width + 16f; val path = remember { Path() }; val at = by.translate(dir * step, 0f)
    fun level() = c01(v.value) * (1f - c01(off?.value ?: 0f))
    Box(
        Modifier.offset(at.left.dp, at.top.dp).size(at.width.dp, at.height.dp)
            .graphicsLayer { val m = c01((st.m.value - .35f) / .65f); compositingStrategy = CompositingStrategy.ModulateAlpha; alpha = m; translationX = -dir * (1f - m) * 36.dp.toPx(); scaleX = mix(.9f, 1f, m); scaleY = scaleX }
            .drawBehind {
                val r = Rect(Offset.Zero, size); val k = size.minDimension * st.cap.value; val x = level(); path.smooth(r, k)
                clipPath(path) { surface(g, c, Offset(at.left, at.top) * density); drawRect(c.fill(size), Offset(0f, size.height * (1 - x)), Size(size.width, size.height * x)) }
                if (!c.solid) rim(r, k)
            }
            .semantics { contentDescription = name; progressBarRangeInfo = ProgressBarRangeInfo(v.targetValue, 0f..1f); setProgress { st.go { v.animateTo(c01(it), ChromeMotion.follow) }; true } }
            .slide(st, v) { at.height },
        Alignment.BottomCenter,
    ) { Glyph(icon, { lerp(c.text, c.onText, c01((level() - .12f) / .06f)) }, Modifier.padding(bottom = 24.dp), 32.dp) }
}

@Composable
private fun Option(st: ChromeState, name: String, icon: String, on: Boolean, tap: () -> Unit) {
    val c = LocalChrome.current; val lit = onAnim(on)
    Column(Modifier.width(88.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(Modifier.size(64.dp).semantics { stateDescription = if (on) "On" else "Off" }.pressable(name, .9f, onTap = tap).clip(TileShape(ChromeLook.corners.share)).drawBehind { drawRect(if (c.solid) c.wash[0] else c.text.copy(alpha = .14f)); drawRect(c.fill(size), alpha = c01(lit.value)) }, Alignment.Center) {
            Glyph(icon, { lerp(c.text, c.onText, c01(lit.value)) }, size = 27.dp)
        }
        Label(name, 13f, { c.text })
    }
}
