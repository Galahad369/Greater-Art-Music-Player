package com.local.listentomusic

import android.app.Activity
import android.content.Intent
import android.os.Bundle

/**
 * Exported entry: launch normally, or forward exactly one read-granted media URI.
 *
 * The real MainActivity is non-exported so only this app can send its internal
 * mini-window command extras. External launchers receive this trampoline only.
 */
class LauncherActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val target = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        if (intent.action == Intent.ACTION_VIEW) {
            val file = intent.data
            if (file == null || intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION == 0 ||
                !com.local.listentomusic.data.singleMediaUri(this, file) ||
                intent.type?.substringBefore('/') !in setOf("audio", "video")) {
                android.widget.Toast.makeText(this, "Cannot open this file. Choose an audio or video file in Files.", android.widget.Toast.LENGTH_LONG).show()
                finish()
                return
            }
            // Never copy incoming extras, ClipData, write, prefix or persistable grants.
            target.setDataAndType(file, intent.type).setAction(Intent.ACTION_VIEW)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(target)
        finish()
    }
}
