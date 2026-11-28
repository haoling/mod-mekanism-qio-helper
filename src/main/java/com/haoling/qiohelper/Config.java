package com.haoling.qiohelper;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private Config() {
    }

    public static final ModConfigSpec.BooleanValue SHOW_MARKER;
    public static final ModConfigSpec.ConfigValue<String> MARKER_COLOR;
    public static final ModConfigSpec.BooleanValue EMI_COUNT_QIO;
    public static final ModConfigSpec.ConfigValue<String> FAVORITE_COLOR;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FAVORITES;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SHOW_MARKER = b.comment("QIO を開いたとき、手元インベントリの QIO にあるアイテムに枠を付ける")
              .translation("qiohelper.configuration.showMarker").define("showMarker", true);
        MARKER_COLOR = b.comment("枠の色 (AARRGGBB の 16 進、例: FF55FF55)")
              .translation("qiohelper.configuration.markerColor").define("markerColor", "FF55FF55");
        EMI_COUNT_QIO = b.comment("QIO を開いているとき、EMI のレシピツリーの「手持ち」に QIO の在庫も含める（false なら手持ちのインベントリだけ）")
              .translation("qiohelper.configuration.emiCountQio").define("emiCountQio", false);
        FAVORITE_COLOR = b.comment("先頭のお気に入りの枠に重ねる色 (AARRGGBB の 16 進。薄くしたいときはアルファを小さく。例: 40FFD54F)")
              .translation("qiohelper.configuration.favoriteColor").define("favoriteColor", "40FFD54F");
        FAVORITES = b.comment("お気に入りアイテムのレジストリ名（QIO 画面で Alt + 左クリックで追加/解除。手で編集してもよい）")
              .defineListAllowEmpty("favorites", List::of, () -> "minecraft:stone", o -> o instanceof String);
        SPEC = b.build();
    }

    public static int favoriteColor() {
        try {
            return (int) Long.parseLong(FAVORITE_COLOR.get().replace("#", ""), 16);
        } catch (NumberFormatException e) {
            return 0x40FFD54F;
        }
    }

    public static int markerColor() {
        try {
            return (int) Long.parseLong(MARKER_COLOR.get().replace("#", ""), 16);
        } catch (NumberFormatException e) {
            return 0xFF55FF55;
        }
    }
}
