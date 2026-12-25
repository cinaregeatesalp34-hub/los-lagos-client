package com.loslagos.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * "Şu an çalan" bilgisi. Launcher (Windows GSMTC) oyun klasörüne loslagos-medya.json yazar:
 * {baslik, sanatci, kaynak, konum, sure, oynuyor, zaman, kapak}. Düğmeler loslagos-medya-komut.json'a komut yazar,
 * launcher bunu okuyup Windows medya oturumuna iletir.
 */
public final class Medya {
    private static final Path DOSYA = FabricLoader.getInstance().getGameDir().resolve("loslagos-medya.json");
    private static final Path KOMUT = FabricLoader.getInstance().getGameDir().resolve("loslagos-medya-komut.json");
    public static final Identifier KAPAK = Identifier.fromNamespaceAndPath("loslagos", "medya_kapak");

    public static String baslik = "", sanatci = "", kaynak = "";
    public static double konum, sure;
    public static boolean oynuyor, var, kapakVar;
    private static long zaman, okunma, dosyaZamani = -1;
    private static String kapakYolu = "";
    private static long kapakZamani = -1;
    private static DynamicTexture kapakDoku;

    private Medya() {}

    private static String yazi(JsonObject o, String a) {
        return o.has(a) && o.get(a).isJsonPrimitive() ? o.get(a).getAsString() : "";
    }

    private static double sayi(JsonObject o, String a) {
        try { return o.has(a) && o.get(a).isJsonPrimitive() ? o.get(a).getAsDouble() : 0; } catch (Exception e) { return 0; }
    }

    /** Saniyede en fazla bir kez dosyayı yeniden okur. */
    public static void guncelle() {
        long simdi = System.currentTimeMillis();
        if (simdi - okunma < 500) return;
        okunma = simdi;
        try {
            if (!Files.exists(DOSYA)) { var = false; return; }
            long dz = Files.getLastModifiedTime(DOSYA).toMillis();
            if (dz == dosyaZamani) return;
            dosyaZamani = dz;
            JsonObject o = JsonParser.parseString(Files.readString(DOSYA, StandardCharsets.UTF_8)).getAsJsonObject();
            baslik = yazi(o, "baslik");
            sanatci = yazi(o, "sanatci");
            kaynak = yazi(o, "kaynak");
            konum = sayi(o, "konum");
            sure = sayi(o, "sure");
            oynuyor = o.has("oynuyor") && o.get("oynuyor").getAsBoolean();
            zaman = (long) sayi(o, "zaman");
            if (zaman <= 0) zaman = dz;
            var = !baslik.isEmpty();
            kapakYukle(yazi(o, "kapak"));
        } catch (Exception e) {
            var = false;
        }
    }

    /** Oynuyorsa son okumadan bu yana geçen süreyi ekleyerek anlık konum. */
    public static double anlikKonum() {
        double k = konum;
        if (oynuyor && zaman > 0) k += (System.currentTimeMillis() - zaman) / 1000.0;
        return sure > 0 ? Math.max(0, Math.min(sure, k)) : Math.max(0, k);
    }

    private static void kapakYukle(String yol) {
        try {
            if (yol.isEmpty() || !Files.exists(Path.of(yol))) { kapakVar = false; return; }
            long kz = Files.getLastModifiedTime(Path.of(yol)).toMillis();
            if (yol.equals(kapakYolu) && kz == kapakZamani && kapakVar) return;
            kapakYolu = yol;
            kapakZamani = kz;
            NativeImage resim;
            try (InputStream in = Files.newInputStream(Path.of(yol))) {
                resim = NativeImage.read(in);
            }
            Minecraft mc = Minecraft.getInstance();
            if (kapakDoku != null) {
                kapakDoku.setPixels(resim);
                kapakDoku.upload();
            } else {
                kapakDoku = new DynamicTexture(() -> "loslagos medya kapak", resim);
                mc.getTextureManager().register(KAPAK, kapakDoku);
            }
            kapakVar = true;
        } catch (Exception e) {
            kapakVar = false;
        }
    }

    /** oynat_durdur | onceki | sonraki */
    public static void komut(String k) {
        try {
            String json = "{\"komut\":\"" + k + "\",\"zaman\":" + System.currentTimeMillis() + "}";
            Path gecici = KOMUT.resolveSibling("loslagos-medya-komut.tmp");
            Files.writeString(gecici, json, StandardCharsets.UTF_8);
            Files.move(gecici, KOMUT, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            if (k.equals("oynat_durdur")) {
                // anında geri bildirim; launcher bir sonraki yazımda doğrusunu bildirir
                konum = anlikKonum();
                zaman = System.currentTimeMillis();
                oynuyor = !oynuyor;
            }
        } catch (Exception e) {
            LosLagosClient.LOG.warn("Medya komutu yazılamadı", e);
        }
    }

    public static String sureYaz(double s) {
        int t = (int) Math.max(0, s);
        int sa = t / 3600, dk = (t % 3600) / 60, sn = t % 60;
        return sa > 0 ? String.format("%d:%02d:%02d", sa, dk, sn) : String.format("%d:%02d", dk, sn);
    }
}
