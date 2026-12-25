package com.loslagos.client.ekran;

import com.google.gson.JsonObject;
import com.loslagos.client.Paylasim;
import com.loslagos.client.Sosyal;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Oyun içi Sosyal: solda arkadaşlar / istekler / oyuncu arama, sağda seçili arkadaşla sohbet.
 * Dünyasını Safra ile paylaşan arkadaşın yanında "Katıl" düğmesi çıkar; modlar uyuşmuyorsa eksikler gösterilir.
 */
public class SosyalEkrani extends LosEkran {
    private static final String[] SEKMELER = {"Arkadaşlar", "İstekler", "Oyuncu bul"};
    private static final DateTimeFormatter SAAT = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());
    private final Screen onceki;
    private int sekme;
    private JsonObject secili;
    /** 0 yok, 1 arama/ekleme kutusu, 2 mesaj kutusu */
    private int odak;
    private String aramaMetni = "", mesaj = "";
    private String bildirim;
    private long bildirimZamani;
    private List<String> eksikModlar;
    private JsonObject katilinacak;

    public SosyalEkrani(Screen onceki) {
        super(Component.literal("Sosyal"));
        this.onceki = onceki;
    }

    @Override
    protected void init() {
        super.init();
        if (Sosyal.aktif()) { Sosyal.yenile(); Sosyal.ara(""); }
    }

    private void bildir(String s) {
        bildirim = s;
        bildirimZamani = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float tick) {
        if (minecraft.level == null) super.renderBackground(g, mx, my, tick);
        else g.fill(0, 0, width, height, 0x90000000);
        g.fill(0, 0, width, height, 0x66060904);
    }

    @Override
    protected void ciz(GuiGraphics g) {
        boolean u = alan("geri", 48, 104, 200, 30, this::onClose);
        ikon("geri20", 50, 110, 18, u ? 0xFFFFFFFF : Tema.SOLUK);
        yazi(minecraft.level == null ? "Ana menüye dön" : "Oyuna dön", Y15, 76, 119, u ? 0xFFFFFFFF : Tema.SOLUK);
        yazi("Sosyal", B40, 50, 165, Tema.METIN);

        if (!Sosyal.aktif()) {
            panel(50, 230, 1820, 200, 18, CAM, CAM_KENAR);
            yaziOrta("Sosyal için oyunu Los Lagos launcher'dan, giriş yapmış olarak aç.", O20, 960, 305, Tema.METIN);
            yaziOrta("Arkadaşların, istekler ve sohbet burada görünür; arkadaşının paylaştığı dünyaya buradan katılabilirsin.", Y15, 960, 350, Tema.SOLUK);
            return;
        }
        solPanel();
        sohbetPaneli();
        if (Sosyal.hata != null) yazi(kisalt(Sosyal.hata, Y15, 900), Y15, 600, 165, 0xFFE8806A);
    }

    // ---------------------------------------------------------------- sol: arkadaşlar / istekler / arama
    private void solPanel() {
        int x = 50, y = 210, w = 520, h = H - 260;
        panel(x, y, w, h, 18, CAM, CAM_KENAR);
        // sekmeler
        int sx = x + 14;
        for (int i = 0; i < SEKMELER.length; i++) {
            String s = SEKMELER[i] + (i == 1 && Sosyal.bekleyenIstek() > 0 ? " (" + Sosyal.bekleyenIstek() + ")" : "");
            int sw = en(s, O16) + 28;
            final int n = i;
            boolean ust = alan("sekme" + i, sx, y + 14, sw, 36, () -> { sekme = n; cal(SES_SEKME, 1f, 0.5f); if (n == 2) Sosyal.ara(aramaMetni); });
            if (sekme == i) yuvarlak(sx, y + 14, sw, 36, 10, Tema.ALTIN);
            else if (ust) yuvarlak(sx, y + 14, sw, 36, 10, 0x20FFFFFF);
            yaziOrta(s, O16, sx + sw / 2, y + 32, sekme == i ? 0xFF12170C : Tema.METIN);
            sx += sw + 8;
        }
        // arama / ekleme kutusu
        int ky = y + 64;
        boolean uk = alan("arama", x + 14, ky, w - 28 - 92, 40, () -> odak = 1);
        panel(x + 14, ky, w - 28 - 92, 40, 10, odak == 1 ? 0x30FFFFFF : 0x18FFFFFF, odak == 1 ? 0x90D8A93C : (uk ? 0x70FFFFFF : 0x40FFFFFF));
        boolean imlec = odak == 1 && (System.currentTimeMillis() / 500) % 2 == 0;
        if (aramaMetni.isEmpty() && odak != 1) yazi("Oyuncu adı…", Y15, x + 28, ky + 20, 0xFF9A9F8C);
        else yazi(kisalt(aramaMetni, Y15, w - 160) + (imlec ? "|" : ""), Y15, x + 28, ky + 20, Tema.METIN);
        dugmeAltin("ekle", x + w - 14 - 84, ky, 84, 40, "arti", "Ekle", O16, this::ekle);

        int ly = ky + 56;
        int alt = y + h - 12;
        switch (sekme) {
            case 0 -> arkadasListesi(x, ly, w, alt);
            case 1 -> istekListesi(x, ly, w, alt);
            default -> oyuncuListesi(x, ly, w, alt);
        }
    }

    private void arkadasListesi(int x, int y, int w, int alt) {
        List<JsonObject> l = Sosyal.arkadaslar;
        if (l.isEmpty()) {
            yazi(Sosyal.yuklendi ? "Henüz arkadaşın yok. Adını yazıp Ekle'ye bas." : "Yükleniyor…", Y15, x + 20, y + 20, Tema.SOLUK);
            return;
        }
        long cevrimici = l.stream().filter(a -> bool(a, "cevrimici")).count();
        yazi(cevrimici + "/" + l.size() + " çevrimiçi", Y14, x + 20, y + 10, Tema.SOLUK);
        int yy = y + 28;
        for (JsonObject a : l) {
            if (yy + 64 > alt) break;
            String id = str(a, "id");
            boolean sec = secili != null && id.equals(str(secili, "id"));
            boolean paylasim = a.has("paylasim") && a.get("paylasim").isJsonObject();
            boolean ust = alan("ark" + id, x + 10, yy, w - 20, 60, () -> sec(a));
            if (sec) yuvarlak(x + 10, yy, w - 20, 60, 12, 0x30D8A93C);
            else if (ust) yuvarlak(x + 10, yy, w - 20, 60, 12, 0x14FFFFFF);
            daire(x + 32, yy + 30, 6, bool(a, "cevrimici") ? 0xFF5CCB7A : 0xFF5A5F52);
            yazi(kisalt(str(a, "ad"), O17, 260), O17, x + 50, yy + 21, Tema.METIN);
            String durum = bool(a, "cevrimici") ? (str(a, "durum").isEmpty() ? "Çevrimiçi" : str(a, "durum")) : "Çevrimdışı";
            yazi(kisalt(durum, Y14, paylasim ? 270 : 400), Y14, x + 50, yy + 43, Tema.SOLUK);
            if (paylasim) dugmeAltin("katil" + id, x + w - 20 - 96, yy + 12, 96, 36, null, "Katıl", O16, () -> katilDene(a));
            yy += 66;
        }
    }

    private void istekListesi(int x, int y, int w, int alt) {
        int yy = y + 10;
        if (Sosyal.gelen.isEmpty() && Sosyal.giden.isEmpty()) { yazi("Bekleyen istek yok.", Y15, x + 20, yy + 10, Tema.SOLUK); return; }
        for (JsonObject i : Sosyal.gelen) {
            if (yy + 60 > alt) return;
            long id = i.get("id").getAsLong();
            yuvarlak(x + 10, yy, w - 20, 56, 12, 0x14FFFFFF);
            yazi(kisalt(str(i, "ad"), O17, 220), O17, x + 26, yy + 19, Tema.METIN);
            yazi("sana istek gönderdi", Y14, x + 26, yy + 40, Tema.SOLUK);
            dugmeAltin("kabul" + id, x + w - 20 - 190, yy + 10, 96, 36, null, "Kabul", O16, () -> { Sosyal.yanitla(id, true); bildir("İstek kabul edildi"); });
            dugme("ret" + id, x + w - 20 - 86, yy + 10, 76, 36, null, "Ret", O16, () -> Sosyal.yanitla(id, false));
            yy += 62;
        }
        for (JsonObject i : Sosyal.giden) {
            if (yy + 50 > alt) return;
            yuvarlak(x + 10, yy, w - 20, 48, 12, 0x0CFFFFFF);
            yazi(kisalt(str(i, "ad"), O17, 260), O17, x + 26, yy + 24, Tema.SOLUK);
            yaziSag("yanıt bekleniyor", Y14, x + w - 30, yy + 24, Tema.SOLUK);
            yy += 54;
        }
    }

    private void oyuncuListesi(int x, int y, int w, int alt) {
        int yy = y + 10;
        if (Sosyal.oyuncular.isEmpty()) { yazi("Los Lagos kullanan oyuncu bulunamadı.", Y15, x + 20, yy + 10, Tema.SOLUK); return; }
        for (JsonObject o : Sosyal.oyuncular) {
            if (yy + 54 > alt) return;
            String ad = str(o, "ad");
            yuvarlak(x + 10, yy, w - 20, 50, 12, 0x10FFFFFF);
            daire(x + 30, yy + 25, 5, bool(o, "cevrimici") ? 0xFF5CCB7A : 0xFF5A5F52);
            yazi(kisalt(ad, O17, 260), O17, x + 46, yy + 25, Tema.METIN);
            if (bool(o, "arkadas")) yaziSag("arkadaşın", Y14, x + w - 30, yy + 25, Tema.SOLUK);
            else if (bool(o, "istek")) yaziSag("istek gönderildi", Y14, x + w - 30, yy + 25, Tema.SOLUK);
            else dugme("oek" + ad, x + w - 20 - 100, yy + 8, 90, 34, "arti", "Ekle", Y15, () -> Sosyal.istekGonder(ad, this::bildir));
            yy += 56;
        }
    }

    private void ekle() {
        String ad = aramaMetni.trim();
        if (ad.isEmpty()) { odak = 1; return; }
        Sosyal.istekGonder(ad, s -> { bildir(s); aramaMetni = ""; });
    }

    private void sec(JsonObject a) {
        secili = a;
        Sosyal.sohbetAc(str(a, "id"));
        odak = 2;
    }

    // ---------------------------------------------------------------- sağ: sohbet
    private void sohbetPaneli() {
        int x = 600, y = 210, w = 1270, h = H - 260;
        panel(x, y, w, h, 18, CAM, CAM_KENAR);
        if (secili == null) {
            yaziOrta("Sohbet etmek için soldan bir arkadaş seç", O20, x + w / 2, y + h / 2 - 12, Tema.SOLUK);
            yaziOrta("Dünyasını paylaşan arkadaşına \"Katıl\" ile bağlanabilirsin.", Y15, x + w / 2, y + h / 2 + 22, Tema.SOLUK);
            return;
        }
        String id = str(secili, "id");
        yazi(str(secili, "ad"), O22, x + 26, y + 34, Tema.METIN);
        kutu(x + 1, y + 64, w - 2, 1, 0x26FFFFFF);
        // mesajlar (alttan yukarı)
        List<JsonObject> l = Sosyal.MESAJLAR.getOrDefault(id, List.of());
        int my = y + h - 84;
        g.enableScissor(x, y + 66, x + w, y + h - 74);
        for (int i = l.size() - 1; i >= 0 && my > y + 70; i--) {
            JsonObject m = l.get(i);
            boolean ben = !str(m, "gonderen").equals(str(secili, "ad"));
            String metin = str(m, "metin");
            if ("davet".equals(str(m, "tur"))) metin = "Davet: " + metin;
            int mw = Math.min(760, en(metin, Y15) + 36);
            int bx = ben ? x + w - 24 - mw : x + 24;
            yuvarlak(bx, my - 44, mw, 40, 12, ben ? 0xC0A8822E : 0x30FFFFFF);
            yazi(kisalt(metin, Y15, 730), Y15, bx + 18, my - 24, ben ? 0xFF12170C : Tema.METIN);
            String saat = m.has("zaman") ? SAAT.format(Instant.ofEpochSecond(m.get("zaman").getAsLong())) : "";
            if (ben) yaziSag(saat, Y13, bx - 10, my - 24, Tema.SOLUK);
            else yazi(saat, Y13, bx + mw + 10, my - 24, Tema.SOLUK);
            my -= 50;
        }
        g.disableScissor();
        // yazma kutusu
        int ky = y + h - 62;
        boolean uk = alan("mesaj", x + 20, ky, w - 40 - 130, 44, () -> odak = 2);
        panel(x + 20, ky, w - 40 - 130, 44, 12, odak == 2 ? 0x30FFFFFF : 0x18FFFFFF, odak == 2 ? 0x90D8A93C : (uk ? 0x70FFFFFF : 0x40FFFFFF));
        boolean imlec = odak == 2 && (System.currentTimeMillis() / 500) % 2 == 0;
        if (mesaj.isEmpty() && odak != 2) yazi("Mesaj yaz…", Y15, x + 38, ky + 22, 0xFF9A9F8C);
        else yazi(kisaltSondan(mesaj, w - 220) + (imlec ? "|" : ""), Y15, x + 38, ky + 22, Tema.METIN);
        dugmeAltin("gonder", x + w - 20 - 120, ky, 120, 44, null, "Gönder", O16, this::gonder);
    }

    private String kisaltSondan(String s, int enFazla) {
        while (!s.isEmpty() && en(s, Y15) > enFazla) s = s.substring(1);
        return s;
    }

    private void gonder() {
        String m = mesaj.trim();
        if (m.isEmpty() || secili == null) return;
        Sosyal.mesajGonder(str(secili, "id"), m);
        mesaj = "";
    }

    // ---------------------------------------------------------------- katılma
    private void katilDene(JsonObject a) {
        JsonObject p = a.getAsJsonObject("paylasim");
        String surum = str(p, "surum"), bizim = net.minecraft.SharedConstants.getCurrentVersion().name();
        if (!surum.isEmpty() && !surum.equals(bizim)) {
            bildir(str(a, "ad") + " " + surum + " oynuyor, sen " + bizim + ". Launcher'daki Katıl düğmesi uygun profili hazırlar.");
            return;
        }
        // Karşı tarafın sunucuyu da etkileyen modları bizde var mı?
        java.util.Set<String> bizdekiler = new java.util.HashSet<>();
        for (var e : Paylasim.modlar()) bizdekiler.add(e.getAsString().split("@")[0]);
        java.util.List<String> eksik = new java.util.ArrayList<>();
        if (p.has("modlar") && p.get("modlar").isJsonArray())
            for (var e : p.getAsJsonArray("modlar")) {
                String mid = e.getAsString().split("@")[0];
                if (!bizdekiler.contains(mid) && !mid.equals("loslagos") && !mid.startsWith("fabric")) eksik.add(mid);
            }
        if (!eksik.isEmpty()) {
            eksikModlar = eksik;
            katilinacak = a;
            return;
        }
        Paylasim.katil(minecraft, str(p, "adres"), str(a, "ad"));
    }

    @Override
    protected void ustKatman(GuiGraphics g) {
        if (bildirim != null) {
            if (System.currentTimeMillis() - bildirimZamani > 4500) bildirim = null;
            else {
                int w = en(bildirim, Y15) + 40, x = 960 - w / 2;
                panel(x, 84, w, 44, 12, 0xEE0E1309, 0x8CB08A35);
                yazi(bildirim, Y15, x + 22, 106, Tema.METIN);
            }
        }
        if (eksikModlar != null) {
            int w = 760, h = 150 + Math.min(10, eksikModlar.size()) * 30, x = 960 - w / 2, y = Math.max(120, H / 2 - h / 2);
            g.fill(0, 0, gx(1920) + 10, gx(H) + 10, 0x80000000);
            panel(x, y, w, h, 18, 0xF40E1309, 0x8CB08A35);
            alan("pencere", x, y, w, h, () -> {});
            yazi("Eksik modlar", O22, x + 28, y + 36, Tema.METIN);
            yazi(str(katilinacak, "ad") + " dünyasında bu modlar var, sende yok:", Y15, x + 28, y + 70, Tema.SOLUK);
            int yy = y + 102;
            for (int i = 0; i < Math.min(10, eksikModlar.size()); i++) {
                daire(x + 36, yy, 3, Tema.ALTIN);
                yazi(eksikModlar.get(i), Y15, x + 50, yy, Tema.METIN);
                yy += 30;
            }
            yazi("Launcher'daki Katıl düğmesi eksikleri kurar.", Y14, x + 28, y + h - 30, Tema.SOLUK);
            dugme("yinede", x + w - 28 - 300, y + h - 52, 160, 38, null, "Yine de katıl", Y15, () -> {
                JsonObject a = katilinacak; eksikModlar = null;
                Paylasim.katil(minecraft, str(a.getAsJsonObject("paylasim"), "adres"), str(a, "ad"));
            });
            dugmeAltin("tamam", x + w - 28 - 126, y + h - 52, 126, 38, null, "Tamam", O16, () -> eksikModlar = null);
        }
    }

    // ---------------------------------------------------------------- girdi
    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean cift) {
        odak = 0;
        return super.mouseClicked(e, cift);
    }

    @Override
    public boolean charTyped(CharacterEvent e) {
        if (odak == 0) return super.charTyped(e);
        String s = e.codepointAsString();
        if (odak == 1 && aramaMetni.length() < 16 && s.matches("[A-Za-z0-9_]")) { aramaMetni += s; if (sekme == 2) Sosyal.ara(aramaMetni); }
        if (odak == 2 && mesaj.length() < 400) mesaj += s;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (odak != 0) {
            if (e.key() == GLFW.GLFW_KEY_BACKSPACE) {
                if (odak == 1 && !aramaMetni.isEmpty()) { aramaMetni = aramaMetni.substring(0, aramaMetni.length() - 1); if (sekme == 2) Sosyal.ara(aramaMetni); }
                if (odak == 2 && !mesaj.isEmpty()) mesaj = mesaj.substring(0, mesaj.length() - 1);
                return true;
            }
            if (e.key() == GLFW.GLFW_KEY_ENTER || e.key() == GLFW.GLFW_KEY_KP_ENTER) {
                if (odak == 2) gonder(); else ekle();
                return true;
            }
            if (e.key() == GLFW.GLFW_KEY_ESCAPE) { odak = 0; return true; }
            return true;
        }
        if (e.key() == GLFW.GLFW_KEY_ESCAPE && eksikModlar != null) { eksikModlar = null; return true; }
        return super.keyPressed(e);
    }

    @Override
    public void onClose() {
        Sosyal.sohbetKapat();
        minecraft.setScreen(onceki);
    }

    private static String str(JsonObject o, String a) {
        return o != null && o.has(a) && o.get(a).isJsonPrimitive() ? o.get(a).getAsString() : "";
    }

    private static boolean bool(JsonObject o, String a) {
        return o != null && o.has(a) && o.get(a).isJsonPrimitive() && o.get(a).getAsBoolean();
    }
}
