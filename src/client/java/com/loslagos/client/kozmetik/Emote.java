package com.loslagos.client.kozmetik;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import java.util.Map;

/** Emote animasyonları: seçili emote B tuşuyla 3 saniye oynar (üçüncü şahıs görünümde görünür). */
public final class Emote {
    private static long baslangic = -1;
    private static final float SURE = 3000f;

    private Emote() {}

    public static void baslat() {
        baslangic = System.currentTimeMillis();
    }

    public static void uygula(PlayerModel m, AvatarRenderState s) {
        var mc0 = Minecraft.getInstance();
        if (s.id == -2 || (com.loslagos.client.MenuDunyasi.kameraSabit() && mc0.player != null && mc0.player.getId() == s.id)) rahat(m, s.ageInTicks);
        Map<Kozmetik.Kategori, Kozmetik.Esya> g = Kozmetik.giyilenler(s);
        Kozmetik.Esya e = g.get(Kozmetik.Kategori.EMOTE);
        if (e == null) return;
        float t;
        if (s.id < 0) {
            t = s.ageInTicks / 20f; // önizlemede sürekli döner
        } else {
            var mc = Minecraft.getInstance();
            if (mc.player == null || mc.player.getId() != s.id || baslangic < 0) return;
            float gecen = System.currentTimeMillis() - baslangic;
            if (gecen > SURE) { baslangic = -1; return; }
            t = gecen / 1000f;
        }
        oynat(m, e.sekil(), t);
    }

    /** Menüde rahat duruş: ağırlık bir ayakta, kollar gevşek, hafif nefes. */
    public static void rahat(PlayerModel m, float t) {
        float nefes = (float) Math.sin(t * 0.08f) * 0.03f;
        m.rightArm.zRot = 0.12f + nefes; m.rightArm.xRot = 0.08f;
        m.leftArm.zRot = -0.16f - nefes; m.leftArm.xRot = -0.12f;
        m.rightLeg.zRot = 0.05f; m.rightLeg.xRot = -0.06f;
        m.leftLeg.zRot = -0.03f; m.leftLeg.xRot = 0.1f; m.leftLeg.yRot = -0.15f;
        m.body.yRot = -0.1f; m.head.zRot = 0.06f;
    }

    private static float sin(float x) { return (float) Math.sin(x); }

    private static void oynat(PlayerModel m, int n, float t) {
        float P = (float) Math.PI;
        var sa = m.rightArm; var so = m.leftArm; var b = m.head; var gv = m.body; var sb = m.rightLeg; var sl = m.leftLeg;
        switch (n) {
            case 0 -> { sa.xRot = -P * 0.9f; sa.zRot = 0.3f + sin(t * 10) * 0.35f; }
            case 1 -> { so.xRot = -P * 0.9f; so.zRot = -0.3f - sin(t * 10) * 0.35f; }
            case 2 -> { sa.xRot = so.xRot = -P * 0.9f; sa.zRot = 0.3f + sin(t * 10) * 0.35f; so.zRot = -0.3f - sin(t * 10) * 0.35f; }
            case 3 -> { sa.xRot = so.xRot = -1.2f; float k = 0.35f + Math.abs(sin(t * 9)) * 0.4f; sa.yRot = -k; so.yRot = k; }
            case 4 -> { sa.xRot = -2.4f; sa.yRot = -0.6f; sa.zRot = 0.8f; }
            case 5 -> { sa.xRot = -P / 2; b.yRot = 0; }
            case 6 -> { sa.xRot = so.xRot = -P + sin(t * 6) * 0.3f; }
            case 7 -> { gv.yRot = sin(t * 5) * 0.4f; sa.zRot = 0.5f + sin(t * 5) * 0.4f; so.zRot = -0.5f + sin(t * 5) * 0.4f; b.zRot = sin(t * 5) * 0.15f; }
            case 8 -> { sa.zRot = 2.6f; so.zRot = -2.6f; }
            case 9 -> { float k = Math.max(0, sin(t * 6)) * 0.4f; sa.zRot = 0.4f + k; so.zRot = -0.4f - k; b.xRot = 0.15f; }
            case 10 -> { sa.xRot = -2.1f; sa.yRot = -0.5f; b.xRot = 0.3f; b.yRot = 0.2f; }
            case 11 -> { gv.xRot = 0.45f; b.xRot = 0.5f; sa.xRot = 0.6f; so.xRot = -0.3f; }
            case 12 -> { sa.xRot = -P + sin(t * 4) * 1.2f; so.xRot = -P - sin(t * 4) * 1.2f; }
            case 13 -> { float k = (float) Math.floor(t * 4) % 2 == 0 ? 1 : -1; sa.xRot = -P / 2; so.xRot = -P / 2 * (k > 0 ? 0 : 1); b.yRot = k * 0.5f; }
            case 14 -> { sa.xRot = sin(t * 14) * 1.2f; so.xRot = -sin(t * 14) * 1.2f; sb.xRot = -sin(t * 14) * 1.2f; sl.xRot = sin(t * 14) * 1.2f; }
            case 15 -> b.xRot = sin(t * 9) * 0.35f;
            case 16 -> b.yRot = sin(t * 9) * 0.5f;
            case 17 -> { sa.xRot = so.xRot = -P + 0.3f; sa.zRot = 0.3f; so.zRot = -0.3f; b.xRot = -0.4f; }
            case 18 -> { sa.xRot = t * 8; so.xRot = -t * 8; }
            case 19 -> { so.xRot = -1.1f; so.yRot = 0.6f; sa.xRot = -0.8f + sin(t * 14) * 0.25f; sa.yRot = -0.3f; }
            case 20 -> { sa.xRot = -1.2f + sin(t * 14) * 0.4f; so.xRot = -1.2f - sin(t * 14) * 0.4f; }
            case 21 -> { sa.xRot = -2.6f; sa.zRot = 0.2f; b.xRot = -0.2f; }
            case 22 -> { sa.xRot = so.xRot = -1f; sa.yRot = 0.9f; so.yRot = -0.9f; }
            case 23 -> { sa.xRot = -2f; sa.yRot = 0.3f; b.yRot = -0.3f; b.xRot = -0.1f; }
            case 24 -> { sa.xRot = -1.4f; sa.yRot = -0.3f; so.xRot = -0.9f; so.yRot = 0.6f; sb.xRot = -0.6f; sl.xRot = 0.3f; }
            case 25 -> { sa.zRot = 0.9f; so.zRot = -0.9f; sa.xRot = so.xRot = -0.3f; b.xRot = 0.1f + sin(t * 2) * 0.05f; }
            case 26 -> { sa.zRot = P / 2; so.zRot = -P / 2; gv.zRot = sin(t * 2) * 0.2f; }
            case 27 -> { sa.zRot = 0.9f + sin(t * 10) * 0.3f; so.zRot = -0.9f - sin(t * 10) * 0.3f; sa.xRot = so.xRot = 0.5f; b.zRot = sin(t * 10) * 0.2f; }
            case 28 -> { gv.zRot = sin(t * 3) * 0.12f; b.zRot = sin(t * 3) * 0.2f; sa.zRot = 0.1f + sin(t * 3) * 0.15f; so.zRot = -0.1f + sin(t * 3) * 0.15f; }
            default -> { float z = Math.abs(sin(t * 6)); sa.zRot = 2.4f * z + 0.2f; so.zRot = -2.4f * z - 0.2f; sb.xRot = -z * 0.4f; sl.xRot = -z * 0.4f; }
        }
    }
}
