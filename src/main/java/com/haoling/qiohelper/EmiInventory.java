package com.haoling.qiohelper;

import com.haoling.qiohelper.mixin.QIOItemViewerContainerAccessor;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import dev.emi.emi.api.stack.EmiStack;
import java.util.ArrayList;
import java.util.List;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;

/** QIO 画面で EMI のレシピツリーが使う「手持ち」を作る。Mekanism の EMI 連携は空の手持ちを返すため、ここで補う。 */
public final class EmiInventory {
    private EmiInventory() {
    }

    public static EmiPlayerInventory build(AbstractContainerScreen<?> screen) {
        List<EmiStack> stacks = new ArrayList<>();
        var player = Minecraft.getInstance().player;
        if (player != null) {
            for (ItemStack stack : player.getInventory().items) {
                if (!stack.isEmpty()) {
                    stacks.add(EmiStack.of(stack));
                }
            }
        }
        if (Config.EMI_COUNT_QIO.get() && screen.getMenu() instanceof QIOItemViewerContainer menu) {
            for (IScrollableSlot slot : ((QIOItemViewerContainerAccessor) menu).qiohelper$getItemList()) {
                ItemStack stack = slot.getInternalStack();
                if (!stack.isEmpty() && slot.count() > 0) {
                    stacks.add(EmiStack.of(stack, slot.count()));
                }
            }
        }
        // カーソルで持っている分は EmiPlayerInventory 側が足してくれる
        return new EmiPlayerInventory(stacks);
    }
}
