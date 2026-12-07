# RTMR-SignalControllerMod

[繁體中文](#繁體中文) ｜ [日本語](#日本語) ｜ [English](#english)

## 繁體中文

本專案以 masa300 的 [SignalControllerMod](https://github.com/masa300/SignalControllerMod) 為基礎，依原作採用的 GPL-3.0 授權修改原始碼，把 SignalControllerMod 1.4.0 移植到 Minecraft 1.20.1，作為 [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn)（RTMR）的附加模組使用。移植版的問題請回報到本專案的 [Issues](https://github.com/C-TREC/RTMR-SignalControllerMod/issues)。

SignalControllerMod 提供號誌控制器方塊。控制器每 tick 讀取下一座 RTM 號誌（nextSignal）的現示，依號誌種類換算後寫入指定位置的號誌（displayPos）；控制器收到紅石訊號時一律顯示停止現示。右鍵控制器可開啟設定畫面，設定號誌種類、last、repeat、Reduced Speed 與座標清單。座標設定工具分為 NextSignal 與 DisplayPos 兩種，右鍵 RTM 號誌記住座標後，蹲下右鍵控制器即可加入。本模組沒有合成表，請從創造模式物品欄的「SignalController」分頁取得。遊戲中的行為與原作 1.7.10 版相同。

### 需求

Minecraft 1.20.1，並安裝 RealTrainMod:Reborn 0.3.5-beta 以上與 Architectury API 9.2.14 以上。Fabric 版需要 Fabric Loader 0.15.11 以上與 Fabric API 0.92.3+1.20.1；Forge 版需要 Forge 47。伺服器與用戶端都要安裝。

### 下載與安裝

請從 [Releases](https://github.com/C-TREC/RTMR-SignalControllerMod/releases) 下載與載入器相符的 jar（`SignalControllerMod-fabric-1201-*.jar` 或 `SignalControllerMod-forge-1201-*.jar`），放入 `mods` 資料夾。

用 RealTrainMod:Reborn 開啟 1.7.10 或 1.12.2 的舊世界時，RTMR 的轉換器會先把號誌控制器暫存為佔位方塊，安裝本模組後會在區塊載入時自動還原，號誌種類、座標清單與選項也一併保留。箱子、物品展示框、掉落物、終界箱與玩家物品欄裡的佔位物品同樣會還原。轉換前請務必備份世界。

### 設定

設定檔是 `config/signalcontrollermod.properties`。`stepwiseRise` 預設為 `false`，與原作相同，現示會立即變成目標現示。設為 `true` 時，現示變嚴格會立即套用，變寬鬆則每 tick 只升一級，每座號誌每 tick 也只寫入一次。

### 注意事項

以下是原作的行為，本專案沒有更動。設定封包由伺服器直接套用，沒有權限與距離檢查，因此任何玩家都能修改任何位置的控制器，請只在信任的伺服器上使用。控制器所在的區塊必須保持載入才會運作。設定畫面上的 above 勾選框只在該控制器已經開啟 above 時才會顯示，這是原作者在 1.4.0 刻意做的變更：新的控制器無法再開啟 above，舊世界中已開啟的 above 會照常運作，也可以從畫面上關閉。

### 與原作的差異

除了配合 Minecraft 1.20.1 與 RTMR 所必需的修改，遊戲行為沒有變更。登錄名稱改為小寫（沿用原作者 1.12.2 版的 `signalcontrollermod:signalcontroller` 等），NBT 鍵維持不變。1.20.1 的世界最低可到 y=-64，因此 above 改以「是否找到上方號誌」判斷，不再使用 y ≥ 1 的條件。設定封包改在伺服器主執行緒處理，座標不是號誌控制器時會忽略並記錄，而不是中斷該玩家的連線。座標設定工具在沒有座標資料時不做任何事，加入座標後會將區塊標記為需要存檔。

### 建置

需要 JDK 17。先取得 [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) 的 `v0.3.5-beta-hotfix1` 標籤並以 `./gradlew build` 建置，放在本專案旁邊的 `RealTrainMod-Reborn` 資料夾；放在其他位置時，請在 `local.properties` 寫入 `rtm_dir=<路徑>`。接著執行 `./gradlew build`，jar 會輸出到 `fabric/build/libs` 與 `forge/build/libs`。

### 授權

GPL-3.0，詳見 [LICENSE](LICENSE)。原作 SignalControllerMod 的著作權屬於 masa300。本專案自 2026 年 11 月起修改原作原始碼，將其移植到 Minecraft 1.20.1 與 RealTrainMod:Reborn。

## 日本語

本プロジェクトは masa300 氏の [SignalControllerMod](https://github.com/masa300/SignalControllerMod) をもとに、原作の GPL-3.0 ライセンスに基づいてソースコードを改変し、SignalControllerMod 1.4.0 を Minecraft 1.20.1 に移植して、[RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn)（RTMR）のアドオンとして使えるようにしたものです。移植版に関する不具合は本プロジェクトの [Issues](https://github.com/C-TREC/RTMR-SignalControllerMod/issues) へお寄せください。

SignalControllerMod は信号制御ブロックを追加します。制御ブロックは毎 tick 次の RTM 信号機（nextSignal）の現示を読み取り、信号の種類に応じて換算したうえで、指定した位置の信号機（displayPos）に書き込みます。制御ブロックにレッドストーン信号が入ると、常に停止現示になります。右クリックで設定画面を開き、信号の種類、last、repeat、Reduced Speed、座標リストを設定できます。座標設定ツールには NextSignal 用と DisplayPos 用の二種類があり、RTM の信号機を右クリックして座標を記憶し、しゃがみながら制御ブロックを右クリックすると追加されます。レシピはないため、クリエイティブインベントリの「SignalController」タブから入手してください。ゲーム内の動作は原作の 1.7.10 版と同じです。

### 動作環境

Minecraft 1.20.1 に、RealTrainMod:Reborn 0.3.5-beta 以降と Architectury API 9.2.14 以降が必要です。Fabric 版は Fabric Loader 0.15.11 以降と Fabric API 0.92.3+1.20.1、Forge 版は Forge 47 が必要です。サーバーとクライアントの両方に導入してください。

### ダウンロードと導入

[Releases](https://github.com/C-TREC/RTMR-SignalControllerMod/releases) からローダーに合った jar（`SignalControllerMod-fabric-1201-*.jar` または `SignalControllerMod-forge-1201-*.jar`）をダウンロードし、`mods` フォルダーに入れてください。

1.7.10 や 1.12.2 の古いワールドを RealTrainMod:Reborn で開くと、RTMR の変換機能が信号制御ブロックをいったんプレースホルダーとして保存します。本 MOD を導入すると、チャンクの読み込み時に信号の種類、座標リスト、オプションごと自動で復元されます。チェスト、額縁、ドロップアイテム、エンダーチェスト、プレイヤーのインベントリにあるプレースホルダーアイテムも復元されます。変換の前には必ずワールドのバックアップを取ってください。

### 設定

設定ファイルは `config/signalcontrollermod.properties` です。`stepwiseRise` の既定値は `false` で、原作と同じく現示はすぐに目標の現示になります。`true` にすると、現示が厳しくなる変化はすぐに反映され、緩くなる変化は 1 tick に一段階ずつになります。各信号機への書き込みも 1 tick に一回だけになります。

### 注意事項

以下は原作の動作で、本プロジェクトでは変更していません。設定パケットは権限や距離の確認なしにサーバーで適用されるため、どのプレイヤーでもどの位置の制御ブロックでも変更できます。信頼できるサーバーでのみ使用してください。制御ブロックのあるチャンクが読み込まれていないと動作しません。設定画面の above チェックボックスは、その制御ブロックで above がすでに有効な場合にだけ表示されます。これは原作者が 1.4.0 で意図的に行った変更で、新しい制御ブロックでは above を有効にできません。古いワールドで有効になっている above はそのまま動作し、画面から無効にすることもできます。

### 原作との違い

Minecraft 1.20.1 と RTMR に合わせるために必要な変更以外、ゲームの動作は変えていません。登録名は小文字になりました（原作者の 1.12.2 版と同じ `signalcontrollermod:signalcontroller` など）。NBT のキーは変わりません。1.20.1 のワールドは y=-64 まであるため、above は y ≥ 1 ではなく上方の信号機が見つかったかどうかで判定します。設定パケットはサーバーのメインスレッドで処理し、座標が信号制御ブロックでない場合はプレイヤーを切断せず、無視してログに記録します。座標設定ツールは座標データがなければ何もせず、座標を追加したときはチャンクを保存対象にします。

### ビルド

JDK 17 が必要です。まず [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) のタグ `v0.3.5-beta-hotfix1` を取得して `./gradlew build` でビルドし、本プロジェクトと同じ階層の `RealTrainMod-Reborn` フォルダーに置いてください。別の場所に置く場合は `local.properties` に `rtm_dir=<パス>` を書きます。その後 `./gradlew build` を実行すると、jar が `fabric/build/libs` と `forge/build/libs` に出力されます。

### ライセンス

GPL-3.0 です。詳しくは [LICENSE](LICENSE) をご覧ください。原作 SignalControllerMod の著作権は masa300 氏に帰属します。本プロジェクトは 2026 年 11 月から原作のソースコードを改変し、Minecraft 1.20.1 と RealTrainMod:Reborn に移植しています。

## English

This project is based on masa300's [SignalControllerMod](https://github.com/masa300/SignalControllerMod) and modifies its source under the GPL-3.0 license the original is released under, porting SignalControllerMod 1.4.0 to Minecraft 1.20.1 as an add-on for [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) (RTMR). Please report problems with this port in this project's [Issues](https://github.com/C-TREC/RTMR-SignalControllerMod/issues).

SignalControllerMod adds a signal controller block. Every tick the controller reads the aspect of the next RTM signal (nextSignal), converts it for the signal type and writes it to the signals at the configured positions (displayPos). A redstone signal into the controller always gives the stop aspect. Right-click the controller to set the signal type, the last, repeat and Reduced Speed options and the position lists. The position setting tool comes in a NextSignal and a DisplayPos version: right-click an RTM signal to store its position, then sneak and right-click the controller to add it. There is no crafting recipe; take the items from the "SignalController" creative tab. In-game behaviour is the same as the original 1.7.10 version.

### Requirements

Minecraft 1.20.1 with RealTrainMod:Reborn 0.3.5-beta or later and Architectury API 9.2.14 or later. The Fabric build needs Fabric Loader 0.15.11 or later and Fabric API 0.92.3+1.20.1; the Forge build needs Forge 47. Install it on both the server and the client.

### Download and installation

Download the jar for your loader (`SignalControllerMod-fabric-1201-*.jar` or `SignalControllerMod-forge-1201-*.jar`) from [Releases](https://github.com/C-TREC/RTMR-SignalControllerMod/releases) and put it in the `mods` folder.

When RealTrainMod:Reborn opens an old 1.7.10 or 1.12.2 world, its converter keeps signal controllers as placeholders. With this mod installed they are restored, with their signal type, position lists and options, when their chunks load. Placeholder items in chests, item frames, dropped items, ender chests and player inventories are restored as well. Always back up a world before converting it.

### Configuration

The configuration file is `config/signalcontrollermod.properties`. `stepwiseRise` defaults to `false`, which keeps the original behaviour: the aspect changes to the target aspect at once. With `true`, a more restrictive aspect applies at once, a less restrictive one rises by one step per tick, and each signal is written at most once per tick.

### Notes

The following is original behaviour and has not been changed. The settings packet is applied on the server without permission or distance checks, so any player can change any controller; use the mod only on servers you trust. A controller works only while its chunk is loaded. The above checkbox in the settings screen appears only when that controller already has above enabled. The original author made this change on purpose in 1.4.0: new controllers cannot enable above, while above that is already enabled in an old world keeps working and can be turned off in the screen.

### Differences from the original

Apart from the changes Minecraft 1.20.1 and RTMR require, gameplay is unchanged. Registry names are now lower case, following the original author's 1.12.2 version (`signalcontrollermod:signalcontroller` and so on); NBT keys are unchanged. Because 1.20.1 worlds go down to y=-64, above checks whether a signal was found above the controller instead of testing y ≥ 1. The settings packet is handled on the server thread, and a position that is not a signal controller is ignored and logged instead of disconnecting the player. The position setting tool does nothing when it holds no position, and adding a position marks the chunk to be saved.

### Building

JDK 17 is required. Check out [RealTrainMod:Reborn](https://github.com/C-TREC/RealTrainMod-Reborn) at tag `v0.3.5-beta-hotfix1`, build it with `./gradlew build` and place it in a `RealTrainMod-Reborn` folder next to this project, or set `rtm_dir=<path>` in `local.properties`. Then run `./gradlew build`; the jars are written to `fabric/build/libs` and `forge/build/libs`.

### License

GPL-3.0; see [LICENSE](LICENSE). The original SignalControllerMod is copyright masa300. This project has modified the original source since November 2026 to port it to Minecraft 1.20.1 and RealTrainMod:Reborn.
