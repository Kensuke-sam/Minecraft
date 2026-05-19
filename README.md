# MiniCraft 3D

**1日で作ったにしては凄すぎる、Minecraft 風の自作3Dボクセルゲーム (Java製)**

外部ライブラリを一切使わず、Java標準機能のみで1日（という設定）で開発された3Dボクセルエンジンです。レイキャスティングによるソフトウェアレンダリングを実装しています。

Minimal 3D voxel sandbox written in plain Java (no external libraries).

## 実行方法 (Run)

このフォルダで以下を実行してください:

```
javac Main.java
java Main
```

あるいは Java 11以上であれば:

```
java Main.java
```

## 操作方法 (Controls)

- 移動 (Move): WASD
- 視点 (Look): 矢印キー (Arrow keys)
- ジャンプ (Jump): Space
- ダッシュ (Sprint): Shift
- ブロック破壊 (Break block): 左クリック (Left click)
- ブロック設置 (Place block): 右クリック (Right click)
- ブロック選択 (Select block): 1-9キー または マウスホイール
- 飛行モード (Fly toggle): F (Space/Control で上昇/下降, Shift で加速)
- 保存 (Save): P
- 新規ワールド (New world): N
- 時間の切り替え (Time toggle): T
- 時間調整 (Time adjust): , .
- 描画距離 (View distance): [ ]
- ヘルプ表示 (Toggle help): H
- デバッグ表示 (Debug): F3
- スクリーンショット (Screenshot): F2 (NEW!)

ワールドデータは `minicraft3d.save` に保存されます。
