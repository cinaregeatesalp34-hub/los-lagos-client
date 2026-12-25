// 1.20.1 sürümü (authlib 4, SkinManager.getInsecureSkinInformation, PlayerSkin yok → uyum.PlayerSkin). Ana kaynak: src/client/java/com/loslagos/client/Skin.java
package com.loslagos.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import com.loslagos.client.uyum.PlayerSkin;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * Oyuncunun gerçek skini. Oturum profilinde skin yoksa (çevrimdışı/deneme açılışı) Mojang'ın herkese açık
 * profil servisinden oyuncu adıyla bulunur ve config/loslagos-skin.json'a önbelleğe alınır; böylece sonraki
 * açılışlarda karakter beklemeden kendi skininle görünür.
 */
public final class Skin {
    private static final Path ONBELLEK = FabricLoader.getInstance().getConfigDir().resolve("loslagos-skin.json");
    private static Supplier<PlayerSkin> lookup;
    private static boolean arandi;

    private Skin() {}

    /** Launcher'da seçilen yerel skin (oyun klasöründe loslagos-skin.png): isimle girenler için. */
    private static final Path YEREL = FabricLoader.getInstance().getGameDir().resolve("loslagos-skin.png");
    private static PlayerSkin yerel;
    private static long yerelZaman = -1;

    /** Çevrimdışı oturumda launcher'dan seçilen skin varsa onu döndürür (dosya değişince yenilenir). */
    public static PlayerSkin yerelSkin() {
        try {
            if (!ozellikYok() || !Files.exists(YEREL)) return null;
            long z = Files.getLastModifiedTime(YEREL).toMillis();
            if (z == yerelZaman) return yerel;
            yerelZaman = z;
            com.mojang.blaze3d.platform.NativeImage r;
            try (var in = Files.newInputStream(YEREL)) { r = com.mojang.blaze3d.platform.NativeImage.read(in); }
            if (r.getHeight() == 32) r = eskiSkiniCevir(r);
            if (r.getWidth() != 64 || r.getHeight() != 64) { yerel = null; return null; }
            boolean ince = ((r.getPixelRGBA(54, 20) >>> 24) & 255) == 0;
            var id = new net.minecraft.resources.ResourceLocation("loslagos", "yerel_skin_" + z);
            Minecraft.getInstance().getTextureManager().register(id, new net.minecraft.client.renderer.texture.DynamicTexture(r));
            var doku = id;
            yerel = new PlayerSkin(doku, null, null, null, ince ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, false);
        } catch (Exception e) {
            LosLagosClient.LOG.warn("Yerel skin okunamadı", e);
            yerel = null;
        }
        return yerel;
    }

    /** 64x32 eski skin biçimini 64x64'e çevirir (sol kol/bacak sağdakinin kopyası). */
    private static com.mojang.blaze3d.platform.NativeImage eskiSkiniCevir(com.mojang.blaze3d.platform.NativeImage e) {
        var y = new com.mojang.blaze3d.platform.NativeImage(64, 64, true);
        for (int j = 0; j < 32; j++) for (int i = 0; i < 64; i++) y.setPixelRGBA(i, j, e.getPixelRGBA(i, j));
        for (int j = 16; j < 32; j++) for (int i = 0; i < 16; i++) y.setPixelRGBA(16 + i, 32 + j, e.getPixelRGBA(i, j));
        for (int j = 16; j < 32; j++) for (int i = 40; i < 56; i++) y.setPixelRGBA(i - 8, 32 + j, e.getPixelRGBA(i, j));
        e.close();
        return y;
    }

    public static PlayerSkin al() {
        PlayerSkin ys = yerelSkin();
        if (ys != null) return ys;
        Minecraft mc = Minecraft.getInstance();
        if (lookup == null) {
            GameProfile p = mc.getUser().getGameProfile();
            if (p.getProperties().isEmpty()) {
                GameProfile o = onbellektenOku(p);
                if (o != null) p = o;
            }
            lookup = bul(p);
        }
        if (!arandi) {
            arandi = true;
            if (ozellikYok()) {
                String ad = mc.getUser().getName();
                CompletableFuture.runAsync(() -> {
                    try {
                        uuidBul(ad).ifPresent(p -> {
                            GameProfile tam = p;
                            try {
                                var r = mc.getMinecraftSessionService().fillProfileProperties(p, true);
                                if (r != null) tam = r;
                            } catch (Exception ignored) {
                            }
                            onbellegeYaz(tam);
                            GameProfile son = tam;
                            mc.execute(() -> lookup = bul(son));
                        });
                    } catch (Exception e) {
                        LosLagosClient.LOG.info("Skin bulunamadı: {}", e.toString());
                    }
                });
            }
        }
        return lookup.get();
    }

    private static GameProfile onbellektenOku(GameProfile p) {
        try {
            if (!Files.exists(ONBELLEK)) return null;
            JsonObject o = JsonParser.parseString(Files.readString(ONBELLEK, StandardCharsets.UTF_8)).getAsJsonObject();
            if (!p.getName().equalsIgnoreCase(o.get("ad").getAsString())) return null;
            String imza = o.has("imza") ? o.get("imza").getAsString() : null;
            Property t = imza == null ? new Property("textures", o.get("doku").getAsString())
                    : new Property("textures", o.get("doku").getAsString(), imza);
            GameProfile g = new GameProfile(UUID.fromString(o.get("uuid").getAsString()), p.getName());
            g.getProperties().put("textures", t);
            return g;
        } catch (Exception e) {
            return null;
        }
    }

    private static void onbellegeYaz(GameProfile p) {
        try {
            for (Property t : p.getProperties().get("textures")) {
                JsonObject o = new JsonObject();
                o.addProperty("ad", p.getName());
                o.addProperty("uuid", p.getId().toString());
                o.addProperty("doku", t.getValue());
                if (t.getSignature() != null) o.addProperty("imza", t.getSignature());
                Files.writeString(ONBELLEK, o.toString(), StandardCharsets.UTF_8);
                return;
            }
        } catch (Exception ignored) {
        }
    }

    /** 1.21.9 öncesi: oyuncu adından UUID (Mojang'ın herkese açık API'si). */
    private static java.util.Optional<GameProfile> uuidBul(String ad) {
        try {
            var istek = java.net.http.HttpRequest.newBuilder(java.net.URI.create("https://api.mojang.com/users/profiles/minecraft/" + ad)).GET().build();
            var yanit = java.net.http.HttpClient.newHttpClient().send(istek, java.net.http.HttpResponse.BodyHandlers.ofString());
            if (yanit.statusCode() != 200) return java.util.Optional.empty();
            JsonObject o = JsonParser.parseString(yanit.body()).getAsJsonObject();
            String h = o.get("id").getAsString();
            UUID id = UUID.fromString(h.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5"));
            return java.util.Optional.of(new GameProfile(id, o.get("name").getAsString()));
        } catch (Exception e) {
            return java.util.Optional.empty();
        }
    }

    private static Boolean ozellikYok;

    /** Oturumda imzalı skin özelliği yok mu (çevrimdışı/deneme açılışı)? Bir kez sorulur. */
    private static boolean ozellikYok() {
        if (ozellikYok == null) {
            try { ozellikYok = Minecraft.getInstance().getProfileProperties().isEmpty(); }
            catch (Exception e) { ozellikYok = true; }
        }
        return ozellikYok;
    }

    /** 1.20.2+ SkinManager.lookupInsecure karşılığı: doku bilgisini çözer, indirmeyi başlatır. */
    private static Supplier<PlayerSkin> bul(GameProfile p) {
        Minecraft mc = Minecraft.getInstance();
        PlayerSkin sonuc;
        try {
            var m = mc.getSkinManager().getInsecureSkinInformation(p);
            var t = m.get(com.mojang.authlib.minecraft.MinecraftProfileTexture.Type.SKIN);
            if (t != null) {
                var doku = mc.getSkinManager().registerTexture(t, com.mojang.authlib.minecraft.MinecraftProfileTexture.Type.SKIN);
                sonuc = new PlayerSkin(doku, t.getUrl(), null, null, PlayerSkin.Model.coz(t.getMetadata("model")), false);
            } else sonuc = varsayilan(p);
        } catch (Exception e) {
            sonuc = varsayilan(p);
        }
        PlayerSkin s = sonuc;
        return () -> s;
    }

    private static PlayerSkin varsayilan(GameProfile p) {
        var id = p.getId() != null ? p.getId() : UUID.nameUUIDFromBytes(("OfflinePlayer:" + p.getName()).getBytes(StandardCharsets.UTF_8));
        return new PlayerSkin(net.minecraft.client.resources.DefaultPlayerSkin.getDefaultSkin(id), null, null, null,
                PlayerSkin.Model.coz(net.minecraft.client.resources.DefaultPlayerSkin.getSkinModelName(id)), false);
    }

    public static Supplier<PlayerSkin> tedarik() {
        return Skin::al;
    }
}
