package com.loslagos.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Los Lagos Client ayarları: config/loslagos.json */
public class Ayarlar {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path YOL = FabricLoader.getInstance().getConfigDir().resolve("loslagos.json");
    private static Ayarlar ornek;

    public boolean tanitimGoruldu = false;
    public boolean ozelMenu = true;
    public boolean blokCercevesi = true;
    public int cerceveRengi = 0xFFD8A93C; // Los Lagos altını
    public float cerceveKalinligi = 3f;
    public boolean skin3d = true;
    public boolean dalgaliPelerin = true;
    /** 0 = kapalı, 1 = performans, 2 = kalite */
    public int hareketBulaniklik = 0;
    /** Ana menüde son seçilen sekme: true = Çok oyunculu */
    public boolean sonSekmeCok = true;
    public boolean haberlerOkundu = false;
    public boolean azaltilmisHareket = false;
    /** 0 kapalı, 1 hızlı, 2 akıcı, 3 gerçek zamanlı (LambDynamicLights) */
    public int dinamikIsik = 2;
    public float cerceveOpaklik = 0.45f;
    public boolean cerceveDuvar = false, cerceveAnim = false, cerceveDolgu = false;
    public int cerceveRenkNo = 0;
    /** Hareket bulanıklığı gücü 0..1 */
    public float bulaniklikGucu = 0.25f;
    /** Sağ Shift: 0 Los Lagos ayarları, 1 mod menüsü */
    public int sagShift = 0;
    /** Gardırop kıyafetleri: her biri kategori adı -> eşya kimliği */
    public java.util.List<java.util.Map<String, String>> kiyafetler = new java.util.ArrayList<>();
    public int aktifKiyafet = 0;
    /** Sol üstte FPS ve (altında) koordinat göstergesi */
    public boolean fpsGoster = false, koordinatGoster = false;

    /** Şu an giyilen kıyafet (yoksa oluşturur). */
    public java.util.Map<String, String> giyilen() {
        if (kiyafetler == null) kiyafetler = new java.util.ArrayList<>();
        if (kiyafetler.isEmpty()) kiyafetler.add(new java.util.HashMap<>());
        aktifKiyafet = Math.max(0, Math.min(kiyafetler.size() - 1, aktifKiyafet));
        return kiyafetler.get(aktifKiyafet);
    }

    public static Ayarlar al() {
        if (ornek == null) {
            try {
                ornek = Files.exists(YOL) ? GSON.fromJson(Files.readString(YOL), Ayarlar.class) : new Ayarlar();
            } catch (Exception e) {
                ornek = new Ayarlar();
            }
            if (ornek == null) ornek = new Ayarlar();
            ornek.hareketBulaniklik = Math.max(0, Math.min(2, ornek.hareketBulaniklik));
        }
        return ornek;
    }

    public void kaydet() {
        try {
            Files.createDirectories(YOL.getParent());
            Files.writeString(YOL, GSON.toJson(this));
        } catch (Exception e) {
            LosLagosClient.LOG.warn("Ayarlar kaydedilemedi", e);
        }
    }
}
