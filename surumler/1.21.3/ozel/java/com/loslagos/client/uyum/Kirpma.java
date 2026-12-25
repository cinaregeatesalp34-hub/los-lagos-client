package com.loslagos.client.uyum;

import net.minecraft.client.gui.GuiGraphics;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 1.21.2-1.21.3: GuiGraphics.enableScissor koordinatları o anki dönüşümle (bizim ekran ölçeğimizle) çarpmaz;
 * 1.21.4+ çarpar. Burada köşeler elle dönüştürülür ki kırpma alanı yeni sürümlerdekiyle aynı olsun.
 */
public final class Kirpma {
    private Kirpma() {}

    public static void ac(GuiGraphics g, int x0, int y0, int x1, int y1) {
        Matrix4f m = g.pose().last().pose();
        Vector3f a = m.transformPosition(new Vector3f(x0, y0, 0));
        Vector3f b = m.transformPosition(new Vector3f(x1, y1, 0));
        int sol = (int) Math.floor(Math.min(a.x, b.x)), ust = (int) Math.floor(Math.min(a.y, b.y));
        int sag = (int) Math.ceil(Math.max(a.x, b.x)), alt = (int) Math.ceil(Math.max(a.y, b.y));
        g.enableScissor(sol, ust, sag, alt);
    }
}
