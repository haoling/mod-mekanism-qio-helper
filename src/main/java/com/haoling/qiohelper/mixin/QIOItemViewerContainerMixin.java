package com.haoling.qiohelper.mixin;

import com.haoling.qiohelper.FavoriteList;
import com.haoling.qiohelper.Favorites;
import java.util.List;
import java.util.function.Supplier;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** QIO 一覧の先頭にお気に入りを足す、Alt + 左クリックでお気に入りを切り替える。 */
@Mixin(value = QIOItemViewerContainer.class, remap = false)
public abstract class QIOItemViewerContainerMixin {
    @Inject(method = "getQIOItemList", at = @At("RETURN"), cancellable = true, require = 1)
    private void qiohelper$withFavorites(CallbackInfoReturnable<List<IScrollableSlot>> cir) {
        // 専用サーバーでは呼ばれないが、念のためクライアントの画面があるときだけ加工する
        if (net.minecraft.client.Minecraft.getInstance() != null) {
            cir.setReturnValue(FavoriteList.decorate(cir.getReturnValue()));
        }
    }

    @Inject(method = "onClick", at = @At("HEAD"), cancellable = true, require = 1)
    private void qiohelper$altClick(Supplier<IScrollableSlot> slotProvider, int button, boolean hasShiftDown, ItemStack heldItem, CallbackInfo ci) {
        if (button == 0 && Screen.hasAltDown()) {
            IScrollableSlot slot = slotProvider.get();
            if (slot != null) {
                Favorites.toggle(slot.getInternalStack());
            }
            ci.cancel();
        }
    }
}
