package com.loslagos.client.uyum;

import com.loslagos.client.kozmetik.Onizleme;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

import java.util.function.Supplier;

/** 1.20.1'de hazır karakter bileşeni yok; tanıtım ekranındaki döndürülebilir karakteri kendi Onizleme çizicimizle gösterir. */
public class PlayerSkinWidget extends AbstractWidget {
    /** Gardırop (-3, -300...) ve ana menü (-2) önizlemeleriyle çakışmayan kimlik. */
    private static final int KIMLIK = -4;

    private final Supplier<PlayerSkin> skin;
    private float donus = -30f, egim = -5f;

    /** modeller kullanılmaz; ortak kodun çağrısı her sürümde aynı kalsın diye durur. */
    public PlayerSkinWidget(int genislik, int yukseklik, EntityModelSet modeller, Supplier<PlayerSkin> skin) {
        super(0, 0, genislik, yukseklik, Component.empty());
        this.skin = skin;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int fareX, int fareY, float tik) {
        float zaman = (System.currentTimeMillis() % 1000000L) / 50f;
        Onizleme.ciz(g, getX(), getY(), getX() + width, getY() + height, height / 2f, donus, egim, KIMLIK, skin.get(), zaman);
    }

    @Override
    protected void onDrag(double x, double y, double dx, double dy) {
        donus = (donus - (float) dx * 2f) % 360f;
        egim = Math.max(-45f, Math.min(45f, egim - (float) dy * 2f));
    }

    @Override
    public void playDownSound(SoundManager sesler) {}

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent olay) { return null; } // Tab ile seçilmez

    @Override
    protected void updateWidgetNarration(NarrationElementOutput cikti) {}
}
