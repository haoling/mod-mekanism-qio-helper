package com.haoling.qiohelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** お気に入りアイテム（レジストリ名で保存。設定ファイルの favorites）。 */
public final class Favorites {
    private Favorites() {
    }

    private static Set<String> cache;
    private static int version;

    /** お気に入りが変わるたびに増える。キャッシュ無効化用。 */
    public static int version() {
        return version;
    }

    private static Set<String> set() {
        if (cache == null) {
            cache = new HashSet<>(Config.FAVORITES.get());
        }
        return cache;
    }

    public static boolean isEmpty() {
        return set().isEmpty();
    }

    public static boolean isFavorite(Item item) {
        return set().contains(BuiltInRegistries.ITEM.getKey(item).toString());
    }

    public static void toggle(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        Set<String> s = set();
        boolean added = s.add(id);
        if (!added) {
            s.remove(id);
        }
        version++;
        Config.FAVORITES.set(new ArrayList<>(s));
        // set だけではメモリ上の値が変わるだけでファイルに書かれない
        Config.FAVORITES.save();
        var player = Minecraft.getInstance().player;
        if (player != null) {
            player.displayClientMessage(Component.translatable(added ? "qiohelper.favorite.added" : "qiohelper.favorite.removed", stack.getHoverName()), true);
        }
    }

    /** 設定ファイルが再読み込みされたときなど用。 */
    public static void invalidate() {
        cache = null;
        version++;
    }

    static List<String> snapshot() {
        return new ArrayList<>(set());
    }
}
