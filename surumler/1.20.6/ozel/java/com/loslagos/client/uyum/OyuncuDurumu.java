package com.loslagos.client.uyum;

import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.Entity;

/**
 * 1.21-1.21.1: oyunda "render durumu" (1.21.2+) yok. Ortak kodun ihtiyaç duyduğu alanlar burada tutulur;
 * önizlemede elle doldurulur, oyunda varlıktan üretilir.
 */
public class OyuncuDurumu {
    public int id;
    public float ageInTicks;
    public boolean isInvisible;
    public PlayerSkin skin;
    public boolean showCape;
    public float capeFlap, capeLean, capeLean2;
    public float bodyRot, yRot, xRot;

    public static OyuncuDurumu varliktan(Entity e, float yas) {
        OyuncuDurumu s = new OyuncuDurumu();
        s.id = e.getId();
        s.ageInTicks = yas;
        s.isInvisible = e.isInvisible();
        return s;
    }
}
