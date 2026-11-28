package com.haoling.qiohelper;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Mekanism QIO の使い勝手を良くするクライアント専用 mod（タブ順ソート、QIO 在庫マーカー）。 */
@Mod(value = QioHelperMod.MOD_ID, dist = Dist.CLIENT)
public class QioHelperMod {
    public static final String MOD_ID = "qiohelper";

    public QioHelperMod(ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC);
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(StockMarker.class);
    }
}
