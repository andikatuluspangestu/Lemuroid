package com.swordfish.lemuroid.j2me

import android.app.Activity
import android.app.AlertDialog
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.KeyEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Toast
import java.io.File
import kotlin.concurrent.thread
import kotlin.system.exitProcess

/** Runs one MIDlet. It lives in its own process, which is ended together with the activity. */
class J2meActivity : Activity() {
    private lateinit var runtime: J2meRuntime

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        volumeControlStream = AudioManager.STREAM_MUSIC

        val soundDirectory = File(cacheDir, "j2me-sound").apply { deleteRecursively() }
        runtime = J2meRuntime(SCREEN_WIDTH, SCREEN_HEIGHT, File(filesDir, "j2me-saves"), soundDirectory)
        J2meRuntime.install(runtime)

        val screen = ScreenView(this, runtime.screen) { action, x, y -> runtime.pointer(action, x, y) }
        runtime.onFrame = { screen.present() }
        runtime.onExit = { runOnUiThread { finish() } }
        runtime.onVibrate = { vibrate(it) }

        setContentView(PhoneLayout(this, screen, phoneKeys(this), ::onPhoneKey))

        val uri = intent.data
        if (uri == null) {
            finish()
            return
        }
        thread(name = "j2me-loader") { loadAndStart(uri) }
    }

    private fun loadAndStart(uri: Uri) {
        try {
            val jar = File(cacheDir, "j2me-game.jar")
            contentResolver.openInputStream(uri)!!.use { input ->
                jar.outputStream().use { input.copyTo(it) }
            }
            val midlet = MidletLoader.load(this, jar)
            runtime.start(midlet)
        } catch (t: Throwable) {
            Log.e(TAG, "Cannot load the MIDlet", t)
            runOnUiThread {
                Toast.makeText(this, getString(R.string.j2me_cannot_load, t.message), Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    private fun onPhoneKey(
        key: PhoneKey,
        pressed: Boolean,
    ) {
        val code = key.code
        if (code != null) {
            runtime.key(code, pressed)
        } else if (!pressed) {
            showMenu()
        }
    }

    private fun showMenu() {
        AlertDialog.Builder(this)
            .setTitle(R.string.j2me_key_menu)
            .setPositiveButton(R.string.j2me_menu_exit) { _, _ -> finish() }
            .setNegativeButton(R.string.j2me_menu_resume, null)
            .setOnDismissListener { hideSystemBars() }
            .show()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    /** The phone frame takes the whole display. A swipe from the edge brings the system bars back. */
    private fun hideSystemBars() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes =
                window.attributes.apply {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsets.Type.systemBars())
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility =
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        }
    }

    private fun vibrate(millis: Int) {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator ?: return
        vibrator.vibrate(VibrationEffect.createOneShot(millis.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val code = midpKeyCode(event.keyCode)
        if (code != null && event.repeatCount == 0) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> runtime.key(code, true)
                KeyEvent.ACTION_UP -> runtime.key(code, false)
            }
            return true
        }
        return super.dispatchKeyEvent(event)
    }

    private fun midpKeyCode(androidKey: Int): Int? =
        when (androidKey) {
            KeyEvent.KEYCODE_DPAD_UP -> -1
            KeyEvent.KEYCODE_DPAD_DOWN -> -2
            KeyEvent.KEYCODE_DPAD_LEFT -> -3
            KeyEvent.KEYCODE_DPAD_RIGHT -> -4
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> -5
            in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> '0'.code + (androidKey - KeyEvent.KEYCODE_0)
            KeyEvent.KEYCODE_STAR -> 42
            KeyEvent.KEYCODE_POUND -> 35
            else -> null
        }

    override fun onStart() {
        super.onStart()
        runtime.setInBackground(false)
    }

    override fun onStop() {
        super.onStop()
        runtime.setInBackground(true)
    }

    override fun onDestroy() {
        super.onDestroy()
        runtime.stop()
        // The MIDlet's static state must not survive into the next game, so the process ends with it.
        exitProcess(0)
    }

    companion object {
        private const val TAG = "J2meActivity"
        private const val SCREEN_WIDTH = 240
        private const val SCREEN_HEIGHT = 320
    }
}
