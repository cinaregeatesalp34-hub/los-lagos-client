package com.loslagos.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Oyun içi Sosyal: Los Lagos arkadaş sunucusu (launcher'ın Arkadaşlar sayfasıyla aynı hesap).
 * Oturum launcher'dan ortam değişkeniyle gelir (LOSLAGOS_SOSYAL_SUNUCU / _BELIRTEC / _ID); diske yazılmaz.
 * Tüm ağ işleri arka planda yapılır, sonuçlar oyunun ana iş parçacığında uygulanır.
 */
public final class Sosyal {
    private static final String SUNUCU = System.getenv("LOSLAGOS_SOSYAL_SUNUCU");
    private static final String BELIRTEC = System.getenv("LOSLAGOS_SOSYAL_BELIRTEC");
    public static final String BEN = System.getenv("LOSLAGOS_SOSYAL_ID");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();

    public static List<JsonObject> arkadaslar = new ArrayList<>();
    public static List<JsonObject> gelen = new ArrayList<>(), giden = new ArrayList<>();
    public static List<JsonObject> oyuncular = new ArrayList<>();
    /** arkadaş id → mesajlar (eskiden yeniye) */
    public static final Map<String, List<JsonObject>> MESAJLAR = new HashMap<>();
    public static String hata;
    public static boolean yuklendi;
    private static int sayac;
    private static String acikSohbet;
    private static long sonSohbet;

    private Sosyal() {}

    public static boolean aktif() {
        return SUNUCU != null && !SUNUCU.isBlank() && BELIRTEC != null && !BELIRTEC.isBlank();
    }

    private static void istek(String yontem, String yol, JsonObject govde, Consumer<JsonElement> sonuc) {
        if (!aktif()) return;
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(SUNUCU + yol)).timeout(Duration.ofSeconds(12))
                .header("authorization", "Bearer " + BELIRTEC).header("content-type", "application/json");
        b.method(yontem, govde == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(govde.toString()));
        HTTP.sendAsync(b.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)).whenComplete((r, e) -> {
            Minecraft.getInstance().execute(() -> {
                if (e != null) { hata = "Arkadaş sunucusuna bağlanılamadı."; return; }
                JsonElement v;
                try { v = JsonParser.parseString(r.body()); } catch (Exception x) { v = new JsonObject(); }
                if (r.statusCode() == 401) { hata = "Oturum düştü; launcher'dan oyunu yeniden aç."; return; }
                if (r.statusCode() >= 400) {
                    hata = v.isJsonObject() && v.getAsJsonObject().has("hata") ? v.getAsJsonObject().get("hata").getAsString() : "Sunucu hatası";
                    return;
                }
                hata = null;
                if (sonuc != null) sonuc.accept(v);
            });
        });
    }

    private static List<JsonObject> liste(JsonElement v) {
        List<JsonObject> l = new ArrayList<>();
        if (v != null && v.isJsonArray()) for (JsonElement e : v.getAsJsonArray()) if (e.isJsonObject()) l.add(e.getAsJsonObject());
        return l;
    }

    /** Arkadaşlar, istekler ve (oyun açıkken) çevrimiçi durumu. */
    public static void yenile() {
        Minecraft mc = Minecraft.getInstance();
        JsonObject d = new JsonObject();
        var s = mc.getSingleplayerServer();
        String kod = Paylasim.kod();
        if (kod != null && s != null && s.isPublished()) {
            d.addProperty("durum", "Dünyasını paylaşıyor: " + s.getWorldData().getLevelName());
            JsonObject p = new JsonObject();
            p.addProperty("adres", kod);
            p.addProperty("dunya", s.getWorldData().getLevelName());
            p.addProperty("surum", net.minecraft.SharedConstants.getCurrentVersion().name());
            p.addProperty("yukleyici", "fabric");
            p.add("modlar", Paylasim.modlar());
            p.add("projeler", new JsonArray());
            d.add("paylasim", p);
        } else {
            d.addProperty("durum", mc.level != null ? (s != null ? "Tek oyunculu oynuyor" : "Sunucuda oynuyor") : "Oyunda, menüde");
        }
        istek("POST", "/durum", d, v -> {});
        istek("GET", "/arkadaslar", null, v -> { arkadaslar = liste(v); yuklendi = true; });
        istek("GET", "/istekler", null, v -> {
            if (!v.isJsonObject()) return;
            gelen = liste(v.getAsJsonObject().get("gelen"));
            giden = liste(v.getAsJsonObject().get("giden"));
        });
    }

    public static void ara(String metin) {
        istek("GET", "/oyuncular?ara=" + URLEncoder.encode(metin, StandardCharsets.UTF_8), null, v -> oyuncular = liste(v));
    }

    public static void istekGonder(String ad, Consumer<String> bitti) {
        JsonObject o = new JsonObject();
        o.addProperty("ad", ad);
        istek("POST", "/istek", o, v -> {
            boolean arkadas = v.isJsonObject() && v.getAsJsonObject().has("arkadas");
            bitti.accept(arkadas ? ad + " ile artık arkadaşsınız" : ad + " adlı oyuncuya istek gönderildi");
            yenile();
        });
    }

    public static void yanitla(long id, boolean kabul) {
        JsonObject o = new JsonObject();
        o.addProperty("id", id);
        o.addProperty("kabul", kabul);
        istek("POST", "/istek/yanit", o, v -> yenile());
    }

    /** Açık sohbet: yeni mesajları getirir. */
    public static void sohbetAc(String id) {
        acikSohbet = id;
        sonSohbet = 0;
        sohbetGetir();
    }

    private static void sohbetGetir() {
        String id = acikSohbet;
        if (id == null) return;
        List<JsonObject> var = MESAJLAR.computeIfAbsent(id, x -> new ArrayList<>());
        long son = var.isEmpty() ? 0 : var.get(var.size() - 1).get("id").getAsLong();
        istek("GET", "/sohbet/" + URLEncoder.encode(id, StandardCharsets.UTF_8) + "?sonra=" + son, null, v -> {
            List<JsonObject> l = MESAJLAR.computeIfAbsent(id, x -> new ArrayList<>());
            for (JsonObject m : liste(v)) if (l.isEmpty() || m.get("id").getAsLong() > l.get(l.size() - 1).get("id").getAsLong()) l.add(m);
        });
    }

    public static void mesajGonder(String id, String metin) {
        JsonObject o = new JsonObject();
        o.addProperty("metin", metin);
        istek("POST", "/sohbet/" + URLEncoder.encode(id, StandardCharsets.UTF_8), o, v -> sohbetGetir());
    }

    public static void sohbetKapat() {
        acikSohbet = null;
    }

    public static int bekleyenIstek() {
        return gelen.size();
    }

    public static void tik(Minecraft mc) {
        if (!aktif()) return;
        sayac++;
        if (sayac == 40 || sayac % 1200 == 0) yenile(); // açılışta ve 60 sn'de bir
        if (acikSohbet != null && System.currentTimeMillis() - sonSohbet > 3000) {
            sonSohbet = System.currentTimeMillis();
            sohbetGetir();
        }
    }
}
