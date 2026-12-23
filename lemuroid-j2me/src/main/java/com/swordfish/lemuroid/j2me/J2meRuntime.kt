package com.swordfish.lemuroid.j2me

import android.graphics.Bitmap
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.util.Log
import java.io.File
import java.io.InputStream
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.lcdui.Canvas
import javax.microedition.lcdui.Displayable
import javax.microedition.lcdui.Graphics
import javax.microedition.media.Manager
import javax.microedition.midlet.MIDlet
import javax.microedition.rms.RecordStore

/**
 * Everything a running MIDlet talks to: the screen it paints on, the thread its callbacks run on, its
 * properties and resources. There is one per process, since each MIDlet runs in its own process.
 */
class J2meRuntime(
    val width: Int,
    val height: Int,
    private val savesRoot: File,
    private val soundRoot: File,
) {
    val screen: Bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)

    private val graphics = Graphics(screen)
    private val thread = HandlerThread("j2me-midlet").also { it.start() }
    private val handler = Handler(thread.looper)
    private val repaintPending = AtomicBoolean(false)

    @Volatile
    private var current: Displayable? = null

    private var midlet: MIDlet? = null
    private var loaded: LoadedMidlet? = null

    /** Called on the MIDlet thread each time [screen] has new content. */
    @Volatile
    var onFrame: (() -> Unit)? = null

    /** Called when the MIDlet asks to exit. */
    @Volatile
    var onExit: (() -> Unit)? = null

    @Volatile
    var onVibrate: ((Int) -> Unit)? = null

    @Volatile
    var onPlatformRequest: ((String) -> Boolean)? = null

    fun getCurrent(): Displayable? = current

    fun start(midlet: LoadedMidlet) {
        loaded = midlet
        RecordStore.internalSetDirectory(File(savesRoot, saveFolderName(midlet)))
        handler.post {
            try {
                val constructor = midlet.mainClass.getDeclaredConstructor()
                constructor.isAccessible = true
                val instance = constructor.newInstance() as MIDlet
                this.midlet = instance
                invoke(instance, "startApp")
            } catch (t: Throwable) {
                Log.e(TAG, "MIDlet failed to start", t)
                onExit?.invoke()
            }
        }
    }

    // The same game keeps its saves when the jar is renamed or moved.
    private fun saveFolderName(midlet: LoadedMidlet): String {
        val id = midlet.properties["MIDlet-Vendor"].orEmpty() + "/" + midlet.name
        val readable = id.replace(Regex("[^A-Za-z0-9._-]"), "_").take(64)
        return "$readable-${Integer.toHexString(id.hashCode())}"
    }

    // Scratch space for the sounds of the running game.
    fun soundDirectory(): File = soundRoot.apply { mkdirs() }

    fun setInBackground(background: Boolean) {
        Manager.internalSuspend(background)
    }

    fun stop() {
        val instance = midlet ?: return
        handler.post {
            runCatching { invoke(instance, "destroyApp", true) }
        }
    }

    private fun invoke(
        instance: MIDlet,
        name: String,
        vararg args: Any,
    ) {
        val parameterTypes = args.map { if (it is Boolean) Boolean::class.javaPrimitiveType!! else it.javaClass }
        val method = MIDlet::class.java.getDeclaredMethod(name, *parameterTypes.toTypedArray())
        method.isAccessible = true
        method.invoke(instance, *args)
    }

    fun post(runnable: Runnable) {
        handler.post {
            try {
                runnable.run()
            } catch (t: Throwable) {
                Log.e(TAG, "Uncaught exception in callSerially", t)
            }
        }
    }

    fun setCurrent(displayable: Displayable?) {
        handler.post {
            val previous = current
            if (previous !== displayable) {
                previous?.internalHide()
                current = displayable
                displayable?.internalShow()
            }
            requestRepaint()
        }
    }

    fun requestRepaint() {
        if (repaintPending.compareAndSet(false, true)) {
            handler.post { paintNow() }
        }
    }

    fun serviceRepaints() {
        if (Looper.myLooper() == thread.looper) {
            if (repaintPending.get()) paintNow()
        }
    }

    private fun paintNow() {
        repaintPending.set(false)
        val displayable = current
        graphics.reset()
        if (displayable is Canvas) {
            try {
                displayable.internalPaint(graphics)
            } catch (t: Throwable) {
                Log.e(TAG, "Uncaught exception in paint()", t)
            }
        } else {
            screen.eraseColor(0xFF000000.toInt())
        }
        onFrame?.invoke()
    }

    /** Delivers a key to the current canvas. [code] is a MIDP key code, e.g. -1 for up. */
    fun key(
        code: Int,
        pressed: Boolean,
    ) {
        handler.post {
            val canvas = current as? Canvas ?: return@post
            try {
                if (pressed) canvas.internalKeyPressed(code) else canvas.internalKeyReleased(code)
            } catch (t: Throwable) {
                Log.e(TAG, "Uncaught exception in key handler", t)
            }
        }
    }

    fun pointer(
        action: Int,
        x: Int,
        y: Int,
    ) {
        handler.post {
            val canvas = current as? Canvas ?: return@post
            try {
                when (action) {
                    POINTER_DOWN -> canvas.internalPointerPressed(x, y)
                    POINTER_UP -> canvas.internalPointerReleased(x, y)
                    else -> canvas.internalPointerDragged(x, y)
                }
            } catch (t: Throwable) {
                Log.e(TAG, "Uncaught exception in pointer handler", t)
            }
        }
    }

    fun getProperty(key: String): String? = loaded?.properties?.get(key)

    fun openResource(name: String): InputStream? = loaded?.classLoader?.getResourceAsStream(name)

    fun platformRequest(url: String): Boolean = onPlatformRequest?.invoke(url) ?: false

    fun vibrate(durationMillis: Int) {
        onVibrate?.invoke(durationMillis)
    }

    fun onMidletDestroyed() {
        onExit?.invoke()
    }

    fun shutdown() {
        thread.quitSafely()
    }

    companion object {
        const val POINTER_DOWN = 0
        const val POINTER_UP = 1
        const val POINTER_MOVE = 2
        private const val TAG = "J2meRuntime"

        @Volatile
        private var instance: J2meRuntime? = null

        @JvmStatic
        fun get(): J2meRuntime = checkNotNull(instance) { "No MIDlet is running" }

        fun install(runtime: J2meRuntime) {
            instance = runtime
        }
    }
}
