package com.haoling.qiohelper;

import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.registry.EmiStackList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** EMI の一覧順を引く。EMI が無い環境ではこのクラスは読み込まれない。 */
final class EmiIndex {
    private EmiIndex() {
    }

    private static List<?> lastIndex;
    private static final Map<Item, Integer> ITEM_CACHE = new IdentityHashMap<>();

    static int indexOf(ItemStack stack) {
        List<?> current = EmiStackList.stacks;
        if (current != lastIndex) {
            lastIndex = current;
            ITEM_CACHE.clear();
        }
        // まず NBT/コンポーネントまで含めて探し、無ければアイテム単位で探す
        int idx = EmiStackList.getIndex(EmiStack.of(stack));
        if (idx != Integer.MAX_VALUE) {
            return idx;
        }
        return ITEM_CACHE.computeIfAbsent(stack.getItem(), item -> EmiStackList.getIndex(EmiStack.of(item)));
    }
}
