package com.loslagos.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModEnvironment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.network.chat.contents.TranslatableContents;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Arkadaşlarla oynama (Safra P2P):
 * - Dünyayı paylaşan: Safra sohbete "paylaşım kodu" yazınca kod yakalanır; dünya adı, sürüm ve
 *   sunucu tarafını etkileyen modların listesiyle loslagos-paylasim.json'a yazılır (launcher sosyal sunucuya bildirir).
 * - Katılan: launcher loslagos-katil.json'a kodu koyar; menü hazır olunca menü dünyasından çıkılıp koda bağlanılır.
 */
public final class Paylasim {
    private static final Path DOSYA = FabricLoader.getInstance().getGameDir().resolve("loslagos-paylasim.json");
    private static final Path KATIL = FabricLoader.getInstance().getGameDir().resolve("loslagos-katil.json");
    private static String kod;
    private static int sayac;
    private static long baglanmaZamani;

    /** Arkadaş dünyasına bağlanılırken menü dünyası yeniden açılmasın. */
    public static boolean baglaniyor() {
        return System.currentTimeMillis() - baglanmaZamani < 30_000;
    }

    private Paylasim() {}

    public static void kur() {
        ClientReceiveMessageEvents.GAME.register((mesaj, ustte) -> {
            if (mesaj.getContents() instanceof TranslatableContents t && t.getKey().equals("safra.p2p.host.started") && t.getArgs().length > 0) {
                Object a = t.getArgs()[0];
                kod = a instanceof net.minecraft.network.chat.Component c ? c.getString() : String.valueOf(a);
                yaz(Minecraft.getInstance());
            }
        });
    }

    /** Sunucu tarafını etkileyen (yalnız client olmayan) modlar: "kimlik@sürüm". */
    public static JsonArray modlar() {
        JsonArray l = new JsonArray();
        for (ModContainer m : FabricLoader.getInstance().getAllMods()) {
            var md = m.getMetadata();
            if (m.getContainingMod().isPresent() || md.getEnvironment() == ModEnvironment.CLIENT) continue;
            String id = md.getId();
            if (id.equals("minecraft") || id.equals("java") || id.equals("fabricloader") || md.getType().equals("builtin")) continue;
            l.add(id + "@" + md.getVersion().getFriendlyString());
        }
        return l;
    }

    private static void yaz(Minecraft mc) {
        try {
            var s = mc.getSingleplayerServer();
            if (kod == null || s == null || !s.isPublished()) { Files.deleteIfExists(DOSYA); return; }
            JsonObject o = new JsonObject();
            o.addProperty("kod", kod);
            o.addProperty("dunya", s.getWorldData().getLevelName());
            o.addProperty("surum", net.minecraft.SharedConstants.getCurrentVersion().name());
            o.addProperty("yukleyici", "fabric");
            o.addProperty("zaman", System.currentTimeMillis());
            o.add("modlar", modlar());
            Files.writeString(DOSYA, o.toString(), StandardCharsets.UTF_8);
        } catch (Exception e) {
            LosLagosClient.LOG.warn("Paylaşım bilgisi yazılamadı", e);
        }
    }

    /** Bu oyunun Safra paylaşım kodu (paylaşım yoksa null). */
    public static String kod() {
        return kod;
    }

    /** Arkadaşın Safra koduna bağlanır (açık dünyadan çıkarak). */
    public static void katil(Minecraft mc, String k, String ad) {
        String adres = k;
        try { // Safra'nın kodu "Doğrudan Bağlan" adresine çevirme yöntemi
            adres = (String) Class.forName("org.developerkubilay.safra.client.p2p.P2pManager")
                    .getMethod("toStoredAddress", String.class).invoke(null, k);
        } catch (Exception e) {
            LosLagosClient.LOG.warn("Safra bulunamadı, kod doğrudan adres olarak deneniyor");
        }
        ServerData sd = new ServerData(ad != null ? ad + " dünyası" : "Arkadaş dünyası", adres, ServerData.Type.OTHER);
        String son = adres;
        baglanmaZamani = System.currentTimeMillis();
        Runnable baglan = () -> ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(son), sd, false, null);
        if (mc.level != null) { mc.disconnect(new TitleScreen(), false); mc.execute(baglan); }
        else baglan.run();
    }

    public static void tik(Minecraft mc) {
        if (++sayac % 200 == 0) {
            if (mc.getSingleplayerServer() == null || !mc.getSingleplayerServer().isPublished() || MenuDunyasi.aktif()) kod = null;
            if (kod != null) yaz(mc); else try { Files.deleteIfExists(DOSYA); } catch (Exception ignored) {}
        }
        // Katılma isteği: menü hazırken (ya da başlık ekranında) koda bağlan
        if (sayac % 20 == 0 && Files.exists(KATIL) && (MenuDunyasi.hazir() || (mc.level == null && mc.screen != null))) {
            try {
                JsonObject o = JsonParser.parseString(Files.readString(KATIL, StandardCharsets.UTF_8)).getAsJsonObject();
                Files.deleteIfExists(KATIL);
                katil(mc, o.get("kod").getAsString(), o.has("ad") ? o.get("ad").getAsString() : null);
            } catch (Exception e) {
                LosLagosClient.LOG.warn("Katılma isteği okunamadı", e);
            }
        }
    }
}
