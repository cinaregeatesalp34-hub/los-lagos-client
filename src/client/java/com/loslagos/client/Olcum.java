package com.loslagos.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.Difficulty;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Geliştirici FPS ölçümü (LOSLAGOS_FOTO=olcum): sabit tohumlu dünya, hep aynı nokta ve bakış, gündüz, açık hava.
 * Chunk'lar yüklendikten sonra 20 sn boyunca saniyede bir FPS örneklenir; sonuç oyun klasöründe olcum-sonuc.txt.
 * Böylece aynı yerde, aynı ayarlarla "öncesi / sonrası" karşılaştırılabilir.
 */
public final class Olcum {
    private static final String DUNYA = "loslagos-olcum";
    private static final long TOHUM = 20261216L;
    private static int asama, sayac;
    private static final List<Integer> ORNEK = new ArrayList<>();

    private Olcum() {}

    public static void basla(Minecraft mc) {
        if (!mc.getWindow().isFullscreen()) mc.getWindow().toggleFullScreen();
        try {
            if (Files.exists(mc.gameDirectory.toPath().resolve("saves").resolve(DUNYA).resolve("level.dat"))) {
                mc.createWorldOpenFlows().openWorld(DUNYA, () -> {});
            } else {
                LevelSettings ayar = new LevelSettings(DUNYA, GameType.CREATIVE, false, Difficulty.PEACEFUL, true,
                        new GameRules(FeatureFlags.DEFAULT_FLAGS), WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel(DUNYA, ayar, new WorldOptions(TOHUM, true, false),
                        WorldPresets::createNormalWorldDimensions, new net.minecraft.client.gui.screens.TitleScreen());
            }
        } catch (Exception e) {
            LosLagosClient.LOG.error("Ölçüm dünyası açılamadı", e);
            mc.stop();
        }
        asama = 1;
    }

    /** true dönerse ölçüm bitti. */
    public static boolean tik(Minecraft mc) {
        if (asama == 1) {
            if (mc.player == null || mc.level == null || mc.getConnection() == null || mc.screen != null) return false;
            var c = mc.getConnection();
            c.sendCommand("gamemode creative");
            c.sendCommand("time set 6000");
            c.sendCommand("weather clear 100000");
            c.sendCommand("gamerule advance_time false");
            c.sendCommand("gamerule advance_weather false");
            c.sendCommand("tp @s 8 100 8 45 8");
            mc.player.getAbilities().flying = true;
            asama = 2;
            sayac = 0;
            return false;
        }
        if (asama == 2) {
            if (mc.player != null) {
                mc.player.getAbilities().flying = true;
                mc.player.setDeltaMovement(0, 0, 0);
            }
            sayac++;
            // ilk 35 sn: chunk'lar yüklensin, derleyiciler ısınsın; sonra 20 sn ölç
            if (sayac > 700 && sayac % 20 == 0) ORNEK.add(mc.getFps());
            if (sayac >= 700 + 400) {
                yaz(mc);
                asama = 3;
                return true;
            }
        }
        return false;
    }

    private static void yaz(Minecraft mc) {
        double ort = ORNEK.stream().mapToInt(Integer::intValue).average().orElse(0);
        int en = ORNEK.stream().mapToInt(Integer::intValue).min().orElse(0), ust = ORNEK.stream().mapToInt(Integer::intValue).max().orElse(0);
        String s = String.format(java.util.Locale.ROOT, "ortalama=%.0f en_dusuk=%d en_yuksek=%d ornek=%s", ort, en, ust, ORNEK);
        LosLagosClient.LOG.info("[OLCUM] {}", s);
        try { Files.writeString(mc.gameDirectory.toPath().resolve("olcum-sonuc.txt"), s); } catch (Exception ignored) {}
        net.minecraft.client.Screenshot.grab(mc.gameDirectory, "olcum.png", mc.getMainRenderTarget(), 1, m -> {});
    }
}
