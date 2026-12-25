package com.loslagos.client.ekran;

import com.loslagos.client.Ayarlar;
import com.loslagos.client.Skin;
import com.loslagos.client.kozmetik.Kozmetik;
import com.loslagos.client.kozmetik.Pelerin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * İlk giriş kurulumu — OneClient kurulum sihirbazının birebir düzeni (Los Lagos renkleriyle):
 * solda büyük cam panel, sağda oyuncunun 3D karakteri, altta Geri / Kurulumu atla / noktalar / İleri.
 */
public class Tanitim extends LosEkran {
    private static final int SAYFA_SAYISI = 7;
    private static final String[] ISIK = {"Kapalı", "Hızlı", "Akıcı", "Gerçek zamanlı"};
    private static final String[] ONAYAR = {"Özel", "Los Lagos", "Vanilla", "Neon"};
    private static final int[] RENKLER = {0xFF000000, 0xFFFFFFFF, 0xFFE05A5A, 0xFFF0A030, 0xFFF0DC50, 0xFF4CC864, 0xFF5AC8F0, 0xFFA07AE6, 0xFFD8A93C};
    private final Screen sonra;
    private int sayfa = 0;
    private int onayar = 1;

    public Tanitim(Screen sonra) {
        super(Component.literal("Los Lagos Client"));
        this.sonra = sonra;
    }

    /** Belirli sayfadan başlat (geliştirici aracı için). */
    public Tanitim sayfa(int n) {
        sayfa = Math.max(0, Math.min(SAYFA_SAYISI - 1, n));
        return this;
    }

    @Override
    protected void init() {
        super.init();
        // Sağda büyük 3D karakter (OneClient'taki gibi)
        PlayerSkinWidget k = new PlayerSkinWidget(gx(330), gx(560), minecraft.getEntityModels(), Skin.tedarik());
        k.setPosition(gx(1350), gx(H / 2f - 250));
        addRenderableWidget(k);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        arkaPlan(g);
        g.nextStratum(); // bulanıklık önceki katmana (arka plan resmine) uygulanır
        renderBlurredBackground(g);
        g.fill(0, 0, width, height, 0x30000000);
    }

    private int ust() { return Math.round(H / 2f) - 448; }

    @Override
    protected void ciz(GuiGraphics g) {
        if (sayfa == 0) { hosGeldin(); return; }
        int y0 = ust();
        int x0 = 40, w = 1195, h = 896;
        yuvarlak(x0, y0, w, h, 28, CAM);
        yuvarlakCerceve(x0, y0, w, h, 28, 2, CAM_KENAR);
        int dy = y0 - 92; // referans görüntüdeki panel y=92
        String ustYazi = sayfa == SAYFA_SAYISI - 1 ? "Son bir seçim:" : "Devam ediyoruz:";
        String[] baslik = {"", "Modlar", "Modlar", "Zoom", "Blok Çerçevesi", "Sağ Shift Tuşu", "Hareket Bulanıklığı"};
        yaziOrta(ustYazi, Y20, 637, dy + 154, 0xFFE4E4DC);
        yaziOrta(baslik[sayfa], Y44, 637, dy + 213, Tema.METIN);

        switch (sayfa) {
            case 1 -> modlar(dy);
            case 2 -> dinamikIsik(dy);
            case 3 -> zoom(dy);
            case 4 -> blokCercevesi(dy);
            case 5 -> sagShift(dy);
            default -> bulaniklik(dy);
        }

        // alt çubuk
        int by = dy + 914;
        dugme("geri", 73, by, 135, 43, "geri20", "Geri", O17, () -> sayfa--);
        if (sayfa < SAYFA_SAYISI - 1) {
            boolean u = alan("atla", 222, by, 150, 43, this::bitir);
            yazi("Kurulumu atla", O17, 229, by + 22, u ? Tema.ALTIN2 : Tema.METIN);
            noktalar(620, by + 22, SAYFA_SAYISI, sayfa);
            dugmeAltin("ileri", 1065, by, 135, 43, "ileri20", "İleri", O17, () -> sayfa++);
        } else {
            noktalar(620, by + 22, SAYFA_SAYISI, sayfa);
            yaziSag("Devam etmek için bir mod seç", Y16, 1047, by + 22, 0xFF9A9F8C);
            dugmeAltin("ileri", 1065, by, 135, 43, "ileri20", "Bitir", O17, this::bitir);
        }
    }

    // ------------------------------------------------------------ 0: hoş geldin
    private void hosGeldin() {
        Ayarlar a = Ayarlar.al();
        int dy = Math.round(H / 2f) - 540;
        int x0 = 217, y0 = dy + 305, w = 841, h = 470;
        yuvarlak(x0, y0, w, h, 28, CAM);
        yuvarlakCerceve(x0, y0, w, h, 28, 2, CAM_KENAR);
        yaziOrta("Hoş geldin", Y20, 637, dy + 357, 0xFFE4E4DC);
        // logo + LOS LAGOS (aralıklı harfler)
        String ad = "LOS LAGOS";
        int tw = 0;
        for (char c : ad.toCharArray()) tw += en(String.valueOf(c), B40) + 5;
        int lx = 637 - (tw + 54) / 2;
        resim("logo", lx, dy + 386, 34);
        int x = lx + 58;
        for (char c : ad.toCharArray()) {
            String s = String.valueOf(c);
            yazi(s, B40, x, dy + 404, Tema.METIN);
            x += en(s, B40) + 5;
        }
        yaziOrta("Metin okuyucuyu açmak veya Erişilebilirlik Ayarlarını ziyaret etmek ister misiniz?", Y16, 637, dy + 470, 0xFFB9BCAD);

        boolean okuyucu = minecraft.options.narrator().get() != net.minecraft.client.NarratorStatus.OFF;
        dugme("okuyucu", 250, dy + 516, 381, 43, "kulaklik20", "Metin Okuyucu: " + (okuyucu ? "AÇIK" : "KAPALI"), O17, () -> {
            var n = minecraft.options.narrator();
            n.set(n.get() == net.minecraft.client.NarratorStatus.OFF ? net.minecraft.client.NarratorStatus.ALL : net.minecraft.client.NarratorStatus.OFF);
            minecraft.options.save();
        });
        dugme("erisim", 643, dy + 516, 381, 43, "disli20", "Erişilebilirlik Ayarları...", O17,
                () -> minecraft.setScreen(new AccessibilityOptionsScreen(this, minecraft.options)));
        dugme("dil", 250, dy + 571, 381, 43, "dunya20", "Dil...", O17,
                () -> minecraft.setScreen(new LanguageSelectScreen(this, minecraft.options, minecraft.getLanguageManager())));
        String hareket = "Azaltılmış hareket: " + (a.azaltilmisHareket ? "AÇIK" : "KAPALI");
        boolean u = alan("hareket", 643, dy + 571, 381, 43, () -> { a.azaltilmisHareket = !a.azaltilmisHareket; a.kaydet(); });
        panel(643, dy + 571, 381, 43, 8, a.azaltilmisHareket ? 0x50D8A93C : (u ? 0x2AFFFFFF : 0x30D8A93C), Tema.ALTIN);
        int hw = 32 + en(hareket, O17);
        ikon("duraklat20", 833 - hw / 2, dy + 582, 20, Tema.METIN);
        yazi(hareket, O17, 833 - hw / 2 + 32, dy + 593, Tema.METIN);

        boolean lu = alan("standart", 500, dy + 664, 275, 26, () -> { a.ozelMenu = false; bitir(); });
        yaziOrta("Minecraft'ın standart açılışını kullan", Y15, 637, dy + 677, lu ? Tema.ALTIN2 : Tema.ALTIN);

        dugme("atla", 250, dy + 702, 135, 43, "kapat20", "Atla", O17, this::bitir);
        noktalar(623, dy + 722, SAYFA_SAYISI, 0);
        dugmeAltin("devam", 888, dy + 702, 136, 43, "ileri20", "Devam", O17, () -> sayfa++);
    }

    // ------------------------------------------------------------ ortak kart
    private void kartBasligi(int x, int y, String ikon, String baslik) {
        ikon(ikon, x, y - 13, 26, Tema.METIN);
        yazi(baslik, O22, x + 44, y, Tema.METIN);
    }

    private void fpsRozeti(int sagX, int y, String fps) {
        int w = en(fps, Y15) + 20;
        yuvarlak(sagX - w, y, w, 30, 8, 0xB0101A0C);
        yaziOrta(fps, Y15, sagX - w / 2, y + 15, 0xFF5CCB7A);
    }

    private void paragraf(String s, FontDescription f, int x, int y, int w, int ara, int renk) {
        List<FormattedCharSequence> l = font.split(yz(s, f), w);
        for (int i = 0; i < l.size(); i++) g.drawString(font, l.get(i), x, y + i * ara - 8, renk, false);
    }

    private void gokyuzu(int x, int y, int w, int h) {
        g.fillGradient(x, y, x + w, y + h, 0xFF8FB8EE, 0xFFD3E3F7);
    }

    // ------------------------------------------------------------ 1: modlar (dalgalı pelerin + 3D skin)
    private void modlar(int dy) {
        Ayarlar a = Ayarlar.al();
        for (int i = 0; i < 2; i++) {
            int x = i == 0 ? 104 : 655, y = dy + 275;
            panel(x, y, 516, 583, 20, KART, KART_KENAR);
            kartBasligi(x + 27, y + 44, i == 0 ? "kisi26" : "resim26", i == 0 ? "Dalgalı Pelerin" : "3D Skin Katmanları");
            int px = x + 26, py = y + 77, pw = 463, ph = 203;
            gokyuzu(px, py, pw, ph);
            g.enableScissor(px, py, px + pw, py + ph);
            var skin = Skin.al();
            if (i == 0) skin = Pelerin.taki(skin, Kozmetik.KIMLIK.values().stream()
                    .filter(e -> e.kategori() == Kozmetik.Kategori.PELERIN && e.sekil() == 28).findFirst().orElseThrow());
            oyuncu(px, py, px + pw, py + ph + 30, 105, i == 0 ? 160 : 15, 0, -900 - i, skin);
            g.disableScissor();
            yuvarlakCerceve(px - 1, py - 1, pw + 2, ph + 2, 6, 2, 0x40FFFFFF);
            fpsRozeti(px + pw - 11, py + 11, "400 FPS");
            paragraf(i == 0 ? "Pelerinin sen hareket ettikçe sallanıp yerine oturur, düz bir tahta gibi durmaz."
                            : "Skininin tüm dış katmanlarını modelden kaldırır; şapka ve ceketin derinlik kazanır.",
                    Y16, px, y + 309, pw, 25, 0xFF9A9F8C);
            yazi(i == 0 ? "Dalgalanma" : "Derinlik", Y16, px, y + 539, 0xFF9A9F8C);
            if (i == 0) acikKapali("dalga", px + 139, y + 520, 324, 38, a.dalgaliPelerin, v -> { a.dalgaliPelerin = v; a.kaydet(); });
            else acikKapali("derin", px + 139, y + 520, 324, 38, a.skin3d, v -> { a.skin3d = v; a.kaydet(); });
        }
    }

    // ------------------------------------------------------------ 2: dinamik ışık
    private void tekKart(int dy, String ikon, String baslik) {
        int x = 380, y = dy + 275;
        panel(x, y, 516, 583, 20, KART, KART_KENAR);
        kartBasligi(x + 27, y + 44, ikon, baslik);
    }

    private void dinamikIsik(int dy) {
        Ayarlar a = Ayarlar.al();
        tekKart(dy, "ay26", "Dinamik Işık");
        int px = 406, py = dy + 352, pw = 463, ph = 203;
        g.fillGradient(px, py, px + pw, py + ph, 0xFF0B0D0A, 0xFF1A1C16);
        if (a.dinamikIsik > 0) {
            int cx = px + 230, cy = py + 120;
            for (int r = 8; r >= 1; r--) {
                int al = 10 + (8 - r) * 4;
                kutu(cx - r * 22, cy - r * 14, r * 44, r * 28, (al << 24) | 0xF0B050);
            }
        }
        g.pose().pushMatrix();
        g.pose().translate(px + 230 - 24, py + 120 - 24);
        g.pose().scale(3f, 3f);
        g.renderItem(new ItemStack(Items.TORCH), 0, 0);
        g.pose().popMatrix();
        yuvarlakCerceve(px - 1, py - 1, pw + 2, ph + 2, 6, 2, 0x40FFFFFF);
        fpsRozeti(px + pw - 11, py + 11, a.dinamikIsik == 0 ? "400 FPS" : a.dinamikIsik == 3 ? "340 FPS" : "385 FPS");
        paragraf("Elde tutulan meşaleler ve parlayan varlıklar çevresini aydınlatır. Kalabalık sahnelerde biraz FPS harcar.",
                Y16, px, dy + 584, pw, 25, 0xFF9A9F8C);
        yazi("Mod", Y16, px, dy + 814, 0xFF9A9F8C);
        boolean u = alan("isikmod", 545, dy + 796, 323, 36, () -> { a.dinamikIsik = (a.dinamikIsik + 1) % 4; a.kaydet(); });
        panel(545, dy + 796, 323, 36, 8, u ? 0x2AFFFFFF : 0x14FFFFFF, 0x50FFFFFF);
        yazi(ISIK[a.dinamikIsik], Y16, 561, dy + 814, Tema.METIN);
        ikon("asagi14", 837, dy + 807, 14, Tema.METIN);
    }

    // ------------------------------------------------------------ 3: zoom
    private void zoom(int dy) {
        tekKart(dy, "buyutec26", "Zoomify");
        int px = 406, py = dy + 352, pw = 463, ph = 203;
        g.enableScissor(px, py, px + pw, py + ph);
        manzara(px, py, pw, ph, zoomOrani(), 0, 0xFFFFFFFF);
        g.disableScissor();
        yuvarlakCerceve(px - 1, py - 1, pw + 2, ph + 2, 6, 2, 0x40FFFFFF);
        fpsRozeti(px + pw - 11, py + 11, "400 FPS");
        paragraf("C tuşuna basılı tutunca yumuşakça yakınlaşır. Basılıyken fare tekerleğiyle yakınlığı ayarlarsın; bırakınca yumuşakça geri döner.",
                Y16, px, dy + 584, pw, 25, 0xFF9A9F8C);
        yazi("Tuş", Y16, px, dy + 814, 0xFF9A9F8C);
        panel(545, dy + 796, 50, 36, 8, 0x20FFFFFF, 0x80D8A93C);
        yaziOrta("C", O17, 570, dy + 814, Tema.ALTIN2);
        yazi("basılı tut", Y16, 610, dy + 814, 0xFF9A9F8C);
    }

    // ------------------------------------------------------------ 4: blok çerçevesi
    private void blokCercevesi(int dy) {
        Ayarlar a = Ayarlar.al();
        int px = 104, py = dy + 363, pw = 570, ph = 407;
        yuvarlak(px, py, pw, ph, 10, 0x46283426);
        yuvarlakCerceve(px, py, pw, ph, 10, 2, 0x50FFFFFF);
        int cx = px + pw / 2, cy = py + ph / 2;
        if (a.blokCercevesi && a.cerceveDolgu) kup(cx, cy, 118, (Math.round(a.cerceveOpaklik * 90) << 24) | (a.cerceveRengi & 0xFFFFFF), true);
        g.pose().pushMatrix();
        g.pose().translate(cx - 104, cy - 104);
        g.pose().scale(13f, 13f);
        g.renderItem(new ItemStack(Items.GRASS_BLOCK), 0, 0);
        g.pose().popMatrix();
        if (a.blokCercevesi) {
            int al = Math.round(40 + a.cerceveOpaklik * 215);
            float t = a.cerceveAnim ? (float) (Math.sin(System.currentTimeMillis() / 300.0) * 0.5 + 0.5) : 1f;
            kup(cx, cy, 118, ((int) (al * (0.5f + 0.5f * t)) << 24) | (a.cerceveRengi & 0xFFFFFF), false);
        }

        int lx = 708, cxk = 847, cw = 324;
        String[] et = {"Ön ayar", "Renk", "Opaklık", "Kalınlık", "Duvar arkası", "Animasyon", "Dolgu"};
        for (int i = 0; i < et.length; i++) yazi(et[i], Y16, lx, dy + 381 + i * 46, 0xFF9A9F8C);
        // ön ayar
        int oy = dy + 362;
        panel(cxk, oy, cw, 38, 8, 0x14FFFFFF, 0x50FFFFFF);
        alan("onayar-", cxk, oy, 40, 38, () -> onayarUygula(-1));
        alan("onayar+", cxk + cw - 40, oy, 40, 38, () -> onayarUygula(1));
        ikon("sol14", cxk + 12, oy + 12, 14, 0xFF9A9F8C);
        ikon("sag14", cxk + cw - 26, oy + 12, 14, 0xFF9A9F8C);
        yaziOrta(ONAYAR[onayar], O17, cxk + cw / 2, oy + 19, Tema.METIN);
        // renkler
        for (int i = 0; i < RENKLER.length; i++) {
            int sx = cxk + i * 31, sy = dy + 414;
            final int n = i;
            alan("renk" + i, sx, sy, 26, 26, () -> { a.cerceveRenkNo = n; a.cerceveRengi = RENKLER[n]; onayar = 0; a.kaydet(); });
            if (a.cerceveRenkNo == i) yuvarlakCerceve(sx - 3, sy - 3, 32, 32, 7, 2, Tema.ALTIN2);
            yuvarlak(sx, sy, 26, 26, 5, RENKLER[i]);
        }
        kaydirici("opak", cxk, dy + 473, 229, a.cerceveOpaklik, v -> { a.cerceveOpaklik = (float) v; onayar = 0; });
        rozet(Math.round(a.cerceveOpaklik * 100) + "%", cxk + 258, dy + 473);
        kaydirici("kalin", cxk, dy + 519, 229, (a.cerceveKalinligi - 1f) / 9f, v -> { a.cerceveKalinligi = 1f + Math.round(v * 90) / 10f; onayar = 0; });
        rozet(String.format(java.util.Locale.ROOT, "%.1f", a.cerceveKalinligi), cxk + 262, dy + 519);
        acikKapali("duvar", cxk, dy + 546, cw, 38, a.cerceveDuvar, v -> { a.cerceveDuvar = v; a.kaydet(); });
        acikKapali("anim", cxk, dy + 592, cw, 38, a.cerceveAnim, v -> { a.cerceveAnim = v; a.kaydet(); });
        acikKapali("dolgu", cxk, dy + 638, cw, 38, a.cerceveDolgu, v -> { a.cerceveDolgu = v; a.kaydet(); });
        acikKapali("cerceve", cxk, dy + 700, cw, 38, a.blokCercevesi, v -> { a.blokCercevesi = v; a.kaydet(); });
        yazi("Çerçeve", Y16, lx, dy + 719, 0xFF9A9F8C);
    }

    private void onayarUygula(int yon) {
        Ayarlar a = Ayarlar.al();
        onayar = (onayar + yon + ONAYAR.length) % ONAYAR.length;
        switch (onayar) {
            case 1 -> { a.cerceveRenkNo = 8; a.cerceveRengi = RENKLER[8]; a.cerceveOpaklik = 0.8f; a.cerceveKalinligi = 3f; }
            case 2 -> { a.cerceveRenkNo = 0; a.cerceveRengi = RENKLER[0]; a.cerceveOpaklik = 0.4f; a.cerceveKalinligi = 1f; }
            case 3 -> { a.cerceveRenkNo = 6; a.cerceveRengi = RENKLER[6]; a.cerceveOpaklik = 1f; a.cerceveKalinligi = 4f; }
            default -> {}
        }
        a.kaydet();
    }

    /** İzometrik küp çerçevesi (çimen bloğu çiziminin kenarlarına oturur). */
    private void kup(int cx, int cy, int r, int renk, boolean dolgu) {
        float k2 = Ayarlar.al().cerceveKalinligi;
        int ux = Math.round(r * 0.88f), uy = Math.round(r * 0.5f);
        int[][] p = {{cx, cy - r}, {cx + ux, cy - r + uy}, {cx + ux, cy + uy}, {cx, cy + r}, {cx - ux, cy + uy}, {cx - ux, cy - r + uy}, {cx, cy}};
        if (dolgu) {
            for (int y = cy - r; y <= cy + r; y++) {
                int yarim = y < cy - r + uy ? (int) ((y - (cy - r)) * ux / (float) uy) : (y > cy + uy ? (int) ((cy + r - y) * ux / (float) uy) : ux);
                kutu(cx - yarim, y, yarim * 2, 1, renk);
            }
            return;
        }
        int[][] kenar = {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 0}, {6, 1}, {6, 3}, {6, 5}};
        for (int[] e : kenar) cizgi(p[e[0]][0], p[e[0]][1], p[e[1]][0], p[e[1]][1], Math.max(1, Math.round(k2)), renk);
    }

    private void cizgi(int x0, int y0, int x1, int y1, int kal, int renk) {
        int n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int i = 0; i <= n; i += 1) {
            int x = x0 + (x1 - x0) * i / Math.max(1, n), y = y0 + (y1 - y0) * i / Math.max(1, n);
            kutu(x - kal / 2, y - kal / 2, kal, kal, renk);
        }
    }

    // ------------------------------------------------------------ 5: sağ shift
    private void sagShift(int dy) {
        Ayarlar a = Ayarlar.al();
        yaziOrta("Sağ Shift tuşunun önce neyi açacağını seç.", Y16, 637, dy + 348, 0xFF9A9F8C);
        yaziOrta("Diğerine her zaman ayarlar ekranından ulaşabilirsin.", Y16, 637, dy + 375, 0xFF9A9F8C);
        for (int i = 0; i < 2; i++) {
            int x = i == 0 ? 108 : 651, y = dy + 423, w = 516, h = 374;
            final int n = i;
            boolean u = alan("shift" + i, x, y, w, h, () -> { a.sagShift = n; a.kaydet(); });
            boolean sec = a.sagShift == i;
            yuvarlak(x, y, w, h, 20, u ? 0x80182412 : KART);
            yuvarlakCerceve(x, y, w, h, 20, 2, sec ? Tema.ALTIN : KART_KENAR);
            int px = x + 18, py = y + 18, pw = 479, ph = 299;
            manzara(px, py, pw, ph, 1f, i * 120f, 0xFFFFFFFF);
            if (i == 0) {
                int mx = px + 40, my = py + 35;
                panel(mx, my, 400, 230, 10, 0xE80F150B, 0x60D8A93C);
                kutu(mx, my, 90, 230, 0xF00A0F08);
                for (int r = 0; r < 6; r++) kutu(mx + 10, my + 20 + r * 22, 70, 10, r == 0 ? Tema.ALTIN : 0x40FFFFFF);
                for (int r = 0; r < 3; r++) for (int c = 0; c < 4; c++) {
                    int bx = mx + 105 + c * 72, by = my + 25 + r * 66;
                    yuvarlak(bx, by, 64, 56, 5, 0x30FFFFFF);
                    kutu(bx, by + 42, 64, 14, Tema.ALTIN);
                }
            } else {
                int mx = px + 140, my = py + 30;
                panel(mx, my, 200, 240, 10, 0xE80F150B, 0x60D8A93C);
                for (int r = 0; r < 5; r++) {
                    kutu(mx + 12, my + 15 + r * 44, 32, 32, 0x50FFFFFF);
                    kutu(mx + 54, my + 20 + r * 44, 110, 8, 0x70FFFFFF);
                    kutu(mx + 54, my + 34 + r * 44, 80, 6, 0x35FFFFFF);
                }
            }
            yuvarlakCerceve(px - 1, py - 1, pw + 2, ph + 2, 6, 2, 0x40FFFFFF);
            yaziOrta(i == 0 ? "Los Lagos Ayarları" : "Mod Menüsü", O20, x + w / 2, y + 346, Tema.METIN);
        }
    }

    // ------------------------------------------------------------ 6: hareket bulanıklığı
    private void bulaniklik(int dy) {
        Ayarlar a = Ayarlar.al();
        String[] ad = {"Kapalı", "Performans", "Kalite"};
        String[] ikonlar = {"kapat22", "simsek22", "yildiz22"};
        String[] aciklama = {"Hiç hareket bulanıklığı yok. Bu seçenekle en yüksek performansı alırsın.",
            "El bulanıklığı olmadan, kare başına daha az örnekle hareket bulanıklığı.",
            "200+ FPS için en iyisi. Performansa en ağır gelen seçenek."};
        String[] fps = {"300", "225", "200"};
        int[] fpsRenk = {0xFF5CCB7A, 0xFFF0A030, 0xFFE05A5A};
        for (int i = 0; i < 3; i++) {
            int x = 123 + i * 352, y = dy + 269, w = 325, h = 287;
            final int n = i;
            boolean u = alan("mb" + i, x, y, w, h, () -> {
                a.hareketBulaniklik = n;
                if (n > 0 && a.bulaniklikGucu <= 0.01f) a.bulaniklikGucu = 0.25f;
                a.kaydet();
            });
            boolean sec = a.hareketBulaniklik == i;
            yuvarlak(x, y, w, h, 20, u ? 0x80182412 : KART);
            yuvarlakCerceve(x, y, w, h, 20, 2, sec ? Tema.ALTIN : KART_KENAR);
            ikon(ikonlar[i], x + 22, y + 26, 22, Tema.METIN);
            yazi(ad[i], O22, x + 57, y + 37, Tema.METIN);
            paragraf(aciklama[i], Y16, x + 21, y + 76, 285, 25, 0xFF9A9F8C);
            yuvarlak(x + 89, y + 157, 146, 60, 10, 0xE0080A06);
            g.pose().pushMatrix();
            g.pose().translate(x + 101, y + 175);
            g.pose().scale(3f, 3f);
            g.drawString(font, "FPS: ", 0, 0, 0xFFFFFFFF, false);
            g.drawString(font, fps[i], font.width("FPS: "), 0, fpsRenk[i], false);
            g.pose().popMatrix();
            if (i == 0) yaziOrta("Önerilen", K13, x + 162, y + 258, Tema.METIN);
        }
        yazi("Bulanıklık Gücü", O18, 354, dy + 613, Tema.METIN);
        float guc = a.hareketBulaniklik == 0 ? 0 : a.bulaniklikGucu;
        kaydirici("guc", 354, dy + 653, 452, guc, v -> { a.bulaniklikGucu = (float) v; if (a.hareketBulaniklik == 0 && v > 0.01) a.hareketBulaniklik = 1; });
        rozet(guc <= 0.01f ? "Kapalı" : Math.round(guc * 100) + "%", 830, dy + 653);
        int px = 356, py = dy + 693, pw = 563, ph = 157;
        g.enableScissor(px, py, px + pw, py + ph);
        double faz = System.currentTimeMillis() / 900.0;
        float kay = (float) Math.sin(faz) * 60f, hiz = (float) Math.cos(faz);
        manzara(px, py, pw, ph, 1.15f, kay, 0xFFFFFFFF);
        int iz = Math.round(guc * 8);
        for (int i = 1; i <= iz; i++) manzara(px, py, pw, ph, 1.15f, kay - hiz * i * 7f, ((int) (150f / (i + 1)) << 24) | 0xFFFFFF);
        g.disableScissor();
        yuvarlakCerceve(px - 1, py - 1, pw + 2, ph + 2, 6, 2, 0x50FFFFFF);
    }

    // ------------------------------------------------------------ küçük manzara (zoom/bulanıklık önizlemesi)
    private static float zaman() {
        return (System.currentTimeMillis() % 100000L) / 1000f;
    }

    private float zoomOrani() {
        float t = (zaman() % 4f) / 4f;
        float s = t < 0.5f ? t * 2f : (1f - t) * 2f;
        s = s * s * (3 - 2 * s);
        return 1f + 2.2f * s;
    }

    /** Gerçek Minecraft manzarası (oyunun panorama görüntüsünden kesit). */
    private void manzara(int x, int y, int w, int h, float zoom, float kaydir, int renk) {
        int T = 1024;
        float cw = T * 0.62f / zoom, ch = cw * h / w;
        float u = T * 0.5f - cw / 2 + kaydir * cw / w, v = T * 0.56f - ch / 2;
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, PANORAMA, x, y, u, v, w, h, Math.round(cw), Math.round(ch), T, T, renk);
    }

    private static final net.minecraft.resources.Identifier PANORAMA = net.minecraft.resources.Identifier.withDefaultNamespace("textures/gui/title/background/panorama_0.png");

    private void sahne(int cx, int cy, float olcek) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(olcek, olcek);
        g.fillGradient(-220, -110, 220, 20, 0xFF6FA8DC, 0xFFB7D4EE);
        g.fill(60, -80, 84, -56, 0xFFFFF4B0);
        for (int i = -220; i < 220; i += 20) {
            int h = (int) (Math.sin(i * 0.03) * 12);
            g.fill(i, 10 + h, i + 20, 110, 0xFF5B8C2A);
            g.fill(i, 16 + h, i + 20, 110, 0xFF7A5230);
        }
        g.fill(-10, -40, 6, 14, 0xFF6B4A2B);
        g.fill(-34, -70, 30, -30, 0xFF3F7A26);
        g.fill(40, -20, 90, 14, 0xFFB08850);
        g.fill(36, -34, 94, -20, 0xFF7A3B2A);
        g.fill(58, -6, 70, 14, 0xFF4A3020);
        g.fill(-120, -30, -80, 14, 0xFFA8A8A8);
        g.fill(-124, -40, -76, -30, 0xFF8A8A8A);
        g.pose().popMatrix();
    }

    // ------------------------------------------------------------
    private void bitir() {
        Ayarlar a = Ayarlar.al();
        a.tanitimGoruldu = true;
        a.kaydet();
        isikAyariYaz(a.dinamikIsik);
        minecraft.setScreen(sonra);
    }

    /** LambDynamicLights ayar dosyasına seçilen modu yazar (mod kuruluysa). */
    private static void isikAyariYaz(int mod) {
        try {
            Path p = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir().resolve("lambdynlights.toml");
            String deger = switch (mod) { case 0 -> "off"; case 1 -> "fastest"; case 2 -> "fast"; default -> "fancy"; };
            String eski = Files.exists(p) ? Files.readString(p, StandardCharsets.UTF_8) : "";
            String yeni = eski.matches("(?s).*\\bmode\\s*=.*")
                    ? eski.replaceAll("(?m)^(\\s*mode\\s*=\\s*).*$", "$1\"" + deger + "\"")
                    : "mode = \"" + deger + "\"\n" + eski;
            Files.writeString(p, yeni, StandardCharsets.UTF_8);
        } catch (Exception ignored) {
        }
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.key() == GLFW.GLFW_KEY_ENTER || e.key() == GLFW.GLFW_KEY_RIGHT) {
            if (sayfa == SAYFA_SAYISI - 1) bitir(); else sayfa++;
            cal(SES_TIK, 1f, 0.7f);
            return true;
        }
        if (e.key() == GLFW.GLFW_KEY_LEFT && sayfa > 0) {
            sayfa--;
            cal(SES_TIK, 1f, 0.7f);
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
