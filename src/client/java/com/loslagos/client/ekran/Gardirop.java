package com.loslagos.client.ekran;

import com.loslagos.client.Ayarlar;
import com.loslagos.client.Skin;
import com.loslagos.client.kozmetik.Kozmetik;
import com.loslagos.client.kozmetik.Kozmetik.Esya;
import com.loslagos.client.kozmetik.Kozmetik.Kategori;
import com.loslagos.client.kozmetik.Onizleme;
import com.loslagos.client.kozmetik.Pelerin;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerSkin;
import org.lwjgl.glfw.GLFW;

import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Gardırop — OneClient gardırop ekranının birebir düzeni (Los Lagos renkleri, Türkçe).
 * Fiyat yok: her şey ücretsiz, "Giy" ile giyilir. Eşyalar oyunda da çizilir (KozmetikKatmani).
 */
public class Gardirop extends LosEkran {
    private static final String[] UST_SEKME = {"Oyna", "Gardırop", "Mağaza", "Sosyal", "Haberler"};
    private static final String[] SIRALAMA = {"Popüler", "Yeni", "A-Z"};
    private final Screen onceki;
    /** 0 kozmetik, 1 kıyafet, 2 skin */
    private int sekme = 0;
    /** 0 popüler, 1 yeni, 2.. kategoriler */
    private int kategori = 1;
    private int siralama = 0;
    private boolean sadeceGiyilen;
    private String arama = "";
    private boolean aramaOdak;
    private float kaydirma = 0, hedefKaydirma = 0;
    private float donusSag = -20;
    private boolean surukluyor;
    private String bildirim;
    private long bildirimZamani;

    public Gardirop(Screen onceki) {
        super(Component.literal("Gardırop"));
        this.onceki = onceki;
    }

    private Map<String, String> giyilen() {
        return Ayarlar.al().giyilen();
    }

    private List<String> kategoriAdlari() {
        List<String> l = new ArrayList<>(List.of("Popüler", "Yeni"));
        for (Kategori k : Kategori.values()) l.add(k.ad);
        return l;
    }

    private List<Esya> liste() {
        List<Esya> l = new ArrayList<>();
        String a = arama.toLowerCase(Locale.ROOT);
        for (Esya e : Kozmetik.HEPSI) {
            if (kategori == 0 && !e.populer()) continue;
            if (kategori == 1 && !e.yeni()) continue;
            if (kategori >= 2 && e.kategori() != Kategori.values()[kategori - 2]) continue;
            if (sadeceGiyilen && !e.id().equals(giyilen().get(e.kategori().name()))) continue;
            if (!a.isEmpty() && !e.ad().toLowerCase(Locale.ROOT).contains(a)) continue;
            l.add(e);
        }
        if (siralama == 1) l.sort(Comparator.comparing((Esya e) -> !e.yeni()));
        if (siralama == 2) l.sort(Comparator.comparing(Esya::ad));
        return l;
    }

    private void bildir(String s) {
        bildirim = s;
        bildirimZamani = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        arkaPlan(g);
        g.nextStratum(); // bulanıklık önceki katmana (arka plan resmine) uygulanır
        renderBlurredBackground(g);
        g.fill(0, 0, width, height, 0x9A0A0E08);
    }

    @Override
    protected void ciz(GuiGraphics g) {
        kaydirma += (hedefKaydirma - kaydirma) * 0.35f;
        ustCubuk();
        boolean u = alan("geri", 48, 104, 260, 26, this::onClose);
        ikon("geri20", 50, 107, 20, u ? Tema.ALTIN2 : Tema.METIN);
        yazi("Ana menüye dön", Y15, 76, 117, u ? Tema.ALTIN2 : Tema.METIN);
        yazi("Gardırop", B40, 50, 165, Tema.METIN);

        // arama + kod kullan
        boolean ua = alan("arama", 1433, 145, 323, 41, () -> aramaOdak = true);
        panel(1433, 145, 323, 41, 8, aramaOdak ? 0x30FFFFFF : 0x18FFFFFF, aramaOdak ? 0x90D8A93C : (ua ? 0x70FFFFFF : 0x40FFFFFF));
        ikon("arama20", 1445, 155, 20, 0xFF9A9F8C);
        boolean imlec = aramaOdak && (System.currentTimeMillis() / 500) % 2 == 0;
        if (arama.isEmpty() && !aramaOdak) yazi("Ara...", Y16, 1475, 166, 0xFF9A9F8C);
        else yazi(kisalt(arama, Y16, 260) + (imlec ? "|" : ""), Y16, 1475, 166, Tema.METIN);
        dugmeAltin("kod", 1767, 145, 103, 41, null, "Kod", O18, () -> bildir("Kod kullanma yakında: etkinlik ödülleri için"));

        // sekmeler
        String[] sad = {"Kozmetik", "Kıyafet", "Skin"};
        String[] sik = {"kozmetik20", "kiyafet20", "firca20"};
        int[] sx = {50, 198, 325}, sw = {137, 116, 92};
        for (int i = 0; i < 3; i++) {
            final int n = i;
            boolean us = alan("sekme" + i, sx[i], 208, sw[i], 41, () -> { sekme = n; hedefKaydirma = 0; });
            if (sekme == i) yuvarlak(sx[i], 208, sw[i], 41, 8, Tema.ALTIN);
            else panel(sx[i], 208, sw[i], 41, 8, us ? 0x26FFFFFF : 0x12FFFFFF, 0x40FFFFFF);
            int renk = sekme == i ? 0xFF12170C : (us ? Tema.METIN : 0xFFB9BCAD);
            ikon(sik[i], sx[i] + 15, 218, 20, renk);
            yazi(sad[i], O18, sx[i] + 43, 229, renk);
        }

        if (sekme == 0) {
            // sıralama, giyilenler, sıfırla, giyilen sayısı
            boolean us = alan("sirala", 1063, 210, 164, 37, () -> siralama = (siralama + 1) % SIRALAMA.length);
            panel(1063, 210, 164, 37, 8, us ? 0x26FFFFFF : 0x12FFFFFF, 0);
            ikon("filtre20", 1088, 218, 20, Tema.METIN);
            yazi(SIRALAMA[siralama], O16, 1116, 229, Tema.METIN);
            ikon("asagi14", 1182, 222, 14, Tema.METIN);
            simgeKutu("gecmis", 1239, "gecmis20", sadeceGiyilen, () -> { sadeceGiyilen = !sadeceGiyilen; hedefKaydirma = 0; });
            simgeKutu("yenile", 1289, "yenile20", false, () -> { arama = ""; sadeceGiyilen = false; kategori = 1; siralama = 0; hedefKaydirma = 0; });
            dugmeAltin("giyilen", 1338, 210, 111, 37, null, "Giyilen (" + giyilen().size() + ")", O16, () -> { kategori = -1; sadeceGiyilen = true; hedefKaydirma = 0; });

            // kategori satırı
            List<String> ka = kategoriAdlari();
            int x = 50;
            for (int i = 0; i < ka.size(); i++) {
                String s = ka.get(i);
                int w = en(s, Y15) + 24;
                final int n = i;
                boolean uk = alan("kat" + i, x, 266, w, 34, () -> { kategori = n; hedefKaydirma = 0; cal(SES_SEKME, 1f, 0.4f); });
                if (kategori == i) yuvarlak(x, 266, w, 34, 8, 0x26FFFFFF);
                yazi(s, Y15, x + 12, 283, kategori == i ? Tema.METIN : (uk ? 0xFFD9D9CC : 0xFF9A9F8C));
                x += w + 4;
            }
            String bolum = kategori < 0 ? "GİYİLENLER" : ka.get(kategori).toUpperCase(Locale.forLanguageTag("tr"));
            int bw = en(bolum, Y13) + 24;
            kutu(50, 337, 695 - bw / 2 - 50, 1, 0x30FFFFFF);
            kutu(695 + bw / 2, 337, 1440 - 695 - bw / 2, 1, 0x30FFFFFF);
            yaziOrta(bolum, Y13, 695, 337, 0xFF9A9F8C);
            kartlar(liste());
        } else if (sekme == 1) {
            kiyafetler();
        } else {
            skinSekmesi();
        }
        kiyafetPaneli();
    }

    private void simgeKutu(String id, int x, String ikon, boolean aktif, Runnable is) {
        boolean u = alan(id, x, 210, 38, 37, is);
        panel(x, 210, 38, 37, 8, aktif ? 0x50D8A93C : (u ? 0x26FFFFFF : 0x12FFFFFF), 0x40FFFFFF);
        ikon(ikon, x + 9, 218, 20, aktif ? Tema.ALTIN2 : Tema.METIN);
    }

    // ------------------------------------------------------------ üst çubuk (ana menüyle aynı)
    private void ustCubuk() {
        resim("logo", 34, 23, 34);
        int x = 80;
        for (char c : "LOS LAGOS".toCharArray()) {
            String s = String.valueOf(c);
            yazi(s, LOGO, x, 40, Tema.METIN);
            x += en(s, LOGO) + 3;
        }
        int bosluk = 33, toplam = -bosluk;
        for (String s : UST_SEKME) toplam += en(s, O17) + bosluk;
        int sx = 960 - toplam / 2;
        for (int i = 0; i < UST_SEKME.length; i++) {
            String s = UST_SEKME[i];
            int w = en(s, O17);
            final int n = i;
            boolean u = alan("ust" + i, sx - 8, 22, w + 16, 38, () -> { if (n == 3) minecraft.setScreen(new SosyalEkrani(onceki)); else if (n != 1 && n != 2) onClose(); });
            yazi(s, O17, sx, 40, i == 1 ? Tema.METIN : (u ? 0xFFD9D9CC : Tema.SOLUK));
            if (i == 1) yuvarlak(sx, 58, w, 3, 1, Tema.ALTIN);
            if (i == 3) daire(sx + w + 5, 33, 3, Tema.ALTIN);
            sx += w + bosluk;
        }
        String ad = minecraft.getUser().getName();
        yaziSag(ad, O17, 1727, 40, Tema.METIN);
        yuvarlak(1738, 17, 46, 46, 9, 0x40FFFFFF);
        PlayerFaceRenderer.draw(g, Skin.al(), 1740, 19, 42);
        boolean u1 = alan("tam", 1795, 21, 38, 38, () -> minecraft.getWindow().toggleFullScreen());
        if (u1) yuvarlak(1795, 21, 38, 38, 8, 0x26FFFFFF);
        ikon("tamekran", 1802, 28, 24, Tema.METIN);
        boolean u2 = alan("kapat", 1846, 21, 38, 38, this::onClose);
        if (u2) yuvarlak(1846, 21, 38, 38, 8, 0x26FFFFFF);
        ikon("kapat", 1853, 28, 24, Tema.METIN);
    }

    // ------------------------------------------------------------ kart ızgarası
    private int altSinir() { return H - 80; }

    private void kartlar(List<Esya> l) {
        int ust = 352, alt = altSinir();
        int satir = (l.size() + 3) / 4;
        float enFazla = Math.max(0, satir * 453 - (alt - ust) + 20);
        hedefKaydirma = Math.max(0, Math.min(enFazla, hedefKaydirma));
        if (l.isEmpty()) {
            yaziOrta(sadeceGiyilen ? "Henüz bir şey giymedin" : "Sonuç yok", O20, 745, 500, 0xFF9A9F8C);
            return;
        }
        g.enableScissor(40, ust, 1450, alt);
        PlayerSkin skin = Skin.al();
        for (int i = 0; i < l.size(); i++) {
            int x = 50 + (i % 4) * 351, y = 363 + (i / 4) * 453 - Math.round(kaydirma);
            if (y + 436 < ust || y > alt) continue;
            kart(l.get(i), x, y, -100 - i, skin, ust, alt);
        }
        g.disableScissor();
        // kaydırma çubuğu
        if (enFazla > 0) {
            int yuk = alt - ust;
            int ch = Math.max(40, Math.round(yuk * yuk / (float) (satir * 453)));
            int cy = ust + Math.round((yuk - ch) * (kaydirma / enFazla));
            yuvarlak(1436, cy, 6, ch, 3, 0x50FFFFFF);
        }
    }

    private void kart(Esya e, int x, int y, int id, PlayerSkin skin, int ust, int alt) {
        boolean giyili = e.id().equals(giyilen().get(e.kategori().name()));
        boolean uk = fy >= ust && fy <= alt && uzerinde(x, y, 335, 436);
        yuvarlak(x, y, 335, 436, 14, uk ? 0x60182412 : 0x48101A0C);
        yuvarlakCerceve(x, y, 335, 436, 14, giyili ? 2 : 1, giyili ? Tema.ALTIN : (uk ? 0x50FFFFFF : 0x30FFFFFF));
        // önizleme
        yuvarlak(x + 22, y + 23, 291, 291, 10, 0x40000000);
        yuvarlakCerceve(x + 22, y + 23, 291, 291, 10, 1, 0x26FFFFFF);
        Map<Kategori, Esya> m = new HashMap<>();
        m.put(e.kategori(), e);
        Onizleme.ESYALAR.put(id, m);
        PlayerSkin s = e.kategori() == Kategori.PELERIN ? Pelerin.taki(skin, e) : skin;
        float donus = e.kategori().arkadan ? 160 : -15;
        g.enableScissor(Math.max(x + 22, 40), Math.max(y + 23, ust), x + 313, Math.min(y + 314, alt));
        oyuncu(x + 22, y + 30, x + 313, y + 314, 128, donus, 8, id, s);
        g.disableScissor();
        // etiket
        String etiket = e.yeni() ? "YENİ" : "ÜCRETSİZ";
        int tw = 154;
        yuvarlak(x + 91, y, tw, 26, 6, 0xFFEAD9A6);
        kutu(x + 91, y, tw, 8, 0xFFEAD9A6);
        yaziOrta(etiket, K13, x + 91 + tw / 2, y + 13, 0xFF2A2410);
        yazi(kisalt(e.ad(), O18, 290), O18, x + 22, y + 336, Tema.METIN);
        yazi("Ücretsiz", Y16, x + 22, y + 365, 0xFF5CCB7A);
        yazi(e.kategori().ad, Y14, x + 22 + en("Ücretsiz", Y16) + 10, y + 365, 0xFF9A9F8C);
        kutu(x + 1, y + 392, 333, 1, 0x26FFFFFF);
        boolean ub = fy >= ust && fy <= alt && alan("giy" + e.id(), x, y + 393, 335, 43, () -> giy(e));
        if (ub) yuvarlak(x + 1, y + 393, 333, 42, 12, 0x18FFFFFF);
        String yazi = giyili ? "Çıkar" : "Giy";
        int iw = 18 + 12 + en(yazi, O17);
        ikon(giyili ? "tik18" : "arti", x + 167 - iw / 2, y + 405, 18, giyili ? Tema.ALTIN2 : Tema.METIN);
        yazi(yazi, O17, x + 167 - iw / 2 + 30, y + 414, giyili ? Tema.ALTIN2 : Tema.METIN);
    }

    private void giy(Esya e) {
        Map<String, String> m = giyilen();
        String k = e.kategori().name();
        if (e.id().equals(m.get(k))) m.remove(k);
        else {
            m.put(k, e.id());
            if (e.kategori() == Kategori.EMOTE) bildir("Emote seçildi: oyunda B tuşuyla oynat (F5 ile kendini gör)");
        }
        Ayarlar.al().kaydet();
    }

    // ------------------------------------------------------------ kıyafet ve skin sekmeleri
    private void kiyafetler() {
        Ayarlar a = Ayarlar.al();
        a.giyilen();
        int ust = 300, alt = altSinir();
        g.enableScissor(40, ust, 1450, alt);
        PlayerSkin skin = Skin.al();
        int n = a.kiyafetler.size();
        for (int i = 0; i <= n; i++) {
            int x = 50 + (i % 4) * 351, y = 310 + (i / 4) * 453 - Math.round(kaydirma);
            if (i == n) {
                boolean u = alan("yeni", x, y, 335, 436, this::yeniKiyafet);
                yuvarlak(x, y, 335, 436, 14, u ? 0x40182412 : 0x28101A0C);
                yuvarlakCerceve(x, y, 335, 436, 14, 1, u ? 0x70FFFFFF : 0x30FFFFFF);
                ikon("arti", x + 158, y + 190, 18, Tema.METIN);
                yaziOrta("Yeni kıyafet", O18, x + 167, y + 230, Tema.METIN);
                continue;
            }
            final int k = i;
            boolean aktif = a.aktifKiyafet == i;
            boolean u = alan("kiy" + i, x, y, 335, 436, () -> { a.aktifKiyafet = k; a.kaydet(); });
            yuvarlak(x, y, 335, 436, 14, u ? 0x60182412 : 0x48101A0C);
            yuvarlakCerceve(x, y, 335, 436, 14, aktif ? 2 : 1, aktif ? Tema.ALTIN : 0x30FFFFFF);
            yuvarlak(x + 22, y + 23, 291, 291, 10, 0x40000000);
            Map<Kategori, Esya> m = Kozmetik.coz(a.kiyafetler.get(i));
            Onizleme.ESYALAR.put(-300 - i, m);
            PlayerSkin s = m.containsKey(Kategori.PELERIN) ? Pelerin.taki(skin, m.get(Kategori.PELERIN)) : skin;
            oyuncu(x + 22, y + 30, x + 313, y + 314, 128, -15, 8, -300 - i, s);
            yazi("Kıyafet #" + (i + 1), O18, x + 22, y + 336, Tema.METIN);
            yazi(m.size() + " eşya", Y16, x + 22, y + 365, 0xFF9A9F8C);
            kutu(x + 1, y + 392, 333, 1, 0x26FFFFFF);
            yaziOrta(aktif ? "Giyili" : "Giy", O17, x + 167, y + 414, aktif ? Tema.ALTIN2 : Tema.METIN);
        }
        g.disableScissor();
    }

    private void yeniKiyafet() {
        Ayarlar a = Ayarlar.al();
        a.kiyafetler.add(new HashMap<>());
        a.aktifKiyafet = a.kiyafetler.size() - 1;
        a.kaydet();
    }

    private void skinSekmesi() {
        int x = 50, y = 310;
        yuvarlak(x, y, 700, 436, 14, 0x48101A0C);
        yuvarlakCerceve(x, y, 700, 436, 14, 1, 0x30FFFFFF);
        yuvarlak(x + 22, y + 23, 291, 391, 10, 0x40000000);
        oyuncu(x + 22, y + 40, x + 313, y + 410, 180, -15, 8, -400, Skin.al());
        yazi("Skinin", O22, x + 340, y + 50, Tema.METIN);
        yazi("Skinin Minecraft hesabına bağlıdır.", Y16, x + 340, y + 95, 0xFFB9BCAD);
        yazi("Değiştirmek için minecraft.net'te skin", Y16, x + 340, y + 122, 0xFFB9BCAD);
        yazi("yükle; Los Lagos bir sonraki açılışta alır.", Y16, x + 340, y + 149, 0xFFB9BCAD);
        dugmeAltin("skinweb", x + 340, y + 200, 300, 44, null, "minecraft.net'te aç", O17,
                () -> Util.getPlatform().openUri(URI.create("https://www.minecraft.net/msaprofile/mygames/editskin")));
    }

    // ------------------------------------------------------------ sağ panel: kıyafet + büyük 3D karakter
    private void kiyafetPaneli() {
        Ayarlar a = Ayarlar.al();
        a.giyilen();
        simgeKutuX("onceki", 1470, "geri20", () -> { a.aktifKiyafet = (a.aktifKiyafet - 1 + a.kiyafetler.size()) % a.kiyafetler.size(); a.kaydet(); });
        panel(1520, 208, 249, 39, 8, 0x12FFFFFF, 0x40FFFFFF);
        yaziOrta("Kıyafet #" + (a.aktifKiyafet + 1), O17, 1644, 228, Tema.METIN);
        simgeKutuX("sonraki", 1781, "ileri20", () -> { a.aktifKiyafet = (a.aktifKiyafet + 1) % a.kiyafetler.size(); a.kaydet(); });
        simgeKutuX("ekle", 1831, "arti", this::yeniKiyafet);

        int py = 264, ph = altSinir() - py;
        yuvarlak(1470, py, 399, ph, 16, 0x48101A0C);
        yuvarlakCerceve(1470, py, 399, ph, 16, 1, 0x30FFFFFF);
        Map<Kategori, Esya> m = Kozmetik.coz(a.giyilen());
        yazi("Kıyafet #" + (a.aktifKiyafet + 1), O18, 1492, py + 34, Tema.METIN);
        yazi(m.isEmpty() ? "Kıyafet" : m.size() + " eşya giyili", Y15, 1492, py + 60, 0xFF9A9F8C);
        Onizleme.ESYALAR.put(-3, m);
        PlayerSkin s = Skin.al();
        if (m.containsKey(Kategori.PELERIN)) s = Pelerin.taki(s, m.get(Kategori.PELERIN));
        alanlar.add(new Alan("panel3d", 1470, py + 80, 399, ph - 80, () -> surukluyor = true));
        oyuncu(1480, py + 90, 1860, py + ph - 20, Math.min(270, (ph - 120) / 2f), donusSag, 6, -3, s);
        if (bildirim != null) {
            if (System.currentTimeMillis() - bildirimZamani > 3500) bildirim = null;
            else {
                int w = en(bildirim, Y15) + 40, x = 960 - w / 2;
                panel(x, 84, w, 44, 12, 0xEE0E1309, 0x8CB08A35);
                yazi(bildirim, Y15, x + 20, 106, Tema.METIN);
            }
        }
    }

    private void simgeKutuX(String id, int x, String ikon, Runnable is) {
        boolean u = alan(id, x, 208, 38, 39, is);
        panel(x, 208, 38, 39, 8, u ? 0x26FFFFFF : 0x12FFFFFF, 0x40FFFFFF);
        int b = ikon.equals("arti") ? 18 : 20;
        ikon(ikon, x + 19 - b / 2, 227 - b / 2, b, Tema.METIN);
    }

    // ------------------------------------------------------------ girdi
    @Override
    public boolean mouseScrolled(double x, double y, double sx, double sy) {
        hedefKaydirma -= (float) sy * 160f;
        if (hedefKaydirma < 0) hedefKaydirma = 0;
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean cift) {
        aramaOdak = false;
        return super.mouseClicked(e, cift);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
        if (surukluyor) {
            donusSag += (float) dx / k * 0.8f;
            return true;
        }
        return super.mouseDragged(e, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent e) {
        surukluyor = false;
        return super.mouseReleased(e);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        if (!aramaOdak) return super.charTyped(e);
        String s = e.codepointAsString();
        if (arama.length() < 40) arama += s;
        hedefKaydirma = 0;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (aramaOdak) {
            if (e.key() == GLFW.GLFW_KEY_BACKSPACE && !arama.isEmpty()) { arama = arama.substring(0, arama.length() - 1); return true; }
            if (e.key() == GLFW.GLFW_KEY_ESCAPE || e.key() == GLFW.GLFW_KEY_ENTER) { aramaOdak = false; return true; }
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public void onClose() {
        Ayarlar.al().kaydet();
        minecraft.setScreen(onceki);
    }
}
