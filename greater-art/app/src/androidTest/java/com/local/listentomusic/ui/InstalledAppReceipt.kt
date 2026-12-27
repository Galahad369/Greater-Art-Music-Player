package com.local.listentomusic.ui

import android.content.Context
import android.util.Log
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.runner.Result
import org.junit.runner.notification.RunListener
import java.io.File
import java.security.MessageDigest
import java.util.Locale

/** The hosted smoke runner requires fresh proof of both installed packages for each test group. */
class InstalledAppReceipt : RunListener() {
    override fun testRunFinished(result: Result) {
        val token = requireNotNull(InstrumentationRegistry.getArguments().getString("gaReceipt"))
        require(token.matches(Regex("[a-f0-9]{32}")))
        val test = InstrumentationRegistry.getInstrumentation()
        val app = "com.local.listentomusic"
        val playerHash = digest(test.targetContext, app)
        val testHash = digest(test.context, "$app.test")
        Log.i("GreaterArtUiHash", "$token $playerHash $testHash")
    }

    private fun digest(context: Context, expected: String): String {
        check(context.packageName == expected)
        check(context.applicationInfo.splitSourceDirs.isNullOrEmpty())
        val sha = MessageDigest.getInstance("SHA-256")
        File(context.applicationInfo.sourceDir).inputStream().use { input ->
            val buffer = ByteArray(65536)
            while (true) {
                val length = input.read(buffer)
                if (length < 0) break
                sha.update(buffer, 0, length)
            }
        }
        return sha.digest().joinToString("") { "%02x".format(Locale.ROOT, it.toInt() and 255) }
    }
}
