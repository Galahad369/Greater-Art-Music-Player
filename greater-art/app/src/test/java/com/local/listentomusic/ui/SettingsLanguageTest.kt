package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsLanguageTest {
    @Test fun providerLabelIsNotAPathOrAControlSequence() {
        assertEquals("夜の音", safeFolderName("  夜の音 "))
        for (name in listOf(null, " ", "..", "content://provider/tree/raw", "folders/notes",
            "Music\\practice", "a\nb", "abc\u202edef", "\u2066name")) {
            assertEquals(null, safeFolderName(name))
        }
    }

    @Test fun playlistCountsUseTheRightUnit() {
        assertEquals("1 song", settingsSongCount(AppLanguage.ENGLISH, 1))
        assertEquals("2 songs", settingsSongCount(AppLanguage.ENGLISH, 2))
        assertEquals("0 titre", settingsSongCount(AppLanguage.FRENCH, 0))
        assertEquals("1 titre", settingsSongCount(AppLanguage.FRENCH, 1))
        assertEquals("2 titres", settingsSongCount(AppLanguage.FRENCH, 2))
        assertEquals("1 曲", settingsSongCount(AppLanguage.JAPANESE, 1))
    }

    @Test fun folderStatusAndActionsFollowTheSelectedLanguage() {
        val labels = listOf("No folder selected", "Preview", "Revoke")
        val originalChinese = listOf("尚未選擇資料夾", "預覽", "撤銷")
        for (language in AppLanguage.entries) {
            val expected = when (language) {
                AppLanguage.ENGLISH -> labels
                AppLanguage.TRADITIONAL_CHINESE -> listOf("尚未選擇資料夾", "預覽", "撤銷存取權")
                AppLanguage.CANTONESE -> listOf("未揀資料夾", "預覽", "取消存取權")
                AppLanguage.JAPANESE -> listOf("フォルダが選択されていません", "プレビュー", "アクセス権を解除")
                AppLanguage.GERMAN -> listOf("Kein Ordner ausgewählt", "Vorschau", "Zugriff entziehen")
                AppLanguage.FRENCH -> listOf("Aucun dossier sélectionné", "Aperçu", "Révoquer l’accès")
            }
            assertEquals(language.name, expected, labels.mapIndexed { index, label ->
                uiText(language, label, originalChinese[index])
            })
        }
    }

    @Test fun settingsDescriptionsAndRepeatChoicesDoNotRevertToEnglish() {
        val labels = listOf(
            "Grant access to one media folder to use it as your playable Library without All Files Access.",
            "Revoking access disconnects the folder without deleting files. Choose a folder to listen again.",
            "Library uses the selected folder. Clear it to return to Download. To delete an original, select that file again and confirm. Some providers do not support deletion.",
            "Excluded subfolders", "Rescan selected folder", "Floating playback mode", "Loop 1", "Loop all", "On",
            "The Now Playing mode icon cycles through three choices. Background only never shows an external floating window.",
            "The playing video fills the background. Fit tiles Stack videos; this needs more device decoder/GPU capacity. Crop is the default. Hidden previews stop; audio keeps playing.",
        )
        for (language in AppLanguage.entries.filterNot { it == AppLanguage.ENGLISH }) {
            for (label in labels) {
                val actual = uiText(language, label, "")
                assertTrue("$language: $label", actual.isNotBlank() && actual != label)
            }
            assertEquals(2, listOf("Loop 1", "Loop all").map { uiText(language, it, "") }.distinct().size)
        }
    }
}
