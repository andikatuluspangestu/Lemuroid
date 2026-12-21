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
import androidx.compose.ui.graphics.StrokeCap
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
import com.swordfish.touchinput.radial.settings.TouchControllerID
import gg.padkit.PadKitScope
import gg.padkit.controls.ControlButton
import gg.padkit.controls.ControlCross
import gg.padkit.ids.Id
import kotlin.math.hypot

/** Paint of a handheld shell: body, screen surround, buttons and speaker. */
class ShellSkin(
    val bodyLight: Color,
    val bodyBase: Color,
    val bodyEdge: Color,
    /** Plate around the screen. Null means the screen sits directly in the body. */
    val screenSurround: Color?,
    val plastic: Color,
    val plasticPressed: Color,
    val plasticHighlight: Color,
    val faceButton: Color,
    val faceButtonPressed: Color,
    val faceButtonHighlight: Color,
    val faceButtonLabel: Color,
    val pill: Color,
    val pillPressed: Color,
    val printed: Color,
    val speakerDots: Boolean,
    val speakerColor: Color,
)

/**
 * Portrait "device" layouts for the Game Boy family: a handheld body with the screen on top and the
 * controls placed like on the real console. Positions are fractions of the screen so the artwork
 * keeps its proportions on any phone.
 */
object GbcShell {
    /** Bottom edge of the screen, as a fraction of the screen height. */
    const val SCREEN_BOTTOM_FRACTION = 0.53f

    val Gbc =
        ShellSkin(
            bodyLight = Color(0xFFF7CE3A),
            bodyBase = Color(0xFFF0BF18),
            bodyEdge = Color(0xFFC99A0A),
            screenSurround = null,
            plastic = Color(0xFF2B2B2B),
            plasticPressed = Color(0xFF151515),
            plasticHighlight = Color(0xFF4A4A4A),
            faceButton = Color(0xFF2B2B2B),
            faceButtonPressed = Color(0xFF151515),
            faceButtonHighlight = Color(0xFF4A4A4A),
            faceButtonLabel = Color(0xFF6A6A6A),
            pill = Color(0xFF2B2B2B),
            pillPressed = Color(0xFF151515),
            printed = Color(0xFF6B5000),
            speakerDots = true,
            speakerColor = Color(0xCC1B1500),
        )

    val Gb =
        ShellSkin(
            bodyLight = Color(0xFFD3CFC8),
            bodyBase = Color(0xFFC3BFB7),
            bodyEdge = Color(0xFF8E8A83),
            screenSurround = Color(0xFF5E5D69),
            plastic = Color(0xFF202020),
            plasticPressed = Color(0xFF0E0E0E),
            plasticHighlight = Color(0xFF454545),
            faceButton = Color(0xFFA32552),
            faceButtonPressed = Color(0xFF741A3A),
            faceButtonHighlight = Color(0xFFC24A74),
            faceButtonLabel = Color(0xFFE9C3D1),
            pill = Color(0xFF7D7A82),
            pillPressed = Color(0xFF55535A),
            printed = Color(0xFF45455A),
            speakerDots = false,
            speakerColor = Color(0xFF8E8A83),
        )

    fun skinFor(id: TouchControllerID): ShellSkin? =
        when (id) {
            TouchControllerID.GBC -> Gbc
            TouchControllerID.GB -> Gb
            else -> null
        }
}

/** The painted shell. [screenRect] is the game viewport in this composable's own coordinates. */
@Composable
fun GbcShellFrame(
    screenRect: Rect?,
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val bezelRadius = 28.dp.toPx()
        val surroundWidth = if (skin.screenSurround != null) 16.dp.toPx() else 0f
        val outer = screenRect?.inflate(surroundWidth)
        val outerRadius = bezelRadius + surroundWidth * 0.6f

        val body =
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRect(Rect(Offset.Zero, size))
                if (outer != null) addRoundRect(RoundRect(outer, CornerRadius(outerRadius)))
            }
        drawPath(body, Brush.verticalGradient(listOf(skin.bodyLight, skin.bodyBase), 0f, size.height))

        if (outer != null && screenRect != null) {
            drawRoundRect(
                color = skin.bodyEdge,
                topLeft = outer.topLeft,
                size = outer.size,
                cornerRadius = CornerRadius(outerRadius),
                style = Stroke(width = 3.dp.toPx()),
            )
            if (skin.screenSurround != null) {
                val plate =
                    Path().apply {
                        fillType = PathFillType.EvenOdd
                        addRoundRect(RoundRect(outer, CornerRadius(outerRadius)))
                        addRoundRect(RoundRect(screenRect, CornerRadius(bezelRadius)))
                    }
                drawPath(plate, skin.screenSurround)
            }
            // Faint lighter panel behind the controls, like the molded plate on the real shell.
            drawRect(
                color = Color.White.copy(alpha = 0.07f),
                topLeft = Offset(size.width * 0.14f, outer.bottom + 12.dp.toPx()),
                size = Size(size.width * 0.72f, size.height - outer.bottom - 12.dp.toPx()),
            )
        }

        val speakerCenter = Offset(size.width * 0.855f, size.height * 0.925f)
        if (skin.speakerDots) {
            drawSpeakerDots(speakerCenter, size.width * 0.095f, skin.speakerColor)
        } else {
            drawSpeakerGrooves(speakerCenter, size.width * 0.065f, skin.speakerColor)
        }
    }
}

private fun DrawScope.drawSpeakerDots(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val step = radius / 3.4f
    val dot = step * 0.32f
    rotate(degrees = -35f, pivot = center) {
        for (row in -4..4) {
            for (col in -4..4) {
                val x = col * step + if (row % 2 != 0) step / 2f else 0f
                val y = row * step
                if (hypot(x, y) <= radius) {
                    drawCircle(color, radius = dot, center = Offset(center.x + x, center.y + y))
                }
            }
        }
    }
}

private fun DrawScope.drawSpeakerGrooves(
    center: Offset,
    radius: Float,
    color: Color,
) {
    val gap = 9.dp.toPx()
    rotate(degrees = -30f, pivot = center) {
        for (i in -3..2) {
            val y = center.y + (i + 0.5f) * gap
            drawLine(
                color = color,
                start = Offset(center.x - radius, y),
                end = Offset(center.x + radius, y),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )
        }
    }
}

/** D-pad, A, B, Select, Start and Menu, laid out over the shell. */
@Composable
fun PadKitScope.GbcShellControls(
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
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
            foreground = { ShellCross(it, skin) },
        )

        val round = w * 0.21f
        ShellButton(
            modifier = Modifier.centeredAt(0.858f, 0.706f, round, round),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_A),
        ) { ShellRoundButton(it, "A", skin) }
        ShellButton(
            modifier = Modifier.centeredAt(0.6875f, 0.795f, round, round),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_B),
        ) { ShellRoundButton(it, "B", skin) }

        val hit = w * 0.2f
        val hitHeight = 52.dp
        ShellButton(
            modifier = Modifier.centeredAt(0.167f, 0.919f, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_MODE),
        ) { ShellMenuButton(it, skin) }
        ShellButton(
            modifier = Modifier.centeredAt(0.393f, 0.919f, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_SELECT),
        ) { ShellPill(it, skin) }
        ShellButton(
            modifier = Modifier.centeredAt(0.608f, 0.919f, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_START),
        ) { ShellPill(it, skin) }

        ShellLabel("MENU", skin, Modifier.centeredAt(0.167f, 0.9535f, hit, 16.dp))
        ShellLabel("SELECT", skin, Modifier.centeredAt(0.393f, 0.9535f, hit, 16.dp))
        ShellLabel("START", skin, Modifier.centeredAt(0.608f, 0.9535f, hit, 16.dp))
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
    skin: ShellSkin,
    modifier: Modifier,
) {
    // The printed labels repeat what the buttons already announce, so they stay out of accessibility.
    Box(modifier = modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = skin.printed,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ShellRoundButton(
    pressed: State<Boolean>,
    label: String,
    skin: ShellSkin,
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
                                listOf(skin.faceButtonPressed, skin.faceButton)
                            } else {
                                listOf(skin.faceButtonHighlight, skin.faceButton)
                            },
                        ),
                    radius = r,
                )
            }
        }
        Text(
            text = label,
            color = skin.faceButtonLabel,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun ShellPill(
    pressed: State<Boolean>,
    skin: ShellSkin,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val pillW = size.width * 0.62f
        val pillH = 26.dp.toPx()
        val topLeft = Offset((size.width - pillW) / 2f, (size.height - pillH) / 2f)
        drawRoundRect(
            color = if (pressed.value) skin.pillPressed else skin.pill,
            topLeft = topLeft + Offset(0f, if (pressed.value) 1.dp.toPx() else 0f),
            size = Size(pillW, pillH),
            cornerRadius = CornerRadius(pillH / 2f),
        )
    }
}

@Composable
private fun ShellMenuButton(
    pressed: State<Boolean>,
    skin: ShellSkin,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val r = 15.dp.toPx()
        drawCircle(if (pressed.value) skin.plasticPressed else skin.plastic, radius = r)
        drawCircle(Color(0xFF8A8A8A), radius = r * 0.42f, style = Stroke(width = 2.dp.toPx()))
        drawCircle(Color(0xFF8A8A8A), radius = r * 0.12f)
    }
}

@Composable
private fun ShellCross(
    direction: State<Offset>,
    skin: ShellSkin,
) {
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
        drawPath(shape, skin.plastic)
        drawPath(shape, skin.plasticHighlight, style = Stroke(width = 1.5.dp.toPx()))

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
