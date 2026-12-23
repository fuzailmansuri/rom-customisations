// Chrome style for Quick Settings and the island. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import kotlin.math.abs
import kotlin.math.hypot

enum class Kind(vararg val sizes: Pair<Int, Int>) {
    Toggle(1 to 1, 2 to 1),
    Net(1 to 1, 2 to 1),
    Media(2 to 1, 2 to 2, 4 to 1),
    Level(1 to 2, 2 to 1, 4 to 1),
}

/** One tile. [w] and [h] are in cells; the animated values are in dp. */
class Tile(val id: String, val name: String, val kind: Kind, w: Int, h: Int) {
    var w by mutableIntStateOf(w)
    var h by mutableIntStateOf(h)
    var hidden by mutableStateOf(false)
    var held by mutableStateOf(false)
    var row by mutableIntStateOf(0)
    var cell = 0 to 0
    val x = Animatable(0f); val y = Animatable(0f); val sw = Animatable(0f); val sh = Animatable(0f)
}

private fun defaults() = listOf(
    Tile("wifi", "Wi-Fi", Kind.Net, 2, 1), Tile("media", "Music", Kind.Media, 2, 2), Tile("bt", "Bluetooth", Kind.Net, 2, 1),
    Tile("bright", "Brightness", Kind.Level, 1, 2), Tile("vol", "Volume", Kind.Level, 1, 2),
) + listOf(
    "torch" to "Torch", "dnd" to "Silent", "rot" to "Rotate", "plane" to "Flight mode", "save" to "Saver", "hot" to "Hotspot",
    "dark" to "Dark theme", "rec" to "Record", "pin" to "Location", "nfc" to "NFC", "cast" to "Cast", "night" to "Night light",
).map { (id, name) -> Tile(id, name, Kind.Toggle, 1, 1) }

/** Places tiles on the grid, each in the first gap it fits, and moves them there. */
class ChromeLayout(private val st: ChromeState, private val grid: ChromeGrid, saved: String?) {
    val tiles = mutableStateListOf<Tile>()

    /** Rows in use, and the most there may be: a layout made upright can need one more sideways. */
    var used by mutableIntStateOf(0)
        private set
    private val most get() = maxOf(grid.rows, used)

    init { load(saved); settle(false) }

    fun tile(id: String) = tiles.first { it.id == id }
    fun wide(w: Int) = w * grid.c + (w - 1) * ChromeGrid.GAP
    fun high(h: Int) = h * grid.unit + (h - 1) * ChromeGrid.GAP
    private fun at(cell: Pair<Int, Int>) = Offset(grid.x0 + cell.first * (grid.c + ChromeGrid.GAP), grid.a + cell.second * (grid.unit + ChromeGrid.GAP))

    private fun pack(list: List<Tile>): Pair<Map<Tile, Pair<Int, Int>>, Int> {
        val used = HashSet<Pair<Int, Int>>(); val out = HashMap<Tile, Pair<Int, Int>>(); var rows = 0
        for (t in list) {
            var n = 0
            while (true) {
                val c = n % grid.cols; val r = n / grid.cols; n++
                if (c + t.w > grid.cols) continue
                val cells = (0 until t.w).flatMap { i -> (0 until t.h).map { j -> c + i to r + j } }
                if (cells.any { it in used }) continue
                used += cells; out[t] = c to r; rows = maxOf(rows, r + t.h); break
            }
        }
        return out to rows
    }

    fun settle(animate: Boolean = true, keepPlace: Tile? = null, keepSize: Tile? = null) {
        val (cells, rows) = pack(tiles); used = rows
        for (t in tiles) {
            t.cell = cells.getValue(t); t.row = t.cell.second
            val p = at(t.cell); val w = wide(t.w); val h = high(t.h)
            fun to(a: Anim, v: Float) { if (a.targetValue != v || a.value != v) st.go { if (animate) a.animateTo(v, ChromeMotion.followPx) else a.snapTo(v) } }
            if (t != keepPlace) { to(t.x, p.x); to(t.y, p.y) }
            if (t != keepSize) { to(t.sw, w); to(t.sh, h) }
        }
    }

    /** Moves the held tile to whichever place lands it closest to where it is being held. */
    fun drag(t: Tile) {
        val shown = tiles.count { !it.hidden }
        fun off(cell: Pair<Int, Int>) = at(cell).let { hypot(it.x - t.x.value, it.y - t.y.value) }
        val rest = tiles.filter { it != t }
        var best = -1; var near = off(t.cell) - 14f
        for (i in 0 until shown) {
            val d = off(pack(rest.take(i) + t + rest.drop(i)).first.getValue(t))
            if (d < near) { near = d; best = i }
        }
        if (best < 0) return
        tiles.remove(t); tiles.add(best, t)
        settle(keepPlace = t); st.buzz(Buzz.Tick)
    }

    /** False when the panel has no room left for that size. */
    fun resize(t: Tile, size: Pair<Int, Int>, hold: Boolean = false): Boolean {
        val old = t.w to t.h
        if (size == old) return true
        t.w = size.first; t.h = size.second
        val fits = pack(tiles).second <= most
        if (!fits) { t.w = old.first; t.h = old.second }
        st.buzz(if (fits) Buzz.Tick else Buzz.Edge)
        settle(keepSize = if (hold) t else null)
        return fits
    }

    fun nearest(t: Tile, w: Float, h: Float) = t.kind.sizes.minBy { (a, b) -> abs(wide(a) - w) + abs(high(b) - h) }

    fun next(t: Tile) {
        val s = t.kind.sizes; val i = s.indexOf(t.w to t.h)
        for (k in 1 until s.size) if (resize(t, s[(i + k) % s.size])) break
        st.onChoice()
    }

    fun show(t: Tile, on: Boolean) {
        t.hidden = !on
        val (w, h) = if (on) defaults().first { it.id == t.id }.let { it.w to it.h } else 1 to 1
        t.w = w; t.h = h
        tiles.remove(t); tiles.add(if (on) tiles.count { !it.hidden } else tiles.size, t)
        if (on && pack(tiles).second > most) t.kind.sizes.first().let { t.w = it.first; t.h = it.second }
        if (on && pack(tiles).second > most) { t.hidden = true; t.w = 1; t.h = 1; tiles.remove(t); tiles.add(t); st.buzz(Buzz.Edge) } else st.buzz(Buzz.Click)
        settle(); st.onChoice()
    }

    fun reset() {
        val d = defaults()
        for (n in d) tile(n.id).let { it.w = n.w; it.h = n.h; it.hidden = false }
        val order = d.map { n -> tile(n.id) }
        tiles.clear(); tiles.addAll(order); settle(); st.buzz(Buzz.Heavy); st.onChoice()
    }

    fun save() = tiles.joinToString(",") { "${it.id}:${it.w}:${it.h}:${if (it.hidden) 1 else 0}" }

    private fun load(saved: String?) {
        val all = defaults().associateBy { it.id }.toMutableMap()
        for (s in saved.orEmpty().split(",")) {
            val p = s.split(":"); if (p.size != 4) continue
            val t = all.remove(p[0]) ?: continue
            t.hidden = p[3] == "1"
            val size = (p[1].toIntOrNull() ?: 0) to (p[2].toIntOrNull() ?: 0)
            if (t.hidden) { t.w = 1; t.h = 1 } else if (size in t.kind.sizes) { t.w = size.first; t.h = size.second }
            tiles += t
        }
        // Tiles added since the layout was saved go before the removed ones.
        tiles.addAll(tiles.count { !it.hidden }, all.values)
        if (!grid.land && pack(tiles).second > grid.rows) { tiles.clear(); tiles += defaults() }
    }

    /** The part of the tile that looks like a button, relative to the tile. A small one is as high as it is wide. */
    fun face(t: Tile): Rect {
        val w = t.sw.value; val h = t.sh.value
        if (t.kind.sizes[0] != 1 to 1 && !t.hidden) return Rect(0f, 0f, w, h)
        val k = c01((w - grid.c) / (grid.c + ChromeGrid.GAP)); val s = minOf(grid.unit, grid.c); val y = (grid.unit - s) / 2 * (1f - k)
        return Rect(mix((grid.c - s) / 2, 0f, k), y, mix((grid.c + s) / 2, w, k), y + mix(s, h, k))
    }

    fun faceOnScreen(id: String): Rect = tile(id).let { face(it).translate(it.x.value, it.y.value) }
    fun radius(t: Tile, s: Size) = if (t.kind == Kind.Media && t.w > 1) cardCorner(grid.unit, st.cap.value) else s.minDimension * st.cap.value
}
