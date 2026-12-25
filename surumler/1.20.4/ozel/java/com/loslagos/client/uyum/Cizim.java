package com.loslagos.client.uyum;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * 1.21-1.21.1: GuiGraphics.blit renk almaz ve RenderType seçilmez (1.21.2+). Burada 1.21.2+ blit imzaları
 * karşılanır: renk RenderSystem gölgelendirici rengiyle, saydamlık karıştırma açılarak verilir.
 */
public final class Cizim {
    private Cizim() {}

    /** (doku, x, y, u, v, en, boy, dokuEn, dokuBoy) */
    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, float u, float v, int w, int h, int tw, int th) {
        blit(g, id, x, y, u, v, w, h, w, h, tw, th, -1);
    }

    /** (doku, x, y, u, v, en, boy, dokuEn, dokuBoy, renk) */
    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, float u, float v, int w, int h, int tw, int th, int renk) {
        blit(g, id, x, y, u, v, w, h, w, h, tw, th, renk);
    }

    /** (doku, x, y, u, v, en, boy, bolgeEn, bolgeBoy, dokuEn, dokuBoy) */
    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, float u, float v, int w, int h, int uw, int vh, int tw, int th) {
        blit(g, id, x, y, u, v, w, h, uw, vh, tw, th, -1);
    }

    /** (doku, x, y, u, v, en, boy, bolgeEn, bolgeBoy, dokuEn, dokuBoy, renk) */
    public static void blit(GuiGraphics g, ResourceLocation id, int x, int y, float u, float v, int w, int h, int uw, int vh, int tw, int th, int renk) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(((renk >> 16) & 255) / 255f, ((renk >> 8) & 255) / 255f, (renk & 255) / 255f, ((renk >>> 24) & 255) / 255f);
        g.blit(id, x, y, w, h, u, v, uw, vh, tw, th);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }
}
