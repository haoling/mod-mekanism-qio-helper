package com.haoling.qiohelper;

import java.util.ArrayList;
import java.util.List;
import mekanism.common.inventory.ISlotClickHandler.IScrollableSlot;

/** QIO の一覧の先頭にお気に入りを足した表示用リストを作る（元の位置の分も残す）。 */
public final class FavoriteList {
    private FavoriteList() {
    }

    private static final long REFRESH_MS = 250;

    private static List<IScrollableSlot> lastBase;
    private static int lastSize = -1;
    private static int lastVersion = -1;
    private static long lastBuild;
    private static List<IScrollableSlot> lastResult;
    private static int lastFavCount;

    public static List<IScrollableSlot> decorate(List<IScrollableSlot> base) {
        if (base.isEmpty() || Favorites.isEmpty()) {
            return base;
        }
        long now = System.currentTimeMillis();
        if (base == lastBase && base.size() == lastSize && Favorites.version() == lastVersion && now - lastBuild < REFRESH_MS && lastResult != null) {
            return lastResult;
        }
        // 元の並び（選択中のソート順）のまま、お気に入りだけを先頭に集める
        List<IScrollableSlot> favs = new ArrayList<>();
        for (IScrollableSlot slot : base) {
            if (Favorites.isFavorite(slot.getInternalStack().getItem())) {
                favs.add(slot);
            }
        }
        lastFavCount = favs.size();
        if (favs.isEmpty()) {
            lastResult = base;
        } else {
            List<IScrollableSlot> all = new ArrayList<>(favs.size() + base.size());
            all.addAll(favs);
            all.addAll(base);
            lastResult = all;
        }
        lastBase = base;
        lastSize = base.size();
        lastVersion = Favorites.version();
        lastBuild = now;
        return lastResult;
    }

    /** この一覧の先頭に並んでいるお気に入りの数（お気に入りを足していない一覧なら 0）。 */
    public static int favoriteCount(List<IScrollableSlot> list) {
        return list == lastResult && list != lastBase ? lastFavCount : 0;
    }
}
