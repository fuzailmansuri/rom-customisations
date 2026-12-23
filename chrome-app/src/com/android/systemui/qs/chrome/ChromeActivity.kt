// Stand-alone preview of the Chrome style. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import android.app.Activity
import android.graphics.BitmapFactory
import android.graphics.Canvas as ACanvas
import android.os.Bundle
import android.view.HapticFeedbackConstants as H
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDateTime
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.delay

class ChromeActivity : ComponentActivity() {
    internal lateinit var state: ChromeState

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            // Ask for the fastest mode at this resolution.
            preferredDisplayModeId = display?.run { supportedModes.filter { it.physicalWidth == mode.physicalWidth }.maxByOrNull { it.refreshRate }?.modeId } ?: 0
        }
        window.setDecorFitsSystemWindows(false)
        fun img(n: String) = assets.open(n).use { BitmapFactory.decodeStream(it) }.asImageBitmap()
        val wall = img("wall.jpg"); val back = img("back.jpg"); val glass = img("glass.jpg"); val art = cover()
        val saved = getPreferences(MODE_PRIVATE)
        ChromeMotion.feel = Feel.entries.firstOrNull { it.name == saved.getString("feel", null) } ?: Feel.Balanced
        ChromeLook.finish = Finish.entries.firstOrNull { it.name == saved.getString("finish", null) } ?: Finish.Glass
        ChromeLook.corners = Corners.entries.firstOrNull { it.name == saved.getString("corners", null) } ?: Corners.Round
        setContent { Preview(wall, back, glass, art, saved.getString("tiles", null)) { state = it; it.onChoice = { saved.edit().putString("feel", ChromeMotion.feel.name).putString("finish", ChromeLook.finish.name).putString("corners", ChromeLook.corners.name).putString("tiles", it.layout.save()).apply() } } }
    }

    override fun onWindowFocusChanged(has: Boolean) {
        super.onWindowFocusChanged(has)
        if (has) window.insetsController?.run { systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE; hide(WindowInsets.Type.systemBars()) }
    }

    private fun cover(): ImageBitmap {
        val d = getDrawable(resources.getIdentifier("cover", "drawable", packageName))!!
        return ImageBitmap(384, 384).also { d.setBounds(0, 0, 384, 384); d.draw(ACanvas(it.asAndroidBitmap())) }
    }
}

@Composable
private fun Preview(wall: ImageBitmap, back: ImageBitmap, glass: ImageBitmap, art: ImageBitmap, tiles: String?, made: (ChromeState) -> Unit) {
    val view = LocalView.current; val scope = rememberCoroutineScope()
    val st = remember {
        ChromeState(scope) { view.performHapticFeedback(when (it) { Buzz.Tick -> H.CLOCK_TICK; Buzz.Click -> H.CONTEXT_CLICK; Buzz.Heavy -> H.LONG_PRESS; Buzz.Snap -> H.GESTURE_END; Buzz.Edge -> H.KEYBOARD_TAP }) }
            .apply { acts.addAll(listOf(Act.Music, Act.Timer)); show(); made(this) }
    }
    val levels = remember { mapOf("bright" to Animatable(.9f), "vol" to Animatable(.46f), "ring" to Animatable(.7f), "alarm" to Animatable(.55f)) }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { delay(1000); now = LocalDateTime.now(); st.second() } }
    val time = now.format(DateTimeFormatter.ofPattern("H:mm")); val date = now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
    val busy by remember { derivedStateOf { st.sheet != null || st.open || st.edit || st.main != null && st.p.targetValue > .5f } }
    BackHandler(busy) { st.back() }
    val paper = remember { Wallpaper(view.context) }
    val colors = remember(st.on["dark"], ChromeLook.finish) { ChromeColors(st.on["dark"] == true, ChromeLook.finish, paper) }
    val solid = remember { Animatable(if (colors.solid) 1f else 0f) }
    LaunchedEffect(colors.solid) { solid.animateTo(if (colors.solid) 1f else 0f, ChromeMotion.fade) }
    val light = remember { Animatable(0f) }
    LaunchedEffect(colors) { light.animateTo(if (colors.dark) 0f else .74f, ChromeMotion.fade) }

    BoxWithConstraints(Modifier.fillMaxSize().drawBehind { drawRect(Color(0xFF04102E)) }) {
        val d = LocalDensity.current.density; val w = maxWidth.value
        val cam = remember { (view.context as Activity).window.windowManager.currentWindowMetrics.windowInsets.displayCutout?.boundingRectTop?.takeIf { !it.isEmpty } }
        // Round cameras report a box from the screen edge; the hole sits in its lower half.
        val camY = if (cam != null) ((cam.bottom - cam.width() * .5f - (cam.bottom - cam.width() * .5f) * .18f) / d).coerceIn(20f, 34f) else 26f
        val grid = remember(w, maxHeight) { ChromeGrid(w, maxHeight.value).also { st.layout = ChromeLayout(st, it, tiles) } }
        // Positions are fixed, so text stops growing where it would leave its tile, and right to left keeps the same places.
        CompositionLocalProvider(LocalDensity provides Density(d, LocalDensity.current.fontScale.coerceAtMost(1.3f)), LocalLayoutDirection provides LayoutDirection.Ltr, LocalChrome provides colors, LocalGlass provides remember(glass, w) { GlassSource(glass, Size(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat())) }) {
            Box(Modifier.fillMaxSize().panelPull(st).pointerInput(Unit) { detectTapGestures { if (st.sheet != null || st.card || st.edit) st.back() else if (st.open) st.openPanel(false) } }) {
                Image(wall, null, Modifier.fillMaxSize().graphicsLayer { val k = 1.08f - c01(st.q.value) * .07f; scaleX = k; scaleY = k }, contentScale = ContentScale.Crop)
                Home(st, time, date)
                Image(back, null, Modifier.fillMaxSize().graphicsLayer { alpha = c01(st.q.value * 1.8f) }, contentScale = ContentScale.FillBounds)
                Box(Modifier.fillMaxSize().drawBehind { val a = light.value * c01(st.q.value * 1.8f); if (a > 0f) drawRect(Color(0xFFEEF0F7), alpha = c01(a)) })
                Box(Modifier.fillMaxSize().drawBehind { val a = solid.value * c01(st.q.value * 1.8f); if (a > 0f) drawRect(colors.panel, alpha = a) })
                ChromePanel(st, grid, art, time, date, levels)
                ChromeSheet(st, grid, art, levels)
            }
            Row(Modifier.fillMaxWidth().offset(y = (camY - 10f).dp).padding(horizontal = 24.dp), Arrangement.SpaceBetween) {
                val tint = { if (colors.dark || st.q.value < .5f) Color.White else Navy }
                Label(time, 14f, tint, Modifier.graphicsLayer { alpha = c01(1f - st.p.value * 3f) * c01(1f - st.q.value * 2f) }, FontWeight.SemiBold)
                Label("72%", 13f, tint, Modifier.graphicsLayer { alpha = c01(1f - st.p.value * 3f) * if ((st.main?.w ?: 0f) > 200f || w < 350f && st.acts.size > 1) 0f else 1f }, FontWeight.SemiBold, shadow = colors.dark || !st.open)
            }
            ChromeIsland(st, art, maxWidth, camY)
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = (1f - c01(levels.getValue("bright").value)) * .55f }.drawBehind { drawRect(Color.Black) })
        }
    }
}

@Composable
private fun Home(st: ChromeState, time: String, date: String) {
    val context = LocalView.current.context; val chrome = remember(ChromeLook.finish) { ChromeColors(true, ChromeLook.finish, Wallpaper(context)) }; val white = { Color.White }
    val there by remember { derivedStateOf { st.q.value < .29f } }
    if (there) Box(Modifier.fillMaxSize().graphicsLayer { alpha = c01(1f - st.q.value * 3.5f) }) {
        Column(Modifier.offset(26.dp, 320.dp)) { Label(time, 80f, white, weight = FontWeight.SemiBold, spacing = -4f, shadow = true); Label(date, 17f, white, shadow = true) }
        Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(start = 22.dp, end = 22.dp, bottom = 40.dp), Arrangement.SpaceBetween) {
            for ((i, n, a) in listOf(Triple("call", "Call", Act.Call), Triple("timer", "Timer", Act.Timer), Triple("bolt", "Charger", Act.Charge), Triple("buds", "Earbuds", Act.Buds))) Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(62.dp).pressable("Send $n to the island", .88f) { st.add(a) }.clip(RoundedCornerShape(22.dp)).drawBehind { drawRect(chrome.fill(size)) }, Alignment.Center) { Glyph(i, { chrome.onText }) }
                Label(n, 12f, white, shadow = true)
            }
        }
    }
}
