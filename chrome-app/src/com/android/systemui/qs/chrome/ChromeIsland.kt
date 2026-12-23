// Chrome style for Quick Settings and the island. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

private val White = { Color.White }
private val Dim = { Color(0xA8FFFFFF) }
private val Green = { Color(0xFF5FE08B) }
private const val Pill = 34f

/** Everything about the island's outline at this instant, in pixels inside its fixed box. */
private class Form(val rect: Rect, val radius: Float)

private fun Density.form(st: ChromeState, boxW: Float, camY: Float): Form {
    val p = st.p.value; val s = st.s.value
    val wide = boxW / density
    val cw = mix(18f, st.w.value, s) + abs(st.dx.value) * .28f
    val w = max(16f, mix(cw, wide, p)); val h = max(16f, mix(mix(18f, Pill, s), st.h.value, p))
    val top = mix(camY - h.coerceAtMost(Pill) / 2, camY - 17f, c01(p))
    val l = wide / 2 - w / 2 + st.dx.value
    return Form(Rect(l * density, top * density, (l + w) * density, (top + h) * density), min(h / 2, mix(17f, 38f, c01(p))) * density)
}

@Composable
fun ChromeIsland(st: ChromeState, art: ImageBitmap, width: Dp, camY: Float) {
    val boxW = width - 24.dp
    val shown by remember { derivedStateOf { st.s.value > .02f } }
    Box(Modifier.offset(x = 12.dp).size(boxW, 270.dp)) {
        Bubble(st, art, boxW, camY)
        if (shown) Box(
            Modifier.size(boxW, 270.dp)
                .graphicsLayer {
                    val f = form(st, size.width, camY)
                    clip = true
                    shape = MovingShape(f.rect, f.radius)
                    scaleX = st.ip.value; scaleY = st.ip.value
                    transformOrigin = TransformOrigin(.5f, camY / 270f)
                }
                .drawBehind { drawRect(Color.Black) }
                .semantics { contentDescription = "Island"; onClick("Open") { st.expand(!st.card); true } }
                .pointerInput(Unit) { islandGestures(st) }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            if (st.p.value < .5f) st.go { st.ip.animateTo(.95f, ChromeMotion.press) }
                            tryAwaitRelease()
                            st.go { st.ip.animateTo(1f, ChromeMotion.press) }
                        },
                        onLongPress = { if (!st.card) st.expand(true) },
                        onTap = { st.expand(!st.card) },
                    )
                }
        ) { for (a in Act.entries) Activity(st, a, art, boxW, camY) }
    }
}

private suspend fun androidx.compose.ui.input.pointer.PointerInputScope.islandGestures(st: ChromeState) = awaitEachGesture {
    val down = awaitFirstDown(requireUnconsumed = false)
    val wasCard = st.card; val p0 = st.p.value
    val first = awaitTouchSlopOrCancellation(down.id) { c, _ -> c.consume() } ?: return@awaitEachGesture
    val start = first.position
    val side = abs(start.x - down.position.x) > abs(start.y - down.position.y)
    val vt = VelocityTracker().apply { addPosition(down.uptimeMillis, down.position) }
    var x = 0f; var y = 0f
    val done = drag(first.id) { c ->
        vt.addPosition(c.uptimeMillis, c.position)
        val d = c.positionChange() / density
        x += d.x; y += d.y; c.consume()
        st.go {
            when {
                side -> st.dx.snapTo(rubber(x, if (wasCard) 26f else 84f))
                wasCard -> st.p.snapTo(over(p0 + y / st.h.value))
                y > 0 -> { st.s.snapTo(1f); st.p.snapTo(over(y / 130f)) }
                else -> { st.p.snapTo(0f); st.s.snapTo(1f - c01(-y / 60f) * .75f) }
            }
        }
    }
    val v = vt.calculateVelocity(); val vx = v.x / density; val vy = v.y / density
    when {
        side -> st.endSwipe(x, if (done) vx else 0f)
        wasCard -> st.expand(st.p.value + vy / st.h.value * .14f > .62f, vy / st.h.value)
        y > 0 -> st.expand(st.p.value + vy * .001f > .4f, vy / 130f)
        y + vy * .1f < -34f -> st.main?.let { st.buzz(Buzz.Tick); st.drop(it) }
        else -> st.go { st.s.animateTo(1f, ChromeMotion.shape) }
    }
}

private fun over(v: Float) = if (v > 1f) 1f + rubber((v - 1f) * 100f, 12f) / 100f else max(0f, v)

@Composable
private fun Bubble(st: ChromeState, art: ImageBitmap, boxW: Dp, camY: Float) {
    val vis by remember { derivedStateOf { st.b.value > .02f && st.p.value < .42f } }
    val a = st.side
    if (!vis || a == null) return
    Box(
        Modifier.offset(y = (camY - 17f).dp).size(Pill.dp).graphicsLayer {
            val b = st.b.value * c01(1f - st.p.value * 2.4f)
            val w = mix(18f, st.w.value, st.s.value) + abs(st.dx.value) * .28f
            translationX = (boxW.value / 2 + (w / 2 + 8f + 17f) * b - 17f + st.dx.value * .6f).dp.toPx()
            alpha = c01(b * 4f); scaleX = mix(.5f, 1f, b); scaleY = scaleX
        }.pressable("Switch activity", .86f) { st.swap(-1f, -300f) }.clip(CircleShape).drawBehind { drawRect(Color.Black) },
        Alignment.Center,
    ) {
        when (a) {
            Act.Music -> Image(art, null, Modifier.size(24.dp).clip(CircleShape))
            Act.Call -> Glyph("call", Green, size = 18.dp)
            else -> Glyph("timer", White, size = 18.dp)
        }
    }
}

@Composable
private fun Activity(st: ChromeState, a: Act, art: ImageBitmap, boxW: Dp, camY: Float) {
    val t = st.slots.getValue(a)
    val live by remember { derivedStateOf { t.on.value > .01f } }
    if (!live) return
    val big by remember { derivedStateOf { st.p.value > .16f } }
    val small by remember { derivedStateOf { st.p.value < .33f } }
    val top = (camY - 17f).dp
    if (small) Row(
        Modifier.offset(boxW / 2 - (a.w / 2).dp, top).size(a.w.dp, Pill.dp).graphicsLayer {
            compositingStrategy = CompositingStrategy.ModulateAlpha
            translationX = (t.x.value + st.dx.value * .75f).dp.toPx()
            val h = mix(Pill, st.h.value, st.p.value)
            translationY = ((h - Pill) / 2 * c01(1f - st.p.value * 2f)).dp.toPx()
            alpha = c01(t.on.value) * c01(st.s.value * 2 - 1) * c01(1f - st.p.value * 3.2f) * c01(1f - abs(st.dx.value) / 110f)
        }.padding(horizontal = 10.dp),
        Arrangement.SpaceBetween, Alignment.CenterVertically,
    ) { Compact(st, a, art) }
    if (big) Box(
        Modifier.offset(y = top).size(boxW, a.h.dp).graphicsLayer {
            compositingStrategy = CompositingStrategy.ModulateAlpha
            val p = st.p.value
            transformOrigin = TransformOrigin(.5f, 0f)
            scaleX = max(.45f, mix(st.w.value, boxW.value, p) / boxW.value); scaleY = scaleX
            translationX = (t.x.value + st.dx.value * .75f).dp.toPx()
            alpha = c01(t.on.value) * c01((p - .17f) / .5f)
        }.padding(start = 20.dp, end = 20.dp, top = 36.dp)
    ) { Card(st, a, art) }
}

@Composable
private fun Compact(st: ChromeState, a: Act, art: ImageBitmap) {
    when (a) {
        Act.Music -> { Image(art, null, Modifier.size(22.dp).clip(RoundedCornerShape(7.dp))); Bars(st) }
        Act.Timer -> { Glyph("timer", White, size = 19.dp); Label(clock(st.timer), 13f, White, weight = FontWeight.SemiBold) }
        Act.Call -> { Glyph("call", Green, size = 19.dp); Label(if (st.ringing) "Ringing" else clock(st.talk), 13f, White, weight = FontWeight.SemiBold) }
        Act.Charge -> { Row(verticalAlignment = Alignment.CenterVertically) { Glyph("bolt", Green, size = 19.dp); Spacer(Modifier.width(6.dp)); Label("Charging", 13f, White, weight = FontWeight.SemiBold) }; Label("72%", 13f, White, weight = FontWeight.SemiBold) }
        Act.Buds -> { Row(verticalAlignment = Alignment.CenterVertically) { Glyph("buds", White, size = 19.dp); Spacer(Modifier.width(6.dp)); Label("Connected", 13f, White, weight = FontWeight.SemiBold) }; Label("88%", 13f, White, weight = FontWeight.SemiBold) }
    }
}

@Composable
private fun Card(st: ChromeState, a: Act, art: ImageBitmap) {
    when (a) {
        Act.Music -> Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(art, null, Modifier.size(58.dp).clip(RoundedCornerShape(17.dp))); Spacer(Modifier.width(14.dp))
                Titles("Silver Orbit", "Halden and the Night Ferry", Modifier.weight(1f)); Bars(st)
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.height(28.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                Label(clock(st.pos.toInt()), 12f, Dim); Progress(st, White, Modifier.weight(1f)); Label(clock(st.len.toInt()), 12f, Dim)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(34.dp, Alignment.CenterHorizontally)) {
                for (k in listOf("prev", "play", "next")) Box(Modifier.size(52.dp).pressable(k, .82f) { st.media(k) }, Alignment.Center) { Glyph(if (k == "play" && st.playing) "pause" else k, White, size = 30.dp) }
            }
        }
        Act.Timer -> Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) { Label("Timer", 14f, Dim); Label(clock(st.timer), 42f, White, weight = FontWeight.SemiBold, spacing = -1.2f) }
            Round("plus", Color(0xFF2A2D38), "Add a minute") { st.timer += 60; st.buzz(Buzz.Click) }; Spacer(Modifier.width(12.dp))
            Round(if (st.timing) "pause" else "play", null, "Pause or resume") { st.timing = !st.timing; st.buzz(Buzz.Click) }; Spacer(Modifier.width(12.dp))
            Round("x", Color(0xFF2A2D38), "Stop timer") { st.drop(Act.Timer) }
        }
        Act.Call -> Row(verticalAlignment = Alignment.CenterVertically) {
            Round(null, null, "Mira Okafor") {}; Spacer(Modifier.width(14.dp))
            Titles("Mira Okafor", if (st.ringing) "Incoming call" else "On call ${clock(st.talk)}", Modifier.weight(1f))
            Round("call", Color(0xFFE5342B), "End call", 135f) { st.drop(Act.Call) }
            if (st.ringing) { Spacer(Modifier.width(12.dp)); Round("call", Color(0xFF1F9D4C), "Answer") { st.ringing = false; st.expand(false) } }
        }
        Act.Charge -> Row(verticalAlignment = Alignment.CenterVertically) { Glyph("bolt", Green, size = 32.dp); Spacer(Modifier.width(14.dp)); Titles("72% charged", "Full in about 24 minutes") }
        Act.Buds -> Row(verticalAlignment = Alignment.CenterVertically) { Glyph("buds", White, size = 32.dp); Spacer(Modifier.width(14.dp)); Titles("Earbuds", "Left 88%, right 91%, case 60%") }
    }
}

@Composable
private fun Titles(a: String, b: String, modifier: Modifier = Modifier) = Column(modifier) { Label(a, 17f, White, weight = FontWeight.SemiBold); Label(b, 14f, Dim) }

@Composable
private fun Round(icon: String?, color: Color?, label: String, turn: Float = 0f, onTap: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalView.current.context; val chrome = remember(ChromeLook.finish) { ChromeColors(true, ChromeLook.finish, Wallpaper(context)) }
    Box(Modifier.size(56.dp).pressable(label, .86f, onTap = onTap).clip(CircleShape).drawBehind { if (color != null) drawRect(color) else drawRect(chrome.fill(size)) }, Alignment.Center) {
        val tint = if (color == null) chrome.onText else Color.White
        if (icon != null) Glyph(icon, { tint }, Modifier.graphicsLayer { rotationZ = turn }) else Label("MO", 20f, { tint }, weight = FontWeight.Bold)
    }
}

fun ChromeState.media(k: String) { buzz(Buzz.Click); when (k) { "prev" -> pos = 0f; "next" -> { pos = 0f; playing = true }; else -> { playing = !playing; if (playing && Act.Music !in acts) { acts.add(Act.Music); show() } } } }

/** Five bars. Drawn in one pass from one clock, and still while paused. */
@Composable
fun Bars(st: ChromeState) {
    val t = if (st.playing) rememberInfiniteTransition(label = "bars").animateFloat(0f, 6.2831855f, infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart), label = "bars") else null
    Canvas(Modifier.size(25.dp, 16.dp)) {
        val bw = 3.dp.toPx(); val gap = 2.5.dp.toPx(); val r = t?.value
        for (i in 0 until 5) {
            val k = if (r == null) .2f else .3f + .7f * abs(kotlin.math.sin(r * (1 + i % 3) + i * 1.3f))
            val h = size.height * k
            drawRoundRect(Brush.verticalGradient(listOf(Color.White, Color(0xFFAAA49F))), Offset(i * (bw + gap), (size.height - h) / 2), Size(bw, h), CornerRadius(bw / 2))
        }
    }
}

/** Glides between seconds, and follows the finger while seeking. */
@Composable
fun Progress(st: ChromeState, color: () -> Color, modifier: Modifier = Modifier) {
    val at = remember { androidx.compose.animation.core.Animatable(st.pos / st.len) }
    androidx.compose.runtime.LaunchedEffect(st.pos) {
        val to = st.pos / st.len
        if (abs(to - at.value) > .02f || !st.playing) at.animateTo(to, ChromeMotion.panel) else at.animateTo(to, tween(1000, easing = LinearEasing))
    }
    Canvas(modifier.height(28.dp).pointerInput(Unit) {
        awaitEachGesture {
            val d = awaitFirstDown(); d.consume()
            fun seek(x: Float) { st.pos = c01(x / size.width) * st.len; st.go { at.snapTo(st.pos / st.len) } }
            seek(d.position.x)
            drag(d.id) { it.consume(); seek(it.position.x) }
        }
    }) {
        val h = 6.dp.toPx(); val y = (size.height - h) / 2; val r = CornerRadius(h / 2)
        drawRoundRect(color().copy(alpha = .24f), Offset(0f, y), Size(size.width, h), r)
        drawRoundRect(color(), Offset(0f, y), Size(max(h, size.width * at.value), h), r)
    }
}
