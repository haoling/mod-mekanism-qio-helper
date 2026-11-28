package com.haoling.qiohelper.mixin;

import com.haoling.qiohelper.Config;
import com.haoling.qiohelper.FavoriteList;
import java.util.List;
import java.util.function.Supplier;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.scroll.GuiScrollBar;
import mekanism.client.gui.element.scroll.GuiSlotScroll;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 先頭に並べたお気に入りのスロットにだけ、薄く色を重ねる（元の位置の分は付けない）。 */
@Mixin(value = GuiSlotScroll.class, remap = false)
public abstract class GuiSlotScrollMixin {
    @Shadow
    @Final
    private int xSlots;
    @Shadow
    @Final
    private int ySlots;
    @Shadow
    @Final
    private GuiScrollBar scrollBar;
    @Shadow
    @Final
    private Supplier<List<IScrollableSlot>> slotList;

    @Inject(method = "drawBackground", at = @At("TAIL"), require = 1)
    private void qiohelper$tintFavorites(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
        int favs = FavoriteList.favoriteCount(slotList.get());
        if (favs <= 0) {
            return;
        }
        GuiElement self = (GuiElement) (Object) this;
        int color = Config.favoriteColor();
        int start = scrollBar.getCurrentSelection() * xSlots;
        int max = xSlots * ySlots;
        for (int i = 0; i < max; i++) {
            int slot = start + i;
            if (slot >= favs) {
                break;
            }
            int x = self.getRelativeX() + 18 * (i % xSlots) + 1;
            int y = self.getRelativeY() + 18 * (i / xSlots) + 1;
            guiGraphics.fill(RenderType.guiOverlay(), x, y, x + 16, y + 16, color);
        }
    }
}
