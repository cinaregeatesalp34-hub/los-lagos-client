// 26.3+ sürümü (PoseStack.rotate): renderToTexture SubmitNodeCollector alır.
package com.loslagos.client.mixin;

import com.loslagos.client.MenuDunyasi;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.renderer.state.gui.pip.GuiEntityRenderState;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.phys.Vec3;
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
 * Ana menü karakteri (önizleme kimliği -2) düz önizleme gibi değil, arka plan resmini çeken oyun kamerasının
 * kendisiyle çizilir: aynı konum, aynı açı, aynı 70° perspektif. Böylece karakter resimdeki dünyada, karın üstünde
 * gerçekten duruyormuş gibi görünür (ayaklar uzakta, baş yakında; oyundaki geometrinin aynısı).
 */
@Mixin(GuiEntityRenderer.class)
public class GuiEntityRendererMixin {
    @Shadow @Final private EntityRenderDispatcher entityRenderDispatcher;
    @Unique private static ProjectionMatrixBuffer loslagos$proj;
    @Unique private static final float D = 0.017453292f;

    @Inject(method = "renderToTexture(Lnet/minecraft/client/renderer/state/gui/pip/GuiEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;)V",
            at = @At("HEAD"), cancellable = true)
    private void loslagos$dunyaKamerasi(GuiEntityRenderState st, PoseStack eski, net.minecraft.client.renderer.SubmitNodeCollector toplayici, CallbackInfo ci) {
        if (!(st.renderState() instanceof AvatarRenderState a) || a.id != -2) return;
        ci.cancel();
        Minecraft mc = Minecraft.getInstance();
        float W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        // arka plan resmi ekranı kaplayacak şekilde ölçeklenir (LosEkran.arkaPlan ile aynı)
        float oran = Math.max(W / 1920f, H / 1080f), bw = 1920 * oran, bh = 1080 * oran, bx = (W - bw) / 2, by = (H - bh) / 2;
        float kx = st.x0(), ky = st.y0(), kw = st.x1() - st.x0(), kh = st.y1() - st.y0();
        // Resmin 1920x1080 kamerasının perspektifi, sonra resim alanından bu kutunun alanına taşınır
        Matrix4f p = new Matrix4f()
                .translation(((bx + bw / 2) - (kx + kw / 2)) / (kw / 2), -((by + bh / 2) - (ky + kh / 2)) / (kh / 2), 0)
                .scale(bw / kw, bh / kh, 1)
                .perspective(70 * D, 1920f / 1080f, 0.05f, 64f);
        if (loslagos$proj == null) loslagos$proj = new ProjectionMatrixBuffer("loslagos menü karakteri");
        RenderSystem.setProjectionMatrix(loslagos$proj.getBuffer(p), ProjectionType.PERSPECTIVE);
        mc.gameRenderer.lighting().setupFor(Lighting.Entry.LEVEL);

        Quaternionf kamera = new Quaternionf().rotationYXZ((float) Math.PI - MenuDunyasi.KYAW * D, -MenuDunyasi.KPITCH * D, 0f);
        PoseStack poz = new PoseStack();
        poz.rotate(kamera.conjugate(new Quaternionf()));
        CameraRenderState cam = new CameraRenderState();
        cam.pos = new Vec3(MenuDunyasi.KX, MenuDunyasi.KY, MenuDunyasi.KZ);
        cam.orientation = kamera;
        cam.initialized = true;
        // 26.2: çizim toplayıcısı PiP çizicisinden gelir; özellikler onun tarafından çizilir
        entityRenderDispatcher.submit(a, cam, MenuDunyasi.OX - MenuDunyasi.KX, MenuDunyasi.OY - MenuDunyasi.KY, MenuDunyasi.OZ - MenuDunyasi.KZ, poz, toplayici);
    }
}