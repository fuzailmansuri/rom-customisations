// Chrome style for Quick Settings and the island. SPDX-License-Identifier: Apache-2.0
package com.android.systemui.qs.chrome

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import android.content.Context
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

enum class Buzz { Tick, Click, Heavy, Snap, Edge }

enum class Feel(val k: Float, val z: Float) { Calm(.55f, .18f), Balanced(1f, 0f), Lively(1.4f, -.2f) }

/** Every movement comes from these. Small things may bounce; the panel never does. */
object ChromeMotion {
    var feel by mutableStateOf(Feel.Balanced)

    private fun of(k: Float, z: Float, e: Float): SpringSpec<Float> =
        spring((z + feel.z).coerceAtMost(1f), k * feel.k, e)

    val shape get() = of(300f, .82f, .0005f)
    val follow get() = of(380f, .86f, .0005f)
    val followPx get() = of(380f, .86f, .1f)
    /** Back into a tile: quicker than opening, straight home, and without a long tail. */
    val close: SpringSpec<Float> get() = spring(1f, 620f * feel.k, .004f)
    val press get() = of(900f, .7f, .0005f)
    val fade get() = of(600f, 1f, .002f)
    val panel: SpringSpec<Float> get() = spring(1f, 420f * feel.k, .0005f)
}

typealias Anim = Animatable<Float, AnimationVector1D>

fun mix(a: Float, b: Float, t: Float) = a + (b - a) * t
fun c01(v: Float) = v.coerceIn(0f, 1f)

/** Resistance past a limit: follows the finger, ever more slowly, never beyond [limit]. */
fun rubber(d: Float, limit: Float) = sign(d) * limit * (1f - 1f / (abs(d) * .62f / limit + 1f))

val Navy = Color(0xFF071540)
private val ChromeStops = arrayOf(.05f to Color.White, .38f to Color(0xFFD2CDC9), .56f to Color(0xFFF5F2EF), 1f to Color(0xFFB3ADA9))
private val NavyStops = arrayOf(0f to Color(0xFF27418C), .55f to Navy, 1f to Color(0xFF132A6B))

/** What switched-on things are made of. */
/** Glass, Tint and Chrome show the blurred screen through the tiles. Material is solid, with no blur. */
enum class Finish { Glass, Tint, Chrome, Material }

/** The wallpaper's colours, as the system works them out. */
class Wallpaper(context: Context) {
    private val c = { id: Int -> Color(context.getColor(id)) }
    val accent = listOf(arrayOf(0f to c(android.R.color.system_accent1_500), 1f to c(android.R.color.system_accent1_600)), arrayOf(0f to c(android.R.color.system_accent1_200), 1f to c(android.R.color.system_accent1_300)))
    val deep = c(android.R.color.system_accent1_900)
    val fill = listOf(c(android.R.color.system_accent1_600), c(android.R.color.system_accent1_200)); val onFill = listOf(Color.White, c(android.R.color.system_accent1_800))
    val tile = listOf(c(android.R.color.system_accent2_100), c(android.R.color.system_neutral2_800)); val panel = listOf(c(android.R.color.system_neutral1_50), c(android.R.color.system_neutral1_900))
    val text = listOf(c(android.R.color.system_neutral1_900), c(android.R.color.system_neutral1_50))
}

/**
 * The one shape that every tile and slider has, whatever its size: the corner as a share of the
 * shorter side. Only the media card differs; it has the corners of a wide tile, but is never a pill.
 */
enum class Corners(val share: Float) { Round(.5f), Squircle(.325f), Square(.1f) }

/** Corner of big surfaces such as the media card, for a wide tile [unit] high. */
fun cardCorner(unit: Float, share: Float) = unit * minOf(share, .375f)

/** A rectangle with corners that ease into the sides, as a squircle does, while there is room for them. */
internal fun Path.smooth(r: Rect, k: Float) {
    rewind()
    if (k < 1f || k * 1.529f > r.minDimension / 2 + .5f) { addRoundRect(RoundRect(r, CornerRadius(k.coerceIn(0f, r.minDimension / 2)))); return }
    // One corner, as distances from it along the side it comes from and the side it goes to.
    val p = floatArrayOf(1.0885f, 0f, .8684f, 0f, .6315f, .0749f, .3728f, .1691f, .1691f, .3728f, .0749f, .6315f, 0f, .8684f, 0f, 1.0885f, 0f, 1.5287f)
    fun corner(x: Float, y: Float, ax: Float, ay: Float, bx: Float, by: Float) {
        for (i in p.indices step 6) {
            fun px(j: Int) = x + (ax * p[i + j] + bx * p[i + j + 1]) * k
            fun py(j: Int) = y + (ay * p[i + j] + by * p[i + j + 1]) * k
            cubicTo(px(0), py(0), px(2), py(2), px(4), py(4))
        }
    }
    val e = 1.5287f * k
    moveTo(r.left + e, r.top); lineTo(r.right - e, r.top); corner(r.right, r.top, -1f, 0f, 0f, 1f)
    lineTo(r.right, r.bottom - e); corner(r.right, r.bottom, 0f, -1f, -1f, 0f)
    lineTo(r.left + e, r.bottom); corner(r.left, r.bottom, 1f, 0f, 0f, -1f)
    lineTo(r.left, r.top + e); corner(r.left, r.top, 0f, 1f, 1f, 0f)
    close()
}

/** The chosen shape for anything of a fixed size. */
class TileShape(private val share: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) = Outline.Generic(Path().apply { smooth(Rect(Offset.Zero, size), size.minDimension * share) })
}

object ChromeLook {
    var finish by mutableStateOf(Finish.Glass)
    var corners by mutableStateOf(Corners.Round)
}

private val SoftDark = arrayOf(0f to Color(0xFFF1F2F7), 1f to Color(0xFFE4E6EF))
private val SoftLight = arrayOf(0f to Color(0xFF1A2E6B), 1f to Color(0xFF142557))

class ChromeColors(val dark: Boolean, val finish: Finish, private val paper: Wallpaper) {
    val solid = finish == Finish.Material
    private val i = if (dark) 1 else 0
    val text = if (solid) paper.text[i] else if (dark) Color.White else Navy
    /** What the panel itself is made of, when that isn't the blurred screen. */
    val panel = paper.panel[i]
    val soft = text.copy(alpha = if (dark) .69f else .72f)
    val onText = if (solid) paper.onFill[i] else if (!dark) Color.White else if (finish == Finish.Tint) paper.deep else Navy
    val wash = if (solid) List(2) { paper.tile[i] } else if (dark) listOf(Color(0x30FFFFFF), Color(0x12FFFFFF), Color(0x1AFFFFFF)) else listOf(Color(0xD9FFFFFF), Color(0xC0FFFFFF), Color(0xA8FFFFFF))
    private val stops = when (finish) {
        Finish.Glass -> if (dark) SoftDark else SoftLight
        Finish.Tint -> paper.accent[i]
        Finish.Material -> Array(2) { it.toFloat() to paper.fill[i] }
        Finish.Chrome -> if (dark) ChromeStops else NavyStops
    }
    fun fill(size: Size) = Brush.linearGradient(*stops, start = Offset.Zero, end = Offset(size.width, size.height))
}

val LocalChrome = staticCompositionLocalOf<ChromeColors> { error("no colours") }

/** What shows through the glass: the screen behind, already blurred, covering [screen] pixels. */
class GlassSource(val image: ImageBitmap, val screen: Size)

val LocalGlass = staticCompositionLocalOf<GlassSource> { error("no glass source") }

/** What a tile is made of while it is off: glass over the screen behind it, or a solid colour. */
internal fun DrawScope.surface(g: GlassSource, c: ChromeColors, at: Offset, area: Size = size) {
    if (!c.solid) glassTexture(g, at, area)
    drawRect(Brush.linearGradient(c.wash, Offset.Zero, Offset(area.width, area.height)), size = area)
}

private fun DrawScope.glassTexture(g: GlassSource, at: Offset, area: Size = size) {
    val kx = g.image.width / g.screen.width
    val ky = g.image.height / g.screen.height
    val l = (at.x * kx).toInt().coerceIn(0, g.image.width - 2)
    val t = (at.y * ky).toInt().coerceIn(0, g.image.height - 2)
    val w = (area.width * kx).toInt().coerceIn(1, g.image.width - l)
    val h = (area.height * ky).toInt().coerceIn(1, g.image.height - t)
    drawImage(g.image, IntOffset(l, t), IntSize(w, h), IntOffset.Zero, IntSize(area.width.toInt() + 1, area.height.toInt() + 1))
}

private val Rim = listOf(Color(0xB0FFFFFF), Color(0x1CFFFFFF), Color(0x08FFFFFF), Color(0x55FFFFFF))

private val RimPath = Path()

internal fun DrawScope.rim(r: Rect, radius: Float, alpha: Float = 1f) {
    val w = 1.dp.toPx()
    RimPath.smooth(r.deflate(w / 2), radius - w / 2)
    drawPath(RimPath, Brush.linearGradient(Rim, r.topLeft, r.bottomRight), alpha, Stroke(w))
}

/** Glass at rest position [at] in pixels, filled with polished chrome as [on] goes to 1. */
fun Modifier.chromeGlass(at: () -> Offset, radius: Dp, on: () -> Float = { 0f }): Modifier = composed {
    val g = LocalGlass.current
    val c = LocalChrome.current
    drawWithCache {
        val r = radius.toPx().coerceAtMost(size.minDimension / 2)
        val path = Path().apply { smooth(Rect(Offset.Zero, size), r) }
        val fill = c.fill(size)
        onDrawBehind {
            val o = on()
            if (o < .995f) {
                clipPath(path) {
                    surface(g, c, at())
                }
                if (!c.solid) rim(Rect(Offset.Zero, size), r)
            }
            if (o > .005f) scale(mix(.6f, 1f, o)) { drawPath(path, fill, c01(o * 1.6f)) }
        }
    }
}

/** A rounded rectangle that can change every frame without any layout. */
class MovingShape(private val rect: Rect, private val radius: Float) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density) =
        radius.coerceAtMost(rect.minDimension / 2).let { k -> if (k * 1.529f > rect.minDimension / 2 + .5f) Outline.Rounded(RoundRect(rect, CornerRadius(k))) else Outline.Generic(Path().apply { smooth(rect, k) }) }
}

@Composable
fun Glyph(name: String, tint: () -> Color, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    val parts = remember(name) { ChromeGlyphs.all.getValue(name).map { (f, d) -> f to PathParser().parsePathString(d).toPath() } }
    Canvas(modifier.size(size)) {
        val k = this.size.width / 24f
        scale(k, k, Offset.Zero) {
            for ((filled, p) in parts) {
                if (filled) drawPath(p, tint()) else drawPath(p, tint(), style = Stroke(1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }
    }
}

@Composable
fun Label(
    text: String, size: Float, color: () -> Color, modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Medium, align: TextAlign = TextAlign.Start, spacing: Float = 0f, shadow: Boolean = false,
) = BasicText(
    text, modifier, TextStyle(fontSize = size.sp, fontWeight = weight, textAlign = align, letterSpacing = spacing.sp, fontFeatureSettings = "tnum", shadow = if (shadow) Shadow(Color(0xD0020A22), Offset(0f, 2f), 12f) else null),
    overflow = TextOverflow.Ellipsis, maxLines = 1, color = { color() },
)

/** Tap target with the shared press feel. */
fun Modifier.pressable(label: String, to: Float = .93f, press: Anim? = null, onLong: (() -> Unit)? = null, onTap: () -> Unit): Modifier = composed {
    val scope = rememberCoroutineScope()
    val own = remember { Animatable(1f) }
    val a = press ?: own
    val tap by rememberUpdatedState(onTap)
    val long by rememberUpdatedState(onLong)
    (if (press == null) Modifier.graphicsLayer { scaleX = a.value; scaleY = a.value } else Modifier)
        .semantics { role = Role.Button; onClick(label) { tap(); true } }
        .pointerInput(onLong != null) {
            detectTapGestures(
                onPress = {
                    scope.launch { a.animateTo(to, ChromeMotion.press) }
                    tryAwaitRelease()
                    scope.launch { a.animateTo(1f, ChromeMotion.press) }
                },
                onLongPress = if (onLong != null) ({ long?.invoke() }) else null,
                onTap = { tap() },
            )
        }
}
