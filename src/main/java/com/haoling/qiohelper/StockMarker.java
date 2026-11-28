package com.haoling.qiohelper;

import com.haoling.qiohelper.mixin.QIOItemViewerContainerAccessor;
import java.util.HashSet;
import java.util.Set;
import mekanism.client.gui.qio.GuiQIOItemViewer;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;
import mekanism.common.inventory.container.QIOItemViewerContainer;
import mekanism.common.lib.inventory.HashedItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** QIO のビューアを開いているとき、手元インベントリのうち QIO に在庫があるアイテムのスロットに枠を描く。 */
public final class StockMarker {
    private StockMarker() {
    }

    private static final long REFRESH_MS = 500;
    private static QIOItemViewerContainer lastMenu;
    private static long lastBuild;
    private static Set<HashedItem> stocked = Set.of();

    @SubscribeEvent
    public static void onForeground(ContainerScreenEvent.Render.Foreground event) {
        if (!Config.SHOW_MARKER.get() || !(event.getContainerScreen() instanceof GuiQIOItemViewer<?> screen)) {
            return;
        }
        QIOItemViewerContainer menu = screen.getMenu();
        refresh(menu);
        if (stocked.isEmpty()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int color = Config.markerColor();
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        for (Slot slot : menu.slots) {
            if (!(slot.container instanceof Inventory)) {
                continue;
            }
            ItemStack stack = slot.getItem();
            if (!stack.isEmpty() && stocked.contains(HashedItem.raw(stack))) {
                g.renderOutline(slot.x, slot.y, 16, 16, color);
            }
        }
        g.pose().popPose();
    }

    /** QIO 画面で、手元インベントリのアイテムを Alt + 左クリックしたらお気に入りを切り替える。 */
    @SubscribeEvent
    public static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() == 0 && net.minecraft.client.gui.screens.Screen.hasAltDown()
              && event.getScreen() instanceof GuiQIOItemViewer<?> screen) {
            Slot slot = screen.getSlotUnderMouse();
            if (slot != null && slot.container instanceof Inventory && slot.hasItem()) {
                Favorites.toggle(slot.getItem());
                event.setCanceled(true);
            }
        }
    }

    private static void refresh(QIOItemViewerContainer menu) {
        long now = System.currentTimeMillis();
        if (menu == lastMenu && now - lastBuild < REFRESH_MS) {
            return;
        }
        lastMenu = menu;
        lastBuild = now;
        Set<HashedItem> set = new HashSet<>();
        // 検索で絞り込まれる前の全一覧を読む
        for (IScrollableSlot slot : ((QIOItemViewerContainerAccessor) menu).qiohelper$getItemList()) {
            set.add(slot.asRawHashedItem());
        }
        stocked = set;
    }
}
