package com.haoling.qiohelper;

import java.util.Comparator;
import mekanism.api.text.ILangEntry;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;

/** enum 拡張で生成される ListSortType.CREATIVE_TAB のコンストラクタ引数を供給する（mixin プラグインが呼ぶ）。 */
public final class SortHooks {
    private SortHooks() {
    }

    private record Lang(String key) implements ILangEntry {
        @Override
        public String getTranslationKey() {
            return key;
        }
    }

    public static ILangEntry name() {
        return new Lang("qiohelper.sort.creative_tab");
    }

    public static ILangEntry tooltip() {
        return new Lang("qiohelper.sort.creative_tab.desc");
    }

    public static Comparator<IScrollableSlot> comparator() {
        return Comparator.<IScrollableSlot>comparingInt(CreativeOrder::indexOf)
              .thenComparing(IScrollableSlot::getDisplayName)
              .thenComparingLong(IScrollableSlot::count);
    }
}
