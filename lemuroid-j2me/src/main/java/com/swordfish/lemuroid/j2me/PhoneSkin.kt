package com.swordfish.lemuroid.j2me

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup

/** The default phone frame. All positions are in a 720x1600 design space, scaled to fit the display. */
private const val DESIGN_W = 720f
private const val DESIGN_H = 1600f

private const val ORANGE = 0xFFFF8A2A.toInt()
private const val ORANGE_DIM = 0xFFB35A17.toInt()
private const val BODY = 0xFF1B1C1F.toInt()

private val SCREEN_GLASS = RectF(30f, 88f, 690f, 968f)

/** What a key looks like. D-pad keys draw only their pressed state, the ring is part of the frame. */
enum class KeyStyle { SOFT, MENU, CLEAR, DIGIT, DPAD, OK }

/** [code] is a MIDP key code, or null for the menu key, which belongs to the emulator itself. */
class PhoneKey(
    val style: KeyStyle,
    val code: Int?,
    val label: String,
    val name: String,
    val bounds: RectF,
)

fun phoneKeys(context: Context): List<PhoneKey> {
    fun name(id: Int) = context.getString(id)

    fun rect(
        left: Int,
        top: Int,
        right: Int,
        bottom: Int,
    ) = RectF(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())

    val keys =
        mutableListOf(
            PhoneKey(KeyStyle.SOFT, -6, "", name(R.string.j2me_key_soft_left), rect(30, 1008, 216, 1070)),
            PhoneKey(KeyStyle.SOFT, -7, "", name(R.string.j2me_key_soft_right), rect(504, 1008, 690, 1070)),
            PhoneKey(KeyStyle.MENU, null, "", name(R.string.j2me_key_menu), rect(30, 1092, 216, 1154)),
            PhoneKey(KeyStyle.CLEAR, -8, "C", name(R.string.j2me_key_clear), rect(504, 1092, 690, 1154)),
            PhoneKey(KeyStyle.DPAD, -1, "", name(R.string.j2me_key_up), rect(319, 994, 401, 1048)),
            PhoneKey(KeyStyle.DPAD, -2, "", name(R.string.j2me_key_down), rect(319, 1112, 401, 1166)),
            PhoneKey(KeyStyle.DPAD, -3, "", name(R.string.j2me_key_left), rect(274, 1039, 328, 1121)),
            PhoneKey(KeyStyle.DPAD, -4, "", name(R.string.j2me_key_right), rect(392, 1039, 446, 1121)),
            PhoneKey(KeyStyle.OK, -5, "", "OK", rect(328, 1048, 392, 1112)),
        )

    val columns = listOf(30 to 243, 254 to 466, 477 to 690)
    val rows = listOf(1180 to 1262, 1272 to 1354, 1364 to 1446, 1456 to 1538)
    "123456789*0#".forEachIndexed { index, char ->
        val (left, right) = columns[index % 3]
        val (top, bottom) = rows[index / 3]
        keys += PhoneKey(KeyStyle.DIGIT, char.code, char.toString(), char.toString(), rect(left, top, right, bottom))
    }
    return keys
}

/** Draws the phone body and places the game screen and the keys on it. */
@SuppressLint("ViewConstructor")
class PhoneLayout(
    context: Context,
    val screen: ScreenView,
    keys: List<PhoneKey>,
    onKey: (PhoneKey, Boolean) -> Unit,
) : ViewGroup(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val keyViews = keys.map { KeyView(context, it, onKey) }

    private var scale = 1f
    private var offsetX = 0f
    private var offsetY = 0f

    init {
        setWillNotDraw(false)
        setBackgroundColor(Color.BLACK)
        addView(screen)
        keyViews.forEach { addView(it) }
    }

    override fun onMeasure(
        widthMeasureSpec: Int,
        heightMeasureSpec: Int,
    ) {
        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec))
    }

    override fun onLayout(
        changed: Boolean,
        l: Int,
        t: Int,
        r: Int,
        b: Int,
    ) {
        scale = minOf((r - l) / DESIGN_W, (b - t) / DESIGN_H)
        offsetX = (r - l - DESIGN_W * scale) / 2f
        offsetY = (b - t - DESIGN_H * scale) / 2f
        place(screen, SCREEN_GLASS)
        keyViews.forEach { place(it, it.key.bounds) }
    }

    private fun place(
        view: View,
        bounds: RectF,
    ) {
        val left = (offsetX + bounds.left * scale).toInt()
        val top = (offsetY + bounds.top * scale).toInt()
        val right = (offsetX + bounds.right * scale).toInt()
        val bottom = (offsetY + bounds.bottom * scale).toInt()
        view.measure(
            MeasureSpec.makeMeasureSpec(right - left, MeasureSpec.EXACTLY),
            MeasureSpec.makeMeasureSpec(bottom - top, MeasureSpec.EXACTLY),
        )
        view.layout(left, top, right, bottom)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        // Body with its orange rim.
        fill(canvas, RectF(4f, 22f, 716f, 1580f), 66f, ORANGE_DIM)
        fill(canvas, RectF(10f, 28f, 710f, 1574f), 62f, BODY)

        // Orange sweep across the lower half.
        paint.style = Paint.Style.STROKE
        paint.color = ORANGE_DIM
        paint.strokeWidth = 4f
        path.reset()
        path.moveTo(10f, 978f)
        path.cubicTo(230f, 1011f, 420f, 1090f, 525f, 1176f)
        canvas.drawPath(path, paint)
        paint.strokeWidth = 2f
        path.offset(0f, 16f)
        canvas.drawPath(path, paint)

        // Upper housing: silver edge, grey face, black glass.
        fill(canvas, RectF(12f, 32f, 708f, 986f), 44f, 0xFFA9ABAF.toInt())
        fill(canvas, RectF(16f, 36f, 704f, 982f), 41f, 0xFF3A3C40.toInt())
        fill(canvas, SCREEN_GLASS, 10f, Color.BLACK)
        fill(canvas, RectF(308f, 55f, 412f, 69f), 7f, 0xFF17181A.toInt())
        paint.color = 0xFF0C0D0E.toInt()
        canvas.drawCircle(123f, 62f, 10f, paint)

        // D-pad ring.
        paint.color = ORANGE
        canvas.drawCircle(360f, 1080f, 90f, paint)
        paint.color = 0xFF8C8E92.toInt()
        canvas.drawCircle(360f, 1080f, 85f, paint)
        paint.color = 0xFF2C2E31.toInt()
        canvas.drawCircle(360f, 1080f, 81f, paint)
        paint.color = ORANGE
        triangle(canvas, 360f, 1013f, 353f, 1024f, 367f, 1024f)
        triangle(canvas, 360f, 1147f, 353f, 1136f, 367f, 1136f)
        triangle(canvas, 293f, 1080f, 304f, 1073f, 304f, 1087f)
        triangle(canvas, 427f, 1080f, 416f, 1073f, 416f, 1087f)

        canvas.restore()
    }

    private fun fill(
        canvas: Canvas,
        rect: RectF,
        radius: Float,
        color: Int,
    ) {
        paint.style = Paint.Style.FILL
        paint.color = color
        canvas.drawRoundRect(rect, radius, radius, paint)
    }

    private fun triangle(
        canvas: Canvas,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        x3: Float,
        y3: Float,
    ) {
        paint.style = Paint.Style.FILL
        path.reset()
        path.moveTo(x1, y1)
        path.lineTo(x2, y2)
        path.lineTo(x3, y3)
        path.close()
        canvas.drawPath(path, paint)
    }
}

@SuppressLint("ViewConstructor")
private class KeyView(
    context: Context,
    val key: PhoneKey,
    private val onKey: (PhoneKey, Boolean) -> Unit,
) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()

    init {
        contentDescription = key.name
        isClickable = true
        isFocusable = true
        defaultFocusHighlightEnabled = false
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                isPressed = true
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                onKey(key, true)
                invalidate()
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                isPressed = false
                onKey(key, false)
                invalidate()
            }
        }
        return true
    }

    // Reached through accessibility services and the hardware enter key, which have no press and release.
    override fun performClick(): Boolean {
        super.performClick()
        onKey(key, true)
        onKey(key, false)
        return true
    }

    override fun onFocusChanged(
        gainFocus: Boolean,
        direction: Int,
        previouslyFocusedRect: Rect?,
    ) {
        super.onFocusChanged(gainFocus, direction, previouslyFocusedRect)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        // One design unit in pixels.
        val unit = width / key.bounds.width()
        rect.set(0f, 0f, width.toFloat(), height.toFloat())
        paint.style = Paint.Style.FILL
        paint.shader = null

        when (key.style) {
            KeyStyle.DPAD -> {
                if (isPressed) {
                    paint.color = 0x55FF8A2A
                    canvas.drawOval(rect, paint)
                }
            }

            KeyStyle.OK -> {
                paint.color = 0xFF17181A.toInt()
                canvas.drawCircle(width / 2f, height / 2f, width / 2f, paint)
                paint.color = if (isPressed) ORANGE_DIM else 0xFF55575C.toInt()
                canvas.drawCircle(width / 2f, height / 2f, width / 2f - 3f * unit, paint)
            }

            else -> drawCap(canvas, unit)
        }

        if (isFocused) {
            paint.style = Paint.Style.STROKE
            paint.color = Color.WHITE
            paint.strokeWidth = 4f * unit
            canvas.drawRoundRect(rect, 16f * unit, 16f * unit, paint)
        }
    }

    private fun drawCap(
        canvas: Canvas,
        unit: Float,
    ) {
        paint.color = 0xFF0C0D0E.toInt()
        canvas.drawRoundRect(rect, 18f * unit, 18f * unit, paint)

        rect.inset(3f * unit, 3f * unit)
        val top = if (isPressed) 0xFF2A2C2F.toInt() else 0xFF75777C.toInt()
        val bottom = if (isPressed) 0xFF404246.toInt() else 0xFF2E3033.toInt()
        paint.shader = LinearGradient(0f, rect.top, 0f, rect.bottom, top, bottom, Shader.TileMode.CLAMP)
        canvas.drawRoundRect(rect, 15f * unit, 15f * unit, paint)
        paint.shader = null

        val cx = width / 2f
        val cy = height / 2f
        paint.color = ORANGE
        when (key.style) {
            KeyStyle.SOFT -> canvas.drawRoundRect(cx - 32f * unit, cy - 5f * unit, cx + 32f * unit, cy + 5f * unit, 5f * unit, 5f * unit, paint)

            KeyStyle.MENU ->
                for (line in -1..1) {
                    val y = cy + line * 11f * unit
                    canvas.drawRect(cx - 17f * unit, y - 2.5f * unit, cx + 17f * unit, y + 2.5f * unit, paint)
                }

            else -> {
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT_BOLD
                paint.textSize = 38f * unit
                canvas.drawText(key.label, cx, cy - (paint.ascent() + paint.descent()) / 2f, paint)
            }
        }
    }
}

/** Shows the MIDlet's picture and forwards touches on it in MIDlet coordinates. */
@SuppressLint("ViewConstructor")
class ScreenView(
    context: Context,
    private val source: Bitmap,
    private val onPointer: (action: Int, x: Int, y: Int) -> Unit,
) : View(context) {
    // A copy of the last finished frame, so drawing never reads a half painted one.
    private val frame = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
    private val frameCanvas = Canvas(frame)
    private val paint = Paint().apply { isFilterBitmap = false }
    private val target = Rect()

    /** Call on the thread that paints [source]. */
    fun present() {
        synchronized(frame) { frameCanvas.drawBitmap(source, 0f, 0f, null) }
        postInvalidate()
    }

    override fun onSizeChanged(
        w: Int,
        h: Int,
        oldw: Int,
        oldh: Int,
    ) {
        val scale = minOf(w / frame.width.toFloat(), h / frame.height.toFloat())
        val width = (frame.width * scale).toInt()
        val height = (frame.height * scale).toInt()
        target.set((w - width) / 2, (h - height) / 2, (w + width) / 2, (h + height) / 2)
    }

    override fun onDraw(canvas: Canvas) {
        synchronized(frame) { canvas.drawBitmap(frame, null, target, paint) }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (target.isEmpty) return false
        val x = ((event.x - target.left) * frame.width / target.width()).toInt()
        val y = ((event.y - target.top) * frame.height / target.height()).toInt()
        val action =
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> J2meRuntime.POINTER_DOWN
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> J2meRuntime.POINTER_UP
                MotionEvent.ACTION_MOVE -> J2meRuntime.POINTER_MOVE
                else -> return false
            }
        onPointer(action, x, y)
        return true
    }
}
