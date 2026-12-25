package com.loslagos.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

/**
 * Sol üst göstergeler (Sağ Shift ayarlarından açılır): FPS ve altında koordinatlar.
 * Minecraft yazı tipinde, küçük, gölgeli; F3 açıkken ya da arayüz gizliyken çizilmez.
 */
public final class Gosterge {
    private Gosterge() {}

    public static void kur() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("loslagos", "gosterge"), (g, t) -> ciz(g));
    }

    /** Göstergenin ölçeği: Minecraft yazısının %70'i (küçük ve sade). */
    private static final float OLCEK = 0.7f;

    private static void ciz(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        Ayarlar a = Ayarlar.al();
        if ((!a.fpsGoster && !a.koordinatGoster) || mc.options.hideGui || mc.player == null || mc.getDebugOverlay().showDebugScreen()) return;
        g.pose().pushMatrix();
        g.pose().translate(3, 3);
        g.pose().scale(OLCEK, OLCEK);
        int y = 0, satir = mc.font.lineHeight + 2;
        if (a.fpsGoster) {
            int fps = mc.getFps();
            int renk = fps >= 60 ? 0xFF7CE38B : fps >= 30 ? 0xFFF3D27A : 0xFFFF7A6B;
            String s = fps + " FPS";
            g.fill(-2, y - 2, mc.font.width(s) + 2, y + mc.font.lineHeight, 0x48000000);
            g.drawString(mc.font, s, 0, y, renk, true);
            y += satir;
        }
        if (a.koordinatGoster) {
            var p = mc.player;
            String s = String.format(java.util.Locale.ROOT, "XYZ: %d  %d  %d", p.getBlockX(), p.getBlockY(), p.getBlockZ());
            g.fill(-2, y - 2, mc.font.width(s) + 2, y + mc.font.lineHeight, 0x48000000);
            g.drawString(mc.font, s, 0, y, 0xFFECEAD9, true);
        }
        g.pose().popMatrix();
    }
}
