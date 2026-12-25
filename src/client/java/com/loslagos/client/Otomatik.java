package com.loslagos.client;

import com.loslagos.client.ekran.AnaMenu;
import com.loslagos.client.ekran.AyarEkrani;
import com.loslagos.client.ekran.Gardirop;
import com.loslagos.client.ekran.Tanitim;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import org.lwjgl.glfw.GLFW;

/**
 * Geliştirici aracı: LOSLAGOS_FOTO ortam değişkeni verilirse (ör. "ana,tanitim:2,gardirop")
 * ekranları sırayla açar, 1920x1080 ekran görüntüsü alır (screenshots/foto-*.png) ve oyunu kapatır.
 * Normal kullanımda hiçbir şey yapmaz.
 */
public final class Otomatik {
    private static String[] adimlar;
    private static int sira = -1, bekle, bitis = -1;
    private static boolean sahne;
    private static int arka = -1;
    private static boolean olcum;

    private Otomatik() {}

    public static void kur() {
        String e = System.getenv("LOSLAGOS_FOTO");
        if (e == null || e.isBlank()) return;
        adimlar = e.split(",");
        ClientTickEvents.END_CLIENT_TICK.register(Otomatik::tik);
    }

    private static void tik(Minecraft mc) {
        if (mc.getOverlay() != null) return;
        if (bitis >= 0) {
            if (--bitis == 0) mc.stop();
            return;
        }
        if (arka >= 0) { arkaPlanCek(mc); return; }
        if (olcum) { if (Olcum.tik(mc)) { olcum = false; bitis = 40; } return; }
        if (sahne) {
            if (SahneKurucu.tik(mc)) { sahne = false; mc.stop(); }
            return;
        }
        if (sira < 0) {
            if (!(mc.screen instanceof AnaMenu) && !(mc.screen instanceof Tanitim)) return;
            GLFW.glfwSetWindowSize(mc.getWindow().handle(), 1920, 1080);
            if (adimlar[0].trim().equals("kozmetik")) {
                sahne = true;
                Ayarlar.al().tanitimGoruldu = true;
                SahneKurucu.oyunTesti(mc);
                return;
            }
            if (adimlar[0].trim().equals("olcum")) {
                Ayarlar.al().tanitimGoruldu = true;
                olcum = true;
                Olcum.basla(mc);
                return;
            }
            if (adimlar[0].trim().equals("arkaplan")) {
                Ayarlar.al().tanitimGoruldu = true;
                MenuDunyasi.cekim = true;
                if (!mc.getWindow().isFullscreen()) mc.getWindow().toggleFullScreen();
                MenuDunyasi.ac(mc);
                arka = 0;
                return;
            }
            if (adimlar[0].trim().equals("sahne")) {
                sahne = true;
                Ayarlar.al().tanitimGoruldu = true;
                SahneKurucu.basla(mc);
                return;
            }
            if (!mc.getWindow().isFullscreen()) mc.getWindow().toggleFullScreen();
            sira = 0;
            bekle = 80;
            ac(mc);
            return;
        }
        if (--bekle > 0) return;
        LosLagosClient.LOG.info("[FPS] {} = {}", adimlar[sira], mc.getFps());
        Screenshot.grab(mc.gameDirectory, "foto-" + adimlar[sira].replace(':', '-') + ".png", mc.getMainRenderTarget(), 1, m -> {});
        sira++;
        if (sira >= adimlar.length) {
            bitis = 60;
        } else {
            ac(mc);
            bekle = 50;
        }
    }

    /** Menü arka planı: sahne hazır olunca (shader + chunk'lar) önce oyuncusuz, sonra oyunculu iki resim çeker. */
    private static void arkaPlanCek(Minecraft mc) {
        if (!MenuDunyasi.hazir()) return;
        arka++;
        if (arka == 500) MenuDunyasi.oyuncuGizli = true;
        if (arka == 600) Screenshot.grab(mc.gameDirectory, "arka-bos.png", mc.getMainRenderTarget(), 1, m -> {});
        if (arka == 610) MenuDunyasi.oyuncuGizli = false;
        if (arka == 700) Screenshot.grab(mc.gameDirectory, "arka-oyuncu.png", mc.getMainRenderTarget(), 1, m -> {});
        if (arka == 760) mc.stop();
    }

    private static void ac(Minecraft mc) {
        String a = adimlar[sira].trim();
        Ayarlar.al().tanitimGoruldu = true;
        if (a.startsWith("tanitim")) {
            int n = a.contains(":") ? Integer.parseInt(a.substring(a.indexOf(':') + 1)) : 0;
            mc.setScreen(new Tanitim(new AnaMenu()).sayfa(n));
        } else if (a.startsWith("gardirop")) {
            mc.setScreen(new Gardirop(new AnaMenu()));
        } else if (a.startsWith("sosyal")) {
            mc.setScreen(new com.loslagos.client.ekran.SosyalEkrani(new AnaMenu()));
        } else if (a.startsWith("karakter")) {
            AnaMenu m = new AnaMenu(); m.yalnizKarakter = true; mc.setScreen(m);
        } else if (a.startsWith("ayar")) {
            mc.setScreen(new AyarEkrani(new AnaMenu()));
        } else {
            mc.setScreen(new AnaMenu());
        }
    }
}
