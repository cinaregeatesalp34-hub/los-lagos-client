package com.loslagos.client.uyum;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;

/** 1.20.2+ WorldOpenFlows.checkForBackupAndLoad(id, iptal) karşılığı (1.20.1: loadLevel(ekran, id)). */
public final class Dunya {
    private Dunya() {}

    public static void ac(WorldOpenFlows f, String id, Runnable iptal) {
        f.loadLevel(Minecraft.getInstance().screen, id);
    }
}
