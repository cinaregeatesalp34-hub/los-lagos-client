package com.loslagos.client.ekran;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Los Lagos ekranlarının ortak tabanı. Her şey 1920x1080 "referans piksel" düzleminde çizilir
 * (OneClient ekran görüntüsüyle birebir ölçü alabilmek için); k = ekran genişliği / 1920.
 * Köşeler kare, düğmeler düz çizim (vanilla doku yok), yazılar Poppins.
 */
public abstract class LosEkran extends Screen {
    public static final int GEN = 1920;

    // Yazı tipleri (assets/loslagos/font/*.json)
    public static final FontDescription Y13 = yt("y13"), Y14 = yt("y14"), Y15 = yt("y15"), O16 = yt("o16"),
            O17 = yt("o17"), O20 = yt("o20"), O28 = yt("o28"), LOGO = yt("logo"), K13 = yt("k13"),
            Y44 = yt("y44"), Y20 = yt("y20"), O22 = yt("o22"), Y16 = yt("y16"), O18 = yt("o18"), B40 = yt("b40");

    /** Panel renkleri (OneClient'ın lacivert camı yerine koyu zeytin camı) */
    public static final int CAM = 0xD20F150B, CAM_KENAR = 0x38FFFFFF, KART = 0x66101A0C, KART_KENAR = 0x30FFFFFF;

    public static final SoundEvent SES_TIK = ses("ui.tik"), SES_UZERINE = ses("ui.uzerine"), SES_SEKME = ses("ui.sekme");

    /** Tıklanabilir alan (referans koordinatlarında). */
    protected record Alan(String id, int x, int y, int w, int h, Runnable is) {
        boolean icinde(double fx, double fy) { return fx >= x && fx < x + w && fy >= y && fy < y + h; }
    }

    protected float k = 1f;
    /** Referans yüksekliği (16:9 ekranda 1080). */
    protected int H = 1080;
    protected double fx, fy;
    protected final List<Alan> alanlar = new ArrayList<>();
    private List<Alan> sonAlanlar = List.of();
    private String uzerindeki;
    protected GuiGraphics g;

    protected LosEkran(Component baslik) {
        super(baslik);
    }

    private static FontDescription yt(String ad) {
        return new FontDescription.Resource(Identifier.fromNamespaceAndPath("loslagos", ad));
    }

    private static SoundEvent ses(String ad) {
        return SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("loslagos", ad));
    }

    public static Identifier doku(String yol) {
        return Identifier.fromNamespaceAndPath("loslagos", "textures/gui/" + yol + ".png");
    }

    @Override
    protected void init() {
        olcekle();
    }

    protected void olcekle() {
        k = width / (float) GEN;
        H = Math.round(height / k);
    }

    /** Referans → GUI koordinatı. */
    protected int gx(float rx) { return Math.round(rx * k); }

    /** Ekranın asıl çizimi (referans düzleminde). */
    protected abstract void ciz(GuiGraphics g);

    @Override
    public void render(GuiGraphics g, int mx, int my, float tick) {
        olcekle();
        this.g = g;
        fx = mx / k;
        fy = my / k;
        alanlar.clear();
        kaydiricilar.clear();
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        ciz(g);
        g.pose().popMatrix();
        super.render(g, mx, my, tick); // vanilla bileşenler (3D karakter)
        g.pose().pushMatrix();
        g.pose().scale(k, k);
        ustKatman(g);
        g.pose().popMatrix();
        sonAlanlar = new ArrayList<>(alanlar);
        String yeni = null;
        for (int i = sonAlanlar.size() - 1; i >= 0; i--) {
            if (sonAlanlar.get(i).icinde(fx, fy)) { yeni = sonAlanlar.get(i).id(); break; }
        }
        if (yeni != null && !yeni.equals(uzerindeki)) cal(SES_UZERINE, 1f, 0.35f);
        uzerindeki = yeni;
    }

    /** Bileşenlerin üstüne çizilecek şeyler (açılır menüler vb.). */
    protected void ustKatman(GuiGraphics g) {}

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean cift) {
        if (e.button() == 0) {
            double x = e.x() / k, y = e.y() / k;
            if (kaydiriciTikla(x, y)) return true;
            for (int i = sonAlanlar.size() - 1; i >= 0; i--) {
                Alan a = sonAlanlar.get(i);
                if (a.icinde(x, y)) {
                    cal(SES_TIK, 1f, 0.7f);
                    a.is().run();
                    return true;
                }
            }
            if (bosTiklama(x, y)) return true;
        }
        return super.mouseClicked(e, cift);
    }

    /** Hiçbir alana denk gelmeyen tıklama (açık menüyü kapatmak için). */
    protected boolean bosTiklama(double x, double y) { return false; }

    protected void cal(SoundEvent s, float perde, float ses) {
        if (minecraft != null) minecraft.getSoundManager().play(SimpleSoundInstance.forUI(s, perde, ses));
    }

    // ---------------- çizim yardımcıları (hepsi referans koordinatında) ----------------

    protected boolean uzerinde(int x, int y, int w, int h) {
        return fx >= x && fx < x + w && fy >= y && fy < y + h;
    }

    /** Tıklanabilir alan kaydeder, fare üstündeyse true döner. */
    protected boolean alan(String id, int x, int y, int w, int h, Runnable is) {
        alanlar.add(new Alan(id, x, y, w, h, is));
        return uzerinde(x, y, w, h);
    }

    protected void kutu(int x, int y, int w, int h, int renk) {
        g.fill(x, y, x + w, y + h, renk);
    }

    protected void cerceve(int x, int y, int w, int h, int kalinlik, int renk) {
        g.fill(x, y, x + w, y + kalinlik, renk);
        g.fill(x, y + h - kalinlik, x + w, y + h, renk);
        g.fill(x, y + kalinlik, x + kalinlik, y + h - kalinlik, renk);
        g.fill(x + w - kalinlik, y + kalinlik, x + w, y + h - kalinlik, renk);
    }

    /** Yuvarlak köşeli panel: zemin + ince kenar (varsayılan yarıçap 8). */
    protected void panel(int x, int y, int w, int h, int zemin, int kenar) {
        panel(x, y, w, h, 8, zemin, kenar);
    }

    protected void panel(int x, int y, int w, int h, int r, int zemin, int kenar) {
        if (kenar == 0) { yuvarlak(x, y, w, h, r, zemin); return; }
        yuvarlak(x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), zemin);
        yuvarlakCerceve(x, y, w, h, r, 1, kenar);
    }

    /**
     * Köşe dokuları: (yarıçap, kalınlık) başına bir kez üretilen, kenarı yumuşatılmış tam daire / halka.
     * Yuvarlak dikdörtgen = 4 köşe çeyreği (doku) + 3 düz dikdörtgen; eskiden satır satır yüzlerce parçayla çiziliyordu.
     */
    private static final java.util.Map<Long, Identifier> KOSELER = new java.util.HashMap<>();

    private Identifier kose(int px, int kalPx) {
        long anahtar = ((long) px << 32) | kalPx;
        return KOSELER.computeIfAbsent(anahtar, a -> {
            int n = px * 2;
            com.mojang.blaze3d.platform.NativeImage r = new com.mojang.blaze3d.platform.NativeImage(n, n, true);
            for (int y = 0; y < n; y++)
                for (int x = 0; x < n; x++) {
                    float kap = 0;
                    for (int sy = 0; sy < 4; sy++)
                        for (int sx = 0; sx < 4; sx++) {
                            double dx = x + (sx + 0.5) / 4 - px, dy = y + (sy + 0.5) / 4 - px, d = Math.sqrt(dx * dx + dy * dy);
                            if (d <= px && (kalPx <= 0 || d >= px - kalPx)) kap += 1f / 16f;
                        }
                    r.setPixel(x, y, (Math.round(kap * 255) << 24) | 0xFFFFFF);
                }
            Identifier id = Identifier.fromNamespaceAndPath("loslagos", "kose/" + px + "_" + kalPx);
            net.minecraft.client.Minecraft.getInstance().getTextureManager()
                    .register(id, new net.minecraft.client.renderer.texture.DynamicTexture(() -> "loslagos köşe", r));
            return id;
        });
    }

    /** Dört köşe çeyreğini (referans koordinatında r büyüklüğünde) çizer. */
    private void koseler(int x, int y, int w, int h, int r, int kal, int renk) {
        // dokunun her pikseli ekranın bir pikseline denk gelsin (GUI ölçeği dahil), yoksa köşeler basamaklı görünür
        double o = k * net.minecraft.client.Minecraft.getInstance().getWindow().getGuiScale();
        int px = Math.max(1, (int) Math.round(r * o)), kp = kal <= 0 ? 0 : Math.max(1, (int) Math.round(kal * o));
        Identifier id = kose(px, kp);
        int n = px * 2;
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, r, r, px, px, n, n, renk);
        g.blit(RenderPipelines.GUI_TEXTURED, id, x + w - r, y, px, 0, r, r, px, px, n, n, renk);
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y + h - r, 0, px, r, r, px, px, n, n, renk);
        g.blit(RenderPipelines.GUI_TEXTURED, id, x + w - r, y + h - r, px, px, r, r, px, px, n, n, renk);
        // Oyun aynı katmandaki düz renkleri ve dokuları ayrı gruplarda çizer; iç içe panellerde sıra karışmasın
        g.nextStratum();
    }

    /** Yuvarlak köşeli dolu dikdörtgen (kenarları yumuşatılmış). */
    protected void yuvarlak(int x, int y, int w, int h, int r, int renk) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { kutu(x, y, w, h, renk); return; }
        g.fill(x + r, y, x + w - r, y + h, renk);
        g.fill(x, y + r, x + r, y + h - r, renk);
        g.fill(x + w - r, y + r, x + w, y + h - r, renk);
        koseler(x, y, w, h, r, 0, renk);
    }

    /** Yuvarlak köşeli çerçeve (halka). */
    protected void yuvarlakCerceve(int x, int y, int w, int h, int r, int kal, int renk) {
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) { cerceve(x, y, w, h, kal, renk); return; }
        g.fill(x + r, y, x + w - r, y + kal, renk);
        g.fill(x + r, y + h - kal, x + w - r, y + h, renk);
        g.fill(x, y + r, x + kal, y + h - r, renk);
        g.fill(x + w - kal, y + r, x + w, y + h - r, renk);
        koseler(x, y, w, h, r, kal, renk);
    }
    /** Daire. */
    protected void daire(int cx, int cy, int r, int renk) {
        yuvarlak(cx - r, cy - r, r * 2, r * 2, r, renk);
    }

    protected static Component yz(String s, FontDescription f) {
        return Component.literal(s).withStyle(Style.EMPTY.withFont(f));
    }

    protected int en(String s, FontDescription f) {
        return font.width(yz(s, f));
    }

    /** Yazı: (x, ortaY) — dikey olarak ortaY'ye ortalanır. */
    protected void yazi(String s, FontDescription f, int x, int ortaY, int renk) {
        g.drawString(font, yz(s, f), x, ortaY - ust(f), renk, false);
    }

    protected void yaziOrta(String s, FontDescription f, int ortaX, int ortaY, int renk) {
        yazi(s, f, ortaX - en(s, f) / 2, ortaY, renk);
    }

    protected void yaziSag(String s, FontDescription f, int sagX, int ortaY, int renk) {
        yazi(s, f, sagX - en(s, f), ortaY, renk);
    }

    protected String kisalt(String s, FontDescription f, int enFazla) {
        if (en(s, f) <= enFazla) return s;
        String t = s;
        while (!t.isEmpty() && en(t + "…", f) > enFazla) t = t.substring(0, t.length() - 1);
        return t.stripTrailing() + "…";
    }

    /** Yazı tipine göre çizim noktasından görsel ortaya uzaklık. */
    private static int ust(FontDescription f) {
        // ölçüm: taban çizgisi ≈ çizimY + 3 + 0.162·em; görsel orta ≈ taban − 0.35·em
        return Math.round(3 - 0.211f * em(f));
    }

    private static float em(FontDescription f) {
        if (f == Y44) return 44;
        if (f == B40) return 40;
        if (f == O22) return 22;
        if (f == Y20) return 20;
        if (f == O18) return 18;
        if (f == Y16) return 16;
        if (f == O28) return 28;
        if (f == LOGO) return 26;
        if (f == O20) return 20;
        if (f == O17) return 17;
        if (f == O16) return 16;
        if (f == Y15) return 15;
        if (f == Y14) return 14;
        return 13;
    }

    /** Beyaz simgeyi renklendirerek çizer. */
    protected void ikon(String ad, int x, int y, int boyut, int renk) {
        g.blit(RenderPipelines.GUI_TEXTURED, doku("ikon/" + ad), x, y, 0f, 0f, boyut, boyut, boyut, boyut, renk);
    }

    protected void resim(String ad, int x, int y, int boyut) {
        g.blit(RenderPipelines.GUI_TEXTURED, doku(ad), x, y, 0f, 0f, boyut, boyut, boyut, boyut);
    }

    // ---------------- ortak bileşenler ----------------

    /** Kenarlı düğme (OneClient "Back/Skip" tarzı); ikon isteğe bağlı. */
    protected void dugme(String id, int x, int y, int w, int h, String ikon, String yazi, FontDescription f, Runnable is) {
        boolean u = alan(id, x, y, w, h, is);
        panel(x, y, w, h, u ? 0x2AFFFFFF : 0x12FFFFFF, u ? 0x80FFFFFF : 0x50FFFFFF);
        icerik(x, y, w, h, ikon, yazi, f, Tema.METIN);
    }

    /** Dolu altın düğme (OneClient mavi "Next" düğmesinin karşılığı). */
    protected void dugmeAltin(String id, int x, int y, int w, int h, String ikon, String yazi, FontDescription f, Runnable is) {
        boolean u = alan(id, x, y, w, h, is);
        yuvarlak(x, y, w, h, 8, u ? Tema.ALTIN2 : Tema.ALTIN);
        icerik(x, y, w, h, ikon, yazi, f, 0xFF12170C);
    }

    private void icerik(int x, int y, int w, int h, String ikon, String yazi, FontDescription f, int renk) {
        int iw = ikon == null ? 0 : 20 + 12;
        int tw = iw + en(yazi, f);
        int sx = x + w / 2 - tw / 2;
        if (ikon != null) ikon(ikon, sx, y + h / 2 - 10, 20, renk);
        yazi(yazi, f, sx + iw, y + h / 2, renk);
    }

    /** Açık / Kapalı ikili seçim (iki kutu, seçili olan altın dolu). */
    protected void acikKapali(String id, int x, int y, int w, int h, boolean acik, java.util.function.Consumer<Boolean> ata) {
        int bw = (w - 12) / 2;
        for (int i = 0; i < 2; i++) {
            boolean bu = i == 0 ? acik : !acik;
            int bx = x + i * (bw + 12);
            final boolean deger = i == 0;
            boolean u = alan(id + i, bx, y, bw, h, () -> ata.accept(deger));
            if (bu) yuvarlak(bx, y, bw, h, 8, Tema.ALTIN);
            else panel(bx, y, bw, h, u ? 0x22FFFFFF : 0x10FFFFFF, 0x50FFFFFF);
            yaziOrta(i == 0 ? "Açık" : "Kapalı", O17, bx + bw / 2, y + h / 2, bu ? 0xFF12170C : Tema.METIN);
        }
    }

    /** Kaydırıcı: değer 0..1; sürüklenebilir. */
    protected record Kaydirici(String id, int x, int y, int w, java.util.function.DoubleConsumer ata) {}
    protected final List<Kaydirici> kaydiricilar = new ArrayList<>();
    private Kaydirici surukle;

    protected void kaydirici(String id, int x, int y, int w, float deger, java.util.function.DoubleConsumer ata) {
        kaydiricilar.add(new Kaydirici(id, x, y, w, ata));
        alanlar.add(new Alan(id, x - 8, y - 12, w + 16, 24, () -> {}));
        yuvarlak(x, y - 2, w, 4, 2, 0x40FFFFFF);
        yuvarlak(x, y - 2, Math.max(4, Math.round(w * deger)), 4, 2, Tema.ALTIN);
        int kx = x + Math.round(w * deger);
        daire(kx, y, 10, 0x60000000);
        daire(kx, y, 9, 0xFFE4E4DC);
    }

    /** Değer rozeti (ör. "45%"). */
    protected void rozet(String s, int x, int ortaY) {
        int w = en(s, Y14) + 20;
        yuvarlak(x, ortaY - 13, w, 26, 13, 0x30FFFFFF);
        yaziOrta(s, Y14, x + w / 2, ortaY, Tema.METIN);
    }

    /** Sayfa noktaları (daire). */
    protected void noktalar(int ortaX, int y, int adet, int secili) {
        int ara = 21, x0 = ortaX - (adet - 1) * ara / 2;
        for (int i = 0; i < adet; i++) {
            int cx = x0 + i * ara;
            if (i == secili) daire(cx, y, 7, 0xFFCFCFC4);
            else yuvarlakCerceve(cx - 6, y - 6, 12, 12, 6, 1, 0x90CFCFC4);
        }
    }

    /** 3D oyuncu (referans koordinatında kutu). */
    protected void oyuncu(int x0, int y0, int x1, int y1, float olcek, float donus, float egim, int id,
                          net.minecraft.world.entity.player.PlayerSkin skin) {
        oyuncu(x0, y0, x1, y1, olcek, donus, egim, id, skin, 0xF000F0);
    }

    protected void oyuncu(int x0, int y0, int x1, int y1, float olcek, float donus, float egim, int id,
                          net.minecraft.world.entity.player.PlayerSkin skin, int isik) {
        g.pose().pushMatrix();
        g.pose().identity();
        try {
            com.loslagos.client.kozmetik.Onizleme.ciz(g, gx(x0), gx(y0), gx(x1), gx(y1), olcek * k, donus, egim, id, skin,
                    (System.currentTimeMillis() % 1000000L) / 50f, isik);
        } catch (Exception e) {
            com.loslagos.client.LosLagosClient.LOG.warn("Önizleme çizilemedi", e);
        }
        g.pose().popMatrix();
    }

    /** Arka plan resmindeki (1920x1080) bir noktanın referans düzlemdeki yeri (resim ekranı kaplayacak şekilde ölçeklenir). */
    protected float arkaOran() { return Math.max(width / 1920f, height / 1080f) / k; }
    protected float arkaX(float x) { return ((width - 1920 * Math.max(width / 1920f, height / 1080f)) / 2f) / k + x * arkaOran(); }
    protected float arkaY(float y) { return ((height - 1080 * Math.max(width / 1920f, height / 1080f)) / 2f) / k + y * arkaOran(); }

    protected void oyuncu(int x0, int y0, int x1, int y1, float olcek, float donus, float egim, int id,
                          net.minecraft.world.entity.player.PlayerSkin skin, int isik, float kafaY, float kafaX) {
        g.pose().pushMatrix();
        g.pose().identity();
        try {
            com.loslagos.client.kozmetik.Onizleme.ciz(g, gx(x0), gx(y0), gx(x1), gx(y1), olcek * k, donus, egim, id, skin,
                    (System.currentTimeMillis() % 1000000L) / 50f, isik, kafaY, kafaX);
        } catch (Exception e) {
            com.loslagos.client.LosLagosClient.LOG.warn("Önizleme çizilemedi", e);
        }
        g.pose().popMatrix();
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (surukle != null) {
            double x = e.x() / k;
            surukle.ata().accept(Math.max(0, Math.min(1, (x - surukle.x()) / surukle.w())));
            return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        if (surukle != null) {
            surukle = null;
            com.loslagos.client.Ayarlar.al().kaydet();
        }
        return super.mouseReleased(e);
    }

    private boolean kaydiriciTikla(double x, double y) {
        for (Kaydirici s : kaydiricilar) {
            if (x >= s.x() - 8 && x <= s.x() + s.w() + 8 && y >= s.y() - 12 && y <= s.y() + 12) {
                surukle = s;
                s.ata().accept(Math.max(0, Math.min(1, (x - s.x()) / s.w())));
                return true;
            }
        }
        return false;
    }

    public static final Identifier ARKA = doku("menu_arka");

    /** Karlı yılbaşı sahnesi (1920x1080), ekranı kaplayacak şekilde. */
    protected void arkaPlan(GuiGraphics g) {
        // Menü arka planı: oyunun içinden (shader'lı) çekilmiş yılbaşı köyü resmi; vanilla panorama gibi ama dünya açılmaz.
        float oran = Math.max(width / 1920f, height / 1080f);
        int w = Math.round(1920 * oran), h = Math.round(1080 * oran);
        int x = (width - w) / 2, y = (height - h) / 2;
        g.blit(RenderPipelines.GUI_TEXTURED, ARKA, x, y, 0f, 0f, w, h, 1920, 1080, 1920, 1080);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        arkaPlan(g);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
