package com.swordfish.lemuroid.app.shared.covers

import android.content.Context
import coil.intercept.Interceptor
import coil.network.HttpException
import coil.request.CachePolicy
import coil.request.ErrorResult
import coil.request.ImageResult
import coil.request.SuccessResult
import com.swordfish.lemuroid.lib.library.covers.LibretroThumbnails

/**
 * Libretro-thumbnails names rarely match a game's title exactly. When the exact box art is a 404
 * this tries close alternatives (see [LibretroThumbnails.fallbackUrls]) and remembers the outcome,
 * so the probing happens once per cover and not on every launch.
 */
class ThumbnailFallbackInterceptor(context: Context) : Interceptor {
    private val preferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
        val request = chain.request
        val url = request.data as? String
        if (url == null || !LibretroThumbnails.isThumbnailUrl(url)) return chain.proceed(request)

        val remembered = preferences.getString(url, null)
        if (remembered == MISSING_MARKER && !missingExpired(url)) {
            // Known to have no cover: only serve what is already cached, no network round trip.
            return chain.proceed(request.newBuilder().networkCachePolicy(CachePolicy.DISABLED).build())
        }
        if (remembered != null && remembered != MISSING_MARKER) {
            return chain.proceed(request.newBuilder().data(remembered).build())
        }

        var last: ImageResult = chain.proceed(request)
        if (last is SuccessResult || !last.isNotFound()) return last

        for (candidate in LibretroThumbnails.fallbackUrls(url)) {
            last = chain.proceed(request.newBuilder().data(candidate).build())
            if (last is SuccessResult) {
                preferences.edit().putString(url, candidate).apply()
                return last
            }
            if (!last.isNotFound()) return last
        }

        preferences.edit()
            .putString(url, MISSING_MARKER)
            .putLong(timestampKey(url), System.currentTimeMillis())
            .apply()
        return last
    }

    private fun missingExpired(url: String): Boolean {
        val savedAt = preferences.getLong(timestampKey(url), 0L)
        return System.currentTimeMillis() - savedAt > RETRY_MISSING_AFTER_MS
    }

    private fun timestampKey(url: String) = "$url#at"

    private fun ImageResult.isNotFound(): Boolean {
        val error = (this as? ErrorResult)?.throwable ?: return false
        return (error as? HttpException)?.response?.code == 404 ||
            error.message?.contains("code: 404") == true
    }

    private companion object {
        const val PREFERENCES_NAME = "cover_resolution"
        const val MISSING_MARKER = "-"
        const val RETRY_MISSING_AFTER_MS = 7L * 24 * 60 * 60 * 1000
    }
}
