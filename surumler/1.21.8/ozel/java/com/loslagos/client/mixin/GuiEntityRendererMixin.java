package com.loslagos.client.mixin;

import com.loslagos.client.MenuDunyasi;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.PerspectiveProjectionMatrixBuffer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.21.6-1.21.8 sürümü (submit/CameraRenderState yok; doğrudan MultiBufferSource ile çizilir).
 * Ana menü karakteri (önizleme kimliği -2) arka plan resmini çeken oyun kamerasının kendisiyle çizilir:
 * aynı konum, aynı açı, aynı 70° perspektif.
 */
@Mixin(GuiEntityRenderer.class)
public class GuiEntityRendererMixin {
    @Shadow @Final private EntityRenderDispatcher entityRenderDispatcher;
    @Unique private static PerspectiveProjectionMatrixBuffer loslagos$proj;
    @Unique private static final float D = 0.017453292f;

    @Inject(method = "renderToTexture(Lnet/minecraft/client/gui/render/state/pip/GuiEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V",
            at = @At("HEAD"), cancellable = true)
    private void loslagos$dunyaKamerasi(GuiEntityRenderState st, PoseStack eski, CallbackInfo ci) {
        if (!(st.renderState() instanceof PlayerRenderState a) || a.id != -2) return;
        ci.cancel();
        Minecraft mc = Minecraft.getInstance();
        float W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        float oran = Math.max(W / 1920f, H / 1080f), bw = 1920 * oran, bh = 1080 * oran, bx = (W - bw) / 2, by = (H - bh) / 2;
        float kx = st.x0(), ky = st.y0(), kw = st.x1() - st.x0(), kh = st.y1() - st.y0();
        Matrix4f p = new Matrix4f()
                .translation(((bx + bw / 2) - (kx + kw / 2)) / (kw / 2), -((by + bh / 2) - (ky + kh / 2)) / (kh / 2), 0)
                .scale(bw / kw, bh / kh, 1)
                .perspective(70 * D, 1920f / 1080f, 0.05f, 64f);
        if (loslagos$proj == null) loslagos$proj = new PerspectiveProjectionMatrixBuffer("loslagos menü karakteri");
        RenderSystem.setProjectionMatrix(loslagos$proj.getBuffer(p), ProjectionType.PERSPECTIVE);
        mc.gameRenderer.getLighting().setupFor(Lighting.Entry.LEVEL);

        Quaternionf kamera = new Quaternionf().rotationYXZ((float) Math.PI - MenuDunyasi.KYAW * D, -MenuDunyasi.KPITCH * D, 0f);
        PoseStack poz = new PoseStack();
        poz.mulPose(kamera.conjugate(new Quaternionf()));
        entityRenderDispatcher.overrideCameraOrientation(kamera);
        entityRenderDispatcher.setRenderShadow(false);
        MultiBufferSource.BufferSource tampon = mc.renderBuffers().bufferSource();
        entityRenderDispatcher.render(a, MenuDunyasi.OX - MenuDunyasi.KX, MenuDunyasi.OY - MenuDunyasi.KY, MenuDunyasi.OZ - MenuDunyasi.KZ,
                poz, tampon, 0xF000F0);
        tampon.endBatch();
        entityRenderDispatcher.setRenderShadow(true);
    }
}
