package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage

/** New Settings copy is translated before the legacy English-key fallback. */
internal fun settingsUiText(language: AppLanguage, english: String): String? {
    val index = when (language) {
        AppLanguage.ENGLISH -> return null
        AppLanguage.TRADITIONAL_CHINESE -> 0
        AppLanguage.CANTONESE -> 1
        AppLanguage.JAPANESE -> 2
        AppLanguage.GERMAN -> 3
        AppLanguage.FRENCH -> 4
    }
    return settingsTranslations[english]?.get(index)
}

internal fun settingsSongCount(language: AppLanguage, count: Int): String = when {
    language == AppLanguage.ENGLISH && count == 1 -> "1 song"
    language == AppLanguage.FRENCH && count in 0..1 -> "$count titre"
    else -> uiText(language, "$count songs", "$count 首歌曲")
}

private val settingsTranslations = mapOf(
    "Create playlist · Library row size" to listOf("建立播放清單 · 音樂庫列大小", "建立歌單 · 行高", "プレイリスト作成・行サイズ", "Liste erstellen · Zeilenhöhe", "Créer une liste · Taille des lignes"),
    "No folder selected" to listOf("尚未選擇資料夾", "未揀資料夾", "フォルダが選択されていません", "Kein Ordner ausgewählt", "Aucun dossier sélectionné"),
    "Preview" to listOf("預覽", "預覽", "プレビュー", "Vorschau", "Aperçu"),
    "Revoke" to listOf("撤銷存取權", "取消存取權", "アクセス権を解除", "Zugriff entziehen", "Révoquer l’accès"),
    "Excluded subfolders" to listOf("排除的子資料夾", "唔掃描嘅子資料夾", "除外するサブフォルダ", "Ausgeschlossene Unterordner", "Sous-dossiers exclus"),
    "Rescan selected folder" to listOf("重新掃描所選資料夾", "重新掃描揀咗嘅資料夾", "選択したフォルダを再スキャン", "Gewählten Ordner erneut scannen", "Réanalyser le dossier sélectionné"),
    "Grant access to one media folder to use it as your playable Library without All Files Access." to listOf(
        "只需授權存取一個媒體資料夾，即可用作音樂庫，毋須授予所有檔案存取權。",
        "只要畀 App 存取一個媒體資料夾，就可以用佢做歌庫，唔使開放所有檔案。",
        "フォルダを1つ選ぶと、その中の曲や動画を再生できます。すべてのファイルへのアクセスは不要です。",
        "Gib einen Medienordner für die Bibliothek frei. Zugriff auf alle Dateien ist nicht nötig.",
        "Choisissez un dossier pour la bibliothèque. Il n’est pas nécessaire d’autoriser l’accès à tous les fichiers.",
    ),
    "Revoking access disconnects the folder without deleting files. Choose a folder to listen again." to listOf(
        "撤銷存取權會中斷連結，不會刪除檔案。重新選擇資料夾即可繼續播放。",
        "取消存取權唔會刪除檔案。再揀一個資料夾就可以繼續播。",
        "アクセス権を解除してもファイルは削除されません。再生するには、もう一度フォルダを選んでください。",
        "Beim Entziehen des Zugriffs bleiben die Dateien erhalten. Wähle zum Abspielen erneut einen Ordner.",
        "Révoquer l’accès ne supprime aucun fichier. Choisissez à nouveau un dossier pour reprendre la lecture.",
    ),
    "Library uses the selected folder. Clear it to return to Download. To delete an original, select that file again and confirm. Some providers do not support deletion." to listOf(
        "音樂庫會使用所選資料夾。撤銷存取權後會返回 Download。要刪除原始檔案，請重新選取該檔案並確認。部分提供者不支援刪除。",
        "歌庫會用你揀嘅資料夾。取消存取權就會用返 Download。要刪除原檔，請再揀嗰個檔案同確認。部分供應商唔支援刪除。",
        "ライブラリは選択したフォルダを使います。アクセス権を解除すると Download に戻ります。元のファイルを削除するには、再度ファイルを選んで確定してください。削除に対応しないサービスもあります。",
        "Die Bibliothek nutzt den gewählten Ordner. Ohne Freigabe nutzt sie wieder Download. Zum Löschen einer Originaldatei wähle sie erneut aus und bestätige. Manche Anbieter erlauben das Löschen nicht.",
        "La bibliothèque utilise le dossier choisi. Révoquez l’accès pour revenir à Download. Pour supprimer un original, sélectionnez-le à nouveau et confirmez. Certains services ne permettent pas la suppression.",
    ),
    "Loop 1" to listOf("單曲循環", "單曲循環", "1曲リピート", "Titel wiederholen", "Répéter le titre"),
    "Loop all" to listOf("全部循環", "全部循環", "全曲リピート", "Alle wiederholen", "Tout répéter"),
    "On" to listOf("開啟", "開啟", "オン", "Ein", "Activé"),
    "Floating playback mode" to listOf("浮動播放模式", "浮動播放模式", "フローティング再生", "Schwebende Wiedergabe", "Mode de lecture flottante"),
    "The Now Playing mode icon cycles through three choices. Background only never shows an external floating window." to listOf(
        "點按「正在播放」的模式圖示可切換三種模式。「僅背景播放」不會在其他應用程式上方顯示浮動視窗。",
        "撳「正在播放」嘅模式圖示可以轉換三種模式。淨係喺背景播放就唔會彈出浮動視窗。",
        "再生画面のモードアイコンで3つのモードを切り替えます。バックグラウンド再生のみの場合は、アプリの外にウィンドウを表示しません。",
        "Das Modussymbol im Player wechselt zwischen drei Optionen. Bei reiner Hintergrundwiedergabe erscheint kein Fenster über anderen Apps.",
        "L’icône du lecteur permet de choisir entre trois modes. En mode arrière-plan uniquement, aucune fenêtre ne s’affiche hors de l’application.",
    ),
    "The playing video fills the background. Fit tiles Stack videos; this needs more device decoder/GPU capacity. Crop is the default. Hidden previews stop; audio keeps playing." to listOf(
        "以播放中的影片作為背景，預設為裁切。「完整顯示」會並排顯示疊播影片，需較多解碼及圖像處理資源。隱藏預覽時會停止顯示，音訊繼續播放。",
        "用播緊嘅影片做背景，預設會裁切。「完整顯示」會並排顯示疊播影片，需要更多解碼同圖像處理資源。收埋預覽後聲音會繼續播。",
        "再生中の動画を背景にします。標準は切り抜きです。フィットではスタックの動画を並べるため、デコードと描画の負荷が増えます。非表示のプレビューは停止し、音声は続きます。",
        "Das Video läuft im Hintergrund, standardmäßig zugeschnitten. „Einpassen“ zeigt Stack-Videos nebeneinander und beansprucht Decoder und GPU stärker. Ausgeblendete Vorschauen stoppen, der Ton läuft weiter.",
        "La vidéo en cours sert de fond, recadré par défaut. Le mode Ajuster affiche les vidéos de la pile en mosaïque et sollicite davantage le décodeur et le processeur graphique. Les aperçus masqués s’arrêtent, mais le son continue.",
    ),
    "Black OLED" to listOf("OLED 純黑", "OLED 純黑", "OLED ブラック", "OLED-Schwarz", "Noir OLED"),
    "Follow video colors" to listOf("跟隨影片色彩", "跟影片配色", "動画の色に合わせる", "Videofarben folgen", "Suivre les couleurs de la vidéo"),
    "OLED keeps the base black. Video colors adapt controls to the current media; audio uses cover art." to listOf("OLED 保持純黑底色。影片配色讓控制按鈕跟隨目前媒體；音訊使用封面色彩。", "OLED 用純黑底。影片配色會跟目前媒體改按鈕顏色；音訊用封面色。", "OLEDは黒い背景を保持。動画色は現在のメディアに操作色を合わせ、音声ではカバー画像を使います。", "OLED hält den Hintergrund schwarz. Videofarben passen die Bedienelemente an das aktuelle Medium an; Audio nutzt das Cover.", "OLED conserve le fond noir. Les commandes suivent les couleurs du média ; l’audio utilise la pochette."),
    "Local DEV panel for playback status. Nothing is sent." to listOf("本機 DEV 面板，查看播放狀態；不會傳送資料。", "本機 DEV 面板睇播放狀態，唔會傳資料。", "端末内のDEVパネルで再生状態を確認。送信しません。", "Lokales DEV-Panel für den Wiedergabestatus. Keine Übertragung.", "Panneau DEV local pour l’état de lecture. Aucun envoi."),
    "Choose the font used throughout the app." to listOf("選擇整個應用程式使用的字型。", "揀成個 App 用嘅字款。", "アプリ全体で使うフォントを選びます。", "Schriftart für die gesamte App auswählen.", "Choisissez la police utilisée dans toute l’application."),
    "Choose what appears behind Library, Nodes and Stack." to listOf("選擇音樂庫、節點及疊播頁面的背景。", "揀歌庫、節點同疊播頁面嘅背景。", "ライブラリ・ノード・スタックの背景を選びます。", "Hintergrund für Bibliothek, Knoten und Stack auswählen.", "Choisissez l’arrière-plan de Bibliothèque, Nœuds et Stack."),
    "Crop fills the screen. Fit keeps the whole frame. Neither stretches." to listOf("裁切會填滿螢幕，完整顯示會保留整個畫面；兩者都不會拉伸。", "裁切會填滿個畫面，完整顯示就睇晒成格；兩樣都唔會拉長。", "切り抜きは画面全体に表示。フィットは全体を保持。引き伸ばしません。", "Zuschneiden füllt den Bildschirm. Einpassen zeigt das ganze Bild. Keine Verzerrung.", "Recadrer remplit l’écran. Ajuster conserve toute l’image. Aucun étirement."),
    "Choose how playback continues when a track ends." to listOf("選擇曲目結束後如何繼續播放。", "揀首歌播完之後點繼續。", "曲が終わった後の再生方法を選びます。", "Wählen, wie die Wiedergabe nach einem Titel weitergeht.", "Choisissez la suite de la lecture à la fin d’un titre."),
    "Tap to expand" to listOf("點按展開", "撳開睇設定", "タップして展開", "Zum Öffnen tippen", "Toucher pour développer"),
    "Tap to collapse" to listOf("點按收起", "撳返收埋", "タップして折りたたむ", "Zum Schließen tippen", "Toucher pour replier"),
    "Mini window size" to listOf("迷你視窗大小", "迷你窗大細", "ミニウィンドウのサイズ", "Mini-Fenstergröße", "Taille de la mini-fenêtre"),
    "Ambient" to listOf("氛圍漸層", "氛圍漸層", "アンビエント", "Ambient", "Ambiance"),
    "Forest · green" to listOf("森林 · 綠", "森林 · 綠", "フォレスト · 緑", "Wald · Grün", "Forêt · vert"),
    "Slate · blue" to listOf("岩板 · 藍", "岩板 · 藍", "スレート · 青", "Schiefer · Blau", "Ardoise · bleu"),
    "Amber · gold" to listOf("琥珀 · 金", "琥珀 · 金", "アンバー · 金", "Bernstein · Gold", "Ambre · or"),
    "Indigo · violet" to listOf("靛藍 · 紫", "靛藍 · 紫", "インディゴ · 紫", "Indigo · Violett", "Indigo · violet"),
    "Rose · pink" to listOf("玫瑰 · 粉", "玫瑰 · 粉", "ローズ · ピンク", "Rose · Rosa", "Rose · rose"),
    "Monochrome" to listOf("黑白", "黑白", "モノクロ", "Monochrom", "Monochrome"),
    "OLED · true black" to listOf("OLED · 純黑", "OLED · 純黑", "OLED · 完全な黒", "OLED · echtes Schwarz", "OLED · noir pur"),
    "Small follows Mini size. Medium and Large enlarge the row and artwork." to listOf("小列跟隨迷你視窗大小。中、大列會放大列與縮圖。", "小列跟迷你窗大細，中同大會放大列同封面。", "小はミニサイズに連動。中と大は行と画像を拡大。", "Klein folgt der Mini-Größe. Mittel und Groß vergrößern Zeile und Bild.", "Petit suit la taille mini. Moyen et Grand agrandissent la ligne et l’image."),
    "Sizes the floating player and its docked preview. No invisible border." to listOf("調整浮動播放器及固定預覽大小，不加入隱形邊框。", "改浮動播放器同固定預覽大細，冇隱形邊框。", "フローティングプレーヤーとドックの画像サイズ。隠れた余白なし。", "Größe des schwebenden Players und der Vorschau. Kein unsichtbarer Rand.", "Taille du lecteur flottant et de son aperçu. Sans bord invisible."),
    "Accent colours for controls. OLED uses true black; all other colours follow Light / Dark." to listOf("控制按鈕的重點色。OLED 使用純黑底色；其他配色跟隨淺色／深色設定。", "揀按鈕重點色。OLED 用純黑，其他跟淺色／深色設定。", "操作ボタンのアクセント色。OLEDは完全な黒、他は明暗設定に従います。", "Akzentfarben der Bedienelemente. OLED nutzt echtes Schwarz; andere folgen Hell/Dunkel.", "Couleurs d’accent des commandes. OLED utilise le noir pur ; les autres suivent Clair/Sombre."),
    "A soft gradient from the playing video. No extra decoder or audio stream; neutral when no video colours are available." to listOf("使用播放中影片色彩的柔和漸層，不增加解碼器或聲音。沒有影片色彩時使用中性色。", "用播緊條片嘅色做柔和漸層，唔加解碼器同聲音；冇影片色就用中性色。", "再生動画の色から柔らかなグラデーション。追加のデコーダーや音声なし。色がない場合は中性色。", "Sanfter Verlauf aus dem laufenden Video. Kein zusätzlicher Decoder oder Ton; ohne Videofarben neutral.", "Dégradé doux tiré de la vidéo. Aucun décodeur ni son supplémentaire ; neutre sans couleurs vidéo."),
)
