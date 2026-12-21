package com.swordfish.lemuroid.app.tv.shared

import android.text.TextUtils
import android.widget.TextView
import androidx.leanback.widget.ImageCardView

/** Keeps long titles and subtitles on a single line so they never overflow the card. */
fun ImageCardView.limitTextToSingleLine() {
    listOf(androidx.leanback.R.id.title_text, androidx.leanback.R.id.content_text)
        .mapNotNull { findViewById<TextView>(it) }
        .forEach {
            it.maxLines = 1
            it.ellipsize = TextUtils.TruncateAt.END
        }
}
