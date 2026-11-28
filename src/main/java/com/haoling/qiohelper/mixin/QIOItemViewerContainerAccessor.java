package com.haoling.qiohelper.mixin;

import java.util.List;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 検索で絞り込まれる前の、QIO の全アイテム一覧を読むためのアクセサ。 */
@Mixin(value = QIOItemViewerContainer.class, remap = false)
public interface QIOItemViewerContainerAccessor {
    @Accessor("itemList")
    List<IScrollableSlot> qiohelper$getItemList();
}
