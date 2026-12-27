package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage

/** Interaction results introduced by the UI audit; no English fallback for supported locales. */
internal fun auditUiText(language: AppLanguage, english: String): String? {
    val values = auditMessages[english] ?: return null
    return values[when (language) {
        AppLanguage.TRADITIONAL_CHINESE -> 0
        AppLanguage.CANTONESE -> 1
        AppLanguage.JAPANESE -> 2
        AppLanguage.GERMAN -> 3
        AppLanguage.FRENCH -> 4
        else -> return english
    }]
}

// Translate the fixed prompt first. User names are literal text, not translation keys.
internal fun playlistRemovalMessage(language: AppLanguage, name: String): String =
    uiText(language, "{list} will be removed. Media files stay untouched.", "將移除「{list}」，媒體檔案不會被刪除。")
        .replace("{list}", name)

private val auditMessages = mapOf(
    "Reset clears listening history, the saved queue and your folder and background choices. Playlists and media files stay." to listOf(
        "重設會清除聆聽記錄、已儲存的播放佇列，以及資料夾和背景選擇。播放清單和媒體檔案會保留。",
        "重設會清除收聽記錄、儲低嘅播放佇列，同埋揀咗嘅資料夾同背景設定。播放清單同媒體檔案會保留。",
        "再生履歴、保存したキュー、フォルダと背景の設定が消去されます。プレイリストとメディアファイルは残ります。",
        "Wiedergabeverlauf, gespeicherte Warteschlange, Ordner- und Hintergrundauswahl werden zurückgesetzt. Playlists und Mediendateien bleiben erhalten.",
        "L’historique, la file enregistrée et les choix de dossier et d’arrière-plan seront effacés. Les playlists et les fichiers restent intacts.",
    ),
    "Restart all tracks when the Stack ends." to listOf(
        "疊播結束時，所有音軌會從頭播放。", "成組播完，所有音軌一齊由頭再播。",
        "重ねた曲の再生が終わると、全曲を最初から再生します。",
        "Am Ende des Stacks beginnen alle Spuren von vorn.",
        "À la fin de la pile, toutes les pistes reprennent au début.",
    ),
    "Loop whole Stack" to listOf("循環整個疊播", "循環成組疊播", "重ねた曲をまとめてリピート", "Gesamten Stack wiederholen", "Répéter toute la pile"),
    "Loop" to listOf("循環", "循環", "ループ", "An", "Boucle"),
    "Loop off" to listOf("不循環", "唔循環", "ループなし", "Schleife aus", "Boucle désactivée"),
    "Loading waveform" to listOf("波形載入中", "載入緊波形", "波形を読込中", "Lade Wellenform", "Chargement du tracé"),
    "No waveform" to listOf("無波形", "冇波形", "波形なし", "Keine Wellenform", "Tracé indisponible"),
    "{list} will be removed. Media files stay untouched." to listOf(
        "將移除「{list}」，媒體檔案不會被刪除。",
        "會移除「{list}」，唔會刪除媒體檔案。",
        "「{list}」を削除します。メディアファイルは削除されません。",
        "Die Liste „{list}“ wird gelöscht. Die Mediendateien bleiben erhalten.",
        "La liste « {list} » sera supprimée. Les fichiers multimédias seront conservés.",
    ),
    "Private listening — Bluetooth only" to listOf("私人聆聽 — 僅限藍牙", "私人聽歌 — 只用藍牙", "プライベート再生 — Bluetoothのみ", "Privates Hören — nur Bluetooth", "Écoute privée — Bluetooth uniquement"),
    "Require a connected Bluetooth audio output for playback. Pause if it disconnects; reconnecting never starts playback automatically." to listOf(
        "必須連接藍牙音訊裝置才能播放。斷線時暫停，重新連線不會自動播放。",
        "要連住藍牙音訊裝置先播得。斷線就暫停，重新連線唔會自動播。",
        "Bluetooth音声機器の接続が必要です。切断時は一時停止し、再接続しても自動再生しません。",
        "Wiedergabe nur mit verbundenem Bluetooth-Audiogerät. Bei Trennung pausieren; keine automatische Fortsetzung.",
        "Lecture uniquement avec un appareil audio Bluetooth connecté. Pause à la déconnexion, sans reprise automatique.",
    ),
    "Backup saved" to listOf("設定已備份", "設定備份咗", "設定をバックアップしました", "Sicherung gespeichert", "Sauvegarde enregistrée"),
    "Could not save backup" to listOf("無法儲存備份", "儲存唔到備份", "バックアップを保存できませんでした", "Sicherung konnte nicht gespeichert werden", "Impossible d’enregistrer la sauvegarde"),
    "Settings and playlists restored" to listOf("設定及播放清單已還原", "設定同歌單還原咗", "設定とプレイリストを復元しました", "Einstellungen und Playlists wiederhergestellt", "Paramètres et listes restaurés"),
    "Invalid or unreadable backup" to listOf("備份無效或無法讀取", "備份唔啱或者讀唔到", "無効または読み取れないバックアップ", "Ungültige oder unlesbare Sicherung", "Sauvegarde invalide ou illisible"),
    "Could not update document access. Please retry." to listOf("無法更新文件存取權限，請重試。", "改唔到文件權限，請再試。", "ファイルのアクセス権を更新できません。再試行してください。", "Dateizugriff konnte nicht aktualisiert werden. Bitte erneut versuchen.", "Impossible de modifier l’accès au document. Réessayez."),
    "Use a relative folder path without . or .. or :" to listOf("請輸入相對資料夾路徑，不可包含 .、.. 或 :", "用相對資料夾路徑，唔好加 .、.. 或 :", ".、..、: を含まない相対フォルダーパスを入力してください", "Relativen Ordnerpfad ohne . oder .. oder : verwenden", "Utilisez un chemin relatif sans . ni .. ni :"),
    "Clearing cache…" to listOf("正在清除快取…", "清緊快取…", "キャッシュを削除中…", "Cache wird geleert…", "Suppression du cache…"),
    "Could not clear cache. Please retry." to listOf("無法清除快取，請重試。", "清唔到快取，請再試。", "キャッシュを削除できません。再試行してください。", "Cache konnte nicht geleert werden. Bitte erneut versuchen.", "Impossible de vider le cache. Réessayez."),
    "Paused" to listOf("已暫停", "暫停咗", "一時停止", "Pausiert", "En pause"),
    "Now playing" to listOf("正在播放", "播放緊", "再生中", "Wiedergabe läuft", "Lecture en cours"),
    "Could not read playlist" to listOf("無法讀取播放清單", "讀唔到歌單", "プレイリストを読み込めません", "Playlist konnte nicht gelesen werden", "Impossible de lire la liste"),
    "No matching files in playlist" to listOf("播放清單沒有相符的檔案", "歌單冇相符檔案", "プレイリストに一致するファイルがありません", "Keine passenden Dateien in der Playlist", "Aucun fichier correspondant dans la liste"),
    "Playlist imported" to listOf("播放清單已匯入", "歌單匯入咗", "プレイリストをインポートしました", "Playlist importiert", "Liste importée"),
    "Could not import playlist" to listOf("無法匯入播放清單", "匯入唔到歌單", "プレイリストをインポートできません", "Playlist konnte nicht importiert werden", "Impossible d’importer la liste"),
    "Playlist exported" to listOf("播放清單已匯出", "歌單匯出咗", "プレイリストをエクスポートしました", "Playlist exportiert", "Liste exportée"),
    "Could not export playlist" to listOf("無法匯出播放清單", "匯出唔到歌單", "プレイリストをエクスポートできません", "Playlist konnte nicht exportiert werden", "Impossible d’exporter la liste"),
)
