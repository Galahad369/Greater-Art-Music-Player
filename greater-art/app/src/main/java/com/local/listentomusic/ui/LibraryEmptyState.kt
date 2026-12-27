package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.LocalPlaylist
import com.local.listentomusic.model.MediaFile

internal fun List<MediaFile>.currentLibraryItem(previous: MediaFile?): MediaFile? {
    if (previous == null) return null
    return firstOrNull { it.sameLibraryRevision(previous) }
}

private fun MediaFile.sameLibraryRevision(previous: MediaFile) =
    path == previous.path && sourcePath == previous.sourcePath &&
        sizeBytes == previous.sizeBytes && modifiedMs == previous.modifiedMs

// Preserve the chosen order, including CUE tracks and repeated entries. Tags can refresh.
internal fun List<MediaFile>.currentLibraryGroup(previous: List<MediaFile>): List<MediaFile>? {
    if (this === previous) return previous
    if (previous.size == 1) return currentLibraryItem(previous.first())?.let { listOf(it) }
    val byPath = associateBy { it.path }
    return previous.map { before ->
        byPath[before.path]?.takeIf { it.sameLibraryRevision(before) } ?: return null
    }
}

internal enum class EmptyLibraryAction { CLEAR, BROWSE, SETTINGS, RESCAN }
internal data class LibraryEmptyState(
    val title: String,
    val body: String,
    val button: String,
    val action: EmptyLibraryAction,
)

/** A null favorite count means Favorites is not selected. Only saved references prove a list is nonempty. */
internal fun libraryEmptyState(
    language: AppLanguage,
    query: String,
    playlist: LocalPlaylist?,
    favoriteCount: Int?,
    hasMedia: Boolean,
    hasExclusions: Boolean,
    downloadPath: String?,
): LibraryEmptyState {
    val noMatches = scopedText(language, "No matches", "沒有相符項目", "一致する項目がありません",
        "Keine Treffer", "Aucun résultat", "搵唔到相符項目")
    if (query.isNotBlank()) return LibraryEmptyState(
        noMatches,
        scopedText(language, "Try a different search.", "請嘗試其他搜尋字詞。", "別の言葉で検索してください。",
            "Versuche einen anderen Suchbegriff.", "Essayez un autre terme.", "試吓用其他字眼搵。"),
        scopedText(language, "Clear filter", "清除篩選", "検索をクリア", "Filter löschen", "Effacer le filtre", "清除篩選"),
        EmptyLibraryAction.CLEAR,
    )

    val dynamic = playlist?.rule != null || !playlist?.stackKeyword.isNullOrBlank()
    val saved = if (favoriteCount != null) favoriteCount > 0 else !playlist?.paths.isNullOrEmpty()
    val listActive = favoriteCount != null || playlist != null
    val title = when {
        favoriteCount != null && saved -> scopedText(language, "Favorites unavailable", "我的最愛目前無法使用",
            "お気に入りの曲が見つかりません", "Favoriten nicht verfügbar", "Favoris indisponibles", "暫時搵唔到心水歌")
        favoriteCount != null -> scopedText(language, "No favorites yet", "尚未加入最愛",
            "お気に入りはまだありません", "Noch keine Favoriten", "Aucun favori pour le moment", "仲未有心水歌")
        dynamic -> noMatches
        saved -> scopedText(language, "Playlist songs unavailable", "播放清單中的歌曲目前無法使用",
            "プレイリストの曲が見つかりません", "Titel der Playlist nicht verfügbar",
            "Titres de la playlist indisponibles", "暫時搵唔到歌單入面嘅歌")
        playlist != null -> scopedText(language, "This playlist is empty", "此播放清單是空的",
            "このプレイリストは空です", "Diese Playlist ist leer", "Cette playlist est vide", "呢個歌單未有歌")
        else -> scopedText(language, "No media files yet", "尚未找到媒體檔案", "メディアファイルがありません",
            "Noch keine Mediendateien", "Aucun fichier multimédia", "未搵到媒體檔案")
    }
    if (hasMedia && listActive) {
        val body = when {
            playlist?.rule != null -> scopedText(language, "No songs in this library match the playlist rule.",
                "音樂庫中沒有符合播放清單規則的歌曲。", "ライブラリにプレイリストの条件に合う曲がありません。",
                "Kein Titel in der Bibliothek erfüllt die Playlist-Regel.",
                "Aucun titre de la bibliothèque ne correspond à la règle de la playlist.", "歌庫入面冇歌符合歌單規則。")
            dynamic -> scopedText(language, "No songs in this library match the playlist keyword.",
                "音樂庫中沒有符合播放清單關鍵字的歌曲。", "ライブラリにプレイリストのキーワードに合う曲がありません。",
                "Kein Titel in der Bibliothek passt zum Stichwort der Playlist.",
                "Aucun titre de la bibliothèque ne correspond au mot-clé de la playlist.", "歌庫入面冇歌符合歌單關鍵字。")
            saved -> scopedText(language, "Your list is saved, but none of its songs are in the current library.",
                "清單已保留，但目前的音樂庫中沒有清單內的歌曲。", "リストは保存されていますが、今のライブラリに該当する曲はありません。",
                "Die Liste ist gespeichert, aber keiner ihrer Titel ist in der aktuellen Bibliothek.",
                "La liste est enregistrée, mais aucun de ses titres ne figure dans la bibliothèque actuelle.",
                "歌單仲喺度，但而家嘅歌庫搵唔到入面嘅歌。")
            else -> scopedText(language, "Browse all songs without changing this list.",
                "瀏覽所有歌曲，不會更改此清單。", "リストを変更せずにすべての曲を表示できます。",
                "Alle Titel ansehen, ohne diese Liste zu ändern.", "Parcourez tous les titres sans modifier cette liste.",
                "睇晒所有歌，唔會改動呢個歌單。")
        }
        return LibraryEmptyState(title, body, scopedText(language, "Browse library", "瀏覽音樂庫", "ライブラリを見る",
            "Bibliothek ansehen", "Parcourir la bibliothèque", "瀏覽歌庫"), EmptyLibraryAction.BROWSE)
    }
    if (hasExclusions || saved) return LibraryEmptyState(
        title,
        scopedText(language, "Check the selected folder and exclusions in Settings → Media folders.",
            "請在「設定 → 媒體資料夾」檢查所選資料夾和排除項目。", "「設定 → メディアフォルダー」で選択したフォルダーと除外設定を確認してください。",
            "Prüfe den Ordner und die Ausschlüsse unter Einstellungen → Medienordner.",
            "Vérifiez le dossier choisi et les exclusions dans Paramètres → Dossiers multimédias.",
            "去「設定 → 媒體資料夾」睇吓揀咗同排除咗邊啲資料夾。"),
        scopedText(language, "Open Settings", "開啟設定", "設定を開く", "Einstellungen öffnen", "Ouvrir les paramètres", "開設定"),
        EmptyLibraryAction.SETTINGS,
    )
    val body = if (downloadPath.isNullOrBlank()) scopedText(language,
        "No supported media was found in your selected folder.", "所選資料夾內沒有支援的媒體。",
        "選択したフォルダに対応するメディアが見つかりません。", "Im gewählten Ordner wurden keine unterstützten Medien gefunden.",
        "Aucun média compatible dans le dossier choisi.", "揀咗嘅資料夾入面冇支援嘅媒體。")
    else scopedText(language, "No supported media was found under:", "在以下位置找不到支援的媒體：",
        "次の場所に対応するメディアが見つかりません：", "Keine unterstützten Medien unter:",
        "Aucun média compatible dans :", "以下位置搵唔到支援嘅媒體：") + "\n$downloadPath"
    return LibraryEmptyState(title, body, scopedText(language, "Scan again", "重新掃描", "再スキャン",
        "Erneut scannen", "Relancer l’analyse", "重新掃描"), EmptyLibraryAction.RESCAN)
}
