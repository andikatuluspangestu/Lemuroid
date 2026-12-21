package com.swordfish.touchinput.radial.layouts

import android.view.KeyEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalDensity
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
import androidx.compose.ui.unit.TextUnit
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
    /** Stable id stored in preferences. Never rename a shipped id. */
    val id: String,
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
    val kind: ShellKind = ShellKind.GAME_BOY,
)

/** Which console body a skin paints. */
enum class ShellKind { GAME_BOY, NINTENDO_DS }

/**
 * Portrait "device" layouts for the Game Boy family: a handheld body with the screen on top and the
 * controls placed like on the real console. Positions are fractions of the screen so the artwork
 * keeps its proportions on any phone.
 */
object GbcShell {
    /** Bottom edge of the screen, as a fraction of the screen height. */
    const val SCREEN_BOTTOM_FRACTION = 0.53f

    // Game Boy Color: black buttons on a colored body, the screen sits straight in the body.
    private fun gbcSkin(
        id: String,
        light: Long,
        base: Long,
        edge: Long,
        printed: Long,
        speaker: Long,
    ) = ShellSkin(
        id = id,
        bodyLight = Color(light),
        bodyBase = Color(base),
        bodyEdge = Color(edge),
        screenSurround = null,
        plastic = Color(0xFF2B2B2B),
        plasticPressed = Color(0xFF151515),
        plasticHighlight = Color(0xFF4A4A4A),
        faceButton = Color(0xFF2B2B2B),
        faceButtonPressed = Color(0xFF151515),
        faceButtonHighlight = Color(0xFF4A4A4A),
        faceButtonLabel = Color(0xFF8A8A8A),
        pill = Color(0xFF2B2B2B),
        pillPressed = Color(0xFF151515),
        printed = Color(printed),
        speakerDots = true,
        speakerColor = Color(speaker),
    )

    val GbcYellow = gbcSkin("yellow", 0xFFF7CE3A, 0xFFF0BF18, 0xFFC99A0A, 0xFF6B5000, 0xCC1B1500)
    val GbcGrape = gbcSkin("grape", 0xFF8E63C6, 0xFF7A4DB4, 0xFF54308A, 0xFFEFE6FB, 0xCC1F0E38)
    val GbcKiwi = gbcSkin("kiwi", 0xFF8ED16B, 0xFF6FBF45, 0xFF4A8F2B, 0xFF16300A, 0xCC12280A)
    val GbcTeal = gbcSkin("teal", 0xFF3FD0CA, 0xFF2FB5B0, 0xFF1B8581, 0xFF04302D, 0xCC062927)

    // Atomic Purple: translucent lavender shell, dark screen surround, gray buttons.
    val GbcAtomic =
        ShellSkin(
            id = "atomic",
            bodyLight = Color(0xFFBBA2DB),
            bodyBase = Color(0xFF9F7FC9),
            bodyEdge = Color(0xFF6F4F9A),
            screenSurround = Color(0xFF32323A),
            plastic = Color(0xFF2F2F36),
            plasticPressed = Color(0xFF1A1A1F),
            plasticHighlight = Color(0xFF5A5A63),
            faceButton = Color(0xFF45454D),
            faceButtonPressed = Color(0xFF2A2A30),
            faceButtonHighlight = Color(0xFF6E6E78),
            faceButtonLabel = Color(0xFFE2E2E8),
            pill = Color(0xFF5E5E68),
            pillPressed = Color(0xFF3A3A42),
            printed = Color(0xFF1E0F38),
            speakerDots = true,
            speakerColor = Color(0xCC241240),
        )

    // Original Game Boy: gray body, dark plate around the screen, magenta A and B.
    val GbDmg =
        ShellSkin(
            id = "dmg",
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

    // Game Boy Pocket: lighter silver body with charcoal buttons.
    val GbPocket =
        ShellSkin(
            id = "pocket",
            bodyLight = Color(0xFFE6E5E0),
            bodyBase = Color(0xFFD7D6D0),
            bodyEdge = Color(0xFFA09F98),
            screenSurround = Color(0xFF4F4F57),
            plastic = Color(0xFF2A2A2E),
            plasticPressed = Color(0xFF151518),
            plasticHighlight = Color(0xFF4D4D55),
            faceButton = Color(0xFF34343A),
            faceButtonPressed = Color(0xFF1B1B1F),
            faceButtonHighlight = Color(0xFF5A5A62),
            faceButtonLabel = Color(0xFFC9C9D0),
            pill = Color(0xFF8A8A92),
            pillPressed = Color(0xFF5E5E66),
            printed = Color(0xFF3B3B46),
            speakerDots = false,
            speakerColor = Color(0xFFA09F98),
        )

    // Nintendo DS Lite in black: dark body, glossy black screen bezels, black buttons.
    val DsOnyx =
        ShellSkin(
            id = "onyx",
            bodyLight = Color(0xFF2B2B2E),
            bodyBase = Color(0xFF1D1D20),
            bodyEdge = Color(0xFF46464B),
            screenSurround = Color(0xFF090909),
            plastic = Color(0xFF101011),
            plasticPressed = Color(0xFF000000),
            plasticHighlight = Color(0xFF5C5C62),
            faceButton = Color(0xFF141415),
            faceButtonPressed = Color(0xFF050505),
            faceButtonHighlight = Color(0xFF4A4A50),
            faceButtonLabel = Color(0xFFD8D8DC),
            pill = Color(0xFF101011),
            pillPressed = Color(0xFF000000),
            printed = Color(0xFF9A9AA2),
            speakerDots = true,
            speakerColor = Color(0xFF050505),
            kind = ShellKind.NINTENDO_DS,
        )

    private val skinsByController: Map<TouchControllerID, List<ShellSkin>> =
        mapOf(
            TouchControllerID.GB to listOf(GbDmg, GbPocket),
            TouchControllerID.GBC to listOf(GbcYellow, GbcGrape, GbcAtomic, GbcKiwi, GbcTeal),
            TouchControllerID.MELONDS to listOf(DsOnyx),
            TouchControllerID.DESMUME to listOf(DsOnyx),
        )

    /** Controllers listed in the skin picker. The two DS cores share one entry. */
    fun controllersWithShell(): List<TouchControllerID> =
        listOf(TouchControllerID.GB, TouchControllerID.GBC, TouchControllerID.MELONDS)

    /** Skins to choose from for [id], the first one being the default. Empty if it has no shell. */
    fun skinsFor(id: TouchControllerID): List<ShellSkin> = skinsByController[id].orEmpty()

    /** SharedPreferences key holding the chosen skin id for [id]. */
    fun preferenceKey(id: TouchControllerID): String {
        val shared = if (id == TouchControllerID.DESMUME) TouchControllerID.MELONDS else id
        return "shell_skin_${shared.name.lowercase()}"
    }

    /** The skin saved as [selectedId] for [id], or the default when it is unset or unknown. */
    fun skinFor(
        id: TouchControllerID,
        selectedId: String?,
    ): ShellSkin? {
        val all = skinsByController[id] ?: return null
        return all.firstOrNull { it.id == selectedId } ?: all.first()
    }
}

/** The painted shell. [screenRect] is the game viewport in this composable's own coordinates. */
@Composable
fun GbcShellFrame(
    screenRect: Rect?,
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
    if (skin.kind == ShellKind.NINTENDO_DS) {
        NdsShellFrame(screenRect, skin, modifier)
        return
    }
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
    screenRect: Rect? = null,
    controller: TouchControllerID? = null,
    modifier: Modifier = Modifier,
) {
    if (skin.kind == ShellKind.NINTENDO_DS) {
        NdsShellControls(skin, screenRect, controller, modifier)
        return
    }
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val w = maxWidth
        val h = maxHeight

        fun Modifier.centeredAt(
            xFraction: Float,
            yFraction: Float,
            width: Dp,
            height: Dp,
        ) = offset(x = w * xFraction - width / 2, y = h * yFraction - height / 2).size(width, height)

        val dpadSize = w * ShellPos.DPAD_SIZE
        ControlCross(
            modifier = Modifier.centeredAt(ShellPos.DPAD_X, ShellPos.DPAD_Y, dpadSize, dpadSize),
            id = Id.DiscreteDirection(ComposeTouchLayouts.MOTION_SOURCE_DPAD),
            allowDiagonals = true,
            background = { },
            foreground = { ShellCross(it, skin) },
        )

        val round = w * ShellPos.ROUND_SIZE
        ShellButton(
            modifier = Modifier.centeredAt(ShellPos.A_X, ShellPos.A_Y, round, round),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_A),
        ) { ShellRoundButton(it, "A", skin) }
        ShellButton(
            modifier = Modifier.centeredAt(ShellPos.B_X, ShellPos.B_Y, round, round),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_B),
        ) { ShellRoundButton(it, "B", skin) }

        val hit = w * ShellPos.HIT_WIDTH
        val hitHeight = 52.dp
        ShellButton(
            modifier = Modifier.centeredAt(ShellPos.MENU_X, ShellPos.ROW_Y, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_MODE),
        ) { ShellMenuButton(it, skin) }
        ShellButton(
            modifier = Modifier.centeredAt(ShellPos.SELECT_X, ShellPos.ROW_Y, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_SELECT),
        ) { ShellPill(it, skin) }
        ShellButton(
            modifier = Modifier.centeredAt(ShellPos.START_X, ShellPos.ROW_Y, hit, hitHeight),
            id = Id.Key(KeyEvent.KEYCODE_BUTTON_START),
        ) { ShellPill(it, skin) }

        ShellLabel("MENU", skin, Modifier.centeredAt(ShellPos.MENU_X, ShellPos.LABEL_Y, hit, 16.dp))
        ShellLabel("SELECT", skin, Modifier.centeredAt(ShellPos.SELECT_X, ShellPos.LABEL_Y, hit, 16.dp))
        ShellLabel("START", skin, Modifier.centeredAt(ShellPos.START_X, ShellPos.LABEL_Y, hit, 16.dp))
    }
}

@Composable
internal fun PadKitScope.ShellButton(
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
internal fun ShellLabel(
    text: String,
    skin: ShellSkin,
    modifier: Modifier,
    fontSize: TextUnit = 10.sp,
    color: Color = skin.printed,
) {
    // The printed labels repeat what the buttons already announce, so they stay out of accessibility.
    Box(modifier = modifier.clearAndSetSemantics { }, contentAlignment = Alignment.Center) {
        Text(
            text = text,
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
internal fun ShellRoundButton(
    pressed: State<Boolean>,
    label: String,
    skin: ShellSkin,
    textSize: TextUnit = 26.sp,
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
            fontSize = textSize,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
internal fun ShellPill(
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
internal fun ShellMenuButton(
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
internal fun ShellCross(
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

/** Where each control sits, as fractions of the shell width and height. */
private object ShellPos {
    const val DPAD_X = 0.247f
    const val DPAD_Y = 0.75f
    const val DPAD_SIZE = 0.42f
    const val A_X = 0.858f
    const val A_Y = 0.706f
    const val B_X = 0.6875f
    const val B_Y = 0.795f
    const val ROUND_SIZE = 0.21f
    const val MENU_X = 0.167f
    const val SELECT_X = 0.393f
    const val START_X = 0.608f
    const val ROW_Y = 0.919f
    const val LABEL_Y = 0.9535f
    const val HIT_WIDTH = 0.2f
}

private val PreviewWidth = 360.dp
private val PreviewHeight = 780.dp

/** Horizontal gap between the screen and the shell edge, wider when a surround plate is drawn. */
val ShellSkin.screenInset: Dp get() = if (screenSurround != null) 22.dp else 6.dp

/**
 * A small, non-interactive picture of [skin], drawn at phone size and scaled down to fit the width
 * it is given. It shares the frame and control artwork with the real shell, so it cannot drift.
 */
@Composable
private fun GameBoyShellPreview(
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
    val idle = remember { mutableStateOf(false) }
    val noDirection = remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier =
            modifier
                .aspectRatio(PreviewWidth / PreviewHeight)
                .clip(RoundedCornerShape(14.dp))
                .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        val factor = maxWidth / PreviewWidth
        Box(modifier = Modifier.requiredSize(PreviewWidth, PreviewHeight).scale(factor)) {
            val w = PreviewWidth
            val h = PreviewHeight
            val inset = skin.screenInset
            val top = inset + 8.dp
            val bottom = h * GbcShell.SCREEN_BOTTOM_FRACTION
            val screen =
                with(density) {
                    Rect(inset.toPx(), top.toPx(), (w - inset).toPx(), bottom.toPx())
                }

            Box(
                Modifier
                    .offset(inset, top)
                    .size(w - inset * 2, bottom - top)
                    .background(Color(0xFF0E1410)),
            )
            GbcShellFrame(screenRect = screen, skin = skin)

            fun Modifier.centeredAt(
                x: Float,
                y: Float,
                width: Dp,
                height: Dp,
            ) = offset(x = w * x - width / 2, y = h * y - height / 2).size(width, height)

            val dpad = w * ShellPos.DPAD_SIZE
            Box(Modifier.centeredAt(ShellPos.DPAD_X, ShellPos.DPAD_Y, dpad, dpad)) {
                ShellCross(noDirection, skin)
            }
            val round = w * ShellPos.ROUND_SIZE
            Box(Modifier.centeredAt(ShellPos.A_X, ShellPos.A_Y, round, round)) {
                ShellRoundButton(idle, "A", skin)
            }
            Box(Modifier.centeredAt(ShellPos.B_X, ShellPos.B_Y, round, round)) {
                ShellRoundButton(idle, "B", skin)
            }
            val hit = w * ShellPos.HIT_WIDTH
            val hitHeight = 52.dp
            Box(Modifier.centeredAt(ShellPos.MENU_X, ShellPos.ROW_Y, hit, hitHeight)) {
                ShellMenuButton(idle, skin)
            }
            Box(Modifier.centeredAt(ShellPos.SELECT_X, ShellPos.ROW_Y, hit, hitHeight)) {
                ShellPill(idle, skin)
            }
            Box(Modifier.centeredAt(ShellPos.START_X, ShellPos.ROW_Y, hit, hitHeight)) {
                ShellPill(idle, skin)
            }
            ShellLabel("MENU", skin, Modifier.centeredAt(ShellPos.MENU_X, ShellPos.LABEL_Y, hit, 16.dp))
            ShellLabel("SELECT", skin, Modifier.centeredAt(ShellPos.SELECT_X, ShellPos.LABEL_Y, hit, 16.dp))
            ShellLabel("START", skin, Modifier.centeredAt(ShellPos.START_X, ShellPos.LABEL_Y, hit, 16.dp))
        }
    }
}

/** Preview of [skin] for pickers, whichever console it belongs to. */
@Composable
fun GbcShellPreview(
    skin: ShellSkin,
    modifier: Modifier = Modifier,
) {
    if (skin.kind == ShellKind.NINTENDO_DS) {
        NdsShellPreview(skin, modifier)
    } else {
        GameBoyShellPreview(skin, modifier)
    }
}
