package com.loslagos.client.ekran;

import com.loslagos.client.Ayarlar;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Sağ Shift menüsü: Los Lagos Client özellikleri (tema: kare köşe, altın/yeşil, düz düğmeler). */
public class AyarEkrani extends LosEkran {
    private final Screen onceki;

    public AyarEkrani(Screen onceki) {
        super(Component.literal("Los Lagos Client"));
        this.onceki = onceki;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        if (minecraft.level == null) super.renderBackground(g, mx, my, tick);
        g.fill(0, 0, width, height, 0xA0060904);
    }

    @Override
    protected void ciz(GuiGraphics g) {
        Ayarlar a = Ayarlar.al();
        int w = 640, x = 960 - w / 2;
        String[] ad = {"Blok çerçevesi", "3D skin katmanları", "Dalgalı pelerin", "Los Lagos ana menüsü", "Hareket bulanıklığı", "FPS göstergesi", "Koordinatlar"};
        String[] alt = {"Baktığın blok altın, kalın çerçeveli", "Skinin dış katmanı kabarık", "Pelerin rüzgârda dalgalanır",
            "Vanilla menü yerine Los Lagos menüsü", "Kamera dönerken akıcı görüntü", "Sol üstte küçük FPS sayacı", "FPS'in altında tek satırda X Y Z"};
        int h = 150 + ad.length * 72 + 90;
        int y = Math.round(H / 2f) - h / 2;
        yuvarlak(x, y, w, h, 24, 0xF00E1309);
        yuvarlakCerceve(x, y, w, h, 24, 2, 0x8CB08A35);
        resim("logo", x + 28, y + 26, 34);
        yazi("LOS LAGOS CLIENT", O20, x + 76, y + 43, Tema.METIN);
        yaziSag("Sağ Shift", Y14, x + w - 28, y + 43, Tema.SOLUK);
        kutu(x + 2, y + 84, w - 4, 1, 0x30FFFFFF);
        yazi("Zoom: Zoomify modu (C tuşu). Ayarları Mod menüsünde.", Y14, x + 28, y + 112, Tema.SOLUK);

        for (int i = 0; i < ad.length; i++) {
            int ry = y + 140 + i * 72;
            final int n = i;
            boolean ust = alan("satir" + i, x + 20, ry, w - 40, 62, () -> degistir(a, n));
            yuvarlak(x + 20, ry, w - 40, 62, 12, ust ? 0x30FFFFFF : 0x14FFFFFF);
            yazi(ad[i], O17, x + 40, ry + 21, Tema.METIN);
            yazi(alt[i], Y13, x + 40, ry + 44, Tema.SOLUK);
            if (i == 4) {
                String[] s = {"Kapalı", "Performans", "Kalite"};
                String d = s[a.hareketBulaniklik];
                int dw = en(d, Y15) + 28;
                panel(x + w - 40 - dw, ry + 13, dw, 36, 8, a.hareketBulaniklik > 0 ? Tema.ALTIN : 0x20FFFFFF, 0x50FFFFFF);
                yaziOrta(d, Y15, x + w - 40 - dw / 2, ry + 31, a.hareketBulaniklik > 0 ? 0xFF12170C : Tema.METIN);
            } else {
                boolean acik = switch (i) { case 0 -> a.blokCercevesi; case 1 -> a.skin3d; case 2 -> a.dalgaliPelerin; case 5 -> a.fpsGoster; case 6 -> a.koordinatGoster; default -> a.ozelMenu; };
                anahtar(x + w - 104, ry + 17, acik);
            }
        }
        int by = y + h - 72;
        boolean u1 = alan("tanitim", x + 20, by, 280, 48, () -> { a.tanitimGoruldu = false; a.kaydet(); minecraft.setScreen(new Tanitim(this)); });
        panel(x + 20, by, 280, 48, u1 ? 0x30FFFFFF : 0x10FFFFFF, 0x66FFFFFF);
        yaziOrta("Tanıtımı tekrar göster", Y15, x + 160, by + 24, Tema.METIN);
        boolean u2 = alan("bitti", x + w - 220, by, 200, 48, this::onClose);
        yuvarlak(x + w - 220, by, 200, 48, 8, u2 ? Tema.ALTIN2 : Tema.ALTIN);
        yaziOrta("Bitti", O17, x + w - 120, by + 24, 0xFF12170C);
    }

    /** Kare aç/kapa anahtarı. */
    private void anahtar(int x, int y, boolean acik) {
        yuvarlak(x, y, 64, 28, 14, acik ? Tema.ALTIN : 0x40FFFFFF);
        daire(acik ? x + 50 : x + 14, y + 14, 10, acik ? 0xFF12170C : 0xFFCFCFC4);
    }

    private void degistir(Ayarlar a, int i) {
        switch (i) {
            case 0 -> a.blokCercevesi = !a.blokCercevesi;
            case 1 -> a.skin3d = !a.skin3d;
            case 2 -> a.dalgaliPelerin = !a.dalgaliPelerin;
            case 3 -> a.ozelMenu = !a.ozelMenu;
            case 5 -> a.fpsGoster = !a.fpsGoster;
            case 6 -> a.koordinatGoster = !a.koordinatGoster;
            case 4 -> a.hareketBulaniklik = (a.hareketBulaniklik + 1) % 3;
        }
        a.kaydet();
    }

    @Override
    public void onClose() {
        Ayarlar.al().kaydet();
        minecraft.setScreen(onceki);
    }
}
