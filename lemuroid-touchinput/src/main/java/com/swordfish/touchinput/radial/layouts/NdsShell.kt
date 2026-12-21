package com.swordfish.touchinput.radial.layouts

import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.swordfish.touchinput.controller.R
import com.swordfish.touchinput.radial.layouts.shared.ComposeTouchLayouts
import com.swordfish.touchinput.radial.settings.TouchControllerID
import gg.padkit.PadKitScope
import gg.padkit.controls.ControlCross
import gg.padkit.ids.Id
import kotlin.math.roundToInt

/**
 * Portrait Nintendo DS shell. Both screens come from one emulator picture, so the cores are told to
 * leave a gap of [SCREEN_GAP] pixels between them and the hinge is drawn in that gap. Everything is
 * placed from the game viewport, in units of the shell width, so it scales to any phone.
 */
object NdsShell {
    /** Gap between the two screens, in emulated pixels. */
    const val SCREEN_GAP = 96

    internal const val LEFT = 0.25f
    internal const val WIDTH = 0.50f
    internal const val TOP = 0.07f
    internal const val TOOLBAR = 0.3f

    /** Height of the whole emulator picture (two screens and the gap) over its width. */
    internal const val VIEW_ASPECT = (384f + SCREEN_GAP) / 256f
    internal const val VIEW_H = WIDTH * VIEW_ASPECT
    internal const val SCREEN_H = WIDTH * 192f / 256f
    internal const val DEVICE_H = TOP + VIEW_H + TOP

    /** The core option that sets the gap between the screens, or null if [id] is not a DS core. */
    fun gapOptionKey(id: TouchControllerID): String? =
        when (id) {
            TouchControllerID.MELONDS -> "melonds_screen_gap"
            TouchControllerID.DESMUME -> "desmume_screens_gap"
            else -> null
        }

    /** Where the game view goes on a screen of the given size, in dp. */
    fun viewportIn(
        width: Dp,
        height: Dp,
    ): DpRect {
        // The console sits a little above the middle, the toolbar fits under it.
        val deviceTop = ((height - width * (DEVICE_H + TOOLBAR)) * 0.4f).coerceAtLeast(0.dp)
        val left = width * LEFT
        val top = deviceTop + width * TOP
        return DpRect(left, top, left + width * WIDTH, top + width * VIEW_H)
    }
}

/** Positions of the shell artwork, derived from the viewport the game is drawn in. */
internal class NdsMetrics(val viewport: Rect) {
    val u = viewport.width / NdsShell.WIDTH
    private val ox = viewport.left - NdsShell.LEFT * u
    private val oy = viewport.top - NdsShell.TOP * u

    fun x(f: Float) = ox + f * u

    fun y(f: Float) = oy + f * u

    val device = Rect(ox, oy, ox + u, oy + NdsShell.DEVICE_H * u)
    val topScreen = Rect(viewport.left, viewport.top, viewport.right, viewport.top + NdsShell.SCREEN_H * u)
    val bottomScreen = Rect(viewport.left, viewport.bottom - NdsShell.SCREEN_H * u, viewport.right, viewport.bottom)
}

private object NdsPos {
    const val DPAD_X = 0.12f
    const val DPAD_Y = 0.80f
    const val DPAD_SIZE = 0.20f
    const val FACE_X = 0.878f
    const val FACE_Y = 0.78f
    const val FACE_STEP = 0.0725f
    const val ROW_X = 0.885f
    const val START_Y = 0.936f
    const val SELECT_Y = 1.030f
    const val DOT_X = 0.83f
    const val ROW_WIDTH = 0.23f
    const val ROW_HEIGHT = 0.094f
    const val SHOULDER_L_X = 0.115f
    const val SHOULDER_R_X = 0.885f
    const val TOOLBAR_Y = 1.18f
    const val TOOLBAR_WIDTH = 0.2f
    const val TOOLBAR_HEIGHT = 0.1f
    const val MIC_X = 0.28f
    const val MENU_X = 0.5f
    const val CLOSE_X = 0.72f
}

/** The painted DS. [screenRect] is the game viewport in this composable's own coordinates. */
@Composable
internal fun NdsShellFrame(
    screenRect: Rect?,
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        if (screenRect == null) return@Canvas
        val m = NdsMetrics(screenRect)
        val u = m.u
        val screenRadius = CornerRadius(3.dp.toPx())

        val body =
            Path().apply {
                fillType = PathFillType.EvenOdd
                addRoundRect(RoundRect(m.device, CornerRadius(0.05f * u)))
                addRoundRect(RoundRect(m.topScreen, screenRadius))
                addRoundRect(RoundRect(m.bottomScreen, screenRadius))
            }
        drawPath(body, Brush.verticalGradient(listOf(skin.bodyLight, skin.bodyBase), m.device.top, m.device.bottom))
        drawRoundRect(
            color = skin.bodyEdge,
            topLeft = m.device.topLeft,
            size = m.device.size,
            cornerRadius = CornerRadius(0.05f * u),
            style = Stroke(width = 2.dp.toPx()),
        )

        // Glossy black bezel around each screen.
        val bezelWidth = 0.02f * u
        listOf(m.topScreen, m.bottomScreen).forEach { screen ->
            val outer = screen.inflate(bezelWidth)
            val plate =
                Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRoundRect(RoundRect(outer, CornerRadius(0.02f * u)))
                    addRoundRect(RoundRect(screen, screenRadius))
                }
            drawPath(plate, skin.screenSurround ?: Color.Black)
            drawRoundRect(
                color = skin.plasticHighlight.copy(alpha = 0.5f),
                topLeft = outer.topLeft,
                size = outer.size,
                cornerRadius = CornerRadius(0.02f * u),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Hinge: a cylinder across the whole width, sitting in the gap between the screens.
        val hingeTop = m.topScreen.bottom + 0.06f * u
        val hingeHeight = 0.0675f * u
        val hinge = Rect(m.device.left, hingeTop, m.device.right, hingeTop + hingeHeight)
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(skin.bodyEdge, skin.bodyBase, skin.bodyLight), hinge.top, hinge.bottom),
            topLeft = hinge.topLeft,
            size = hinge.size,
            cornerRadius = CornerRadius(hingeHeight / 2f),
        )
        listOf(hinge.top, hinge.bottom).forEach { y ->
            drawLine(
                color = Color.Black.copy(alpha = 0.55f),
                start = Offset(m.device.left + 0.03f * u, y),
                end = Offset(m.device.right - 0.03f * u, y),
                strokeWidth = 1.5.dp.toPx(),
            )
        }
        // Microphone hole.
        drawCircle(skin.speakerColor, radius = 0.006f * u, center = Offset(m.x(0.5f), hinge.center.y))

        // Speaker grilles either side of the top screen.
        listOf(0.105f, 0.895f).forEach { fx ->
            for (row in 0..1) {
                for (col in -1..1) {
                    drawCircle(
                        color = skin.speakerColor,
                        radius = 0.005f * u,
                        center = Offset(m.x(fx) + col * 0.022f * u, m.topScreen.center.y + (row - 0.5f) * 0.022f * u),
                    )
                }
            }
        }
    }
}

/** D-pad, A/B/X/Y, Start, Select, shoulder buttons and the Menu, mic and close-screen buttons. */
@Composable
internal fun PadKitScope.NdsShellControls(
    skin: ShellSkin,
    screenRect: Rect?,
    controller: TouchControllerID?,
    modifier: Modifier = Modifier,
) {
    if (screenRect == null) return
    Box(modifier = modifier.fillMaxSize()) {
        NdsControlsLayout(
            metrics = NdsMetrics(screenRect),
            skin = skin,
            controller = controller,
            button = { keyCode, buttonModifier, foreground ->
                ShellButton(modifier = buttonModifier, id = Id.Key(keyCode), foreground = foreground)
            },
            cross = { crossModifier, foreground ->
                ControlCross(
                    modifier = crossModifier,
                    id = Id.DiscreteDirection(ComposeTouchLayouts.MOTION_SOURCE_DPAD),
                    allowDiagonals = true,
                    background = { },
                    foreground = { foreground(it) },
                )
            },
        )
    }
}

@Composable
private fun NdsControlsLayout(
    metrics: NdsMetrics,
    skin: ShellSkin,
    controller: TouchControllerID?,
    button: @Composable (Int, Modifier, @Composable (State<Boolean>) -> Unit) -> Unit,
    cross: @Composable (Modifier, @Composable (State<Offset>) -> Unit) -> Unit,
) {
    val density = LocalDensity.current
    val u = metrics.u

    fun Modifier.at(
        fx: Float,
        fy: Float,
        w: Float,
        h: Float,
    ): Modifier {
        val wPx = w * u
        val hPx = h * u
        return offset { IntOffset((metrics.x(fx) - wPx / 2f).roundToInt(), (metrics.y(fy) - hPx / 2f).roundToInt()) }
            .size(with(density) { wPx.toDp() }, with(density) { hPx.toDp() })
    }

    cross(Modifier.at(NdsPos.DPAD_X, NdsPos.DPAD_Y, NdsPos.DPAD_SIZE, NdsPos.DPAD_SIZE)) { ShellCross(it, skin) }

    val step = NdsPos.FACE_STEP
    listOf(
        Triple(KeyEvent.KEYCODE_BUTTON_X, "X", Offset(0f, -step)),
        Triple(KeyEvent.KEYCODE_BUTTON_A, "A", Offset(step, 0f)),
        Triple(KeyEvent.KEYCODE_BUTTON_B, "B", Offset(0f, step)),
        Triple(KeyEvent.KEYCODE_BUTTON_Y, "Y", Offset(-step, 0f)),
    ).forEach { (keyCode, label, offset) ->
        button(
            keyCode,
            Modifier.at(NdsPos.FACE_X + offset.x, NdsPos.FACE_Y + offset.y, step, step),
        ) { ShellRoundButton(it, label, skin, textSize = 15.sp) }
    }

    listOf(
        Triple(KeyEvent.KEYCODE_BUTTON_START, "START", NdsPos.START_Y),
        Triple(KeyEvent.KEYCODE_BUTTON_SELECT, "SELECT", NdsPos.SELECT_Y),
    ).forEach { (keyCode, label, y) ->
        button(keyCode, Modifier.at(NdsPos.ROW_X, y, NdsPos.ROW_WIDTH, NdsPos.ROW_HEIGHT)) {
            NdsDotButton(it, skin)
        }
        ShellLabel(label, skin, Modifier.at(0.92f, y, 0.12f, 0.04f), fontSize = 9.sp)
    }

    val hingeCenterY = NdsShell.TOP + NdsShell.SCREEN_H + 0.06f + 0.03375f
    button(KeyEvent.KEYCODE_BUTTON_L1, Modifier.at(NdsPos.SHOULDER_L_X, hingeCenterY, 0.23f, 0.14f)) {
        NdsShoulderButton(it, "L", skin)
    }
    button(KeyEvent.KEYCODE_BUTTON_R1, Modifier.at(NdsPos.SHOULDER_R_X, hingeCenterY, 0.23f, 0.14f)) {
        NdsShoulderButton(it, "R", skin)
    }

    // The two cores read the mic and close-screen buttons from swapped keys.
    val micKey =
        if (controller == TouchControllerID.DESMUME) KeyEvent.KEYCODE_BUTTON_THUMBL else KeyEvent.KEYCODE_BUTTON_L2
    val closeKey =
        if (controller == TouchControllerID.DESMUME) KeyEvent.KEYCODE_BUTTON_L2 else KeyEvent.KEYCODE_BUTTON_THUMBL

    button(micKey, Modifier.at(NdsPos.MIC_X, NdsPos.TOOLBAR_Y, NdsPos.TOOLBAR_WIDTH, NdsPos.TOOLBAR_HEIGHT)) {
        NdsIconButton(it, R.drawable.button_mic, skin)
    }
    button(KeyEvent.KEYCODE_BUTTON_MODE, Modifier.at(NdsPos.MENU_X, NdsPos.TOOLBAR_Y, NdsPos.TOOLBAR_WIDTH, NdsPos.TOOLBAR_HEIGHT)) {
        ShellMenuButton(it, skin)
    }
    button(closeKey, Modifier.at(NdsPos.CLOSE_X, NdsPos.TOOLBAR_Y, NdsPos.TOOLBAR_WIDTH, NdsPos.TOOLBAR_HEIGHT)) {
        NdsIconButton(it, R.drawable.button_close_screen, skin)
    }
    val labelY = NdsPos.TOOLBAR_Y + 0.075f
    ShellLabel("MIC", skin, Modifier.at(NdsPos.MIC_X, labelY, NdsPos.TOOLBAR_WIDTH, 0.04f), fontSize = 9.sp, color = skin.faceButtonLabel)
    ShellLabel("MENU", skin, Modifier.at(NdsPos.MENU_X, labelY, NdsPos.TOOLBAR_WIDTH, 0.04f), fontSize = 9.sp, color = skin.faceButtonLabel)
    ShellLabel("CLOSE", skin, Modifier.at(NdsPos.CLOSE_X, labelY, NdsPos.TOOLBAR_WIDTH, 0.04f), fontSize = 9.sp, color = skin.faceButtonLabel)
}

@Composable
private fun NdsDotButton(
    pressed: State<Boolean>,
    skin: ShellSkin,
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // The dot sits at the left end of the hit area, the printed label to its right.
        val r = size.height * 0.2f
        val c = Offset(size.width * 0.18f, size.height / 2f)
        drawCircle(if (pressed.value) skin.pillPressed else skin.pill, radius = r, center = c)
        drawCircle(skin.plasticHighlight, radius = r, center = c, style = Stroke(width = 1.dp.toPx()))
    }
}

@Composable
private fun NdsShoulderButton(
    pressed: State<Boolean>,
    label: String,
    skin: ShellSkin,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            modifier =
                Modifier
                    .fillMaxSize(0.5f)
                    .clip(RoundedCornerShape(50))
                    .background(if (pressed.value) skin.plasticPressed else skin.plasticHighlight.copy(alpha = 0.55f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label, color = skin.faceButtonLabel, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun NdsIconButton(
    pressed: State<Boolean>,
    icon: Int,
    skin: ShellSkin,
) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(30.dp)) {
            drawCircle(if (pressed.value) skin.plasticPressed else skin.plastic)
            drawCircle(skin.plasticHighlight, style = Stroke(width = 1.dp.toPx()))
        }
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = skin.faceButtonLabel,
            modifier = Modifier.size(18.dp),
        )
    }
}

private val NdsPreviewWidth = 360.dp

/** A small, non-interactive DS for the skin picker, drawn at phone size and scaled to fit. */
@Composable
internal fun NdsShellPreview(
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
    val idle = remember { mutableStateOf(false) }
    val noDirection = remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val height = NdsPreviewWidth * (NdsShell.DEVICE_H + NdsShell.TOOLBAR)

    androidx.compose.foundation.layout.BoxWithConstraints(
        modifier =
            modifier
                .aspectRatio(NdsPreviewWidth / height)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.Black)
                .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        val factor = maxWidth / NdsPreviewWidth
        Box(modifier = Modifier.requiredSize(NdsPreviewWidth, height).scale(factor)) {
            val viewport =
                with(density) {
                    val w = NdsPreviewWidth.toPx()
                    Rect(
                        w * NdsShell.LEFT,
                        w * NdsShell.TOP,
                        w * (NdsShell.LEFT + NdsShell.WIDTH),
                        w * (NdsShell.TOP + NdsShell.VIEW_H),
                    )
                }
            val metrics = NdsMetrics(viewport)

            with(density) {
                Box(
                    Modifier
                        .offset(viewport.left.toDp(), viewport.top.toDp())
                        .size(viewport.width.toDp(), viewport.height.toDp())
                        .background(Color(0xFF0E1410)),
                )
            }
            NdsShellFrame(screenRect = viewport, skin = skin)
            NdsControlsLayout(
                metrics = metrics,
                skin = skin,
                controller = TouchControllerID.MELONDS,
                button = { _, buttonModifier, foreground -> Box(buttonModifier) { foreground(idle) } },
                cross = { crossModifier, foreground -> Box(crossModifier) { foreground(noDirection) } },
            )
        }
    }
}
