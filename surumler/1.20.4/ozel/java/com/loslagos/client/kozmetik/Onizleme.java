package com.loslagos.client.kozmetik;

import com.loslagos.client.MenuDunyasi;
import com.loslagos.client.uyum.OyuncuDurumu;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

/**
 * 1.21-1.21.1 sürümü: oyuncu "render durumu" yok ve menüde bir oyuncu varlığı da yok. Bu yüzden oyuncu modeli
 * (skin, dış katmanlar, pelerin, kozmetikler) 1.21.2+ LivingEntityRenderer / PlayerRenderer / CapeLayer'ın yaptığı
 * dönüşümlerle elle çizilir. Ana menü karakteri (kimlik -2) oyun kamerası perspektifi ve renk tonuyla çizilir.
 */
public final class Onizleme {
    private Onizleme() {}

    /** Önizleme kimliği → o önizlemede gösterilecek eşyalar (kategori → eşya). */
    public static final Map<Integer, Map<Kozmetik.Kategori, Kozmetik.Esya>> ESYALAR = new HashMap<>();
    private static final float D = 0.017453292f;
    private static PlayerModel<AbstractClientPlayer> genis, ince;

    /** 1.20.5+ envanter ışıkları (1.20.4'te ilk ışığın z'si ters: -1). */
    private static final org.joml.Vector3f ISIK0 = new org.joml.Vector3f(0.2f, -1f, 1f).normalize(), ISIK1 = new org.joml.Vector3f(-0.2f, -1f, 0f).normalize();

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman) {
        ciz(g, x0, y0, x1, y1, olcek, donus, egim, id, skin, zaman, 0xF000F0);
    }

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman, int isik) {
        ciz(g, x0, y0, x1, y1, olcek, donus, egim, id, skin, zaman, isik, 0f, 0f);
    }

    public static void ciz(GuiGraphics g, int x0, int y0, int x1, int y1, float olcek, float donus, float egim,
                           int id, PlayerSkin skin, float zaman, int isik, float kafaY, float kafaX) {
        OyuncuDurumu s = new OyuncuDurumu();
        s.skin = skin;
        s.id = id;
        s.ageInTicks = zaman;
        s.bodyRot = 180f + donus;
        s.yRot = kafaY;
        s.xRot = kafaX;
        s.showCape = skin.capeTexture() != null;
        s.capeFlap = 0.15f + (float) Math.sin(zaman * 0.08f) * 0.1f;
        s.capeLean = 6f + (float) Math.sin(zaman * 0.05f) * 3f;
        s.capeLean2 = 0f;
        if (id == -2) {
            menuKarakteri(g, s, x0, y0, x1, y1);
            return;
        }
        Quaternionf don = new Quaternionf().rotateZ((float) Math.PI).mul(new Quaternionf().rotateX(egim * D));
        Vector3f kaydir = new Vector3f(0f, 1.8f / 2f + 0.0625f, 0f);
        // vanilla InventoryScreen.renderEntityInInventory dönüşümleri
        g.flush();
        g.pose().pushPose();
        g.pose().translate((x0 + x1) / 2f, (y0 + y1) / 2f, 50f);
        // 1.20.4 PoseStack.scale(s,s,-s) normal matrisini negatif küp köküyle ölçüp ışığı bozuyor (daha parlak);
        // 1.20.5+ ile aynı sonuç için normali yalnız işaretle çevir.
        g.pose().last().pose().scale(olcek, olcek, -olcek);
        g.pose().last().normal().scale(1f, 1f, -1f);
        g.pose().translate(kaydir.x, kaydir.y, kaydir.z);
        g.pose().mulPose(don);
        RenderSystem.setShaderLights(ISIK0, ISIK1);
        modelCiz(s, 0, 0, 0, g.pose(), g.bufferSource());
        g.flush();
        g.pose().popPose();
        Lighting.setupFor3DItems();
    }

    /** Ana menü karakteri: arka plan resmini çeken kameranın konumu, açısı ve 70° perspektifiyle. */
    private static void menuKarakteri(GuiGraphics g, OyuncuDurumu a, int x0, int y0, int x1, int y1) {
        Minecraft mc = Minecraft.getInstance();
        g.flush();
        float W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        float oran = Math.max(W / 1920f, H / 1080f), bw = 1920 * oran, bh = 1080 * oran, bx = (W - bw) / 2, by = (H - bh) / 2;
        float kx = x0, ky = y0, kw = x1 - x0, kh = y1 - y0;
        Matrix4f p = new Matrix4f()
                .translation((kx + kw / 2) / W * 2 - 1, 1 - (ky + kh / 2) / H * 2, 0)
                .scale(kw / W, kh / H, 1)
                .translate(((bx + bw / 2) - (kx + kw / 2)) / (kw / 2), -((by + bh / 2) - (ky + kh / 2)) / (kh / 2), 0)
                .scale(bw / kw, bh / kh, 1)
                .perspective(70 * D, 1920f / 1080f, 0.05f, 64f);
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(p, VertexSorting.DISTANCE_TO_ORIGIN);
        com.mojang.blaze3d.vertex.PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.setIdentity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.clear(256, Minecraft.ON_OSX);
        Lighting.setupLevel(new Matrix4f().rotation(new Quaternionf().rotationYXZ((float) Math.PI - MenuDunyasi.KYAW * D, -MenuDunyasi.KPITCH * D, 0f).conjugate()));
        int renk = com.loslagos.client.ekran.AnaMenu.karakterRengi();
        RenderSystem.setShaderColor(((renk >> 16) & 255) / 255f, ((renk >> 8) & 255) / 255f, (renk & 255) / 255f, 1f);

        Quaternionf kamera = new Quaternionf().rotationYXZ((float) Math.PI - MenuDunyasi.KYAW * D, -MenuDunyasi.KPITCH * D, 0f);
        PoseStack poz = new PoseStack();
        poz.mulPose(kamera.conjugate(new Quaternionf()));
        MultiBufferSource.BufferSource tampon = mc.renderBuffers().bufferSource();
        modelCiz(a, MenuDunyasi.OX - MenuDunyasi.KX, MenuDunyasi.OY - MenuDunyasi.KY, MenuDunyasi.OZ - MenuDunyasi.KZ, poz, tampon);
        tampon.endBatch();

        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
        RenderSystem.clear(256, Minecraft.ON_OSX);
        mv.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
        Lighting.setupFor3DItems();
    }

    private static PlayerModel<AbstractClientPlayer> model(boolean slim) {
        var mc = Minecraft.getInstance();
        if (slim) {
            if (ince == null) ince = new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM), true);
            return ince;
        }
        if (genis == null) genis = new PlayerModel<>(mc.getEntityModels().bakeLayer(ModelLayers.PLAYER), false);
        return genis;
    }

    /** PlayerRenderer + LivingEntityRenderer (1.21.2+) dönüşümleriyle duran oyuncuyu çizer: model, pelerin, kozmetikler. */
    private static void modelCiz(OyuncuDurumu s, double x, double y, double z, PoseStack ps, MultiBufferSource tampon) {
        PlayerModel<AbstractClientPlayer> m = model(s.skin.model() == PlayerSkin.Model.SLIM);
        int isik = 0xF000F0;
        ps.pushPose();
        ps.translate(x, y, z);
        ps.mulPose(Axis.YP.rotationDegrees(180f - s.bodyRot));
        ps.scale(-1f, -1f, 1f);
        ps.scale(0.9375f, 0.9375f, 0.9375f);
        ps.translate(0f, -1.501f, 0f);
        poz(m, s);
        m.renderToBuffer(ps, tampon.getBuffer(RenderType.entityTranslucent(s.skin.texture())), isik, OverlayTexture.NO_OVERLAY, 1f, 1f, 1f, 1f);
        if (s.showCape && s.skin.capeTexture() != null) {
            ps.pushPose();
            ps.translate(0f, 0f, 0.125f);
            ps.mulPose(Axis.XP.rotationDegrees(6f + s.capeLean / 2f + s.capeFlap));
            ps.mulPose(Axis.ZP.rotationDegrees(s.capeLean2 / 2f));
            ps.mulPose(Axis.YP.rotationDegrees(180f - s.capeLean2 / 2f));
            m.renderCloak(ps, tampon.getBuffer(RenderType.entitySolid(s.skin.capeTexture())), isik, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }
        KozmetikKatmani.ciz(ps, tampon, isik, m, s);
        ps.popPose();
    }

    /** HumanoidModel/PlayerModel.setupAnim'in duran oyuncu için yaptığı (varlık gerektirmeden). */
    private static void poz(PlayerModel<AbstractClientPlayer> m, OyuncuDurumu s) {
        ModelPart[] parcalar = {m.head, m.hat, m.body, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg,
                m.jacket, m.leftSleeve, m.rightSleeve, m.leftPants, m.rightPants};
        for (ModelPart p : parcalar) p.resetPose();
        m.setAllVisible(true);
        m.young = false;
        m.crouching = false;
        m.head.yRot = s.yRot * D;
        m.head.xRot = s.xRot * D;
        sallan(m.rightArm, s.ageInTicks, 1f);
        sallan(m.leftArm, s.ageInTicks, -1f);
        Emote.uygula(m, s);
        m.hat.copyFrom(m.head);
        m.jacket.copyFrom(m.body);
        m.leftSleeve.copyFrom(m.leftArm);
        m.rightSleeve.copyFrom(m.rightArm);
        m.leftPants.copyFrom(m.leftLeg);
        m.rightPants.copyFrom(m.rightLeg);
    }

    /** AnimationUtils.bobModelPart: kolların hafif nefes sallanması. */
    private static void sallan(ModelPart p, float yas, float yon) {
        p.zRot += yon * ((float) Math.cos(yas * 0.09f) * 0.05f + 0.05f);
        p.xRot += yon * (float) Math.sin(yas * 0.067f) * 0.05f;
    }
}
