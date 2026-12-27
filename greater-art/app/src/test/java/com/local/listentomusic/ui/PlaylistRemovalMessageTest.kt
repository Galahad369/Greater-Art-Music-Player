package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistRemovalMessageTest {
    @Test fun translatesThePromptWithoutInterpretingThePlaylistName() {
        val name = "夜 · 100% {list} \$1 \\"
        for (language in AppLanguage.entries) {
            val expected = when (language) {
                AppLanguage.ENGLISH -> "$name will be removed. Media files stay untouched."
                AppLanguage.TRADITIONAL_CHINESE -> "將移除「$name」，媒體檔案不會被刪除。"
                AppLanguage.CANTONESE -> "會移除「$name」，唔會刪除媒體檔案。"
                AppLanguage.JAPANESE -> "「$name」を削除します。メディアファイルは削除されません。"
                AppLanguage.GERMAN -> "Die Liste „$name“ wird gelöscht. Die Mediendateien bleiben erhalten."
                AppLanguage.FRENCH -> "La liste « $name » sera supprimée. Les fichiers multimédias seront conservés."
            }
            assertEquals(language.name, expected, playlistRemovalMessage(language, name))
        }
    }
}
