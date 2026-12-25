package com.loslagos.client.uyum;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.20.4 ve öncesi: menü bulanıklığı (1.20.5'te geldi) yok. Arka plan resmi sabit olduğu için önceden
 * bulanıklaştırılmış kopyası (menu_arka_bulanik.png) aynı yere çizilir; görünüm 1.20.5+ ile aynı olur.
 */
public final class Bulanik {
    private Bulanik() {}

    private static final ResourceLocation DOKU = new ResourceLocation("loslagos", "textures/gui/menu_arka_bulanik.png");

    public static void ciz(GuiGraphics g, int width, int height) {
        float oran = Math.max(width / 1920f, height / 1080f);
        int w = Math.round(1920 * oran), h = Math.round(1080 * oran);
        int x = (width - w) / 2, y = (height - h) / 2;
        Cizim.blit(g, DOKU, x, y, 0f, 0f, w, h, 1920, 1080, 1920, 1080);
    }
}
