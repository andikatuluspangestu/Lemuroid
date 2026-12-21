package com.swordfish.touchinput.radial.layouts

import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swordfish.touchinput.radial.layouts.shared.ComposeTouchLayouts
import gg.padkit.PadKitScope
import gg.padkit.controls.ControlButton
import gg.padkit.controls.ControlCross
import gg.padkit.ids.Id
import kotlin.math.hypot

/**
 * Portrait "device" layout for the Game Boy Color: a yellow shell with the screen bezel on top and
 * the controls placed like on the real handheld. Positions are fractions of the screen so the
 * artwork keeps its proportions on any phone.
 */
object GbcShell {
    /** Bottom edge of the screen bezel, as a fraction of the screen height. */
    const val SCREEN_BOTTOM_FRACTION = 0.53f

    private val bodyLight = Color(0xFFF7CE3A)
    private val bodyBase = Color(0xFFF0BF18)
    private val bodyEdge = Color(0xFFC99A0A)
    internal val plastic = Color(0xFF2B2B2B)
    internal val plasticPressed = Color(0xFF151515)
    internal val plasticHighlight = Color(0xFF4A4A4A)
    internal val printed = Color(0xFF6B5000)

    internal fun bodyBrush(height: Float) = Brush.verticalGradient(listOf(bodyLight, bodyBase), 0f, height)

    internal val edge = bodyEdge
}

/** The painted shell. [screenRect] is the game viewport in this composable's own coordinates. */
@Composable
fun GbcShellFrame(
    screenRect: Rect?,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val bezelRadius = 28.dp.toPx()
        val body =
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                if (screenRect != null) addRoundRect(RoundRect(screenRect, CornerRadius(bezelRadius)))
            }
        drawPath(body, GbcShell.bodyBrush(size.height))

        if (screenRect != null) {
            drawRoundRect(
                color = GbcShell.edge,
                topLeft = screenRect.topLeft,
                size = screenRect.size,
                cornerRadius = CornerRadius(bezelRadius),
                style = Stroke(width = 3.dp.toPx()),
            )
            // Faint lighter panel behind the controls, like the molded plate on the real shell.
            drawRect(
                color = Color.White.copy(alpha = 0.07f),
                topLeft = Offset(size.width * 0.14f, screenRect.bottom + 12.dp.toPx()),
                size = Size(size.width * 0.72f, size.height - screenRect.bottom - 12.dp.toPx()),
            )
        }

        drawSpeaker(center = Offset(size.width * 0.87f, size.height * 0.925f), radius = size.width * 0.095f)
    }
}

private fun DrawScope.drawSpeaker(
    center: Offset,
    radius: Float,
) {
    val step = radius / 3.4f
    val dot = step * 0.32f
    rotate(degrees = -35f, pivot = center) {
        for (row in -4..4) {
            for (col in -4..4) {
                val x = col * step + if (row % 2 != 0) step / 2f else 0f
                val y = row * step
                if (hypot(x, y) <= radius) {
                    drawCircle(Color(0xCC1B1500), radius = dot, center = Offset(center.x + x, center.y + y))
                }
            }
        }
    }
}

/** D-pad, A, B, Select, Start and Menu, laid out over the shell. */
@Composable
fun PadKitScope.GbcShellControls(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        fun Modifier.centeredAt(
            xFraction: Float,
            yFraction: Float,
            width: Dp,
            height: Dp,
        ) = offset(x = w * xFraction - width / 2, y = h * yFraction - height / 2).size(width, height)

        val dpadSize = w * 0.42f
        ControlCross(
            modifier = Modifier.centeredAt(0.247f, 0.75f, dpadSize, dpadSize),
            id = Id.DiscreteDirection(ComposeTouchLayouts.MOTION_SOURCE_DPAD),
            allowDiagonals = true,
            background = { },
            foreground = { GbcCross(it) },
        )

        val round = w * 0.21f
        ShellButton(
            modifier = Modifier.centeredAt(0.858f, 0.706f, round, round),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_A),
        ) { GbcRoundButton(it, "A") }
        ShellButton(
            modifier = Modifier.centeredAt(0.6875f, 0.795f, round, round),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_B),
        ) { GbcRoundButton(it, "B") }

        val hit = w * 0.2f
        val hitHeight = 52.dp
        ShellButton(
            modifier = Modifier.centeredAt(0.167f, 0.919f, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_MODE),
        ) { GbcMenuButton(it) }
        ShellButton(
            modifier = Modifier.centeredAt(0.393f, 0.919f, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_SELECT),
        ) { GbcPill(it) }
        ShellButton(
            modifier = Modifier.centeredAt(0.608f, 0.919f, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_START),
        ) { GbcPill(it) }

        ShellLabel("MENU", Modifier.centeredAt(0.167f, 0.9535f, hit, 16.dp))
        ShellLabel("SELECT", Modifier.centeredAt(0.393f, 0.9535f, hit, 16.dp))
        ShellLabel("START", Modifier.centeredAt(0.608f, 0.9535f, hit, 16.dp))
    }
}

@Composable
private fun PadKitScope.ShellButton(
    modifier: Modifier,
    id: Id.Key,
    foreground: @Composable (State<Boolean>) -> Unit,
) {
    ControlButton(
        modifier = modifier,
        id = id,
        foreground = foreground,
        background = { },
    )
}

@Composable
private fun ShellLabel(
    text: String,
    modifier: Modifier,
) {
    // The printed labels repeat what the buttons already announce, so they stay out of accessibility.
    Box(modifier = modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = GbcShell.printed,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun GbcRoundButton(
    pressed: State<Boolean>,
    label: String,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            val s = if (pressed.value) 0.94f else 1f
            scale(s) {
                drawCircle(Color(0x33000000), radius = r, center = center + Offset(0f, 2.dp.toPx()))
                drawCircle(
                    brush =
                        Brush.verticalGradient(
                            if (pressed.value) {
                                listOf(GbcShell.plasticPressed, GbcShell.plastic)
                            } else {
                                listOf(GbcShell.plasticHighlight, GbcShell.plastic)
                            },
                        ),
                    radius = r,
                )
            }
        }
        Text(
            text = label,
            color = Color(0xFF6A6A6A),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun GbcPill(pressed: State<Boolean>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val pillW = size.width * 0.62f
        val pillH = 26.dp.toPx()
        val topLeft = Offset((size.width - pillW) / 2f, (size.height - pillH) / 2f)
        drawRoundRect(
            color = if (pressed.value) GbcShell.plasticPressed else GbcShell.plastic,
            topLeft = topLeft + Offset(0f, if (pressed.value) 1.dp.toPx() else 0f),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(pillH / 2f),
        )
    }
}

@Composable
private fun GbcMenuButton(pressed: State<Boolean>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val r = 15.dp.toPx()
        drawCircle(if (pressed.value) GbcShell.plasticPressed else GbcShell.plastic, radius = r)
        drawCircle(Color(0xFF6A6A6A), radius = r * 0.42f, style = Stroke(width = 2.dp.toPx()))
        drawCircle(Color(0xFF6A6A6A), radius = r * 0.12f)
    }
}

@Composable
private fun GbcCross(direction: State<Offset>) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val d = direction.value
        val left = d.x < -0.35f
        val right = d.x > 0.35f
        val up = d.y > 0.35f
        val down = d.y < -0.35f

        val arm = size.minDimension * 0.34f
        val radius = CornerRadius(arm * 0.28f)
        val horizontal = Rect(Offset(0f, (size.height - arm) / 2f), Size(size.width, arm))
        val vertical = Rect(Offset((size.width - arm) / 2f, 0f), Size(arm, size.height))

        val barH = Path().apply { addRoundRect(RoundRect(horizontal, radius)) }
        val barV = Path().apply { addRoundRect(RoundRect(vertical, radius)) }
        val shape = Path.combine(PathOperation.Union, barH, barV)
        drawPath(shape, GbcShell.plastic)
        drawPath(shape, GbcShell.plasticHighlight, style = Stroke(width = 1.5.dp.toPx()))

        val c = Offset(size.width / 2f, size.height / 2f)
        val reach = size.minDimension / 2f
        val tri = arm * 0.3f
        val arrow = Color(0xFF555555)
        val lit = Color(0xFF8A8A8A)
        fun arrowAt(
            dx: Float,
            dy: Float,
            active: Boolean,
        ) {
            val tip = c + Offset(dx, dy) * (reach * 0.78f)
            val base = c + Offset(dx, dy) * (reach * 0.78f - tri * 1.2f)
            val px = -dy
            val py = dx
            val path =
                Path().apply {
                    moveTo(tip.x, tip.y)
                    lineTo(base.x + px * tri * 0.7f, base.y + py * tri * 0.7f)
                    lineTo(base.x - px * tri * 0.7f, base.y - py * tri * 0.7f)
                    close()
                }
            drawPath(path, if (active) lit else arrow)
        }
        arrowAt(-1f, 0f, left)
        arrowAt(1f, 0f, right)
        arrowAt(0f, -1f, up)
        arrowAt(0f, 1f, down)

        drawCircle(Color(0xFF1F1F1F), radius = arm * 0.3f, center = c)
    }
}
