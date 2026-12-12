package com.local.listentomusic.ui

import com.local.listentomusic.data.AppLanguage

/** Newer graph and safety controls, bundled locally with all supported languages. */
internal fun additionalUiText(language: AppLanguage, key: String): String? {
    val row = additionalTranslations[key] ?: return null
    return row[when (language) {
        AppLanguage.ENGLISH -> 0
        AppLanguage.TRADITIONAL_CHINESE, AppLanguage.CANTONESE -> 1
        AppLanguage.JAPANESE -> 2
        AppLanguage.GERMAN -> 3
        AppLanguage.FRENCH -> 4
    }]
}

internal val additionalTranslations = """
Browse by|瀏覽方式|分類して探す|Durchsuchen nach|Parcourir par
Artists|演出者|アーティスト|Interpreten|Artistes
Albums|專輯|アルバム|Alben|Albums
Folders|資料夾|フォルダー|Ordner|Dossiers
Unknown artist|未知演出者|不明なアーティスト|Unbekannter Interpret|Artiste inconnu
Unknown album|未知專輯|不明なアルバム|Unbekanntes Album|Album inconnu
Library root|音樂庫根目錄|ライブラリ直下|Hauptordner der Bibliothek|Racine de la bibliothèque
Continue at|接續播放於|再開位置:|Fortsetzen bei|Reprendre à
Start over|從頭播放|最初から再生|Von vorn beginnen|Recommencer
Resume the last file. Videos of 10 minutes or more also remember their own positions.|接續上一個檔案。每段達 10 分鐘的影片也會記住各自的播放位置。|最後のファイルを再開します。10 分以上の動画では個別に再生位置を記憶します。|Die letzte Datei fortsetzen. Für Videos ab 10 Minuten wird auch die jeweilige Position gespeichert.|Reprendre le dernier fichier. Chaque vidéo de 10 minutes ou plus conserve aussi sa position.
Power saving makes Ambient less vivid. Video quality is unchanged.|省電模式會減弱氛圍燈光效果，但影片畫質不變。|省電力モードではアンビエントの光が控えめになります。動画の画質は変わりません。|Im Energiesparmodus wirkt das Ambient-Licht dezenter. Die Videoqualität bleibt unverändert.|Le mode économie d’énergie atténue l’éclairage ambiant. La qualité vidéo reste inchangée.
Dismiss power saving notice|關閉省電提示|省電力の通知を閉じる|Energiesparhinweis schließen|Fermer l’avis d’économie d’énergie
nodes|節點|ノード|Knoten|nœuds
links|連線|リンク|Verbindungen|liens
Connections|連線|接続|Verbindungen|Connexions
Minimum similarity|最低相似度|最小類似度|Minimale Ähnlichkeit|Similarité minimale
Obsidian-style display and forces|顯示與作用力設定|表示と力の設定|Anzeige und Kräfte|Affichage et forces
Tap node to play  •  Drag node  •  Pinch to zoom  •  Swipe empty space to navigate|點按節點播放 • 拖曳節點 • 雙指縮放 • 滑動空白處切換頁面|タップで再生 • ドラッグで移動 • ピンチで拡大 • 空白をスワイプして移動|Tippen zum Abspielen • Knoten ziehen • Zoomen • Freie Fläche zum Seitenwechsel wischen|Touchez pour lire • Déplacez les nœuds • Pincez pour zoomer • Balayez le vide pour naviguer
Filename similarity graph. Pinch to zoom, drag individual nodes, tap a node to play, or swipe empty space to change page. Use Find / play a node for a text list.|檔名相似度關聯圖。雙指縮放、拖曳節點、點按節點播放，或滑動空白處切換頁面。使用尋找節點開啟文字清單。|ファイル名の類似度グラフ。ピンチで拡大、ドラッグで移動、タップで再生。空白をスワイプしてページを切り替えます。検索でテキスト一覧を開けます。|Dateinamen-Graph. Zoomen, einzelne Knoten ziehen, zum Abspielen tippen oder freie Fläche zum Seitenwechsel wischen. Suchen öffnet eine Textliste.|Graphe de similarité des noms. Pincez pour zoomer, déplacez les nœuds, touchez pour lire ou balayez le vide pour changer de page. Rechercher ouvre une liste textuelle.
No system equalizer is installed on this device.|此裝置未安裝系統等化器。|この端末にはシステムのイコライザーがありません。|Auf diesem Gerät ist kein System-Equalizer installiert.|Aucun égaliseur système n’est installé sur cet appareil.
Align by sound|按聲音對齊|音で位置合わせ|Nach Klang ausrichten|Aligner par le son
Align by picture|按畫面對齊|映像で位置合わせ|Nach Bild ausrichten|Aligner par l’image
Aligning by picture|正在按畫面對齊|映像を解析中|Bilder werden analysiert|Analyse des images
Checking reference video|正在檢查參考影片|基準の映像を確認中|Referenzvideo wird geprüft|Analyse de la vidéo de référence
Wider picture search|正在擴大畫面搜尋範圍|映像の検索範囲を拡大中|Erweiterte Bildsuche|Recherche d’images élargie
Wider search (±30 s)|擴大搜尋（±30 秒）|検索範囲を広げる（±30 秒）|Suche erweitern (±30 s)|Élargir la recherche (±30 s)
Quick scan reached its time limit|快速搜尋已達時間上限|クイック検索が制限時間に達しました|Zeitlimit der Schnellsuche erreicht|Temps limite de la recherche rapide atteint
Suggested offsets|建議偏移|推奨オフセット|Vorgeschlagene Versätze|Décalages proposés
Review offsets|檢視偏移|オフセットを確認|Versätze prüfen|Vérifier les décalages
The pictures match, but one offset cannot line up every cut.|畫面相符，但無法用同一個偏移對齊每次切換。|映像は一致しますが、一つのオフセットではすべてのカットをそろえられません。|Die Bilder stimmen überein, aber nicht jeder Schnitt lässt sich mit demselben Versatz ausrichten.|Les images correspondent, mais un seul décalage ne peut pas aligner toutes les coupes.
Include approximate timing|採用近似時間|おおよそのタイミングを使う|Ungefähren Versatz übernehmen|Inclure le décalage approximatif
Apply alignment|套用對齊|位置合わせを適用|Ausrichtung anwenden|Appliquer l’alignement
Manual offset|手動偏移|手動オフセット|Manueller Versatz|Décalage manuel
Offset (ms)|偏移（毫秒）|オフセット（ms）|Versatz (ms)|Décalage (ms)
Enter −30,000 to +30,000 ms|請輸入 −30,000 至 +30,000 毫秒|−30,000〜+30,000 ms を入力|−30.000 bis +30.000 ms eingeben|Saisissez −30 000 à +30 000 ms
Positive starts this track later in its file.|正數會從此檔案中較後的位置開始。|正の値はファイルの後ろから再生します。|Ein positiver Wert startet später in der Datei.|Une valeur positive commence plus loin dans le fichier.
Enter −30000 to +30000 ms|請輸入 −30000 至 +30000 毫秒|−30000〜+30000 ms を入力|−30000 bis +30000 ms eingeben|Saisissez −30000 à +30000 ms
Positive moves this track earlier; negative moves it later.|正數會提早此歌曲；負數會延後。|正の値はこの曲を早め、負の値は遅らせます。|Positive Werte verschieben diesen Titel nach vorn, negative nach hinten.|Une valeur positive avance cette piste ; une valeur négative la retarde.
Earlier|提早|早める|Früher|Plus tôt
Later|延後|遅らせる|Später|Plus tard
Timing applied|已套用時間調整|タイミングを適用済み|Timing angewendet|Décalage appliqué
Reference track|參考歌曲|基準の曲|Referenztitel|Piste de référence
Current → proposed|目前 → 建議|現在 → 提案|Aktuell → Vorschlag|Actuel → Proposé
Speed fit|速度配合|速度補正|Geschwindigkeitsanpassung|Correction de vitesse
Sound estimates backing timing. Vocals can affect the result; review before applying.|聲音分析會估算伴奏時間，但人聲仍可能影響結果；套用前請先檢查。|音から伴奏のタイミングを推定します。歌声が結果に影響するため、適用前に確認してください。|Der Klangabgleich schätzt das Timing der Begleitung. Stimmen können das Ergebnis beeinflussen; vor dem Anwenden prüfen.|Le son sert à estimer le calage de l’accompagnement. Les voix peuvent influencer le résultat ; vérifiez avant d’appliquer.
Picture timing is frame-limited. Matching images does not verify matching sound.|畫面對齊的精度受影格限制；影像相同不代表聲音已同步。|映像の時間精度はフレームに制限されます。画像が一致しても音の同期は確認できません。|Die Bildgenauigkeit ist durch die Frames begrenzt. Gleiche Bilder bestätigen keinen synchronen Ton.|La précision visuelle dépend des images vidéo. Leur correspondance ne prouve pas la synchronisation du son.
Could not establish one consistent sound offset.|未能確立一致的聲音偏移。|一貫した音のオフセットを特定できませんでした。|Kein einheitlicher Klangversatz ermittelbar.|Impossible d’établir un décalage sonore cohérent.
Could not establish one consistent picture offset.|未能確立一致的畫面偏移。|一貫した映像のオフセットを特定できませんでした。|Kein einheitlicher Bildversatz ermittelbar.|Impossible d’établir un décalage d’image cohérent.
Not completed before the quick scan time limit.|未能在快速搜尋時限內完成。|クイックスキャンの制限時間内に完了しませんでした。|Vor dem Zeitlimit des Schnellsuchlaufs nicht abgeschlossen.|Non terminé avant la limite de temps de la recherche rapide.
Picture scan waited too long for the analysis decoder.|等待畫面分析解碼器的時間過長。|映像解析用デコーダーの待機時間を超えました。|Die Wartezeit auf den Analysedecoder wurde überschritten.|L’attente du décodeur d’analyse a dépassé la limite.
Picture decoding reached its time limit.|畫面解碼已達時間上限。|映像のデコードが制限時間に達しました。|Das Zeitlimit für die Bilddecodierung wurde erreicht.|Le décodage vidéo a atteint sa limite de temps.
This video could not be read. Check folder access.|無法讀取此影片，請檢查資料夾存取權限。|動画を読み込めません。フォルダーへのアクセス権を確認してください。|Dieses Video konnte nicht gelesen werden. Prüfen Sie den Ordnerzugriff.|Impossible de lire cette vidéo. Vérifiez l’accès au dossier.
This video cannot be analysed by this device.|此裝置無法分析此影片。|この端末ではこの動画を解析できません。|Dieses Gerät kann dieses Video nicht analysieren.|Cet appareil ne peut pas analyser cette vidéo.
The video decoder failed. No timing was changed.|影片解碼失敗，未變更時間偏移。|動画デコーダーでエラーが発生しました。タイミングは変更していません。|Der Videodecoder ist fehlgeschlagen. Das Timing wurde nicht verändert.|Le décodeur vidéo a échoué. Aucun décalage n’a été modifié.
The reference video could not be analysed.|無法分析參考影片。|基準の動画を解析できませんでした。|Das Referenzvideo konnte nicht analysiert werden.|Impossible d’analyser la vidéo de référence.
The reference video has insufficient picture evidence.|參考影片的畫面證據不足。|基準の動画には十分な映像情報がありません。|Das Referenzvideo enthält nicht genügend Bildinformationen.|La vidéo de référence ne contient pas assez d’indices visuels.
Retry picture scan|重試畫面分析|映像解析を再試行|Bildanalyse wiederholen|Réessayer l’analyse vidéo
Kept unchanged|保持不變|変更なし|Unverändert|Inchangé
Apply timing ({count})|套用時間調整（{count}）|タイミングを適用（{count}）|Timing anwenden ({count})|Appliquer ({count})
Applying timing briefly pauses the Stack. Listen to check the result.|套用時間調整時，疊播會短暫暫停。請聆聽並檢查結果。|適用時は重ね再生を短く一時停止します。聴いて結果を確認してください。|Beim Anwenden pausiert der Mix kurz. Prüfen Sie das Ergebnis durch Anhören.|L’application du décalage met brièvement le mix en pause. Écoutez pour vérifier le résultat.
Timing was applied, not verified. Listen and adjust if needed.|已套用時間調整，但尚未驗證。請聆聽並按需要調整。|タイミングは適用済みですが、未検証です。聴いて必要なら調整してください。|Das Timing wurde angewendet, nicht überprüft. Hören Sie es an und passen Sie es bei Bedarf an.|Le décalage a été appliqué, pas vérifié. Écoutez et ajustez si nécessaire.
Aligned tracks|已對齊歌曲|位置合わせ済み|Ausgerichtete Titel|Pistes alignées
Playback resumes after analysis|分析後繼續播放|解析後に再生を再開|Wiedergabe nach Analyse fortsetzen|Lecture reprise après analyse
Aligning by sound|正在按聲音對齊|音を解析中|Klang wird analysiert|Analyse du son
Uncertain matches kept unchanged|未能確認的匹配保持不變|不確かな一致は変更しません|Unsichere Treffer bleiben unverändert|Correspondances incertaines inchangées
Stack changed; align again|疊播已改變，請重新對齊|ミックスが変わりました。再解析してください|Mix geändert; erneut ausrichten|Mix modifié ; réalignez
Could not analyse these files|無法分析這些檔案|ファイルを解析できません|Dateien konnten nicht analysiert werden|Impossible d’analyser ces fichiers
Reset alignment|重設對齊|位置合わせをリセット|Ausrichtung zurücksetzen|Réinitialiser l’alignement
Stack|疊播|重ねて再生|Mehrfachmix|Mix simultané
Stack together|一齊播放|まとめて重ねる|Zusammen mischen|Mixer ensemble
Add track|加入歌曲|曲を追加|Titel hinzufügen|Ajouter un titre
Tap to add track|按此加入歌曲|タップして曲を追加|Tippen, um Titel hinzuzufügen|Touchez pour ajouter un titre
Add local track|加入本機歌曲|ローカル曲を追加|Lokalen Titel hinzufügen|Ajouter un titre local
Primary visual|主要畫面|メイン映像|Hauptbild|Image principale
Make primary|設為主要|メインにする|Als Hauptbild|Définir comme image principale
Ended|已播完|終了|Beendet|Terminé
Mute|靜音|ミュート|Stumm|Couper le son
Unmute|取消靜音|ミュート解除|Ton an|Rétablir le son
Solo|獨奏|ソロ|Solo|Solo
Unsolo|取消獨奏|ソロ解除|Solo aus|Quitter solo
Remove track|移除歌曲|曲を削除|Titel entfernen|Retirer le titre
Play together|一齊播放|まとめて再生|Zusammen abspielen|Lire ensemble
Could not add this track|無法加入這首歌曲|この曲を追加できません|Titel konnte nicht hinzugefügt werden|Impossible d’ajouter ce titre
Could not start these files on this device|這部裝置無法播放這些檔案|この端末では再生できません|Dateien konnten auf diesem Gerät nicht gestartet werden|Lecture impossible sur cet appareil
Playback unavailable|無法播放|再生できません|Wiedergabe nicht verfügbar|Lecture indisponible
Pause Stack|暫停疊播|重ね再生を一時停止|Mix pausieren|Mettre le mix en pause
Play Stack|播放疊播|重ね再生を開始|Mix abspielen|Lire le mix
Stop|停止|停止|Stopp|Arrêter
Nodes|關聯圖|関連グラフ|Verbindungen|Connexions
Restore settings and playlists?|還原設定與播放清單？|設定とプレイリストを復元しますか？|Einstellungen und Wiedergabelisten wiederherstellen?|Restaurer les réglages et playlists ?
Choose backup|選擇備份|バックアップを選択|Sicherung auswählen|Choisir une sauvegarde
The selected backup replaces portable settings and playlists. Media files remain unchanged.|所選備份將取代可攜式設定與播放清單，不會更改媒體檔案。|選択したバックアップで設定とプレイリストを置き換えます。メディアは変更しません。|Die Sicherung ersetzt übertragbare Einstellungen und Wiedergabelisten. Mediendateien bleiben unverändert.|La sauvegarde remplace les réglages transférables et les playlists. Les médias restent inchangés.
Liquid metal|液態金屬|リキッドメタル|Flüssigmetall|Métal liquide
Back up settings|備份設定|設定をバックアップ|Einstellungen sichern|Sauvegarder les réglages
Restore backup|還原備份|バックアップを復元|Sicherung wiederherstellen|Restaurer une sauvegarde
Folder / subfolder|資料夾 / 子資料夾|フォルダー / サブフォルダー|Ordner / Unterordner|Dossier / sous-dossier
← Library|← 音樂庫|← ライブラリ|← Bibliothek|← Bibliothèque
Retry|重試|再試行|Erneut versuchen|Réessayer
Preparing filename connections…|正在建立檔名關聯…|ファイル名の関連を準備中…|Dateinamen werden verknüpft…|Préparation des connexions…
Your library is empty. Add media in Download, then refresh Library.|音樂庫是空的。在 Download 加入媒體後重新整理。|Downloadにメディアを追加して更新してください。|Medien in Download ablegen und die Bibliothek aktualisieren.|Ajoutez des médias dans Download puis actualisez la bibliothèque.
Fit|完整顯示|全体表示|Einpassen|Ajuster
Find|尋找|検索|Suchen|Rechercher
Playing|播放中|再生中|Aktueller Titel|En lecture
Controls|控制|調整|Steuerung|Réglages
Animate nodes|展開節點|ノードを展開|Knoten animieren|Animer les nœuds
Pinch to zoom · Drag to move · Tap to play|雙指縮放 · 拖曳移動 · 輕觸播放|ピンチで拡大 · ドラッグで移動 · タップで再生|Zoomen · Ziehen zum Verschieben · Tippen zum Abspielen|Pincer pour zoomer · Glisser pour déplacer · Toucher pour lire
Find a node|尋找節點|ノードを検索|Knoten suchen|Trouver un nœud
Filename|檔案名稱|ファイル名|Dateiname|Nom du fichier
Close|關閉|閉じる|Schließen|Fermer
Graph controls|關聯圖設定|グラフ設定|Graph-Einstellungen|Réglages du graphe
Connection strength|關聯強度|関連の強さ|Verbindungsstärke|Force des connexions
Node size|節點大小|ノードの大きさ|Knotengröße|Taille des nœuds
Link visibility|連線可見度|線の濃さ|Liniensichtbarkeit|Visibilité des liens
Link length|連線長度|線の長さ|Verbindungslänge|Longueur des liens
Node repulsion|節點排斥力|ノードの反発力|Abstoßung|Répulsion des nœuds
Elasticity|彈性|弾性|Elastizität|Élasticité
Filename labels|檔名標籤|ファイル名を表示|Dateinamen anzeigen|Afficher les noms
Hide isolated nodes|隱藏獨立節點|孤立ノードを非表示|Isolierte Knoten ausblenden|Masquer les nœuds isolés
Size by strong connections|依強關聯調整大小|強い関連に応じた大きさ|Größe nach starken Verbindungen|Taille selon les connexions fortes
The double-ring node is playing. Larger nodes have more strong filename connections.|雙環節點為播放中曲目。節點越大代表檔名強關聯越多。|二重リングは再生中です。大きいノードほど強い関連が多くあります。|Der Doppelring zeigt den aktuellen Titel. Große Knoten haben mehr starke Verbindungen.|Le double anneau indique le titre en lecture. Les grands nœuds ont davantage de connexions fortes.
Restore graph defaults|還原關聯圖預設值|グラフ設定を初期化|Graph zurücksetzen|Réinitialiser le graphe
Apply|套用|適用|Anwenden|Appliquer
Cancel|取消|キャンセル|Abbrechen|Annuler
Background fit|背景適配|背景の表示方法|Hintergrundanpassung|Ajustement du fond
Choose how custom images and videos fill the screen. Cut to screen size is the default.|選擇背景圖片與影片如何填滿螢幕。預設為裁切填滿。|背景の表示方法を選択。標準は画面に合わせて切り抜きます。|Darstellung von Bildern und Videos wählen. Standard ist bildschirmfüllender Zuschnitt.|Choisir l’affichage des images et vidéos. Le recadrage est utilisé par défaut.
Background|背景|背景|Hintergrund|Arrière-plan
Color theme|色彩主題|カラーテーマ|Farbthema|Thème de couleur
Choose an accent palette while keeping your light/dark mode preference.|在保留淺色／深色模式偏好的同時，選擇你喜歡的色彩調性。|ライト/ダーク設定を保ったまま、アクセント配色を選びます。|Akzentpalette wählen, ohne Hell/Dunkel-Einstellung zu ändern.|Choisissez une palette d’accent sans changer le mode clair/sombre.
Luna|Luna|Luna|Luna|Luna
Orbit|Orbit|Orbit|Orbit|Orbit
Sol|Sol|Sol|Sol|Sol
Astra|Astra|Astra|Astra|Astra
Nova|Nova|Nova|Nova|Nova
Space Black|Space Black|Space Black|Space Black|Space Black
Library & lists|音樂庫與清單|ライブラリとリスト|Bibliothek und Listen|Bibliothèque et listes
Privacy & data|私隱與資料|プライバシーとデータ|Datenschutz und Daten|Confidentialité et données
Developer|開發者|開発者|Entwickler|Développeur
Stretch|拉伸|引き伸ばす|Strecken|Étirer
Cut to screen size|裁切填滿|画面に合わせて切り抜く|Bildschirmfüllend zuschneiden|Recadrer pour remplir
Clear filter|清除篩選|検索をクリア|Filter löschen|Effacer le filtre
Close player|關閉播放器|プレーヤーを閉じる|Player schließen|Fermer le lecteur
Continue|繼續|続行|Weiter|Continuer
DELETE FILE|刪除檔案|ファイルを削除|DATEI LÖSCHEN|SUPPRIMER LE FICHIER
Delete original file|刪除原始檔案|元のファイルを削除|Originaldatei löschen|Supprimer le fichier original
Delete this file?|要刪除此檔案嗎？|このファイルを削除しますか？|Diese Datei löschen?|Supprimer ce fichier ?
Deleting…|正在刪除…|削除中…|Wird gelöscht…|Suppression…
Exit fullscreen|離開全螢幕|全画面を終了|Vollbild beenden|Quitter le plein écran
File was not deleted|檔案未刪除|ファイルは削除されませんでした|Datei wurde nicht gelöscht|Le fichier n’a pas été supprimé
Final confirmation|最後確認|最終確認|Letzte Bestätigung|Confirmation finale
Fullscreen|全螢幕|全画面|Vollbild|Plein écran
I understand|我明白|理解しました|Verstanden|Je comprends
Newest first|最新優先|新しい順|Neueste zuerst|Plus récents d’abord
Oldest first|最舊優先|古い順|Älteste zuerst|Plus anciens d’abord
Reading Download locally|正在本機讀取 Download|Downloadを端末内で読み込み中|Download wird lokal gelesen|Lecture locale de Download
There is no undo inside Greater Art.|Greater Art 內無法復原。|Greater Art内では元に戻せません。|In Greater Art kann dies nicht rückgängig gemacht werden.|Cette action ne peut pas être annulée dans Greater Art.
This image provider cannot keep access. Choose a local image.|無法保留此圖片的存取權，請選擇本機圖片。|この画像へのアクセスは保持できません。ローカル画像を選んでください。|Zugriff kann nicht gespeichert werden. Lokales Bild auswählen.|L’accès ne peut pas être conservé. Choisissez une image locale.
This removes the original|這會刪除原始檔案|元のファイルが削除されます|Dies löscht das Original|Ceci supprime l’original
Waveform unavailable; seeking still works|無法讀取波形，仍可拖曳播放位置|波形は利用できませんがシークは可能です|Keine Wellenform; Suchen ist weiterhin möglich|Forme d’onde indisponible ; navigation toujours possible
Sans serif|無襯線|サンセリフ|Serifenlos|Sans empattement
Serif|襯線|セリフ|Serifenschrift|Avec empattement
Monospace|等寬|等幅|Festbreitenschrift|Chasse fixe
Cursive|手寫|筆記体|Schreibschrift|Cursive
Black disc mode|黑膠唱片模式|ブラックディスクモード|Schwarze Schallplatte|Mode disque noir
Spin a black vinyl display for audio tracks. Off by default.|音訊曲目顯示平滑旋轉的黑膠唱片，預設關閉。|音声トラックで黒いレコードを滑らかに回転表示します。初期設定はオフです。|Zeigt bei Audiotiteln eine sanft rotierende schwarze Schallplatte. Standardmäßig aus.|Affiche un vinyle noir tournant doucement pour les pistes audio. Désactivé par défaut.
Offline play history|離線播放紀錄|オフライン再生履歴|Offline-Wiedergabeverlauf|Historique hors ligne
Off by default. When enabled, played tracks and times stay only on this device and are never included in backups.|預設關閉。啟用後，播放曲目與時間只會留在此裝置，且永遠不會加入備份。|初期設定はオフです。有効にすると、再生した曲と時刻は端末内だけに保存され、バックアップには含まれません。|Standardmäßig aus. Titel und Zeiten bleiben nur auf diesem Gerät und werden nie gesichert.|Désactivé par défaut. Les titres et heures restent sur cet appareil et ne sont jamais sauvegardés.
Play history|播放紀錄|再生履歴|Wiedergabeverlauf|Historique de lecture
Record locally|只在本機記錄|端末内に記録|Lokal aufzeichnen|Enregistrer localement
Disabled by default. History is never exported in settings backups.|預設關閉，播放紀錄永遠不會匯出到設定備份。|初期設定はオフです。履歴は設定バックアップに出力されません。|Standardmäßig aus. Der Verlauf wird nie mit den Einstellungen exportiert.|Désactivé par défaut. L’historique n’est jamais exporté avec les réglages.
No local play history|尚無本機播放紀錄|ローカル再生履歴はありません|Kein lokaler Wiedergabeverlauf|Aucun historique local
Burn history|燒毀紀錄|履歴を焼却|Verlauf verbrennen|Brûler l’historique
Burn all play history?|燒毀所有播放紀錄？|再生履歴をすべて焼却しますか？|Gesamten Wiedergabeverlauf verbrennen?|Brûler tout l’historique ?
This permanently removes the local record. Media files and playlists are unchanged.|這會永久移除本機紀錄，媒體檔案與播放清單不會變更。|ローカル記録を完全に削除します。メディアとプレイリストは変更されません。|Entfernt den lokalen Verlauf dauerhaft. Medien und Wiedergabelisten bleiben unverändert.|Supprime définitivement l’historique local. Les médias et playlists ne changent pas.
""".trimIndent().lineSequence().filter(String::isNotBlank).associate { line ->
    val fields = line.split('|')
    require(fields.size == 5 && fields.none(String::isBlank)) { "Incomplete offline translation" }
    fields[0] to fields
}
