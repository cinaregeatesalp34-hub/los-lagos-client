package com.loslagos.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.ArrayList;
import java.util.List;

/**
 * Geliştirici aracı: menü arka planı için karlı yılbaşı sahnesi kurar ve 1920x1080 görüntüsünü çeker
 * (screenshots/sahne.png). Düz dünyada kar zemin, köy evleri, süslü çam, hediye kutuları, fenerler, kardan adam.
 * Kamera öyle konur ki ana menüdeki karakter (ekranda 1073, 800) boş kar alanına basar.
 */
public final class SahneKurucu {
    private static int asama = 0, bekle = 0, komutSira = 0;
    private static final List<String> KOMUTLAR = new ArrayList<>();

    private SahneKurucu() {}

    private static boolean oyunTesti;

    /** Kozmetik testi: dünyada kıyafet giyip arkadan/önden görüntü alır. */
    public static void oyunTesti(Minecraft mc) {
        oyunTesti = true;
        var g = Ayarlar.al().giyilen();
        g.clear();
        g.put("SAPKA", "sapka_3_0");
        g.put("KANAT", "kanat_0_5");
        g.put("PELERIN", com.loslagos.client.kozmetik.Kozmetik.kategoride(com.loslagos.client.kozmetik.Kozmetik.Kategori.PELERIN).get(24).id());
        g.put("GOZLUK", "gozluk_1_0");
        basla(mc);
        KOMUTLAR.clear();
        k("gamemode creative @s");
        k("time set 6000");
        k("tp @s 0.5 -60 0.5 0 0");
    }

    public static void basla(Minecraft mc) {
        GameRules kurallar = new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures());
        LevelSettings ayar = new LevelSettings("Los Lagos Sahne", GameType.CREATIVE, false, Difficulty.PEACEFUL, true, kurallar, WorldDataConfiguration.DEFAULT);
        mc.createWorldOpenFlows().createFreshLevel("loslagos-sahne-" + System.currentTimeMillis(), ayar,
                new WorldOptions(5353L, false, false), WorldPresets::createFlatWorldDimensions, null);
        if (!oyunTesti) komutlariHazirla();
        asama = 1;
    }

    /** Her tik çağrılır; true dönerse iş bitti. */
    public static boolean tik(Minecraft mc) {
        if (asama == 1) {
            if (mc.player == null || mc.level == null || mc.getConnection() == null || mc.screen != null) return false;
            bekle = 60;
            asama = 2;
            if (!oyunTesti && !mc.getWindow().isFullscreen()) mc.getWindow().toggleFullScreen();
            if (!oyunTesti) mc.options.renderDistance().set(5);
        } else if (asama == 2) {
            if (--bekle > 0) return false;
            // her tik birkaç komut
            for (int i = 0; i < 4 && komutSira < KOMUTLAR.size(); i++) mc.getConnection().sendCommand(KOMUTLAR.get(komutSira++));
            if (komutSira >= KOMUTLAR.size()) {
                mc.options.hideGui = !oyunTesti;
                mc.options.fov().set(70);
                bekle = 460;
                asama = 3;
            }
        } else if (asama == 3 && oyunTesti) {
            if (bekle == 200) mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            if (bekle == 100) { Screenshot.grab(mc.gameDirectory, "kozmetik-arka.png", mc.getMainRenderTarget(), 1, m -> {}); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); }
            if (--bekle > 0) return false;
            Screenshot.grab(mc.gameDirectory, "kozmetik-on.png", mc.getMainRenderTarget(), 1, m -> {});
            bekle = 40;
            asama = 4;
        } else if (asama == 3) {
            if (bekle == 120) mc.getConnection().sendCommand("tp @s 0.5 -55.12 -5.0 0 38");
            if (--bekle > 0) return false;
            Screenshot.grab(mc.gameDirectory, "sahne.png", mc.getMainRenderTarget(), 1, m -> {});
            bekle = 40;
            asama = 4;
        } else if (asama == 4) {
            return --bekle <= 0;
        }
        return false;
    }

    private static void k(String s) { KOMUTLAR.add(s); }

    /** Ölçekli blok görüntüsü (Minecraft tarzı kendi modellerimiz: hediye, ağaç, takvim). */
    private static void bd(String blok, double x, double y, double z, double sx, double sy, double sz) {
        k(String.format(java.util.Locale.ROOT,
                "summon block_display %.3f %.3f %.3f {block_state:{Name:\"%s\"},brightness:{sky:15,block:12},"
                        + "transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[%.3ff,%.3ff,%.3ff]}}",
                x, y, z, blok, sx, sy, sz));
    }

    private static void yazi(String s, double x, double y, double z, String renk) {
        k(String.format(java.util.Locale.ROOT,
                "summon text_display %.3f %.3f %.3f {text:{text:\"%s\",color:\"%s\",bold:true},background:0,brightness:{sky:15,block:15},"
                        + "transformation:{left_rotation:[0f,1f,0f,0f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[0.45f,0.45f,0.45f]}}",
                x, y, z, s, renk));
    }

    private static void komutlariHazirla() {
        KOMUTLAR.clear();
        k("gamemode spectator @s");
        k("tp @s 0.5 -55.12 -5.0 0 38");
        k("time set 17500");
        k("gamerule advance_time false");
        k("gamerule advance_weather false");
        k("weather clear 100000");
        for (int x = -96; x < 96; x += 32) for (int z = -64; z < 96; z += 32)
            k("fillbiome " + x + " -64 " + z + " " + (x + 31) + " -40 " + (z + 31) + " minecraft:snowy_taiga");
        for (int x = -96; x < 96; x += 64) for (int z = -64; z < 96; z += 64)
            k("fill " + x + " -61 " + z + " " + (x + 63) + " -61 " + (z + 63) + " minecraft:snow_block");
        for (int x = -96; x < 96; x += 64) for (int z = -64; z < 96; z += 64)
            k("fill " + x + " -60 " + z + " " + (x + 63) + " -60 " + (z + 63) + " minecraft:snow[layers=1]");
        // zemin: ışıklı toprak patika (sol önden takvime), kar blokları, karanlık buz çukurları
        int[][] patika = {{9, -5}, {8, -4}, {7, -4}, {7, -3}, {6, -3}, {6, -2}, {5, -2}, {5, -1}, {8, -5}, {9, -4}, {6, -4}, {4, -1}};
        for (int[] p : patika) { k("setblock " + p[0] + " -61 " + p[1] + " minecraft:coarse_dirt"); k("setblock " + p[0] + " -60 " + p[1] + " minecraft:air"); }
        int[][] cukur = {{-3, 2}, {-4, 3}, {-2, 6}, {-1, 6}, {-6, -2}};
        for (int[] c : cukur) { k("setblock " + c[0] + " -60 " + c[1] + " minecraft:air"); k("setblock " + c[0] + " -61 " + c[1] + " minecraft:water"); k("setblock " + c[0] + " -62 " + c[1] + " minecraft:blue_ice"); }
        int[][] karBlok = {};
        for (int[] c : karBlok) k("setblock " + c[0] + " -60 " + c[1] + " minecraft:snow_block");
        // evler: sağda büyük ahşap ev, solda yakın evler, arkada köy
        k("place template minecraft:village/snowy/houses/snowy_medium_house_2 -16 -61 2 none");
        k("place template minecraft:village/snowy/houses/snowy_medium_house_1 -14 -61 14 none");
        k("place template minecraft:village/snowy/houses/snowy_small_house_2 11 -61 4 clockwise_90");
        k("place template minecraft:village/snowy/houses/snowy_small_house_3 2 -61 13 none");
        k("place template minecraft:village/snowy/houses/snowy_small_house_5 -4 -61 16 none");
        k("place template minecraft:village/snowy/houses/snowy_medium_house_3 12 -61 16 none");
        // ufku kapatan evler (uzaklar görünmesin)
        String[][] halka = {{"snowy_medium_house_1","-6","26"},{"snowy_medium_house_2","8","26"},{"snowy_small_house_4","20","24"},{"snowy_small_house_6","-20","24"},
            {"snowy_medium_house_3","-30","12"},{"snowy_medium_house_2","24","10"},{"snowy_small_house_2","-2","34"},{"snowy_small_house_3","14","34"},{"snowy_small_house_5","-16","34"}};
        for (String[] h : halka) k("place template minecraft:village/snowy/houses/" + h[0] + " " + h[1] + " -61 " + h[2] + " none");
        // yılbaşı şapkalı köylüler (arkada, kameraya dönük)
        double[][] koylu = {{-2.5, 7.5}, {1.5, 8.5}, {-5.5, 9.5}, {5.5, 10.5}, {-8.5, 6.5}};
        for (double[] v : koylu) k(String.format(java.util.Locale.ROOT, "summon villager %.1f -60 %.1f {NoAI:1b,PersistenceRequired:1b,Silent:1b,Invulnerable:1b,Rotation:[180f,0f],VillagerData:{type:\"minecraft:snow\",profession:\"minecraft:none\",level:1},Passengers:[{id:\"minecraft:block_display\",block_state:{Name:\"minecraft:red_wool\"},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[-0.27f,-0.42f,-0.27f],scale:[0.54f,0.32f,0.54f]}},{id:\"minecraft:block_display\",block_state:{Name:\"minecraft:white_wool\"},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[-0.3f,-0.5f,-0.3f],scale:[0.6f,0.12f,0.6f]}},{id:\"minecraft:block_display\",block_state:{Name:\"minecraft:red_wool\"},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[-0.13f,-0.12f,-0.05f],scale:[0.26f,0.2f,0.26f]}},{id:\"minecraft:block_display\",block_state:{Name:\"minecraft:white_wool\"},transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[-0.07f,0.05f,0.12f],scale:[0.14f,0.14f,0.14f]}}]}", v[0], v[1]));
        // sol arka dolsun: evler, ladinler, fener
        k("place template minecraft:village/snowy/houses/snowy_medium_house_2 24 -61 -4 clockwise_90");
        k("place template minecraft:village/snowy/houses/snowy_small_house_6 17 -61 9 clockwise_90");
        k("place template minecraft:village/snowy/houses/snowy_medium_house_1 22 -61 18 clockwise_90");
        int[][] solAgac = {{15, -2}, {16, 1}, {13, 3}, {10, 9}, {13, 13}, {9, 14}, {20, 4}, {21, 14}, {14, 22}, {18, 26}, {25, 6}, {12, -6}, {19, -4}};
        for (int[] e : solAgac) { k("setblock " + e[0] + " -61 " + e[1] + " minecraft:podzol"); k("setblock " + e[0] + " -60 " + e[1] + " minecraft:air"); k("place feature minecraft:spruce " + e[0] + " -60 " + e[1]); }
        k("fill 11 -60 6 11 -58 6 minecraft:spruce_fence");
        k("setblock 11 -57 6 minecraft:lantern");
        // en arkada büyük karlı dağ (iki zirve)
        int[][] dag = {{-10, 84, 46, 27}, {24, 78, 36, 21}, {50, 90, 30, 18}};
        for (int[] d : dag) {
            for (int i = 0; i < d[3]; i++) {
                int r = d[2] - i * d[2] / d[3], y = -61 + i;
                int r2 = (int) Math.round(r * 0.72);
                String blok = i > d[3] * 0.55 ? "minecraft:snow_block" : (i % 3 == 0 ? "minecraft:andesite" : "minecraft:stone");
                k("fill " + (d[0] - r) + " " + y + " " + (d[1] - r2) + " " + (d[0] + r) + " " + y + " " + (d[1] + r2) + " " + blok);
                k("fill " + (d[0] - r2) + " " + y + " " + (d[1] - r) + " " + (d[0] + r2) + " " + y + " " + (d[1] + r) + " " + blok);
                if (i <= d[3] * 0.55 && i % 2 == 0) k("fill " + (d[0] - r) + " " + (y + 1) + " " + (d[1] - r2) + " " + (d[0] + r) + " " + (y + 1) + " " + (d[1] + r2) + " minecraft:snow[layers=2] replace minecraft:air");
            }
        }
        int[] dagAgac = {-20, -12, -2, 8, 14, 26};
        for (int x : dagAgac) { k("setblock " + x + " -61 46 minecraft:podzol"); k("place feature minecraft:spruce " + x + " -60 46"); }
        int[][] ladin = {{16, 10}, {18, 2}, {8, 18}, {-8, 22}, {-20, 12}, {20, 20}, {0, 24}, {-24, 2}};
        for (int[] e : ladin) { k("setblock " + e[0] + " -61 " + e[1] + " minecraft:podzol"); k("setblock " + e[0] + " -60 " + e[1] + " minecraft:air"); k("place feature minecraft:spruce " + e[0] + " -60 " + e[1]); }
        // buz sütunları (sol arkada, örnekteki gibi)
        k("fill 7 -60 5 8 -48 6 minecraft:packed_ice");
        k("fill 8 -48 5 8 -46 5 minecraft:packed_ice");
        k("fill 5 -60 7 5 -54 8 minecraft:packed_ice");
        k("fill 6 -60 3 6 -58 3 minecraft:blue_ice");
        // fener direkleri
        int[][] fener = {{6, 1}, {8, 3}, {-4, 0}, {-9, 2}, {3, 6}};
        for (int[] fe : fener) {
            k("fill " + fe[0] + " -60 " + fe[1] + " " + fe[0] + " -57 " + fe[1] + " minecraft:spruce_fence");
            k("setblock " + fe[0] + " -56 " + fe[1] + " minecraft:lantern");
        }
        // --- advent takvimi: ahşap pano, kalın karlı çatı, peri ışıkları, çelenk, 24 kapak + numara
        double tx = 0.3, tz = 1.0, ty = -60;
        bd("minecraft:dark_oak_log", tx + 0.1, ty, tz + 0.05, 0.3, 0.6, 0.3);
        bd("minecraft:dark_oak_log", tx + 3.2, ty, tz + 0.05, 0.3, 0.6, 0.3);
        bd("minecraft:dark_oak_planks", tx, ty + 0.5, tz, 3.6, 2.3, 0.35);
        bd("minecraft:snow_block", tx - 0.15, ty + 2.78, tz - 0.12, 3.9, 0.32, 0.62);
        bd("minecraft:snow_block", tx + 0.4, ty + 3.08, tz - 0.05, 1.2, 0.1, 0.45);
        String[] kapak = {"minecraft:green_terracotta", "minecraft:red_concrete", "minecraft:white_concrete", "minecraft:green_concrete", "minecraft:red_terracotta", "minecraft:lime_concrete"};
        int[] sira = {4, 19, 1, 22, 8, 16, 2, 21, 11, 6, 17, 9, 14, 5, 7, 18, 20, 12, 24, 3, 23, 10, 13, 15};
        String[] renk = {"white", "#FFE27A", "#FF8A8A", "white", "#B8FF9A"};
        for (int r = 0; r < 4; r++) for (int c = 0; c < 6; c++) {
            int n = r * 6 + c;
            double x = tx + 0.12 + c * 0.57, y = ty + 2.3 - r * 0.47;
            bd(kapak[(n * 7 + r) % kapak.length], x, y, tz - 0.04, 0.5, 0.42, 0.05);
            yazi(String.valueOf(sira[n]), x + 0.25, y + 0.07, tz - 0.07, renk[n % renk.length]);
        }
        String[] isik = {"minecraft:ochre_froglight", "minecraft:pearlescent_froglight", "minecraft:verdant_froglight", "minecraft:shroomlight", "minecraft:sea_lantern"};
        for (int i = 0; i < 16; i++) bd(isik[i % isik.length], tx - 0.05 + i * 0.24, ty + 2.72 - (i % 2) * 0.06, tz - 0.14, 0.09, 0.09, 0.09);
        for (int i = 0; i < 6; i++) {
            bd(isik[(i + 2) % isik.length], tx - 0.08, ty + 2.5 - i * 0.36, tz - 0.12, 0.09, 0.09, 0.09);
            bd(isik[(i + 3) % isik.length], tx + 3.6, ty + 2.5 - i * 0.36, tz - 0.12, 0.09, 0.09, 0.09);
        }
        // çelenk (sağ yan) + kırmızı fiyonk
        double wx = tx - 0.25, wy = ty + 1.8;
        for (int i = 0; i < 12; i++) {
            double a = i * Math.PI / 6;
            bd("minecraft:spruce_leaves", wx, wy + Math.sin(a) * 0.32, tz + 0.15 + Math.cos(a) * 0.32, 0.14, 0.16, 0.16);
        }
        bd("minecraft:red_wool", wx - 0.02, wy - 0.38, tz + 0.1, 0.16, 0.14, 0.12);
        // --- hediye kutusu: kırmızı yün, beyaz kar benekleri, yeşil kurdele, fiyonk
        double hx = 1.8, hz = -1.0, hy = -60;
        bd("minecraft:red_wool", hx, hy, hz, 1.4, 1.1, 1.4);
        bd("minecraft:red_wool", hx - 0.07, hy + 1.05, hz - 0.07, 1.54, 0.3, 1.54);
        bd("minecraft:lime_wool", hx + 0.58, hy - 0.01, hz - 0.09, 0.24, 1.38, 1.58);
        bd("minecraft:lime_wool", hx - 0.09, hy - 0.01, hz + 0.58, 1.58, 1.38, 0.24);
        bd("minecraft:lime_wool", hx + 0.25, hy + 1.35, hz + 0.6, 0.42, 0.28, 0.22);
        bd("minecraft:lime_wool", hx + 0.73, hy + 1.35, hz + 0.6, 0.42, 0.28, 0.22);
        bd("minecraft:green_wool", hx + 0.6, hy + 1.37, hz + 0.6, 0.2, 0.24, 0.24);
        double[][] benek = {{0.1, 0.3}, {0.4, 0.8}, {1.0, 0.2}, {1.2, 0.7}, {0.2, 0.9}, {0.9, 0.95}};
        for (double[] b : benek) {
            bd("minecraft:white_wool", hx + b[0], hy + b[1] * 0.9, hz - 0.03, 0.1, 0.1, 0.03);
            bd("minecraft:white_wool", hx - 0.03, hy + b[1] * 0.85, hz + b[0], 0.03, 0.1, 0.1);
        }
        bd("minecraft:snow_block", hx + 0.05, hy + 1.35, hz + 0.05, 0.45, 0.04, 0.4);
        k("setblock 2 -59 -1 minecraft:light[level=10]");
        // küçük hediyeler
        bd("minecraft:blue_wool", 4.6, -60, -1.4, 0.55, 0.5, 0.55);
        bd("minecraft:white_wool", 4.82, -60.01, -1.45, 0.1, 0.53, 0.65);
        bd("minecraft:yellow_wool", 3.5, -60, 1.6, 0.45, 0.4, 0.45);
        bd("minecraft:red_wool", 3.68, -60.01, 1.55, 0.1, 0.43, 0.55);
        // --- ince, küçük yılbaşı ağacı (kar bloğu üstünde), ışıklar, altın yıldız
        double ax = 4.1, az = 0.0, ay = -60;
        bd("minecraft:snow_block", ax - 0.5, ay, az - 0.5, 1.0, 0.35, 1.0);
        bd("minecraft:spruce_log", ax - 0.1, ay + 0.3, az - 0.1, 0.2, 2.1, 0.2);
        double[] gen = {0.95, 0.8, 0.68, 0.55, 0.42, 0.3, 0.2};
        for (int i = 0; i < gen.length; i++) {
            bd("minecraft:moss_block", ax - gen[i] * 0.43, ay + 0.52 + i * 0.27, az - gen[i] * 0.43, gen[i] * 0.86, 0.26, gen[i] * 0.86);
            bd("minecraft:spruce_leaves", ax - gen[i] / 2, ay + 0.5 + i * 0.27, az - gen[i] / 2, gen[i], 0.3, gen[i]);
        }
        for (int i = 0; i < 30; i++) {
            int kat = i % gen.length;
            double aci = i * 2.4, r = gen[kat] / 2 + 0.01;
            bd(isik[i % isik.length], ax + Math.cos(aci) * r - 0.04, ay + 0.55 + kat * 0.27 + (i % 2) * 0.1, az + Math.sin(aci) * r - 0.04, 0.08, 0.08, 0.08);
        }
        bd("minecraft:gold_block", ax - 0.12, ay + 2.42, az - 0.12, 0.24, 0.24, 0.24);
        bd("minecraft:ochre_froglight", ax - 0.06, ay + 2.64, az - 0.06, 0.12, 0.12, 0.12);
        // karakterin duracağı yer: düz kar
        k("fill -2 -60 -2 0 -60 0 minecraft:snow[layers=1]");
    }
}