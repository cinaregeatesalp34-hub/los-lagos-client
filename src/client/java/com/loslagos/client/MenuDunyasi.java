package com.loslagos.client;

import com.loslagos.client.ekran.AnaMenu;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.storage.LevelStorageSource;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Canlı menü dünyası: ana menünün arkasında gerçek oyun dünyası (karlı yılbaşı köyü) çalışır.
 * Oyuncu o dünyada karın üstünde gerçekten durur (kendi skini, kozmetikleri, oyun ışığı),
 * kamera görünmez bir zırh askısına bağlanır. Oyuncu tek/çok oyunculuya geçince dünyadan çıkılır.
 */
public final class MenuDunyasi {
    private static final String SURUM = "3";
    /** Oyuncunun yeri (takvimin önü) ve sabit kamera (çapraz, alçak) */
    public static final double OX = 0.1, OY = -60, OZ = -0.6;
    public static final double KX = -1.35, KY = -56.4, KZ = -5.88;
    public static final float KYAW = -25f, KPITCH = 22f, OYAW = 166f, OPITCH = -16f;
    private static final String DUNYA = "loslagos-menu";
    private static final Path KLASOR = FabricLoader.getInstance().getGameDir().resolve(".loslagos").resolve("menu");
    /** 0 kapalı, 1 yükleniyor, 2 kuruluyor, 3 hazır */
    private static int durum = 0;
    private static int bekle;
    private static boolean basarisiz;
    /** Yalnız geliştirici çekimi (LOSLAGOS_FOTO=arkaplan): menü arka plan resmini üretmek için dünya açılır. Normal oyunda dünya açılmaz. */
    public static boolean cekim;
    /** Çekimde oyuncuyu kadrajdan çıkarır (boş sahne resmi için). */
    public static boolean oyuncuGizli;

    private MenuDunyasi() {}

    public static boolean aktif() {
        return durum != 0;
    }

    public static boolean kameraSabit() {
        Minecraft mc = Minecraft.getInstance();
        return durum >= 2 && mc.level != null;
    }

    public static boolean hazir() {
        Minecraft mc = Minecraft.getInstance();
        return durum == 3 && mc.level != null && mc.player != null;
    }

    /** Ana menü açılırken çağrılır: menü dünyasını açar (zaten açıksa bir şey yapmaz). */
    public static boolean ac(Minecraft mc) {
        if (!cekim || basarisiz || Paylasim.baglaniyor()) return false;
        if (durum != 0 || mc.level != null) return durum != 0;
        try {
            if (!cikar()) return false;
            durum = 1;
            new WorldOpenFlows(mc, LevelStorageSource.createDefault(KLASOR)).openWorld(DUNYA, () -> {
                durum = 0;
                basarisiz = true;
                mc.setScreen(new AnaMenu());
            });
            return true;
        } catch (Exception e) {
            LosLagosClient.LOG.warn("Menü dünyası açılamadı", e);
            durum = 0;
            return false;
        }
    }

    /** Gömülü dünyayı oyun klasörüne açar (sürüm değişince yeniler). */
    private static boolean cikar() throws Exception {
        Path isaret = KLASOR.resolve(DUNYA + ".surum");
        if (Files.exists(isaret) && SURUM.equals(Files.readString(isaret).trim()) && Files.exists(KLASOR.resolve(DUNYA).resolve("level.dat")))
            return true;
        try (InputStream in = MenuDunyasi.class.getResourceAsStream("/loslagos-menu.zip")) {
            if (in == null) return false;
            Path hedef = KLASOR.resolve(DUNYA);
            if (Files.exists(hedef)) try (var s = Files.walk(hedef)) {
                s.sorted(java.util.Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
            }
            try (ZipInputStream z = new ZipInputStream(in)) {
                ZipEntry e;
                while ((e = z.getNextEntry()) != null) {
                    Path p = hedef.resolve(e.getName()).normalize();
                    if (!p.startsWith(hedef)) continue;
                    if (e.isDirectory()) Files.createDirectories(p);
                    else { Files.createDirectories(p.getParent()); Files.copy(z, p); }
                }
            }
            Files.writeString(isaret, SURUM);
        }
        return true;
    }

    /** Her tik: dünya yüklendikten sonra oyuncuyu ve kamerayı yerleştirir, menüyü açar. */
    public static void tik(Minecraft mc) {
        if (durum == 1 && mc.player != null && mc.level != null && mc.getConnection() != null) {
            var c = mc.getConnection();
            c.sendCommand("gamemode adventure @s");
            c.sendCommand("tp @s " + OX + " " + OY + " " + OZ + " " + OYAW + " 0");
            c.sendCommand("time set 17500");
            mc.options.hideGui = true;
            durum = 2;
            bekle = 0;
        } else if (durum == 2) {
            bekle++;
            if (bekle > 10) {
                durum = 3;
                mc.setScreen(BOS);
            }
        } else if (durum == 3) {
            if (mc.level == null) { durum = 0; mc.options.hideGui = false; return; }
            double px = OX, pz = oyuncuGizli ? OZ - 45 : OZ;
            if (mc.player != null && mc.player.distanceToSqr(px, OY, pz) > 0.05) mc.player.setPos(px, OY, pz);
            if (mc.player != null) {
                var o = mc.player;
                o.setYRot(OYAW); o.yRotO = OYAW; o.setYHeadRot(OYAW - 14f); o.yHeadRotO = OYAW - 14f;
                o.yBodyRot = OYAW; o.yBodyRotO = OYAW; o.setXRot(OPITCH); o.xRotO = OPITCH;
            }
            if (mc.screen == null) mc.setScreen(BOS);
        }
    }

    /** Menü dünyasından çıkıp verilen ekrana geçer (tek/çok oyunculu, ayarlar değil). */
    public static void cikVe(Minecraft mc, Screen sonra) {
        if (durum != 0 && mc.level != null) {
            durum = 0;
            mc.options.hideGui = false;
            mc.disconnect(sonra, false);
        } else {
            mc.setScreen(sonra);
        }
    }

    /** Çekim sırasında ekranda hiçbir şey çizmeyen boş ekran. */
    public static final Screen BOS = new Screen(net.minecraft.network.chat.Component.empty()) {
        @Override public void render(net.minecraft.client.gui.GuiGraphics g, int x, int y, float t) {}
        @Override public void renderBackground(net.minecraft.client.gui.GuiGraphics g, int x, int y, float t) {}
        @Override public boolean isPauseScreen() { return false; }
        @Override public boolean shouldCloseOnEsc() { return false; }
    };

    private static int parcacikSayac;

    /** Dünyanın içinde gerçek parçacıklar: hediye ve ağaç çevresinde parıltı, yağan kar. */
    private static void parcacik(Minecraft mc) {
        if (mc.level == null || Ayarlar.al().azaltilmisHareket) return;
        var r = mc.level.random;
        parcacikSayac++;
        if (parcacikSayac % 3 == 0) {
            double x = 2.5 + (r.nextDouble() - 0.5) * 1.8, y = -59.2 + r.nextDouble() * 1.4, z = -0.3 + (r.nextDouble() - 0.5) * 1.8;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.END_ROD, x, y, z, 0, 0.004, 0);
        }
        if (parcacikSayac % 4 == 0) {
            double x = 4.1 + (r.nextDouble() - 0.5) * 1.0, y = -59.4 + r.nextDouble() * 2.2, z = (r.nextDouble() - 0.5) * 1.0;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.WAX_ON, x, y, z, 0, 0, 0);
        }
        for (int i = 0; i < 3; i++) {
            double x = -8 + r.nextDouble() * 16, z = -4 + r.nextDouble() * 14;
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, x, -52 + r.nextDouble() * 2, z, (r.nextDouble() - 0.5) * 0.02, -0.03, 0);
        }
    }
}