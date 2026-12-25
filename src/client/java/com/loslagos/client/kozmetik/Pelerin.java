package com.loslagos.client.kozmetik;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.HashMap;
import java.util.Map;

/** Pelerin dokularını (64x32) koddan üretir ve kaydeder. */
public final class Pelerin {
    private static final Map<String, Identifier> DOKULAR = new HashMap<>();

    private Pelerin() {}

    /** Önceden çizilmiş pelerin dokusu (araclar/pelerinler.py). */
    public static Identifier doku(Kozmetik.Esya e) {
        return DOKULAR.computeIfAbsent(e.id(), id -> Identifier.fromNamespaceAndPath("loslagos", String.format("textures/kozmetik/pelerin/p%02d.png", e.sekil())));
    }

    /** Skine bu pelerini takar. */
    public static PlayerSkin taki(PlayerSkin s, Kozmetik.Esya e) {
        Identifier d = doku(e);
        ClientAsset.Texture t = new ClientAsset.ResourceTexture(d, d);
        return new PlayerSkin(s.body(), t, t, s.model(), s.secure());
    }

    private static int koyu(int c) {
        int r = ((c >> 16) & 255) * 7 / 10, g = ((c >> 8) & 255) * 7 / 10, b = (c & 255) * 7 / 10;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int karistir(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    /** Desen: x 0..9, y 0..15 */
    static int renk(Kozmetik.Esya e, int x, int y) {
        int a = 0xFF000000 | e.a(), b = 0xFF000000 | e.b();
        boolean kenar = x == 0 || x == 9 || y == 0 || y == 15;
        return switch (e.sekil()) {
            case 0 -> kenar ? b : a;
            case 1 -> x < 5 ? a : b;
            case 2 -> (y / 2) % 2 == 0 ? a : b;
            case 3 -> Math.abs(x - y * 10 / 16) <= 1 ? b : a;
            case 4 -> {
                boolean kalkan = y >= 3 && y <= 11 && x >= 2 && x <= 7 && !(y >= 9 && (x == 2 || x == 7)) && !(y == 11 && (x == 3 || x == 6));
                yield kenar ? b : (kalkan ? (x == 4 || x == 5 || y == 6 ? a : b) : a);
            }
            case 5 -> {
                int[][] yildiz = {{2, 3}, {7, 2}, {4, 7}, {8, 9}, {1, 11}, {5, 13}, {3, 5}, {6, 11}};
                int c = a;
                for (int[] p : yildiz) if (p[0] == x && p[1] == y) c = b;
                yield c;
            }
            case 6 -> {
                boolean l1 = (x == 2 || x == 3) && y >= 3 && y <= 10 || (y == 9 || y == 10) && x >= 2 && x <= 5;
                boolean l2 = (x == 5 || x == 6) && y >= 5 && y <= 12 || (y == 11 || y == 12) && x >= 5 && x <= 8;
                yield kenar ? b : (l1 || l2 ? b : a);
            }
            case 7 -> karistir(a, b, y / 15f);
            case 8 -> ((x / 2) + (y / 2)) % 2 == 0 ? a : b;
            default -> y >= 12 ? ((x + y) % 2 == 0 ? b : koyu(b)) : (y == 11 ? b : a);
        };
    }
}
