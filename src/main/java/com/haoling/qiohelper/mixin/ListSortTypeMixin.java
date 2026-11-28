package com.haoling.qiohelper.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * ListSortType に CREATIVE_TAB を足すための目印。実際の enum 定数の追加は {@link QioSortMixinPlugin#postApply} が ASM で行う
 * （mixin 自体には enum 定数を足す機能が無いため）。
 */
@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.QIOItemViewerContainer$ListSortType", remap = false)
public abstract class ListSortTypeMixin {
}
