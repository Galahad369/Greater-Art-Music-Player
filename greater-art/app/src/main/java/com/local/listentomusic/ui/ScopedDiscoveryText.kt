package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage
import com.local.listentomusic.data.DiscoveryProblem

internal fun safeFolderName(value: String?): String? = value?.trim()?.takeIf { name ->
    name.isNotEmpty() && name !in listOf(".", "..") &&
        name.none { it == '/' || it == '\\' || it.isISOControl() || it in '\u202a'..'\u202e' || it in '\u2066'..'\u2069' }
}

internal fun scopedText(language: AppLanguage, en: String, zh: String, ja: String,
    de: String, fr: String, yue: String): String = when (language) {
    AppLanguage.ENGLISH -> en
    AppLanguage.TRADITIONAL_CHINESE -> zh
    AppLanguage.JAPANESE -> ja
    AppLanguage.GERMAN -> de
    AppLanguage.FRENCH -> fr
    AppLanguage.CANTONESE -> yue
}

internal fun scopedChooseFolderLabel(language: AppLanguage) = scopedText(language,
    "Choose folder", "選擇資料夾", "フォルダを選択", "Ordner auswählen", "Choisir un dossier", "揀資料夾")

internal fun scopedScanLabel(language: AppLanguage) = scopedText(language,
    "Inspect Download index", "檢查 Download 索引", "Download の索引を確認",
    "Download-Index prüfen", "Inspecter l’index de Download", "檢查 Download 索引")

internal fun scopedSelectedFolderText(language: AppLanguage) = scopedText(language,
    "Folder selected. Use Preview to check read access.", "已選擇資料夾。按「預覽」檢查讀取權限。",
    "フォルダ選択済み。「プレビュー」で読み取り権限を確認できます。", "Ordner ausgewählt. Mit „Vorschau“ den Lesezugriff prüfen.",
    "Dossier sélectionné. Utilisez « Aperçu » pour vérifier l’accès en lecture.", "揀咗資料夾。撳「預覽」檢查讀取權限。")

internal fun scopedFolderHelp(language: AppLanguage, selected: Boolean, folderOnly: Boolean) = when {
    !selected && folderOnly -> scopedText(language,
        "Choose a folder to start listening.", "請選擇資料夾以開始播放。",
        "再生するにはフォルダを選択してください。", "Zum Abspielen einen Ordner auswählen.",
        "Choisissez un dossier pour commencer l’écoute.", "揀個資料夾就可以開始聽。")
    !selected -> scopedText(language,
        "With storage access, the Library uses Download until you choose a folder.",
        "如有儲存空間存取權，音樂庫會使用 Download，直至你選擇資料夾。",
        "ストレージへのアクセスが許可されている場合、フォルダを選ぶまでライブラリは Download を使います。",
        "Mit Speicherzugriff nutzt die Bibliothek Download, bis du einen Ordner auswählst.",
        "Avec l’accès au stockage, la bibliothèque utilise Download jusqu’au choix d’un dossier.",
        "有儲存空間權限嘅話，未揀資料夾之前，歌庫會用 Download。")
    folderOnly -> scopedText(language,
        "Revoke disconnects this folder without deleting files. Choose a folder to listen again.",
        "「撤銷存取權」不會刪除檔案。重新選擇資料夾即可繼續播放。",
        "「アクセス権を解除」してもファイルは削除されません。再生するにはフォルダを選び直してください。",
        "„Zugriff entziehen“ trennt den Ordner, ohne Dateien zu löschen. Zum Abspielen erneut einen Ordner wählen.",
        "« Révoquer l’accès » ne supprime aucun fichier. Pour reprendre l’écoute, choisissez un dossier.",
        "「取消存取權」唔會刪除檔案。再揀個資料夾就可以繼續聽。")
    else -> scopedText(language,
        "Revoke switches the Library back to Download without deleting files.",
        "按「撤銷存取權」可讓音樂庫改回使用 Download，不會刪除檔案。",
        "「アクセス権を解除」でライブラリは Download に戻ります。ファイルは削除されません。",
        "Mit „Zugriff entziehen“ nutzt die Bibliothek wieder Download. Dateien bleiben erhalten.",
        "Avec « Révoquer l’accès », la bibliothèque revient à Download sans supprimer de fichiers.",
        "撳「取消存取權」，歌庫就會改用返 Download，唔會刪除檔案。")
}

internal fun scopedDeletionHelp(language: AppLanguage) = scopedText(language,
    "To delete an original, select the file again and confirm. Some providers do not allow deletion.",
    "如要刪除原始檔案，請重新選取該檔案並確認。部分提供者不允許刪除。",
    "元のファイルを削除するには、再度ファイルを選んで確定してください。削除できないサービスもあります。",
    "Zum Löschen des Originals die Datei erneut auswählen und bestätigen. Manche Anbieter erlauben kein Löschen.",
    "Pour supprimer l’original, sélectionnez à nouveau le fichier et confirmez. Certains services refusent la suppression.",
    "要刪除原檔，請再揀一次個檔案並確認。部分服務唔畀刪除檔案。")

internal fun scopedExclusionHelp(language: AppLanguage) = scopedText(language,
    "Enter a path relative to the Library folder, like Music/Live. Excluding it does not delete files.",
    "請輸入相對於音樂庫資料夾的路徑，例如 Music/Live。排除資料夾不會刪除檔案。",
    "ライブラリのフォルダからの相対パス（例：Music/Live）を入力します。除外してもファイルは削除されません。",
    "Pfad relativ zum Bibliotheksordner eingeben, z. B. Music/Live. Ausschließen löscht keine Dateien.",
    "Indiquez un chemin relatif au dossier de la bibliothèque, par exemple Music/Live. L’exclusion ne supprime aucun fichier.",
    "由歌庫資料夾開始輸入相對路徑，例如 Music/Live。排除資料夾唔會刪除檔案。")

internal fun scopedScanningText(language: AppLanguage) = scopedText(language,
    "Scanning authorized media (metadata only)…", "正在掃描已授權媒體（只讀取資料）…",
    "許可されたメディアを確認中（メタデータのみ）…", "Autorisierte Medien werden geprüft (nur Metadaten)…",
    "Analyse des médias autorisés (métadonnées uniquement)…", "掃緊已授權媒體（只讀資料）…")

internal fun scopedResultText(language: AppLanguage, media: Int, inspected: Int) = scopedText(language,
    "$media media files indexed; $inspected entries inspected.",
    "已建立 $media 個媒體索引；已檢查 $inspected 個項目。",
    "$media 件のメディアを索引化、$inspected 件を確認。",
    "$media Medien indexiert; $inspected Einträge geprüft.",
    "$media médias indexés ; $inspected entrées examinées.",
    "搵到 $media 個媒體；睇咗 $inspected 個項目。")

internal fun scopedProblemText(language: AppLanguage, problem: DiscoveryProblem): String = when (problem) {
    DiscoveryProblem.PERMISSION_DENIED -> scopedText(language,
        "Read permission missing or revoked; select the folder again.", "讀取權限已遺失或撤銷；請重新選擇資料夾。",
        "読み取り許可がありません。フォルダを再選択してください。", "Leseberechtigung fehlt oder wurde widerrufen. Ordner erneut wählen.",
        "Autorisation de lecture absente ou révoquée. Sélectionnez à nouveau le dossier.", "讀取權限冇咗；請再揀資料夾。")
    DiscoveryProblem.PROVIDER_UNAVAILABLE -> scopedText(language,
        "Provider unavailable; retry the scan.", "資料提供者無法使用；請重試掃描。", "プロバイダを利用できません。再試行してください。",
        "Anbieter nicht verfügbar. Scan wiederholen.", "Fournisseur indisponible. Relancez l’analyse.", "資料提供者用唔到；試多次掃描。")
    DiscoveryProblem.INVALID_ROOT -> scopedText(language,
        "Invalid folder selection; choose an authorized folder.", "資料夾選擇無效；請選擇已授權資料夾。", "フォルダ選択が無効です。許可されたフォルダを選択してください。",
        "Ungültiger Ordner. Autorisierten Ordner wählen.", "Dossier non valide. Choisissez un dossier autorisé.", "揀嘅資料夾唔啱；請揀已授權資料夾。")
    DiscoveryProblem.LIMIT_REACHED -> scopedText(language,
        "Partial result: scan limit reached. Select a smaller folder.", "部分結果：已達掃描上限。請選擇較小的資料夾。", "一部の結果のみ：走査上限です。小さいフォルダを選択してください。",
        "Teilergebnis: Scan-Limit erreicht. Kleineren Ordner wählen.", "Résultat partiel : limite atteinte. Choisissez un dossier plus petit.", "只搵到部分：到咗掃描上限。揀個細啲嘅資料夾。")
}
