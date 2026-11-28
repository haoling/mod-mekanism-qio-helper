package com.haoling.qiohelper.mixin;

import com.haoling.qiohelper.EmiInventory;
import dev.emi.emi.api.recipe.EmiPlayerInventory;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * QIO ダッシュボードを開いているとき、Mekanism の EMI 連携は「手持ちが空」の EMI 用インベントリを返すため、
 * レシピツリーのクラフトモードが手持ちを数えない。手持ちのインベントリ（と任意で QIO の在庫）を数えるよう差し替える。
 */
@Pseudo
@Mixin(targets = "mekanism.client.recipe_viewer.emi.transfer.EmiQIOCraftingTransferHandler", remap = false)
public abstract class EmiQioInventoryMixin {
    @Inject(method = "getInventory", at = @At("RETURN"), cancellable = true, require = 0)
    private void qiohelper$inventory(AbstractContainerScreen<?> screen, CallbackInfoReturnable<EmiPlayerInventory> cir) {
        cir.setReturnValue(EmiInventory.build(screen));
    }
}
