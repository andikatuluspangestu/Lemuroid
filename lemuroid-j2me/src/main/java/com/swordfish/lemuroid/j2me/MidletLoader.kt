package com.swordfish.lemuroid.j2me

import android.content.Context
import dalvik.system.DexClassLoader
import java.io.File
import java.io.InputStream
import java.util.jar.JarFile

/** A MIDlet ready to start: its main class, the properties of its manifest and its class loader. */
class LoadedMidlet(
    val name: String,
    val mainClass: Class<*>,
    val properties: Map<String, String>,
    val classLoader: ClassLoader,
)

object MidletLoader {
    fun load(
        context: Context,
        jar: File,
    ): LoadedMidlet {
        val properties = readManifest(jar)
        val entry =
            properties["MIDlet-1"]
                ?: throw IllegalArgumentException("The jar does not declare a MIDlet-1 entry")
        val parts = entry.split(",").map { it.trim() }
        require(parts.size >= 3) { "Malformed MIDlet-1 entry: $entry" }

        val dexDir = File(context.cacheDir, "j2me-dex").apply { mkdirs() }
        val dexJar = File(dexDir, "${jar.length()}-${jar.lastModified()}.jar")
        if (!dexJar.exists()) {
            dexDir.listFiles()?.forEach { it.deleteRecursively() }
            JarDexer.dex(jar, dexJar)
        }

        val optimized = File(context.codeCacheDir, "j2me-odex").apply { mkdirs() }
        val loader = MidletClassLoader(dexJar.absolutePath, optimized.absolutePath, jar, J2meRuntime::class.java.classLoader!!)
        return LoadedMidlet(parts[0], loader.loadClass(parts[2]), properties, loader)
    }

    private fun readManifest(jar: File): Map<String, String> {
        JarFile(jar).use { file ->
            val attributes = file.manifest?.mainAttributes ?: return emptyMap()
            return attributes.entries.associate { it.key.toString() to it.value.toString() }
        }
    }
}

/** Loads the converted classes, and serves the other files of the jar as resources. */
private class MidletClassLoader(
    dexPath: String,
    optimizedDirectory: String,
    private val jar: File,
    parent: ClassLoader,
) : DexClassLoader(dexPath, optimizedDirectory, null, parent) {
    override fun getResourceAsStream(name: String): InputStream? {
        val path = name.trimStart('/')
        val file = JarFile(jar)
        val entry = file.getJarEntry(path)
        if (entry == null) {
            file.close()
            return super.getResourceAsStream(name)
        }
        // Closing the stream closes the jar file with it.
        return object : java.io.FilterInputStream(file.getInputStream(entry)) {
            override fun close() {
                super.close()
                file.close()
            }
        }
    }
}
