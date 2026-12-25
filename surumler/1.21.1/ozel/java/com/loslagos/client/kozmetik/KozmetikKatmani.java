package com.loslagos.client.kozmetik;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.loslagos.client.uyum.OyuncuDurumu;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Vector3f;

import java.util.List;
import java.util.Map;

/** (1.21-1.21.1 sürümü: varlık tabanlı katman + önizleme için statik çizim) Oyuncunun üstüne gardırop eşyalarını (küplerden) çizen katman. Pelerinler vanilla pelerin katmanıyla çizilir. */
public class KozmetikKatmani extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final ResourceLocation[] MALZEME = java.util.Arrays.stream(Kozmetik.MALZEME)
            .map(ad -> ResourceLocation.fromNamespaceAndPath("loslagos", "textures/kozmetik/malzeme/" + ad + ".png")).toArray(ResourceLocation[]::new);

    public KozmetikKatmani(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> ebeveyn) {
        super(ebeveyn);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource c, int isik, AbstractClientPlayer e, float a, float b, float t, float yas, float y, float x) {
        ciz(ps, c, isik, getParentModel(), OyuncuDurumu.varliktan(e, yas));
    }

    /** Kozmetikleri verilen modelin kemiklerine çizer (oyunda katman, menüde önizleme kullanır). */
    public static void ciz(PoseStack ps, MultiBufferSource c, int isik, PlayerModel<?> m, OyuncuDurumu s) {
        if (s.isInvisible) return;
        Map<Kozmetik.Kategori, Kozmetik.Esya> esyalar = Kozmetik.giyilenler(s);
        if (esyalar.isEmpty()) return;
        for (Kozmetik.Esya e : esyalar.values()) {
            if (e.kategori() == Kozmetik.Kategori.PELERIN || e.kategori() == Kozmetik.Kategori.EMOTE) continue;
            List<Kozmetik.Kup> kupler = Kozmetik.model(e, s.ageInTicks);
            for (int kemik = 0; kemik < 6; kemik++) {
                final int kk = kemik;
                List<Kozmetik.Kup> bu = kupler.stream().filter(k -> k.kemik() == kk).toList();
                if (bu.isEmpty()) continue;
                ModelPart p = switch (kemik) {
                    case Kozmetik.KAFA -> m.head;
                    case Kozmetik.GOVDE -> m.body;
                    case Kozmetik.SAG_KOL -> m.rightArm;
                    case Kozmetik.SOL_KOL -> m.leftArm;
                    case Kozmetik.SAG_BACAK -> m.rightLeg;
                    default -> m.leftLeg;
                };
                ps.pushPose();
                p.translateAndRotate(ps);
                ps.scale(1 / 16f, 1 / 16f, 1 / 16f);
                // Her malzeme kendi dokusuyla (örgü, deri, metal, cam...) ayrı çizilir
                for (int mz = 0; mz < Kozmetik.MALZEME.length; mz++) {
                    final int mm = mz;
                    List<Kozmetik.Kup> parca = bu.stream().filter(k -> k.malzeme() == mm).toList();
                    if (parca.isEmpty()) continue;
                    var tur = mm == 5 || mm == 7 ? RenderType.entityTranslucent(MALZEME[mm]) : RenderType.entityCutoutNoCull(MALZEME[mm]);
                    VertexConsumer vc = c.getBuffer(tur);
                    for (Kozmetik.Kup k : parca) kup(ps.last(), vc, k, isik);
                }
                ps.popPose();
            }
        }
    }

    private static final float[][] YUZ_NORMAL = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    private static final float[] YUZ_ISIK = {1f, 0.6f, 0.85f, 0.8f, 0.75f, 0.75f};

    private static void kup(PoseStack.Pose poz, VertexConsumer vc, Kozmetik.Kup k, int isik) {
        Matrix3f don = new Matrix3f().rotationZYX((float) Math.toRadians(k.rz()), (float) Math.toRadians(k.ry()), (float) Math.toRadians(k.rx()));
        float x0 = k.x(), y0 = k.y(), z0 = k.z(), x1 = x0 + k.w(), y1 = y0 + k.h(), z1 = z0 + k.d();
        float[][] v = {
            {x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0},
            {x0, y0, z1}, {x1, y0, z1}, {x1, y1, z1}, {x0, y1, z1}};
        Vector3f[] p = new Vector3f[8];
        for (int i = 0; i < 8; i++) {
            p[i] = new Vector3f(v[i][0], v[i][1], v[i][2]).mul(don).add(k.px(), k.py(), k.pz());
        }
        int[][] yuz = {{0, 1, 5, 4}, {3, 7, 6, 2}, {0, 3, 2, 1}, {4, 5, 6, 7}, {0, 4, 7, 3}, {1, 2, 6, 5}};
        int a = (k.renk() >>> 24) & 255;
        if (a == 0) a = 255;
        for (int f = 0; f < 6; f++) {
            Vector3f n = new Vector3f(YUZ_NORMAL[f][0], YUZ_NORMAL[f][1], YUZ_NORMAL[f][2]).mul(don);
            float l = YUZ_ISIK[f];
            int r = (int) (((k.renk() >> 16) & 255) * l), g = (int) (((k.renk() >> 8) & 255) * l), b = (int) ((k.renk() & 255) * l);
            int renk = (a << 24) | (Math.min(255, (int) (r * 1.12f)) << 16) | (Math.min(255, (int) (g * 1.12f)) << 8) | Math.min(255, (int) (b * 1.12f));
            // yüzün gerçek boyutu kadar doku: 1 model pikseli = 1 doku pikseli (en fazla 16)
            float yu = f < 2 ? k.w() : (f < 4 ? k.w() : k.d()), yv = f < 2 ? k.d() : k.h();
            float uMax = Math.max(1, Math.min(16, yu)) / 16f, vMax = Math.max(1, Math.min(16, yv)) / 16f;
            for (int i = 0; i < 4; i++) {
                Vector3f q = p[yuz[f][i]];
                vc.addVertex(poz, q.x, q.y, q.z).setColor(renk).setUv(i == 1 || i == 2 ? uMax : 0, i >= 2 ? vMax : 0)
                        .setOverlay(OverlayTexture.NO_OVERLAY).setLight(isik).setNormal(poz, n.x, n.y, n.z);
            }
        }
    }
}
