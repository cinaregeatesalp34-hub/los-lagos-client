package com.loslagos.client.kozmetik;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Los Lagos gardırop kataloğu: tamamen kendi (kodla üretilen) modellerimiz, hepsi ücretsiz.
 * Her eşya = şekil × renk. Model küplerden oluşur (piksel birimi, oyuncu kemiğine göre).
 */
public final class Kozmetik {
    private Kozmetik() {}

    public enum Kategori {
        PELERIN("Pelerinler", true), SIRT("Sırt", true), ELDIVEN("Eldivenler", false),
        SAPKA("Şapka", false), GOZLUK("Gözlük", false), AURA("Aura", false), AYAKKABI("Ayakkabı", false),
        OMUZLUK("Omuzluk", false), EMOTE("Emotes", false);

        public final String ad;
        /** Kartta oyuncu arkadan gösterilsin mi */
        public final boolean arkadan;

        Kategori(String ad, boolean arkadan) { this.ad = ad; this.arkadan = arkadan; }
    }

    /** Kemikler */
    public static final int KAFA = 0, GOVDE = 1, SAG_KOL = 2, SOL_KOL = 3, SAG_BACAK = 4, SOL_BACAK = 5;

    public record Esya(String id, String ad, Kategori kategori, int sekil, int a, int b, boolean yeni, boolean populer) {}

    /** Döndürülebilir küp: pivot + açı (derece), kutu pivota göre. */
    public record Kup(int kemik, float px, float py, float pz, float rx, float ry, float rz,
                      float x, float y, float z, float w, float h, float d, int renk, int malzeme) {
        Kup malzemeyle(int m) { return new Kup(kemik, px, py, pz, rx, ry, rz, x, y, z, w, h, d, renk, m); }
    }

    /** textures/kozmetik/malzeme/<ad>.png (araclar/malzemeler.py); Kup.malzeme bu dizinin sırası. */
    public static final String[] MALZEME = {"kumas", "orgu", "deri", "metal", "altin", "cam", "kurk", "kristal", "plastik"};
    static final int KUMAS = 0, ORGU = 1, DERI = 2, METAL = 3, ALTIN_M = 4, CAM = 5, KURK = 6, KRISTAL = 7, PLASTIK = 8;

    // ------------------------------------------------------------ renkler
    record Renk(String ad, int rgb) {}

    static final Renk GECE = new Renk("Gece Mavisi", 0x1F2E4D), ZEYTIN = new Renk("Zeytin", 0x4B5A2A),
            ALTIN = new Renk("Altın", 0xD8A93C), BORDO = new Renk("Bordo", 0x6E1E2A), KOMUR = new Renk("Kömür", 0x2A2A2E),
            KAR = new Renk("Kar Beyazı", 0xE8E8E4), BAKIR = new Renk("Bakır", 0xB0643A), ZUMRUT = new Renk("Zümrüt", 0x1E7A4E),
            LAVANTA = new Renk("Lavanta", 0x8E7CC3), KUM = new Renk("Kum", 0xC8B48A), OKYANUS = new Renk("Okyanus", 0x2A7AB0),
            KIZIL = new Renk("Kızıl", 0xB8302A), GUMUS = new Renk("Gümüş", 0xA8ACB0), GUL = new Renk("Gül", 0xC86A7A);

    private static final Renk[] ALTI = {GECE, KOMUR, BORDO, ZUMRUT, ALTIN, KAR};
    private static final Renk[] ALTI2 = {OKYANUS, KIZIL, LAVANTA, BAKIR, ZEYTIN, GUMUS};

    public static final List<Esya> HEPSI;
    public static final Map<String, Esya> KIMLIK = new LinkedHashMap<>();

    // ------------------------------------------------------------ şekil adları
    static final String[] SAPKA = {"Silindir Şapka", "Bere", "Kasket", "Yılbaşı Şapkası", "Taç", "Kovboy Şapkası", "Kulaklık", "Bandana"};
    static final String[] GOZLUK = {"Klasik Gözlük", "Güneş Gözlüğü", "Kayak Gözlüğü", "Monokl", "Pilot Gözlüğü", "Siber Vizör"};
    static final String[] KANAT = {"Melek Kanadı", "Yarasa Kanadı", "Kelebek Kanadı", "Kristal Kanat", "Mekanik Kanat", "Ejderha Kanadı"};
    static final String[] SIRT = {"Sırt Çantası", "Kılıç", "Okluk", "Kalkan", "Gitar", "Jetpack"};
    static final String[] ELDIVEN = {"Deri Eldiven", "Parmaksız Eldiven", "Zırh Eldiveni", "Bileklik", "Kol Bandı", "Pençe"};
    static final String[] AURA = {"Hale", "Yörünge Küpleri", "Kar Taneleri", "Yıldız Halkası", "Kıvılcım", "Kristal Taç"};
    static final String[] AYAKKABI = {"Bot", "Spor Ayakkabı", "Uzun Çizme", "Kar Botu", "Paten", "Sandalet"};
    static final String[] OMUZLUK = {"Zırh Omuzluk", "Kürk Omuzluk", "Apolet", "Dikenli Omuzluk", "Kristal Omuzluk", "Yaprak Omuzluk"};
    /** araclar/pelerinler.py ile aynı sıra (textures/kozmetik/pelerin/pNN.png) */
    static final String[] PELERIN = {"Creeper", "Altın Kazma", "Elmas", "Mor Kalp", "Yıldız", "Hilal", "Güneş", "Kar Tanesi", "Yılbaşı Çamı",
        "Alev", "Şimşek", "Kraliyet", "Melodi", "Göz", "Ender Küresi", "Mantar", "Balık", "Turuncu Kedi", "Tilki", "Arı", "Ametist", "Çapa",
        "Karlı Dağ", "Pasta", "Hediye", "Balkabağı", "Kardan Adam", "Enderman", "Los Lagos", "Kılıç"};
    static final String[][] EVCIL = {
        {"Turuncu Kedi", "Siyah Kedi", "Beyaz Kedi", "Tekir Kedi"},
        {"Kızıl Tilki", "Kutup Tilkisi", "Gümüş Tilki", "Çöl Tilkisi"},
        {"Penguen", "İmparator Penguen", "Mavi Penguen", "Bebek Penguen"},
        {"Yeşil Slime", "Mor Slime", "Altın Slime", "Buz Slime"},
        {"Bal Arısı", "Bombus Arısı", "Gece Arısı", "Altın Arı"},
        {"Kurbağa", "Ağaç Kurbağası", "Sıcak Kurbağa", "Kar Kurbağası"},
        {"Baykuş", "Kar Baykuşu", "Gece Baykuşu", "Peri Baykuşu"},
        {"Ördek", "Yaban Ördeği", "Lastik Ördek", "Altın Ördek"},
    };
    static final String[] EMOTE = {
        "El Salla", "Sol Elle Salla", "İki Elle Salla", "Alkış", "Asker Selamı", "İşaret Et", "Kollar Havada", "Yan Yana Dans",
        "Zafer", "Omuz Silk", "Düşünceli", "Reverans", "Yüzme Dansı", "Robot Dansı", "Yerinde Koşu", "Evet", "Hayır", "Esneme",
        "Isınma", "Gitar Çal", "Davul Çal", "Hey!", "Kollarını Kavuştur", "Selfie", "Kung-fu", "Meditasyon", "Uçak",
        "Tavuk Dansı", "Sallanma", "Kutlama"};

    static {
        List<Esya> l = new ArrayList<>();
        // Pelerinler: 30 farklı motif
        for (int s = 0; s < PELERIN.length; s++)
            l.add(new Esya("pelerin_" + s, PELERIN[s] + " Pelerini", Kategori.PELERIN, s, 0, 0, s == 8 || s == 26 || s == 24 || s >= 27, s < 4 || s == 28));
        sekilli(l, Kategori.SAPKA, SAPKA, "sapka");
        sekilli(l, Kategori.GOZLUK, GOZLUK, "gozluk");
        sekilli(l, Kategori.SIRT, SIRT, "sirt");
        sekilli(l, Kategori.ELDIVEN, ELDIVEN, "eldiven");
        sekilli(l, Kategori.AURA, AURA, "aura");
        sekilli(l, Kategori.AYAKKABI, AYAKKABI, "ayakkabi");
        sekilli(l, Kategori.OMUZLUK, OMUZLUK, "omuzluk");
        int[][] evcilRenk = {
            {0xE0872E, 0x2A2A2A, 0xEDEDED, 0x8A7A66}, {0xC85A1E, 0xF2F2F2, 0x9A9EA4, 0xD8B27A},
            {0x22252B, 0x2C3340, 0x2A5A9A, 0x7A8088}, {0x6FCB4F, 0x9A62D8, 0xE0B93C, 0x9ADCEC},
            {0xF0C030, 0xE8A020, 0x3A3A5A, 0xE8C860}, {0x5E9A3A, 0x3EB04A, 0xD86A2E, 0xDDEEF2},
            {0x7A5A3A, 0xEDEDED, 0x3A3040, 0xB08ACA}, {0xF2F2F2, 0x5A7A3A, 0xF2D23A, 0xE0B03C}};
        // Evcil hayvanlar kaldırıldı (Bay Stark'ın isteği)
        for (int s = 0; s < EMOTE.length; s++)
            l.add(new Esya("emote_" + s, EMOTE[s], Kategori.EMOTE, s, 0, 0, s >= 24, s < 4));
        HEPSI = Collections.unmodifiableList(l);
        for (Esya e : l) KIMLIK.put(e.id(), e);
    }

    private static void sekilli(List<Esya> l, Kategori k, String[] adlar, String on) {
        for (int s = 0; s < adlar.length; s++) {
            Renk[] r = (s % 2 == 0) ? ALTI : ALTI2;
            for (int c = 0; c < r.length; c++) {
                Renk a = r[c], b = ikincil(a);
                if (k == Kategori.SAPKA && s == 3) { // yılbaşı şapkası: kırmızı/yeşil/mavi… + beyaz kenar
                    Renk[] yb = {KIZIL, ZUMRUT, GECE, BORDO, ALTIN, LAVANTA};
                    a = yb[c];
                    b = KAR;
                }
                l.add(new Esya(on + "_" + s + "_" + c, a.ad + " " + adlar[s], k, s, 0xFF000000 | a.rgb, 0xFF000000 | b.rgb,
                        s >= adlar.length - 2 || (k == Kategori.SAPKA && s == 3), c == 0));
            }
        }
    }

    private static Renk ikincil(Renk a) {
        if (a == ALTIN || a == KUM) return KOMUR;
        if (a == KAR || a == GUMUS) return GECE;
        return ALTIN;
    }

    /** Kayıtlı kıyafeti (kategori adı → kimlik) eşyalara çevirir. */
    public static Map<Kategori, Esya> coz(Map<String, String> kiyafet) {
        Map<Kategori, Esya> r = new java.util.EnumMap<>(Kategori.class);
        if (kiyafet == null) return r;
        for (var g : kiyafet.entrySet()) {
            Esya e = KIMLIK.get(g.getValue());
            if (e != null) r.put(e.kategori(), e);
        }
        return r;
    }

    /** Bu render durumunda giyilen eşyalar (yerel oyuncu veya menü önizlemesi). */
    public static Map<Kategori, Esya> giyilenler(net.minecraft.client.renderer.entity.state.AvatarRenderState s) {
        if (s.id < 0) {
            Map<Kategori, Esya> m = Onizleme.ESYALAR.get(s.id);
            return m == null ? Map.of() : m;
        }
        var mc = net.minecraft.client.Minecraft.getInstance();
        if (mc.player != null && mc.player.getId() == s.id) return coz(com.loslagos.client.Ayarlar.al().giyilen());
        return Map.of();
    }

    public static List<Esya> kategoride(Kategori k) {
        List<Esya> r = new ArrayList<>();
        for (Esya e : HEPSI) if (e.kategori() == k) r.add(e);
        return r;
    }

    public static int sayi(Kategori k) {
        int n = 0;
        for (Esya e : HEPSI) if (e.kategori() == k) n++;
        return n;
    }

    // ------------------------------------------------------------ modeller
    private static int koyu(int c, float f) {
        int r = (int) (((c >> 16) & 255) * f), g = (int) (((c >> 8) & 255) * f), b = (int) ((c & 255) * f);
        return 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.min(255, b);
    }

    private static final class M {
        final List<Kup> l = new ArrayList<>();
        void k(int kemik, float x, float y, float z, float w, float h, float d, int c) {
            l.add(new Kup(kemik, 0, 0, 0, 0, 0, 0, x, y, z, w, h, d, c, 0));
        }
        void r(int kemik, float px, float py, float pz, float rx, float ry, float rz, float x, float y, float z, float w, float h, float d, int c) {
            l.add(new Kup(kemik, px, py, pz, rx, ry, rz, x, y, z, w, h, d, c, 0));
        }
        /** Sağ kol/bacak küpünü sol tarafa aynalar (x ekseni). */
        void ikiKol(int kemikSag, float x, float y, float z, float w, float h, float d, int c) {
            k(kemikSag, x, y, z, w, h, d, c);
            k(kemikSag + 1, -(x + w), y, z, w, h, d, c);
        }
    }

    /** Eşyanın küpleri; t = tik cinsinden zaman (animasyon için). */
    public static List<Kup> model(Esya e, float t) {
        M m = new M();
        int a = e.a(), b = e.b(), s = e.sekil();
        switch (e.kategori()) {
            case SAPKA -> sapka(m, s, a, b);
            case GOZLUK -> gozluk(m, s, a, b);
            case SIRT -> sirt(m, s, a, b);
            case ELDIVEN -> eldiven(m, s, a, b);
            case AURA -> aura(m, s, a, b, t);
            case AYAKKABI -> ayakkabi(m, s, a, b);
            case OMUZLUK -> omuzluk(m, s, a, b);
            default -> {}
        }
        List<Kup> r = new ArrayList<>(m.l.size());
        for (Kup k : m.l) r.add(k.malzemeyle(malzeme(e.kategori(), s, k.renk(), a, b)));
        return r;
    }

    /** Parçanın malzemesi: eşyanın türü + şekli + parçanın rengi (ana renk a / ikinci renk b / özel renk) ile seçilir. */
    private static int malzeme(Kategori k, int s, int renk, int a, int b) {
        int c = renk | 0xFF000000;
        boolean ana = c == (a | 0xFF000000), ikinci = c == (b | 0xFF000000);
        boolean lens = c == 0xFF9FC4D8 || c == 0xFF15171C || c == 0xFFB8D8E8;
        return switch (k) {
            case SAPKA -> switch (s) {
                case 1 -> ana ? ORGU : KURK;           // bere: örgü, ponpon kürk
                case 3 -> ikinci ? KURK : KUMAS;       // yılbaşı: kırmızı kumaş, beyaz kürk
                case 4 -> ikinci ? KRISTAL : ALTIN_M;  // taç: altın, taşlar kristal
                case 5 -> ana ? DERI : KUMAS;          // kovboy: deri
                case 6 -> ana ? METAL : PLASTIK;       // kulaklık
                default -> KUMAS;
            };
            case GOZLUK -> lens ? CAM : switch (s) {
                case 1 -> PLASTIK;
                case 2 -> ana ? KUMAS : CAM;            // kayak: bant kumaş, vizör cam
                case 5 -> ana ? PLASTIK : KRISTAL;      // siber vizör
                default -> METAL;
            };
            case ELDIVEN -> switch (s) { case 2, 5 -> METAL; case 3, 4 -> KUMAS; default -> ikinci ? METAL : DERI; };
            case SIRT -> switch (s) { case 1, 3, 5 -> ana ? METAL : DERI; case 2 -> DERI; case 4 -> PLASTIK; default -> ana ? KUMAS : DERI; };
            case AURA -> KRISTAL;
            case AYAKKABI -> switch (s) { case 1 -> PLASTIK; case 3 -> ikinci ? KURK : DERI; case 4 -> ikinci ? METAL : DERI; default -> DERI; };
            case OMUZLUK -> switch (s) { case 1 -> KURK; case 2 -> ALTIN_M; case 4 -> KRISTAL; case 5 -> KUMAS; default -> ana ? METAL : DERI; };
            default -> KUMAS;
        };
    }

    private static void sapka(M m, int s, int a, int b) {
        int K = KAFA;
        switch (s) {
            case 0 -> { m.k(K, -6, -8.6f, -6, 12, 1, 12, a); m.k(K, -4, -15, -4, 8, 6.4f, 8, a); m.k(K, -4.1f, -10.2f, -4.1f, 8.2f, 1.6f, 8.2f, b); }
            case 1 -> { m.k(K, -4.5f, -9.2f, -4.5f, 9, 3.6f, 9, a); m.k(K, -4.7f, -6.4f, -4.7f, 9.4f, 1.4f, 9.4f, b); m.k(K, -1.5f, -11.2f, -1.5f, 3, 2, 3, b); }
            case 2 -> { m.k(K, -4.4f, -9, -4.4f, 8.8f, 2.6f, 8.8f, a); m.k(K, -4, -6.8f, -8.2f, 8, 0.8f, 4, b); m.k(K, -0.5f, -9.4f, -0.5f, 1, 0.5f, 1, b); }
            case 3 -> {
                // Yılbaşı şapkası: kalın kürk bant, üstte yana yatıp sarkan kumaş katmanlar, ucunda kürk ponpon
                m.k(K, -4.7f, -9.6f, -4.7f, 9.4f, 3.2f, 9.4f, b);                          // kürk bant
                m.k(K, -4.3f, -11.4f, -4.3f, 8.6f, 2.0f, 8.6f, a);                          // taç tabanı
                m.r(K, 0, -11.2f, 0, 0, 0, -7, -4.1f, -2.1f, -4.0f, 8.0f, 2.3f, 8.0f, a);       // birinci kat, hafif yatık, sıkı
                m.r(K, -0.8f, -12.6f, 0.3f, 0, 0, -16, -3.4f, -1.9f, -3.3f, 6.6f, 2.1f, 6.4f, a); // ikinci kat
                m.r(K, -4.2f, -12.6f, 0.3f, 0, 0, -34, -2.1f, -1.7f, -2.3f, 4.4f, 1.9f, 4.6f, a); // yana sarkan uç
                m.r(K, -5.9f, -11.6f, 0.3f, 0, 0, -20, -1.5f, -1.5f, -1.5f, 3.0f, 3.0f, 3.0f, b); // ponpon
            }
            case 4 -> {
                m.k(K, -4.6f, -10, -4.6f, 9.2f, 2, 0.6f, a); m.k(K, -4.6f, -10, 4, 9.2f, 2, 0.6f, a);
                m.k(K, -4.6f, -10, -4.6f, 0.6f, 2, 9.2f, a); m.k(K, 4, -10, -4.6f, 0.6f, 2, 9.2f, a);
                for (int i = 0; i < 3; i++) {
                    float x = -4.6f + i * 4.3f;
                    m.k(K, x, -12, -4.6f, 1, 2, 0.6f, a); m.k(K, x, -12, 4, 1, 2, 0.6f, a);
                }
                m.k(K, -0.8f, -9.6f, -5, 1.6f, 1.2f, 0.6f, b);
            }
            case 5 -> { m.k(K, -7.5f, -8.6f, -7.5f, 15, 1, 15, a); m.k(K, -4, -12.6f, -4, 8, 4, 8, a); m.k(K, -4.1f, -9.8f, -4.1f, 8.2f, 1.2f, 8.2f, b); m.k(K, -7.5f, -9.4f, -7.5f, 1, 1, 15, a); m.k(K, 6.5f, -9.4f, -7.5f, 1, 1, 15, a); }
            case 6 -> { m.k(K, -4.8f, -9.4f, -1, 9.6f, 1.2f, 2, a); m.k(K, -5.8f, -6, -2, 1.6f, 4.2f, 4, b); m.k(K, 4.2f, -6, -2, 1.6f, 4.2f, 4, b); m.k(K, -4.8f, -9.4f, -1, 0.8f, 4, 2, a); m.k(K, 4, -9.4f, -1, 0.8f, 4, 2, a); }
            default -> { m.k(K, -4.4f, -8.5f, -4.4f, 8.8f, 2.6f, 8.8f, a); m.k(K, -1.2f, -7.4f, 4.3f, 2.4f, 2, 1.2f, a); m.k(K, -0.6f, -6, 5.2f, 1.2f, 3, 0.6f, b); }
        }
    }

    private static void gozluk(M m, int s, int a, int b) {
        int K = KAFA;
        float z = -4.6f;
        switch (s) {
            case 0, 1, 4 -> {
                float lw = s == 4 ? 3.4f : 3f, lh = s == 4 ? 2.6f : 2f;
                int cam = s == 0 ? 0xFF9FC4D8 : 0xFF15171C;
                m.k(K, -3.6f, -4.8f, z, lw, lh, 0.5f, a); m.k(K, 0.4f, -4.8f, z, lw, lh, 0.5f, a);
                m.k(K, -3.1f, -4.4f, z - 0.05f, lw - 1, lh - 0.8f, 0.5f, cam); m.k(K, 0.9f, -4.4f, z - 0.05f, lw - 1, lh - 0.8f, 0.5f, cam);
                m.k(K, -0.6f, -4.5f, z, 1.2f, 0.5f, 0.5f, a);
                m.k(K, -4.6f, -4.5f, z, 0.5f, 0.5f, 5, a); m.k(K, 4.1f, -4.5f, z, 0.5f, 0.5f, 5, a);
            }
            case 2 -> { m.k(K, -4.6f, -5.4f, -4.6f, 9.2f, 1.4f, 9.2f, a); m.k(K, -4, -5.8f, z - 0.4f, 8, 2.4f, 0.6f, b); }
            case 3 -> { m.k(K, 0.4f, -5, z, 3, 3, 0.5f, a); m.k(K, 1, -4.4f, z - 0.05f, 1.8f, 1.8f, 0.5f, 0xFFB8D8E8); m.k(K, 3, -2, z, 0.4f, 3, 0.4f, b); }
            default -> { m.k(K, -4.4f, -5, z - 0.3f, 8.8f, 1.8f, 0.8f, a); m.k(K, -3.6f, -4.6f, z - 0.4f, 7.2f, 0.9f, 0.6f, b); m.k(K, -4.6f, -5, z, 0.5f, 1, 5, a); m.k(K, 4.1f, -5, z, 0.5f, 1, 5, a); }
        }
    }

    private static void kanat(M m, int s, int a, int b, float t) {
        float cirp = (float) Math.sin(t * 0.12f) * 8f;
        for (int yon = -1; yon <= 1; yon += 2) {
            float px = yon * 1.5f, py = 2.5f, pz = 2.2f, ry = yon * (-(28 + cirp));
            switch (s) {
                case 0 -> {
                    for (int i = 0; i < 5; i++) {
                        float uz = 11 - i * 2;
                        float x = yon > 0 ? 0 : -uz;
                        m.r(GOVDE, px, py, pz, 0, ry, 0, x, -2 + i * 3, 0, uz, 3, 0.8f, i == 4 ? b : koyu(a, 1f - i * 0.06f));
                    }
                }
                case 1, 5 -> {
                    float k = s == 5 ? 1.3f : 1f;
                    float x0 = yon > 0 ? 0 : -12 * k;
                    m.r(GOVDE, px, py, pz, 0, ry, 0, x0, -3, 0, 12 * k, 1, 0.8f, b);
                    for (int i = 0; i < 4; i++) {
                        float uz = (12 - i * 2.6f) * k, x = yon > 0 ? 0 : -uz;
                        m.r(GOVDE, px, py, pz, 0, ry, 0, x, -2 + i * 2.6f, 0.1f, uz, 2.6f, 0.4f, koyu(a, 1f - i * 0.08f));
                    }
                    for (int i = 1; i < 4; i++) {
                        float x = yon > 0 ? i * 3.5f * k : -i * 3.5f * k - 0.6f;
                        m.r(GOVDE, px, py, pz, 0, ry, 0, x, -3, 0, 0.6f, 9 - i * 1.5f, 0.6f, b);
                    }
                }
                case 2 -> {
                    float x1 = yon > 0 ? 0 : -9, x2 = yon > 0 ? 0 : -6;
                    m.r(GOVDE, px, py, pz, 0, ry, 0, x1, -5, 0, 9, 7, 0.4f, a);
                    m.r(GOVDE, px, py, pz, 0, ry, 0, x2, 2, 0, 6, 6, 0.4f, koyu(a, 0.85f));
                    m.r(GOVDE, px, py, pz, 0, ry, 0, yon > 0 ? 4 : -6.5f, -3, -0.1f, 2.5f, 2.5f, 0.6f, b);
                }
                case 3 -> {
                    for (int i = 0; i < 5; i++) {
                        float uz = 4 + (i % 3) * 3 + i, x = yon > 0 ? 0 : -uz;
                        m.r(GOVDE, px, py, pz, 0, 0, yon * (-20 + i * 12), x, -1, 0, uz, 1.2f, 1.2f, i % 2 == 0 ? a : b);
                    }
                }
                default -> {
                    for (int i = 0; i < 4; i++) {
                        float uz = 10 - i * 1.8f, x = yon > 0 ? 0.5f : -uz - 0.5f;
                        m.r(GOVDE, px, py, pz, 0, ry, 0, x, -2 + i * 3.2f, 0, uz, 2.6f, 0.8f, a);
                        m.r(GOVDE, px, py, pz, 0, ry, 0, yon > 0 ? uz - 0.5f : -uz, -1.6f + i * 3.2f, -0.2f, 0.8f, 0.8f, 1.2f, b);
                    }
                }
            }
        }
    }

    private static void sirt(M m, int s, int a, int b) {
        int G = GOVDE;
        switch (s) {
            case 0 -> { m.k(G, -3.5f, 1, 2, 7, 8, 3, a); m.k(G, -2.5f, 5, 5, 5, 3, 0.8f, b); m.k(G, -3.5f, 0.5f, 2, 7, 1, 3.2f, koyu(a, 0.8f)); }
            case 1 -> { m.r(G, 0, 6, 2.5f, 0, 0, 40, -0.6f, -9, 0, 1.2f, 13, 0.8f, 0xFFC8CCD0); m.r(G, 0, 6, 2.5f, 0, 0, 40, -2, 3.6f, -0.2f, 4, 0.9f, 1.2f, a); m.r(G, 0, 6, 2.5f, 0, 0, 40, -0.6f, 4.4f, 0, 1.2f, 3.5f, 0.9f, b); }
            case 2 -> { m.r(G, 0, 6, 2.6f, 0, 0, -25, -1.6f, -6, 0, 3.2f, 11, 2.6f, a); for (int i = 0; i < 3; i++) m.r(G, 0, 6, 2.6f, 0, 0, -25, -1.2f + i * 1, -8.5f, 0.8f, 0.5f, 3, 0.5f, b); }
            case 3 -> { m.k(G, -4, 0.5f, 2.2f, 8, 10, 1, a); m.k(G, -3, 1.5f, 3.2f, 6, 8, 0.4f, koyu(a, 0.8f)); m.k(G, -1, 4.5f, 3.6f, 2, 2, 0.6f, b); }
            case 4 -> { m.r(G, 0, 6, 2.6f, 0, 0, 35, -2.5f, 0, 0, 5, 6, 1.4f, a); m.r(G, 0, 6, 2.6f, 0, 0, 35, -0.6f, -9, 0.2f, 1.2f, 9, 1, koyu(a, 0.6f)); m.r(G, 0, 6, 2.6f, 0, 0, 35, -1, 2, 1.4f, 2, 2, 0.2f, b); }
            default -> { m.k(G, -3.6f, 1, 2, 3, 8, 3, a); m.k(G, 0.6f, 1, 2, 3, 8, 3, a); m.k(G, -3.2f, 9, 2.4f, 2.2f, 1.6f, 2.2f, b); m.k(G, 1, 9, 2.4f, 2.2f, 1.6f, 2.2f, b); m.k(G, -0.6f, 2, 2.4f, 1.2f, 6, 1.6f, koyu(a, 0.7f)); }
        }
    }

    private static void eldiven(M m, int s, int a, int b) {
        int K = SAG_KOL;
        switch (s) {
            case 0 -> { m.ikiKol(K, -3.3f, 7.2f, -2.3f, 4.6f, 3.4f, 4.6f, a); m.ikiKol(K, -3.5f, 6.4f, -2.5f, 5, 1.2f, 5, b); }
            case 1 -> { m.ikiKol(K, -3.3f, 7.6f, -2.3f, 4.6f, 2, 4.6f, a); m.ikiKol(K, -3.5f, 6.8f, -2.5f, 5, 0.8f, 5, b); }
            case 2 -> { m.ikiKol(K, -3.4f, 6.4f, -2.4f, 4.8f, 4.2f, 4.8f, a); m.ikiKol(K, -3.6f, 6, -2.6f, 5.2f, 1, 5.2f, b); m.ikiKol(K, -3.6f, 8.2f, -2.6f, 5.2f, 0.6f, 5.2f, b); }
            case 3 -> m.ikiKol(K, -3.4f, 6.6f, -2.4f, 4.8f, 1.2f, 4.8f, a);
            case 4 -> { m.ikiKol(K, -3.4f, 1.5f, -2.4f, 4.8f, 1.6f, 4.8f, a); m.ikiKol(K, -3.5f, 2, -2.5f, 5, 0.5f, 5, b); }
            default -> { m.ikiKol(K, -3.3f, 7.4f, -2.3f, 4.6f, 2.6f, 4.6f, a); for (int i = 0; i < 3; i++) m.ikiKol(K, -2.8f + i * 1.4f, 10, -2.6f, 0.6f, 2.2f, 0.6f, b); }
        }
    }

    private static void aura(M m, int s, int a, int b, float t) {
        int G = GOVDE;
        float bob = (float) Math.sin(t * 0.1f) * 0.6f;
        switch (s) {
            case 0 -> { float y = -11.5f + bob; m.k(G, -3, y, -3.5f, 6, 0.8f, 0.8f, a); m.k(G, -3, y, 2.7f, 6, 0.8f, 0.8f, a); m.k(G, -3.8f, y, -3, 0.8f, 0.8f, 6, a); m.k(G, 3, y, -3, 0.8f, 0.8f, 6, a); }
            case 1, 3 -> {
                int n = s == 1 ? 3 : 8;
                float r = s == 1 ? 9 : 7, y0 = s == 1 ? 4 : 11;
                for (int i = 0; i < n; i++) {
                    double aci = t * 0.06 + i * Math.PI * 2 / n;
                    float x = (float) Math.cos(aci) * r, z = (float) Math.sin(aci) * r, y = y0 + (float) Math.sin(t * 0.1 + i) * 1.2f;
                    float bo = s == 1 ? 1.6f : 0.8f;
                    m.k(G, x - bo / 2, y - bo / 2, z - bo / 2, bo, bo, bo, i % 2 == 0 ? a : b);
                }
            }
            case 2, 4 -> {
                for (int i = 0; i < 8; i++) {
                    float faz = ((t * (s == 2 ? 0.04f : 0.07f) + i * 0.125f) % 1f);
                    double aci = i * 2.4;
                    float r = 6 + (i % 3) * 2;
                    float y = s == 2 ? -14 + faz * 28 : 16 - faz * 30;
                    float bo = s == 2 ? 0.7f : 0.5f + (1 - faz) * 0.6f;
                    m.k(G, (float) Math.cos(aci) * r, y, (float) Math.sin(aci) * r, bo, bo, bo, s == 2 ? 0xFFF0F6FF : (faz < 0.5f ? a : b));
                }
            }
            default -> {
                for (int i = 0; i < 5; i++) {
                    float x = -4 + i * 2, h = 1.5f + (i == 2 ? 2 : (i % 2) * 1);
                    m.k(G, x - 0.4f, -11 - h + bob, -0.4f, 0.8f, h, 0.8f, i % 2 == 0 ? a : b);
                }
            }
        }
    }

    private static void ayakkabi(M m, int s, int a, int b) {
        int L = SAG_BACAK;
        switch (s) {
            case 0 -> { m.ikiKol(L, -2.3f, 8.6f, -2.3f, 4.6f, 3, 4.6f, a); m.ikiKol(L, -2.4f, 11.5f, -2.8f, 4.8f, 0.7f, 5.2f, b); }
            case 1 -> { m.ikiKol(L, -2.3f, 10, -2.5f, 4.6f, 1.8f, 4.8f, a); m.ikiKol(L, -2.4f, 11.6f, -2.7f, 4.8f, 0.6f, 5.1f, b); m.ikiKol(L, -2.35f, 10.4f, -2.6f, 4.7f, 0.5f, 1.2f, b); }
            case 2 -> { m.ikiKol(L, -2.3f, 4.5f, -2.3f, 4.6f, 7.2f, 4.6f, a); m.ikiKol(L, -2.4f, 11.5f, -2.8f, 4.8f, 0.7f, 5.2f, koyu(a, 0.6f)); m.ikiKol(L, -2.4f, 4.3f, -2.4f, 4.8f, 0.8f, 4.8f, b); }
            case 3 -> { m.ikiKol(L, -2.3f, 8, -2.3f, 4.6f, 3.6f, 4.6f, a); m.ikiKol(L, -2.6f, 7.4f, -2.6f, 5.2f, 1.4f, 5.2f, 0xFFEDE6DA); m.ikiKol(L, -2.4f, 11.5f, -2.8f, 4.8f, 0.7f, 5.2f, b); }
            case 4 -> { m.ikiKol(L, -2.3f, 9.4f, -2.4f, 4.6f, 2.2f, 4.8f, a); m.ikiKol(L, -0.4f, 11.6f, -2.6f, 0.8f, 0.6f, 5.2f, koyu(a, 0.6f)); for (int i = 0; i < 3; i++) m.ikiKol(L, -0.7f, 12.1f, -2.2f + i * 1.8f, 1.4f, 1, 1, b); }
            default -> { m.ikiKol(L, -2.4f, 11.5f, -2.7f, 4.8f, 0.7f, 5.1f, a); m.ikiKol(L, -2.35f, 10.4f, -1, 4.7f, 0.5f, 0.8f, b); m.ikiKol(L, -2.35f, 9.4f, 1.5f, 4.7f, 2.2f, 0.6f, b); }
        }
    }

    private static void omuzluk(M m, int s, int a, int b) {
        int K = SAG_KOL;
        switch (s) {
            case 0 -> { m.ikiKol(K, -3.9f, -2.9f, -2.9f, 5.8f, 3.4f, 5.8f, a); m.ikiKol(K, -4, 0.3f, -3, 6, 0.7f, 6, b); }
            case 1 -> { m.ikiKol(K, -4.2f, -3.2f, -3.2f, 6.4f, 3.4f, 6.4f, a); m.ikiKol(K, -4.4f, -2.4f, -3.4f, 6.8f, 1.6f, 6.8f, koyu(a, 1.15f)); }
            case 2 -> { m.ikiKol(K, -3.6f, -2.6f, -2.6f, 5.2f, 0.9f, 5.2f, a); for (int i = 0; i < 4; i++) m.ikiKol(K, -3.6f, -1.8f, -2.4f + i * 1.4f, 0.4f, 1.8f, 0.4f, b); }
            case 3 -> { m.ikiKol(K, -3.9f, -2.9f, -2.9f, 5.8f, 3, 5.8f, a); for (int i = 0; i < 3; i++) m.ikiKol(K, -1.6f + i * 1.2f, -4.6f, -0.5f, 1, 1.8f, 1, b); }
            case 4 -> { m.ikiKol(K, -3.6f, -2.8f, -2.6f, 5.2f, 2.4f, 5.2f, a); m.ikiKol(K, -2.4f, -5, -1, 1.4f, 2.6f, 1.4f, b); m.ikiKol(K, -0.4f, -4.4f, 0.2f, 1.2f, 2, 1.2f, b); }
            default -> { m.ikiKol(K, -3.8f, -2.8f, -2.8f, 5.6f, 2.2f, 5.6f, a); m.ikiKol(K, -4.4f, -1.4f, -3.2f, 1.4f, 2.4f, 6.4f, koyu(a, 0.85f)); m.ikiKol(K, -3, -3.4f, -1, 3, 0.8f, 2, b); }
        }
    }

    private static void evcil(M m, int s, int a, float t) {
        int G = GOVDE;
        float ox = 9, oy = -7 + (float) Math.sin(t * 0.12f) * 1.2f, oz = 0;
        int k2 = koyu(a, 0.75f), goz = 0xFF101010, beyaz = 0xFFF4F4F4;
        switch (s) {
            case 0 -> { m.k(G, ox - 2, oy - 2, oz - 3, 4, 3, 5, a); m.k(G, ox - 1.5f, oy - 4.5f, oz - 4, 3, 3, 3, a); m.k(G, ox - 1.5f, oy - 5.2f, oz - 3.5f, 0.8f, 1, 0.8f, k2); m.k(G, ox + 0.7f, oy - 5.2f, oz - 3.5f, 0.8f, 1, 0.8f, k2); m.k(G, ox - 1, oy - 3.6f, oz - 4.05f, 0.6f, 0.6f, 0.1f, 0xFF7ACB4A); m.k(G, ox + 0.4f, oy - 3.6f, oz - 4.05f, 0.6f, 0.6f, 0.1f, 0xFF7ACB4A); m.k(G, ox - 0.4f, oy - 2, oz + 2, 0.8f, 0.8f, 3, k2); }
            case 1 -> { m.k(G, ox - 2, oy - 2, oz - 3, 4, 3, 5, a); m.k(G, ox - 1.6f, oy - 4.4f, oz - 4, 3.2f, 3, 3, a); m.k(G, ox - 0.6f, oy - 3.4f, oz - 5.2f, 1.2f, 1.2f, 1.4f, beyaz); m.k(G, ox - 1.6f, oy - 5.4f, oz - 3, 1, 1.2f, 0.8f, a); m.k(G, ox + 0.6f, oy - 5.4f, oz - 3, 1, 1.2f, 0.8f, a); m.k(G, ox - 1, oy - 1.6f, oz + 2, 2, 2, 3.4f, a); m.k(G, ox - 0.6f, oy - 1.2f, oz + 5, 1.2f, 1.2f, 1, beyaz); }
            case 2 -> { m.k(G, ox - 2, oy - 4.5f, oz - 2, 4, 6, 4, a); m.k(G, ox - 1.5f, oy - 3.5f, oz - 2.1f, 3, 4.5f, 0.2f, beyaz); m.k(G, ox - 0.5f, oy - 3.2f, oz - 3, 1, 0.6f, 1, 0xFFE8A020); m.k(G, ox - 1.4f, oy + 1.5f, oz - 1.5f, 1.2f, 0.5f, 1.6f, 0xFFE8A020); m.k(G, ox + 0.2f, oy + 1.5f, oz - 1.5f, 1.2f, 0.5f, 1.6f, 0xFFE8A020); }
            case 3 -> { m.k(G, ox - 2.5f, oy - 3, oz - 2.5f, 5, 5, 5, a); m.k(G, ox - 1.5f, oy - 1.8f, oz - 2.6f, 0.9f, 0.9f, 0.1f, goz); m.k(G, ox + 0.6f, oy - 1.8f, oz - 2.6f, 0.9f, 0.9f, 0.1f, goz); m.k(G, ox - 1.5f, oy - 1, oz - 1.5f, 3, 3, 3, k2); }
            case 4 -> { m.k(G, ox - 1.6f, oy - 2, oz - 2.5f, 3.2f, 3, 5, a); m.k(G, ox - 1.65f, oy - 2, oz - 0.6f, 3.3f, 3, 1, 0xFF1A1A1A); m.k(G, ox - 3.6f, oy - 3.4f + (float) Math.sin(t * 2) * 0.4f, oz - 1, 2, 0.3f, 2, 0xCCE8F4FF); m.k(G, ox + 1.6f, oy - 3.4f - (float) Math.sin(t * 2) * 0.4f, oz - 1, 2, 0.3f, 2, 0xCCE8F4FF); m.k(G, ox - 1, oy - 1.4f, oz - 2.6f, 0.6f, 0.6f, 0.1f, goz); m.k(G, ox + 0.4f, oy - 1.4f, oz - 2.6f, 0.6f, 0.6f, 0.1f, goz); }
            case 5 -> { m.k(G, ox - 2.2f, oy - 1.5f, oz - 2.5f, 4.4f, 2.5f, 4.5f, a); m.k(G, ox - 2.2f, oy - 2.6f, oz - 2.4f, 1.4f, 1.2f, 1.4f, a); m.k(G, ox + 0.8f, oy - 2.6f, oz - 2.4f, 1.4f, 1.2f, 1.4f, a); m.k(G, ox - 1.8f, oy - 2.3f, oz - 2.45f, 0.6f, 0.6f, 0.1f, goz); m.k(G, ox + 1.2f, oy - 2.3f, oz - 2.45f, 0.6f, 0.6f, 0.1f, goz); m.k(G, ox - 2, oy, oz - 2.55f, 4, 0.5f, 0.1f, k2); }
            case 6 -> { m.k(G, ox - 2, oy - 4, oz - 2, 4, 5.5f, 3.5f, a); m.k(G, ox - 1.6f, oy - 3.2f, oz - 2.1f, 1.4f, 1.4f, 0.1f, 0xFFF0D23A); m.k(G, ox + 0.2f, oy - 3.2f, oz - 2.1f, 1.4f, 1.4f, 0.1f, 0xFFF0D23A); m.k(G, ox - 0.3f, oy - 1.8f, oz - 2.4f, 0.6f, 0.8f, 0.4f, 0xFFE0A030); m.k(G, ox - 2, oy - 4.8f, oz - 1, 0.8f, 1, 0.8f, k2); m.k(G, ox + 1.2f, oy - 4.8f, oz - 1, 0.8f, 1, 0.8f, k2); }
            default -> { m.k(G, ox - 2, oy - 1.5f, oz - 2, 4, 3, 5, a); m.k(G, ox - 1.4f, oy - 4.4f, oz - 2.6f, 2.8f, 3, 2.8f, a); m.k(G, ox - 0.9f, oy - 3, oz - 4, 1.8f, 0.7f, 1.5f, 0xFFF0A020); m.k(G, ox - 1.2f, oy - 3.8f, oz - 2.7f, 0.5f, 0.5f, 0.1f, goz); m.k(G, ox + 0.7f, oy - 3.8f, oz - 2.7f, 0.5f, 0.5f, 0.1f, goz); }
        }
    }
}
