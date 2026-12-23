package com.swordfish.lemuroid.j2me

import android.util.Log
import com.android.tools.r8.D8
import com.android.tools.r8.D8Command
import com.android.tools.r8.Diagnostic
import com.android.tools.r8.DiagnosticsHandler
import com.android.tools.r8.OutputMode
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Turns the Java class files in a MIDlet jar into a dex jar that Android can load. */
object JarDexer {
    private const val TAG = "JarDexer"

    fun dex(
        jar: File,
        output: File,
    ) {
        val workDir = File(output.parentFile, output.nameWithoutExtension + "-out")
        workDir.deleteRecursively()
        workDir.mkdirs()

        val handler =
            object : DiagnosticsHandler {
                override fun warning(warning: Diagnostic) {
                    Log.w(TAG, warning.diagnosticMessage)
                }

                override fun info(info: Diagnostic) {
                    Log.i(TAG, info.diagnosticMessage)
                }
            }

        val command =
            D8Command.builder(handler)
                .addProgramFiles(jar.toPath())
                .setOutput(workDir.toPath(), OutputMode.DexIndexed)
                .setMinApiLevel(26)
                // The MIDP API is provided at runtime, so there is no android.jar to desugar against.
                .setDisableDesugaring(true)
                .build()
        D8.run(command)

        output.delete()
        ZipOutputStream(output.outputStream().buffered()).use { zip ->
            workDir.listFiles { file -> file.extension == "dex" }
                ?.sortedBy { it.name }
                ?.forEach { dexFile ->
                    zip.putNextEntry(ZipEntry(dexFile.name))
                    dexFile.inputStream().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
        }
        workDir.deleteRecursively()
        // Android 14 refuses to load dex files that are still writable.
        output.setReadOnly()
    }
}
