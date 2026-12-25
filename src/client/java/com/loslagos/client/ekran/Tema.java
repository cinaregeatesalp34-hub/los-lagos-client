package com.loslagos.client.ekran;

import net.minecraft.client.gui.GuiGraphics;

/** Los Lagos renkleri (launcher ile aynı: altın + koyu zeytin yeşili) ve çizim yardımcıları. */
public final class Tema {
    public static final int ZEMIN = 0xE0090E07;
    public static final int YUZEY = 0xD8111A0D;
    public static final int YUZEY2 = 0xE0182514;
    public static final int CIZGI = 0xFF2A3D1E;
    public static final int METIN = 0xFFECEAD9;
    public static final int SOLUK = 0xFF9AA284;
    public static final int ALTIN = 0xFFD8A93C;
    public static final int ALTIN2 = 0xFFF3D27A;
    public static final int YESIL = 0xFF3E5F20;

    private Tema() {}

    /** Kenarlıklı panel */
    public static void panel(GuiGraphics g, int x, int y, int w, int h, int zemin) {
        g.fill(x, y, x + w, y + h, zemin);
        g.fill(x, y, x + w, y + 1, CIZGI);
        g.fill(x, y + h - 1, x + w, y + h, CIZGI);
        g.fill(x, y, x + 1, y + h, CIZGI);
        g.fill(x + w - 1, y, x + w, y + h, CIZGI);
    }
}
