package com.loslagos.client.ekran;

import com.loslagos.client.Ayarlar;
import com.loslagos.client.Medya;
import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.level.storage.LevelSummary;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;

/**
 * Los Lagos ana menüsü — OneClient ana menüsünün birebir düzeni (1920x1080 ölçüleriyle).
 * Farklar: kare köşeler, Türkçe yazılar, Los Lagos renkleri (koyu zeytin yeşili + altın).
 */
public class AnaMenu extends LosEkran {
    public static final String SURUM = "1.0";
    private static final String[] SEKMELER = {"Oyna", "Gardırop", "Mağaza", "Sosyal", "Haberler"};
    private static final String[] HABERLER = {
        "Los Lagos Client 1.0 yayında: yeni ana menü ve gardırop",
        "Gardırop: yüzlerce ücretsiz kozmetik (pelerin, kanat, şapka…)",
        "Zoomify ile yumuşak yakınlaştırma (C tuşu)",
        "Tanıtım: her özelliğin açık / kapalı farkını gör",
    };

    private Supplier<PlayerSkin> skin;
    /** Geliştirici karşılaştırması: arayüz çizilmez, yalnız arka plan + karakter. */
    public boolean yalnizKarakter;
    private List<LevelSummary> dunyalar = List.of();
    private final List<ServerData> sunucular = new ArrayList<>();
    private boolean yuklendi;
    /** null, "bildirim", "daha", "haber" */
    private String acikMenu;
    private String bildirim;
    private long bildirimZamani;

    public AnaMenu() {
        super(Component.literal("Los Lagos"));
    }

    private boolean cok() {
        return Ayarlar.al().sonSekmeCok;
    }

    @Override
    protected void init() {
        if (!Ayarlar.al().tanitimGoruldu) {
            minecraft.setScreen(new Tanitim(this));
            return;
        }
        super.init();
        skin = com.loslagos.client.Skin.tedarik();
        if (!yuklendi) {
            yuklendi = true;
            try {
                var ks = minecraft.getLevelSource();
                ks.loadLevelSummaries(ks.findLevelCandidates()).thenAccept(l -> {
                    List<LevelSummary> s = new ArrayList<>(l);
                    s.removeIf(LevelSummary::isDisabled);
                    s.sort(Comparator.comparingLong(LevelSummary::getLastPlayed).reversed());
                    dunyalar = s;
                });
            } catch (Exception ignored) {
            }
            try {
                ServerList liste = new ServerList(minecraft);
                liste.load();
                for (int i = 0; i < liste.size(); i++) sunucular.add(liste.get(i));
            } catch (Exception ignored) {
            }
        }
    }

    /** Ekranın ortasına bağlı öğeler için dikey ölçek (16:9'da aynı kalır). */
    private int orta(int y) {
        return Math.round(y * H / 1080f);
    }

    /** Alta bağlı öğeler. */
    private int alt(int y) {
        return H - (1080 - y);
    }

    private void bildir(String s) {
        bildirim = s;
        bildirimZamani = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        super.renderBackground(g, mx, my, tick);
        // OneClient'taki gibi: üst ve altta koyulaşma, genel hafif karartma
        if (yalnizKarakter) return;
        g.fill(0, 0, width, height, 0x22000000);
        g.fillGradient(0, 0, width, gx(150), 0xB0060904, 0x00060904);
        g.fillGradient(0, height - gx(260), width, height, 0x00060904, 0x80060904);
    }

    @Override
    protected void ciz(GuiGraphics g) {
        karakter();
        if (yalnizKarakter) { adEtiketi(); return; }
        parcaciklar();
        ustCubuk();
        adEtiketi();
        medyaKarti();
        sosyalCubugu();
        hesapKarti();
        simgeGrubu();
        sagPanel();
        altSatir();
    }

    // ---------------------------------------------------------------- üst çubuk
    private void ustCubuk() {
        resim("logo", 34, 23, 34);
        int x = 80;
        for (char c : "LOS LAGOS".toCharArray()) {
            String s = String.valueOf(c);
            yazi(s, LOGO, x, 40, Tema.METIN);
            x += en(s, LOGO) + 3;
        }

        // Sekmeler: grup 960'a ortalı, aralık 33
        int bosluk = 33, toplam = -bosluk;
        for (String s : SEKMELER) toplam += en(s, O17) + bosluk;
        int sx = 960 - toplam / 2;
        for (int i = 0; i < SEKMELER.length; i++) {
            String s = SEKMELER[i];
            int w = en(s, O17);
            final int idx = i;
            boolean ust = alan("sekme" + i, sx - 8, 22, w + 16, 38, () -> sekmeTikla(idx));
            int renk = i == 0 ? Tema.METIN : (ust ? 0xFFD9D9CC : Tema.SOLUK);
            yazi(s, O17, sx, 40, renk);
            if (i == 0) yuvarlak(sx, 58, w, 3, 1, Tema.ALTIN);
            if (i == 3 && com.loslagos.client.Sosyal.bekleyenIstek() > 0) daire(sx + w + 5, 33, 3, Tema.ALTIN);
            sx += w + bosluk;
        }

        // Sağ simgeler
        String[] ikonlar = {"sohbet", "zil", "kaydirici", "disli", "nokta3"};
        Runnable[] isler = {
            () -> minecraft.setScreen(new SosyalEkrani(this)),
            () -> acikMenu = "bildirim".equals(acikMenu) ? null : "bildirim",
            () -> minecraft.setScreen(new AyarEkrani(this)),
            () -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)),
            () -> acikMenu = "daha".equals(acikMenu) ? null : "daha",
        };
        for (int i = 0; i < ikonlar.length; i++) {
            simgeDugme("ust" + i, ikonlar[i], 1406 + i * 51, 40, 24, isler[i]);
        }
        String ad = minecraft.getUser().getName();
        yaziSag(ad, O17, 1727, 40, Tema.METIN);
        yuvarlak(1738, 17, 46, 46, 9, 0x40FFFFFF);
        PlayerFaceRenderer.draw(g, skin.get(), 1740, 19, 42);
        simgeDugme("tamekran", "tamekran", 1814, 40, 24, () -> minecraft.getWindow().toggleFullScreen());
        simgeDugme("kapat", "kapat", 1865, 40, 24, () -> minecraft.stop());
    }

    private void simgeDugme(String id, String ikon, int cx, int cy, int boyut, Runnable is) {
        boolean ust = alan(id, cx - 19, cy - 19, 38, 38, is);
        if (ust) yuvarlak(cx - 19, cy - 19, 38, 38, 8, 0x26FFFFFF);
        ikon(ikon, cx - boyut / 2, cy - boyut / 2, boyut, ust ? 0xFFFFFFFF : 0xFFE4E4DC);
    }

    private void sekmeTikla(int i) {
        switch (i) {
            case 1, 2 -> minecraft.setScreen(new Gardirop(this));
            case 3 -> minecraft.setScreen(new SosyalEkrani(this));
            case 4 -> acikMenu = "haber".equals(acikMenu) ? null : "haber";
            default -> {}
        }
    }

    // ---------------------------------------------------------------- ortadaki karakter
    /**
     * Karakter, arka plan resmindeki yerine (takvimin önü, karın üstü) oyundaki kamera açısıyla çizilir:
     * kendi skini, gardıroptaki kıyafeti, rahat duruş, başı kameraya kalkık. Değerler arka plan resminin 1920x1080 düzleminde.
     * { ayak x, ayak y, ölçek (piksel/blok; isim etiketi ve gölge için), -, -, -, -, parlaklık, mavilik }
     */
    public static float[] KARAKTER = {1078, 692, 114, 0, 0, 0, 0, 1.05f, 0.93f};
    static {
        String e = System.getenv("LOSLAGOS_KARAKTER");
        if (e != null && !e.isBlank()) { String[] p = e.split(","); for (int i = 0; i < p.length && i < KARAKTER.length; i++) KARAKTER[i] = Float.parseFloat(p[i].trim()); }
    }

    /** Karakter resminin çarpılacağı renk: gece, ay ışığı (hafif mavi). */
    public static int karakterRengi() {
        float p = KARAKTER[7], m = KARAKTER[8];
        int r = Math.min(255, Math.round(255 * p * (2 - m))), gr = Math.min(255, Math.round(255 * p)), b = Math.min(255, Math.round(255 * p * m));
        return 0xFF000000 | (r << 16) | (gr << 8) | b;
    }

    private void karakter() {
        float[] c = KARAKTER;
        var kiyafet = com.loslagos.client.kozmetik.Kozmetik.coz(Ayarlar.al().giyilen());
        com.loslagos.client.kozmetik.Onizleme.ESYALAR.put(-2, kiyafet);
        PlayerSkin s = skin.get();
        var p = kiyafet.get(com.loslagos.client.kozmetik.Kozmetik.Kategori.PELERIN);
        if (p != null) s = com.loslagos.client.kozmetik.Pelerin.taki(s, p);
        float o = arkaOran();
        float ax = arkaX(c[0]), ay = arkaY(c[1]), olcek = c[2] * o;
        // karda yumuşak temas gölgesi (shader gölgesi gibi)
        int gw = Math.round(64 * o), gh = Math.round(16 * o);
        for (int i = 0; i < 6; i++)
            yuvarlak(Math.round(ax - gw / 2f + i * 5 * o), Math.round(ay - gh / 2f + i * o), Math.round(gw - i * 10 * o), Math.round(gh - i * 2 * o), Math.round((gh - i * 2 * o) / 2), 0x22080C18);
        // Karakter oyun kamerasıyla (GuiEntityRendererMixin) çizilir; kutu yalnız çizim alanı, resim düzleminde karakterin çevresi.
        int x0 = Math.round(arkaX(c[0] - 190)), y0 = Math.round(arkaY(c[1] - 300)), x1 = Math.round(arkaX(c[0] + 190)), y1 = Math.round(arkaY(c[1] + 60));
        oyuncu(x0, y0, x1, y1, olcek, com.loslagos.client.MenuDunyasi.OYAW - 180f, 0, -2, s, 0xF000F0, -14f, com.loslagos.client.MenuDunyasi.OPITCH);
    }

    /** Canlı parçacıklar: yağan kar + hediye ve ağaç çevresinde yanıp sönen parıltılar (arka plan resmindeki yerlerinde). */
    private void parcaciklar() {
        if (Ayarlar.al().azaltilmisHareket) return;
        double t = (System.currentTimeMillis() % 10_000_000L) / 1000.0;
        for (int i = 0; i < 80; i++) {
            double hiz = 22 + (i * 37 % 29);
            double x = (i * 197.3) % 1920 + Math.sin(t * 0.7 + i) * 22;
            double y = ((t * hiz + i * 131.7) % (H + 40)) - 20;
            int b = 2 + (i % 3);
            int a = 0x55 + (i % 4) * 0x16;
            kutu((int) x, (int) y, b, b, (a << 24) | 0xEEF4FF);
        }
        // ağaçtaki süsler ve hediye kutusu çevresi (arka plan resmi koordinatları)
        int[][] nokta = {{700, 400}, {722, 440}, {690, 470}, {735, 500}, {705, 525}, {745, 455}, {680, 510},
            {760, 470}, {900, 470}, {720, 560}, {955, 520}, {790, 455}, {1125, 400}, {1140, 455}};
        for (int i = 0; i < nokta.length; i++) {
            double f = (Math.sin(t * 2.6 + i * 1.7) + 1) / 2;
            if (f < 0.35) continue;
            int x = Math.round(arkaX(nokta[i][0])), y = Math.round(arkaY(nokta[i][1]));
            int s = 2 + (int) (f * 5), a = (int) (f * 230);
            int renk = i % 3 == 0 ? 0xFFE9A0 : (i % 3 == 1 ? 0xFFFFFF : 0xFFD27A);
            daire(x, y, s + 3, ((a / 5) << 24) | renk);
            kutu(x - s, y, s * 2 + 1, 1, (a << 24) | renk);
            kutu(x, y - s, 1, s * 2 + 1, (a << 24) | renk);
            kutu(x - 1, y - 1, 3, 3, (a << 24) | 0xFFFFFF);
        }
    }

    /** Minecraft isim etiketi görünümü: piksel yazı, yarı saydam koyu zemin, karakterin başının üstünde. */
    private void adEtiketi() {
        String ad = minecraft.getUser().getName();
        float[] c = KARAKTER;
        float olcek = c[2] * arkaOran();
        float o = 2.6f * arkaOran();
        int w = font.width(ad);
        g.pose().pushMatrix();
        g.pose().translate(arkaX(c[0]), arkaY(c[1]) - 2.04f * olcek);
        g.pose().scale(o, o);
        g.fill(-w / 2 - 1, -1, w / 2 + 1, 8, 0x40000000);
        g.drawString(font, ad, -w / 2, 0, 0xFFFFFFFF, false);
        g.pose().popMatrix();
    }
    // ---------------------------------------------------------------- sol alt
    private void medyaKarti() {
        Medya.guncelle();
        int y0 = alt(755);
        panel(35, y0, 454, 145, 18, 0xC4141A10, 0x45FFFFFF);
        int ky = y0 + 13;
        if (Medya.var && Medya.kapakVar) {
            g.blit(Medya.KAPAK, 48, ky, 48 + 78, ky + 78, 0f, 1f, 0f, 1f);
        } else {
            yuvarlak(48, ky, 78, 78, 10, 0xFF1E2716);
            ikon("muzik", 48 + 16, ky + 16, 46, Medya.var ? Tema.ALTIN : 0xFF8A9278);
        }
        String baslik = Medya.var ? Medya.baslik : "Şu an bir şey çalmıyor";
        String alt = Medya.var ? (Medya.sanatci.isEmpty() ? Medya.kaynak
                : Medya.sanatci + (Medya.kaynak.isEmpty() ? "" : " · " + Medya.kaynak))
                : "Müzik ya da video açınca burada görünür";
        yazi(kisalt(baslik, O16, 280), O16, 139, y0 + 38, Tema.METIN);
        yazi(kisalt(alt, Y15, 280), Y15, 139, y0 + 66, 0xFFD2D2C8);

        boolean ust = alan("oynat", 434, y0 + 31, 42, 42, () -> Medya.komut("oynat_durdur"));
        daire(455, y0 + 52, 21, ust ? Tema.ALTIN2 : Tema.ALTIN);
        ikon(Medya.var && Medya.oynuyor ? "durdur" : "oynat", Medya.var && Medya.oynuyor ? 446 : 448, y0 + 43, 18, 0xFF12170C);

        int by = y0 + 116;
        boolean u1 = alan("onceki", 54, by - 11, 22, 22, () -> Medya.komut("onceki"));
        ikon("onceki", 58, by - 7, 14, u1 ? 0xFFFFFFFF : 0xFF8F9484);
        double sure = Medya.var ? Medya.sure : 0, konum = Medya.var ? Medya.anlikKonum() : 0;
        yazi(Medya.sureYaz(konum), Y13, 92, by, 0xFFD2D2C8);
        yuvarlak(131, by - 2, 259, 4, 2, 0x40FFFFFF);
        if (sure > 0) yuvarlak(131, by - 2, Math.max(4, (int) (259 * Math.min(1, konum / sure))), 4, 2, Tema.ALTIN);
        yazi(Medya.sureYaz(sure), Y13, 400, by, 0xFFD2D2C8);
        boolean u2 = alan("sonraki", 448, by - 11, 22, 22, () -> Medya.komut("sonraki"));
        ikon("sonraki", 452, by - 7, 14, u2 ? 0xFFFFFFFF : 0xFF8F9484);
    }

    private void sosyalCubugu() {
        int y = alt(913);
        boolean ust = alan("sosyal", 35, y, 454, 59, () -> minecraft.setScreen(new SosyalEkrani(this)));
        panel(35, y, 454, 59, 16, ust ? 0xC81C2416 : 0xB8141A10, 0x30FFFFFF);
        ikon("mesaj", 47, y + 20, 20, 0xFFE4E4DC);
        yazi("Sosyal'i açmak için Enter'a bas", Y15, 77, y + 30, 0xFFE4E4DC);
    }

    private void hesapKarti() {
        int y = alt(985);
        panel(35, y, 261, 60, 16, 0xC4141A10, 0x30FFFFFF);
        PlayerFaceRenderer.draw(g, skin.get(), 47, y + 12, 36);
        yazi(minecraft.getUser().getName(), O17, 93, y + 19, Tema.METIN);
        yazi("Sen", Y14, 93, y + 44, 0xFFB9BCAD);
        simgeDugme("arkadas", "arkadas", 263, y + 30, 22, () -> minecraft.setScreen(new SosyalEkrani(this)));
    }

    private void ekranGoruntuleri() {
        try {
            Path p = minecraft.gameDirectory.toPath().resolve("screenshots");
            Files.createDirectories(p);
            Util.getPlatform().openPath(p);
        } catch (Exception ignored) {
        }
    }

    private void simgeGrubu() {
        int y = alt(985);
        panel(318, y, 171, 60, 16, 0xC4141A10, 0x30FFFFFF);
        simgeDugme("haber2", "hediye", 347, y + 30, 26, () -> acikMenu = "haber".equals(acikMenu) ? null : "haber");
        if (!Ayarlar.al().haberlerOkundu) {
            daire(358, y + 13, 10, Tema.ALTIN);
            yaziOrta(String.valueOf(HABERLER.length), K13, 358, y + 13, 0xFF12170C);
        }
        simgeDugme("resim", "resim", 404, y + 30, 22, this::ekranGoruntuleri);
        simgeDugme("ses", "ses", 460, y + 30, 22, () -> minecraft.setScreen(new SoundOptionsScreen(this, minecraft.options)));
    }

    // ---------------------------------------------------------------- sağ alt panel
    private void sagPanel() {
        int y0 = alt(640);
        int x0 = 1467;
        yuvarlak(x0, y0, 418, 405, 22, 0xD60E1309);
        yuvarlakCerceve(x0, y0, 418, 405, 22, 2, 0x8CB08A35);

        panel(1481, y0 + 13, 389, 38, 10, 0xC8070A05, 0x30FFFFFF);
        boolean cok = cok();
        boolean u1 = alan("tek", 1484, y0 + 16, 191, 32, () -> sekmeSec(false));
        boolean u2 = alan("cok", 1677, y0 + 16, 190, 32, () -> sekmeSec(true));
        if (!cok) yuvarlak(1484, y0 + 16, 191, 32, 8, Tema.ALTIN);
        else if (u1) yuvarlak(1484, y0 + 16, 191, 32, 8, 0x18FFFFFF);
        if (cok) yuvarlak(1677, y0 + 16, 190, 32, 8, Tema.ALTIN);
        else if (u2) yuvarlak(1677, y0 + 16, 190, 32, 8, 0x18FFFFFF);
        yaziOrta("Tek oyunculu", O17, 1580, y0 + 32, !cok ? 0xFF12170C : Tema.SOLUK);
        yaziOrta("Çok oyunculu", O17, 1772, y0 + 32, cok ? 0xFF12170C : Tema.SOLUK);

        panel(1481, y0 + 97, 113, 112, 12, 0x8C070A05, 0x40FFFFFF);
        ikon(cok ? "dunya" : "kup", 1538 - 23, y0 + 153 - 23, 46, Tema.METIN);
        String baslik, altYazi, kucukDugme;
        Runnable kucukIs;
        boolean yeni;
        if (cok) {
            if (sunucular.isEmpty()) {
                baslik = "Henüz sunucu yok";
                altYazi = "Başlamak için bir sunucu ekle";
                kucukDugme = "Sunucu ekle";
                yeni = true;
                kucukIs = () -> minecraft.setScreen(new JoinMultiplayerScreen(this));
            } else {
                ServerData s = sunucular.get(0);
                baslik = s.name;
                altYazi = s.ip;
                kucukDugme = "Bağlan";
                yeni = false;
                kucukIs = () -> { ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(s.ip), s, false, null); };
            }
        } else {
            if (dunyalar.isEmpty()) {
                baslik = "Henüz dünya yok";
                altYazi = "Başlamak için bir dünya oluştur";
                kucukDugme = "Dünya oluştur";
                yeni = true;
                kucukIs = () -> minecraft.setScreen(new SelectWorldScreen(this));
            } else {
                LevelSummary d = dunyalar.get(0);
                baslik = d.getLevelName();
                altYazi = "Son oynanış: " + onceYaz(d.getLastPlayed());
                kucukDugme = "Oyna";
                yeni = false;
                kucukIs = () -> { minecraft.createWorldOpenFlows().openWorld(d.getLevelId(), () -> minecraft.setScreen(this)); };
            }
        }
        yazi(kisalt(baslik, O28, 256), O28, 1614, y0 + 112, Tema.METIN);
        yazi(kisalt(altYazi, Y15, 256), Y15, 1614, y0 + 150, 0xFFCFCFC4);
        int dw = (yeni ? 48 : 20) + en(kucukDugme, Y15) + 20;
        boolean u3 = alan("kucuk", 1614, y0 + 174, dw, 38, kucukIs);
        panel(1614, y0 + 174, dw, 38, u3 ? 0x30FFFFFF : 0x10FFFFFF, 0x66FFFFFF);
        if (yeni) ikon("arti", 1633, y0 + 184, 18, Tema.METIN);
        yazi(kucukDugme, Y15, 1614 + (yeni ? 48 : 20), y0 + 193, Tema.METIN);

        String buyuk = cok ? "Sunucu seç" : "Dünya seç";
        boolean u4 = alan("buyuk", 1480, y0 + 252, 391, 72,
                () -> minecraft.setScreen(cok ? new JoinMultiplayerScreen(this) : new SelectWorldScreen(this)));
        yuvarlak(1480, y0 + 252, 391, 72, 12, u4 ? Tema.ALTIN2 : Tema.ALTIN);
        yaziOrta(buyuk, O28, 1675, y0 + 288, 0xFF12170C);

        kutu(x0 + 2, y0 + 338, 414, 1, 0x40FFFFFF);
        int sayi = cok ? sunucular.size() : dunyalar.size();
        yazi(sayi + " kayıtlı", Y15, 1480, y0 + 372, 0xFFE4E4DC);
        String tum = cok ? "Tüm sunucular" : "Tüm dünyalar";
        int tw = 18 + en(tum, Y15) + 10 + 18 + 14;
        int tx = 1871 - tw;
        boolean u5 = alan("tum", tx, y0 + 352, tw, 41,
                () -> minecraft.setScreen(cok ? new JoinMultiplayerScreen(this) : new SelectWorldScreen(this)));
        panel(tx, y0 + 352, tw, 41, u5 ? 0x30FFFFFF : 0x10FFFFFF, 0x66FFFFFF);
        yazi(tum, Y15, tx + 18, y0 + 372, Tema.METIN);
        ikon("ok", tx + tw - 32, y0 + 363, 18, Tema.METIN);
    }

    private void sekmeSec(boolean cok) {
        if (cok() != cok) cal(SES_SEKME, 1f, 0.5f);
        Ayarlar a = Ayarlar.al();
        a.sonSekmeCok = cok;
        a.kaydet();
    }

    private static String onceYaz(long zaman) {
        long dk = (System.currentTimeMillis() - zaman) / 60000;
        if (dk < 1) return "az önce";
        if (dk < 60) return dk + " dakika önce";
        if (dk < 60 * 24) return (dk / 60) + " saat önce";
        return (dk / 1440) + " gün önce";
    }

    // ---------------------------------------------------------------- alt satır
    private void altSatir() {
        int y = alt(1063);
        resim("logo-kucuk", 33, y - 9, 18);
        int x = 61;
        for (char c : "LOS LAGOS".toCharArray()) {
            String s = String.valueOf(c);
            yazi(s, K13, x, y, Tema.METIN);
            x += en(s, K13) + 1;
        }
        x += 10;
        String surum = "Fabric " + net.minecraft.SharedConstants.getCurrentVersion().name();
        yazi(surum, Y13, x, y, 0xFF8A8F7E);
        x += en(surum, Y13) + 10;
        yazi("Los Lagos Client " + SURUM, Y13, x, y, 0xFF8A8F7E);
        yaziSag("Telif hakkı Mojang AB. Dağıtmayın!", Y13, 1885, y, 0xFF8A8F7E);
    }

    // ---------------------------------------------------------------- açılır menüler + bildirim
    @Override
    protected void ustKatman(GuiGraphics g) {
        if (bildirim != null) {
            if (System.currentTimeMillis() - bildirimZamani > 3500) bildirim = null;
            else {
                int w = en(bildirim, Y15) + 40;
                int x = 960 - w / 2;
                panel(x, 84, w, 44, 12, 0xEE0E1309, 0x8CB08A35);
                yazi(bildirim, Y15, x + 22, 106, Tema.METIN);
            }
        }
        if (acikMenu == null) return;
        switch (acikMenu) {
            case "bildirim" -> {
                int x = 1457 - 150, y = 66;
                panel(x, y, 300, 120, 14, 0xF00E1309, 0x8CB08A35);
                yazi("Bildirimler", O17, x + 18, y + 26, Tema.METIN);
                kutu(x + 1, y + 48, 298, 1, 0x30FFFFFF);
                yaziOrta("Yeni bildirim yok", Y15, x + 150, y + 84, Tema.SOLUK);
                alan("menu-ic", x, y, 300, 120, () -> {});
            }
            case "daha" -> {
                String[] ad = {"Client ayarları", "Tanıtımı tekrar göster", "Ekran görüntüleri", "Oyundan çık"};
                Runnable[] is = {
                    () -> minecraft.setScreen(new AyarEkrani(this)),
                    () -> minecraft.setScreen(new Tanitim(this)),
                    this::ekranGoruntuleri,
                    () -> minecraft.stop(),
                };
                int w = 260, x = 1610 + 19 - w, y = 66;
                panel(x, y, w, 16 + ad.length * 44, 14, 0xF00E1309, 0x8CB08A35);
                for (int i = 0; i < ad.length; i++) {
                    final int n = i;
                    boolean u = alan("daha" + i, x + 8, y + 8 + i * 44, w - 16, 44, () -> { acikMenu = null; is[n].run(); });
                    if (u) yuvarlak(x + 8, y + 8 + i * 44, w - 16, 44, 8, 0x22FFFFFF);
                    yazi(ad[i], Y15, x + 22, y + 30 + i * 44, i == 3 ? 0xFFE8806A : Tema.METIN);
                }
            }
            case "haber" -> {
                Ayarlar a = Ayarlar.al();
                if (!a.haberlerOkundu) { a.haberlerOkundu = true; a.kaydet(); }
                int w = 560, x = 960 - w / 2, y = 80, h = 70 + HABERLER.length * 40;
                panel(x, y, w, h, 14, 0xF00E1309, 0x8CB08A35);
                yazi("Haberler", O20, x + 22, y + 32, Tema.METIN);
                kutu(x + 1, y + 58, w - 2, 1, 0x30FFFFFF);
                for (int i = 0; i < HABERLER.length; i++) {
                    daire(x + 25, y + 85 + i * 40, 3, Tema.ALTIN);
                    yazi(kisalt(HABERLER[i], Y15, w - 70), Y15, x + 40, y + 85 + i * 40, Tema.METIN);
                }
                alan("menu-ic", x, y, w, h, () -> {});
            }
            default -> {}
        }
    }

    @Override
    protected boolean bosTiklama(double x, double y) {
        if (acikMenu != null) {
            acikMenu = null;
            return true;
        }
        return false;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (e.key() == GLFW.GLFW_KEY_ENTER || e.key() == GLFW.GLFW_KEY_KP_ENTER) {
            minecraft.setScreen(new SosyalEkrani(this));
            return true;
        }
        if (e.key() == GLFW.GLFW_KEY_ESCAPE && acikMenu != null) {
            acikMenu = null;
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
