// Chrome style for Quick Settings and the island. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Compact width, card height, both in dp. [temp] ones leave by themselves. */
enum class Act(val w: Float, val h: Float, val temp: Boolean = false) {
    Music(172f, 208f), Timer(166f, 118f), Call(184f, 116f), Charge(236f, 104f, true), Buds(246f, 104f, true)
}

enum class Sheet { Media, Wifi, Bt, Bright, Vol }

class Slot(act: Act) { val on = Animatable(0f); val x = Animatable(0f) }

class ChromeState(val scope: CoroutineScope, private val haptic: (Buzz) -> Unit) {
    // Quick Settings. Bounded, so nothing can carry it past its resting place.
    val q = Animatable(0f).apply { updateBounds(0f, 1f) }
    val m = Animatable(0f)
    var sheet by mutableStateOf<Sheet?>(null)
    /** A sheet on its way back no longer takes touches, so the panel answers at once. */
    var closing by mutableStateOf(false)

    // Editing.
    lateinit var layout: ChromeLayout
    val e = Animatable(0f).apply { updateBounds(0f, 1f) }
    var edit by mutableStateOf(false)
    val cap = Animatable(ChromeLook.corners.share)
    /** What a small tile just did. Shown in place of the date, as small tiles have no names on them. */
    var said by mutableStateOf("")
    val saying = Animatable(0f)
    private var say: Job? = null

    fun say(text: String) { said = text; say?.cancel(); say = go { saying.animateTo(1f, ChromeMotion.fade); delay(1500); saying.animateTo(0f, ChromeMotion.fade) } }

    fun setEditing(to: Boolean) { if (edit == to) return; edit = to; buzz(Buzz.Click); go { e.animateTo(if (to) 1f else 0f, ChromeMotion.panel) } }

    fun shape(to: Corners) { ChromeLook.corners = to; go { cap.animateTo(to.share, ChromeMotion.follow) }; onChoice() }
    var open by mutableStateOf(false)
    val on = mutableStateMapOf("wifi" to true, "bt" to true, "dark" to true, "rot" to true, "pin" to true)
    val net = mutableStateMapOf(Sheet.Wifi to 0, Sheet.Bt to 0)
    var output by mutableIntStateOf(0)

    // Island.
    val p = Animatable(0f); val s = Animatable(0f); val dx = Animatable(0f)
    val w = Animatable(Act.Music.w); val h = Animatable(Act.Music.h); val b = Animatable(0f); val ip = Animatable(1f)
    val slots = Act.entries.associateWith { Slot(it) }
    val acts = mutableStateListOf<Act>()
    var main by mutableStateOf<Act?>(null)
    var side by mutableStateOf<Act?>(null)
    var card = false
    var onChoice: () -> Unit = {}
    private var temp: Job? = null

    // Sample content.
    var playing by mutableStateOf(true)
    var pos by mutableFloatStateOf(74f)
    val len = 221f
    var timer by mutableIntStateOf(272)
    var timing by mutableStateOf(true)
    var ringing by mutableStateOf(true)
    var talk by mutableIntStateOf(0)

    fun buzz(k: Buzz) = haptic(k)
    fun go(f: suspend CoroutineScope.() -> Unit) = scope.launch(start = CoroutineStart.UNDISPATCHED, block = f)

    fun openPanel(to: Boolean, v: Float = 0f) {
        if (open != to) buzz(Buzz.Tick)
        open = to
        go { q.animateTo(if (to) 1f else 0f, ChromeMotion.panel, v) }
        if (to) expand(false) else { closeSheet(); setEditing(false) }
    }

    /** How far the tile was pressed in when its sheet opened, so the sheet starts at the same size. */
    var from = 1f

    fun openSheet(k: Sheet, pressed: Float = 1f) { sheet = k; closing = false; from = pressed; buzz(if (k == Sheet.Media) Buzz.Click else Buzz.Heavy); go { m.snapTo(0f); m.animateTo(1f, ChromeMotion.shape) } }

    fun closeSheet(v: Float = 0f) { if (sheet != null) { closing = true; go { m.animateTo(0f, ChromeMotion.close, v.coerceIn(-6f, 0f)); sheet = null; closing = false } } }

    fun keepSheet() = go { closing = false; m.animateTo(1f, ChromeMotion.shape) }

    fun toggle(id: String) {
        val now = on[id] != true
        on[id] = now
        buzz(if (now) Buzz.Click else Buzz.Tick)
        if (id == "plane") { on["wifi"] = !now; on["bt"] = !now }
    }

    fun show(dir: Float = 0f, v: Float = 0f) {
        val next = acts.firstOrNull()
        val other = acts.drop(1).firstOrNull { !it.temp }
        if (next != main) {
            val first = main == null
            main?.let { o -> val t = slots.getValue(o); go { t.on.animateTo(0f, ChromeMotion.fade) }; go { t.x.animateTo(dir * 70f, ChromeMotion.followPx, v) } }
            next?.let { n ->
                val t = slots.getValue(n)
                go { if (t.on.value < .05f) t.x.snapTo(-dir * 70f); t.x.animateTo(0f, ChromeMotion.followPx, v) }
                go { t.on.animateTo(1f, ChromeMotion.fade) }
                go { if (first) w.snapTo(n.w) else w.animateTo(n.w, ChromeMotion.followPx) }
                go { if (first) h.snapTo(n.h) else h.animateTo(n.h, ChromeMotion.followPx) }
            }
            main = next
        }
        go { s.animateTo(if (next != null) 1f else 0f, ChromeMotion.shape) }
        if (next == null) expand(false)
        if (other != null) side = other
        go { b.animateTo(if (other != null && next?.temp == false) 1f else 0f, ChromeMotion.shape) }
    }

    fun add(a: Act) {
        temp?.cancel()
        acts.removeAll { it == a || it.temp }
        acts.add(0, a)
        if (a == Act.Call) { ringing = true; talk = 0 }
        show()
        if (a == Act.Call) expand(true) else if (card) expand(false)
        if (a.temp) { buzz(Buzz.Click); temp = scope.launch { delay(2600); drop(a) } }
    }

    fun drop(a: Act) { acts.remove(a); if (card) expand(false); show() }

    fun swap(dir: Float, v: Float) {
        val l = acts.filter { !it.temp }
        if (l.size < 2) return
        acts.clear(); acts.addAll(if (dir < 0) l.drop(1) + l.first() else listOf(l.last()) + l.dropLast(1))
        show(dir, v); buzz(Buzz.Tick)
    }

    fun expand(to: Boolean, v: Float = 0f) {
        if (to && main == null) return
        if (card != to) buzz(if (to) Buzz.Click else Buzz.Tick)
        card = to
        go { p.animateTo(if (to) 1f else 0f, ChromeMotion.shape, v.coerceIn(-9f, 9f)) }
    }

    fun endSwipe(raw: Float, v: Float) {
        go { dx.animateTo(0f, ChromeMotion.followPx, (v * .3f).coerceIn(-900f, 900f)) }
        val far = raw + v * .12f
        if (!card && abs(far) > 48f) swap(if (far > 0) 1f else -1f, (v * .4f).coerceIn(-700f, 700f))
    }

    fun second() {
        if (playing) pos = (pos + 1f) % len
        if (timing && Act.Timer in acts && timer > 0) timer--
        if (Act.Call in acts && !ringing) talk++
    }

    /** Closes the topmost thing. False when there is nothing to close. */
    fun back(): Boolean {
        when { sheet != null -> closeSheet(); edit -> setEditing(false); card -> expand(false); open -> openPanel(false); else -> return false }
        return true
    }
}

fun clock(s: Int) = "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
