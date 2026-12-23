// Chrome style for Quick Settings and the island. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.awaitVerticalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlin.math.abs

private fun icon(id: String) = when (id) { "bright" -> "sun"; "media" -> "play"; else -> id }
private fun sheetOf(id: String) = when (id) { "wifi" -> Sheet.Wifi; "bt" -> Sheet.Bt; "media" -> Sheet.Media; "bright" -> Sheet.Bright; "vol" -> Sheet.Vol; else -> null }

/** The whole grid. It shrinks a little while being edited, to make room for the choices below it. */
@Composable
fun ChromeTiles(st: ChromeState, grid: ChromeGrid, art: ImageBitmap, levels: Map<String, Anim>) {
    val to = grid.shrink(st.layout.used); val small = remember(grid) { Animatable(to) }
    LaunchedEffect(to) { small.animateTo(to, ChromeMotion.follow) }
    Box(Modifier.fillMaxSize().graphicsLayer { val s = mix(1f, small.value, st.e.value); scaleX = s; scaleY = s; transformOrigin = TransformOrigin(.5f, grid.a.dp.toPx() / size.height) }) {
        for (t in st.layout.tiles.sortedBy { it.id }) key(t.id) { TileView(st, grid, t, art, levels[t.id]) }
    }
}

@Composable
private fun TileView(st: ChromeState, grid: ChromeGrid, t: Tile, art: ImageBitmap, level: Anim?) {
    val editing by remember { derivedStateOf { st.e.value > .01f } }
    if (t.hidden && !editing) return
    val c = LocalChrome.current; val press = remember { Animatable(1f) }; val on = st.on[t.id] == true; val lit = onAnim(on); val sheet = sheetOf(t.id)
    val small = t.hidden || t.w == 1 && t.kind != Kind.Level
    Box(
        Modifier.zIndex(if (t.held) 2f else 0f)
            .graphicsLayer { compositingStrategy = CompositingStrategy.ModulateAlpha; translationX = t.x.value.dp.toPx(); translationY = t.y.value.dp.toPx(); alpha = if (t.hidden) .5f * c01(st.e.value) else 1f }
            .layout { m, _ ->
                val w = t.sw.value.dp.roundToPx().coerceAtLeast(1); val h = t.sh.value.dp.roundToPx().coerceAtLeast(1)
                val p = m.measure(Constraints.fixed(w, h)); layout(w, h) { p.place(0, 0) }
            }
            .enter(st, { t.row + 1 }, press, sheet)
            .then(if (t.kind == Kind.Toggle || t.kind == Kind.Net) Modifier.semantics { stateDescription = if (on) "On" else "Off" } else Modifier)
            .then(when (t.kind) {
                Kind.Toggle -> Modifier.pressable(t.name, .93f, press) { if (!st.edit) { st.toggle(t.id); if (t.w == 1) st.say("${t.name} ${if (st.on[t.id] == true) "on" else "off"}") } }
                    .pointerInput(Unit) { awaitEachGesture { val d = awaitFirstDown(false); if (!st.edit) awaitLongPressOrCancellation(d.id)?.let { st.setEditing(true); carry(st, t, press, it.id) } } }
                Kind.Net -> Modifier.pressable(t.name, .95f, press, { if (!st.edit) st.openSheet(sheet!!, press.value) }) { if (!st.edit) { st.toggle(t.id); if (t.w == 1) st.say("${t.name} ${if (st.on[t.id] == true) "on" else "off"}") } }
                Kind.Media -> Modifier.pressable("Open music player", .97f, press) { if (!st.edit) st.openSheet(Sheet.Media, press.value) }
                Kind.Level -> Modifier
            })
            .face(st, t) { if (t.kind == Kind.Toggle || t.kind == Kind.Net) lit.value else 0f }
    ) {
        Appear(Triple(t.w, t.h, t.hidden)) {
            val tint = { lerp(c.text, c.onText, c01(lit.value)) }
            when {
                small -> {
                    Glyph(icon(t.id), tint, Modifier.align(Alignment.Center), 27.dp)
                }
                t.kind == Kind.Level -> Level(st, grid, t, level!!, press)
                t.kind == Kind.Media -> Media(st, t, art)
                else -> Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Glyph(icon(t.id), tint); Spacer(Modifier.width(12.dp))
                    Column {
                        Label(t.name, 15f, tint, weight = FontWeight.SemiBold)
                        val name = if (!on) "Off" else if (t.kind == Kind.Net) Nets.getValue(sheet!!)[st.net[sheet] ?: 0].first else "On"
                        Label(name, 13f, { lerp(c.soft, c.onText.copy(alpha = .75f), c01(lit.value)) })
                    }
                }
            }
        }
        if (editing) Editing(st, t, press)
    }
}

/** New contents fade in when a tile changes size; the tile itself never blinks. */
@Composable
private fun Appear(what: Any, content: @Composable BoxScope.() -> Unit) {
    val a = remember { Animatable(1f) }; val seen = remember { arrayOf(what) }
    if (seen[0] != what) { seen[0] = what; LaunchedEffect(what) { a.snapTo(0f); a.animateTo(1f, ChromeMotion.fade) } }
    LaunchedEffect(what) { if (a.value < 1f) a.animateTo(1f, ChromeMotion.fade) }
    Box(Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.ModulateAlpha; alpha = c01(a.value) }) { key(what) { content() } }
}

private fun DrawScope.faceRect(st: ChromeState, t: Tile): Pair<Rect, Float> {
    val f = st.layout.face(t); val d = density
    return Rect(f.left * d, f.top * d, f.right * d, f.bottom * d) to st.layout.radius(t, f.size) * d
}

/** Glass in the tile's current shape, filled as [on] goes to 1. */
private fun Modifier.face(st: ChromeState, t: Tile, lit: () -> Float): Modifier = composed {
    val g = LocalGlass.current; val c = LocalChrome.current; val path = remember { Path() }; val on = remember { Path() }
    drawBehind {
        val (r, k) = faceRect(st, t); val o = lit()
        if (o < .995f) {
            path.smooth(r, k)
            clipPath(path) { translate(r.left, r.top) {
                surface(g, c, Offset(t.x.value * density + r.left, t.y.value * density + r.top), r.size)
            } }
            if (!c.solid) rim(r, k)
        }
        if (o > .005f) scale(mix(.6f, 1f, o), r.center) { translate(r.left, r.top) { on.smooth(Rect(Offset.Zero, r.size), k); drawPath(on, c.fill(r.size), c01(o * 1.6f)) } }
    }
}

@Composable
private fun BoxScope.Media(st: ChromeState, t: Tile, art: ImageBitmap) {
    val c = LocalChrome.current; val text = { c.text }
    @Composable fun button(k: String, m: Modifier = Modifier) = Box(m.size(44.dp).pressable(k, .82f) { st.media(k) }, Alignment.Center) { Glyph(if (k == "play" && st.playing) "pause" else k, text) }
    if (t.h == 2) {
        Image(art, null, Modifier.offset(14.dp, 14.dp).size(44.dp).clip(TileShape(minOf(ChromeLook.corners.share, .28f))))
        Column(Modifier.padding(start = 68.dp, top = 17.dp, end = 14.dp)) { Label("Silver Orbit", 15f, text, weight = FontWeight.SemiBold); Label("Halden and the Night Ferry", 13f, { c.soft }) }
        Progress(st, text, Modifier.padding(start = 14.dp, top = 76.dp, end = 14.dp).fillMaxWidth())
        Row(Modifier.align(Alignment.BottomCenter).padding(start = 14.dp, end = 14.dp, bottom = 10.dp).fillMaxWidth(), Arrangement.SpaceBetween) { for (k in listOf("prev", "play", "next")) button(k, Modifier.weight(1f, fill = false)) }
    } else Row(Modifier.fillMaxSize().padding(start = 14.dp, end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Image(art, null, Modifier.size(44.dp).clip(TileShape(minOf(ChromeLook.corners.share, .28f)))); Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) { Label("Silver Orbit", 15f, text, weight = FontWeight.SemiBold); Label("Halden and the Night Ferry", 13f, { c.soft }) }
        for (k in if (t.w == 4) listOf("prev", "play", "next") else listOf("play")) button(k)
    }
}

@Composable
private fun BoxScope.Level(st: ChromeState, grid: ChromeGrid, t: Tile, v: Anim, press: Anim) {
    val c = LocalChrome.current; val across = t.w > t.h; val stretch = remember { Animatable(0f) }; val path = remember { Path() }
    Box(
        Modifier.fillMaxSize()
            .graphicsLayer {
                val s = stretch.value; val long = 1f + abs(s) * .05f; val thin = 1f - abs(s) * .04f
                scaleX = if (across) long else thin; scaleY = if (across) thin else long
                transformOrigin = if (across) TransformOrigin(if (s > 0) 0f else 1f, .5f) else TransformOrigin(.5f, if (s > 0) 1f else 0f)
            }
            .semantics { contentDescription = t.name; progressBarRangeInfo = ProgressBarRangeInfo(v.targetValue, 0f..1f); setProgress { st.go { v.animateTo(c01(it), ChromeMotion.follow) }; true } }
            .pointerInput(across) {
                awaitEachGesture {
                    val down = awaitFirstDown(); down.consume(); st.go { press.animateTo(.97f, ChromeMotion.press) }
                    // Holding still opens the big slider, and the same finger goes on to move it.
                    var moved = false
                    val first = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) {
                        (if (across) awaitHorizontalTouchSlopOrCancellation(down.id) { ch, _ -> ch.consume() } else awaitVerticalTouchSlopOrCancellation(down.id) { ch, _ -> ch.consume() }).also { moved = true }
                    }
                    if (!moved) { st.openSheet(sheetOf(t.id)!!, press.value); drag(down.id) { ch -> val by = -ch.positionChange().y / density / grid.sheet(sheetOf(t.id)!!).height; ch.consume(); st.go { v.snapTo(c01(v.value + by)) } } }
                    if (first != null) {
                        val v0 = v.value; val p0 = first.position; var end = false
                        drag(first.id) { ch ->
                            ch.consume(); val raw = v0 + if (across) (ch.position.x - p0.x) / size.width else -(ch.position.y - p0.y) / size.height; val x = c01(raw)
                            val atEnd = x == 0f || x == 1f; if (atEnd && !end) st.buzz(Buzz.Edge); end = atEnd
                            st.go { v.snapTo(x); stretch.snapTo(rubber((raw - x) * 3f, 1f)) }
                        }
                    }
                    st.go { press.animateTo(1f, ChromeMotion.press) }; st.go { stretch.animateTo(0f, ChromeMotion.follow) }
                }
            }
            .drawBehind {
                val (r, k) = faceRect(st, t); path.smooth(r, k); val a = c01(v.value)
                clipPath(path) { if (across) drawRect(c.fill(r.size), size = Size(r.width * a, r.height)) else drawRect(c.fill(r.size), Offset(0f, r.height * (1 - a)), Size(r.width, r.height * a)) }
            },
        if (across) Alignment.CenterStart else Alignment.BottomCenter,
    ) { Glyph(icon(t.id), { lerp(c.text, c.onText, c01((v.value - .14f) / .06f)) }, if (across) Modifier.padding(start = 16.dp) else Modifier.padding(bottom = 18.dp), 26.dp) }
}

/** Carries the tile under the finger until it lifts. The others step aside as it passes. */
private suspend fun AwaitPointerEventScope.carry(st: ChromeState, t: Tile, press: Anim, id: PointerId) {
    val vt = VelocityTracker(); var x = 0f; var y = 0f
    t.held = true; st.buzz(Buzz.Heavy); st.go { press.animateTo(1.06f, ChromeMotion.press) }
    try {
        drag(id) { ch ->
            val d = ch.positionChange() / density * press.value; ch.consume()
            x += d.x; y += d.y; vt.addPosition(ch.uptimeMillis, Offset(x, y))
            val nx = t.x.value + d.x; val ny = t.y.value + d.y
            st.go { t.x.snapTo(nx) }; st.go { t.y.snapTo(ny) }
            if (!t.hidden) st.layout.drag(t)
        }
    } finally {
        t.held = false; val v = vt.calculateVelocity()
        st.go { t.x.animateTo(t.x.value, ChromeMotion.followPx, v.x * .3f) }; st.go { t.y.animateTo(t.y.value, ChromeMotion.followPx, v.y * .3f) }
        st.layout.settle(); st.buzz(Buzz.Snap); st.go { press.animateTo(1f, ChromeMotion.press) }; st.onChoice()
    }
}

/** Covers the tile while editing, so nothing in it can be pressed by mistake. */
@Composable
private fun BoxScope.Editing(st: ChromeState, t: Tile, press: Anim) {
    val c = LocalChrome.current; val many = t.kind.sizes.size > 1
    Box(Modifier.matchParentSize().pointerInput(Unit) {
        awaitEachGesture { val d = awaitFirstDown(); d.consume(); awaitTouchSlopOrCancellation(d.id) { ch, _ -> ch.consume() }?.let { carry(st, t, press, it.id) } }
    })
    fun Modifier.badge() = graphicsLayer { val e = c01(st.e.value); alpha = e; scaleX = mix(.4f, 1f, e); scaleY = scaleX }
    Box(
        Modifier.offset { val f = st.layout.face(t); androidx.compose.ui.unit.IntOffset((f.left - 6f).coerceAtLeast(0f).dp.roundToPx(), f.top.dp.roundToPx()) }.size(36.dp).badge()
            .pressable(if (t.hidden) "Add ${t.name}" else "Remove ${t.name}", .8f) { st.layout.show(t, t.hidden) },
        Alignment.TopStart,
    ) {
        Canvas(Modifier.offset((-5).dp, (-5).dp).size(24.dp)) {
            drawCircle(if (t.hidden) Color(0xFF2E9E57) else Color(0xFF3A4152)); val a = 6.5.dp.toPx(); val w = 2.dp.toPx()
            drawLine(Color.White, Offset(a, center.y), Offset(size.width - a, center.y), w, StrokeCap.Round)
            if (t.hidden) drawLine(Color.White, Offset(center.x, a), Offset(center.x, size.height - a), w, StrokeCap.Round)
        }
    }
    if (!t.hidden && many) Box(
        Modifier.offset { val f = st.layout.face(t); val o = if (f.height < 70f) 25f else 34f; androidx.compose.ui.unit.IntOffset((f.right - o).dp.roundToPx(), (f.bottom - o).dp.roundToPx()) }.size(40.dp).badge()
            .pressable("Resize ${t.name}", .8f) { st.layout.next(t) }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val d = awaitFirstDown(false); val first = awaitTouchSlopOrCancellation(d.id) { ch, _ -> ch.consume() } ?: return@awaitEachGesture
                    val l = st.layout; var w = t.sw.value; var h = t.sh.value; t.held = true; st.buzz(Buzz.Click)
                    val ws = t.kind.sizes.map { l.wide(it.first) }; val hs = t.kind.sizes.map { l.high(it.second) }
                    try {
                        drag(first.id) { ch ->
                            val m = ch.positionChange() / density; ch.consume(); w += m.x; h += m.y
                            l.resize(t, l.nearest(t, w, h), hold = true)
                            st.go { t.sw.snapTo(w.coerceIn(ws.min(), ws.max())) }; st.go { t.sh.snapTo(h.coerceIn(hs.min(), hs.max())) }
                        }
                    } finally { t.held = false; l.settle(); st.buzz(Buzz.Snap); st.onChoice() }
                }
            },
        Alignment.Center,
    ) {
        Canvas(Modifier.size(24.dp)) {
            drawCircle(c.fill(size)); val w = 2.dp.toPx(); val a = 8.dp.toPx(); val z = size.width - a; val k = 5.dp.toPx()
            drawLine(c.onText, Offset(a, a), Offset(z, z), w, StrokeCap.Round)
            for ((p, s) in listOf(Offset(a, a) to 1f, Offset(z, z) to -1f)) { drawLine(c.onText, p, p + Offset(k * s, 0f), w, StrokeCap.Round); drawLine(c.onText, p, p + Offset(0f, k * s), w, StrokeCap.Round) }
        }
    }
}
