package com.haoling.qiohelper;

import java.util.HashMap;
import java.util.Map;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

/** アイテムの「クリエイティブタブ順」の位置。EMI があれば EMI の一覧順、無ければバニラのタブ内容を使う。 */
public final class CreativeOrder {
    private CreativeOrder() {
    }

    private static final boolean EMI = ModList.get().isLoaded("emi");

    private static Map<Item, Integer> vanilla;
    private static int vanillaTabCount = -1;

    public static int indexOf(IScrollableSlot slot) {
        ItemStack stack = slot.getInternalStack();
        if (EMI) {
            try {
                int idx = EmiIndex.indexOf(stack);
                if (idx != Integer.MAX_VALUE) {
                    return idx;
                }
            } catch (Throwable ignored) {
                // EMI の内部 API が変わっていた場合はバニラ順に落とす
            }
        }
        return vanillaIndex(stack.getItem());
    }

    private static int vanillaIndex(Item item) {
        Map<Item, Integer> map = vanilla;
        int tabs = CreativeModeTabs.allTabs().size();
        if (map == null || tabs != vanillaTabCount || map.isEmpty()) {
            map = new HashMap<>();
            int i = 0;
            for (CreativeModeTab tab : CreativeModeTabs.allTabs()) {
                if (tab.getType() != CreativeModeTab.Type.CATEGORY) {
                    continue;
                }
                for (ItemStack s : tab.getDisplayItems()) {
                    map.putIfAbsent(s.getItem(), i++);
                }
            }
            vanilla = map;
            vanillaTabCount = tabs;
        }
        Integer idx = map.get(item);
        // タブに無いアイテムはレジストリ順で最後に回す
        return idx != null ? idx : Integer.MAX_VALUE / 2 + BuiltInRegistries.ITEM.getId(item);
    }
}
