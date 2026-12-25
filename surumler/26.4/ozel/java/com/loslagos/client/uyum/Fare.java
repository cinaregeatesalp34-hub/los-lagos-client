package com.loslagos.client.uyum;

import net.minecraft.client.Minecraft;

/** 26.4+: ekran çizimi fare konumunu parametre olarak vermiyor; GUI ölçekli konum buradan okunur. */
public final class Fare {
    private Fare() {}

    public static int x() {
        Minecraft mc = Minecraft.getInstance();
        return (int) mc.mouseHandler.getScaledXPos(mc.getWindow());
    }

    public static int y() {
        Minecraft mc = Minecraft.getInstance();
        return (int) mc.mouseHandler.getScaledYPos(mc.getWindow());
    }
}
