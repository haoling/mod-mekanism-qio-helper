package com.haoling.qiohelper;

import java.util.List;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class Config {
    private Config() {
    }

    public static final ModConfigSpec.BooleanValue SHOW_MARKER;
    public static final ModConfigSpec.ConfigValue<String> MARKER_COLOR;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FAVORITES;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SHOW_MARKER = b.comment("QIO を開いたとき、手元インベントリの QIO にあるアイテムに枠を付ける")
              .translation("qiohelper.configuration.showMarker").define("showMarker", true);
        MARKER_COLOR = b.comment("枠の色 (AARRGGBB の 16 進、例: FF55FF55)")
              .translation("qiohelper.configuration.markerColor").define("markerColor", "FF55FF55");
        FAVORITES = b.comment("お気に入りアイテムのレジストリ名（QIO 画面で Alt + 左クリックで追加/解除。手で編集してもよい）")
              .defineListAllowEmpty("favorites", List::of, () -> "minecraft:stone", o -> o instanceof String);
        SPEC = b.build();
    }

    public static int markerColor() {
        try {
            return (int) Long.parseLong(MARKER_COLOR.get().replace("#", ""), 16);
        } catch (NumberFormatException e) {
            return 0xFF55FF55;
        }
    }
}
