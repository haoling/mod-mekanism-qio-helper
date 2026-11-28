# QIO Helper

Mekanism の QIO ダッシュボードを使いやすくする、クライアント専用の NeoForge 1.21.1 mod。

- **タブ順ソート**: QIO アイテムビューアのソート種別に「タブ順」を追加します。EMI があれば EMI のアイテム一覧と同じ並び、無ければバニラのクリエイティブタブ順です。
- **QIO 在庫マーカー**: QIO ダッシュボードを開いたとき、手元インベントリのうち QIO に在庫があるアイテムのスロットに色枠を付けます（検索で絞り込んでも消えません）。設定画面（Esc → Mod → QIO Helper）でオン/オフと色を変えられます。

要 Mekanism 10.7 以降。EMI は任意。サーバーには入れません（クライアント専用）。

## 仕組み
ソート種別は Mekanism 側の固定 enum（`QIOItemViewerContainer.ListSortType`）なので、mixin 設定プラグイン（`QioSortMixinPlugin`）が ASM で enum 定数 `CREATIVE_TAB` を後付けします。Mekanism の内部構造が変わると適用に失敗するため、Mekanism 更新時は要確認です。

## ビルド
`./gradlew build` → `build/libs/qiohelper-*.jar`。タグ `v*` を push すると Release に jar が付きます。
