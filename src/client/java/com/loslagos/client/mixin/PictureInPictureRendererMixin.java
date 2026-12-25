package com.loslagos.client.mixin;

import com.loslagos.client.ekran.AnaMenu;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ana menü karakteri (önizleme kimliği -2) arka plan resmindeki gece ışığına uysun diye,
 * çizilmiş karakter resmi ekrana konurken renkle çarpılır (pelerin, kozmetik, 3D katmanlar dahil hepsi).
 */
@Mixin(PictureInPictureRenderer.class)
public class PictureInPictureRendererMixin {
    @Unique
    private static boolean loslagos$menuKarakteri;

    @Inject(method = "blitTexture", at = @At("HEAD"))
    private void loslagos$hangisi(PictureInPictureRenderState s, GuiRenderState g, CallbackInfo ci) {
        loslagos$menuKarakteri = s instanceof GuiEntityRenderState e && e.renderState() instanceof AvatarRenderState a && a.id == -2;
    }

    @ModifyArg(method = "blitTexture", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/render/state/BlitRenderState;<init>(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/client/gui/render/TextureSetup;Lorg/joml/Matrix3x2f;IIIIFFFFILnet/minecraft/client/gui/navigation/ScreenRectangle;Lnet/minecraft/client/gui/navigation/ScreenRectangle;)V"),
            index = 11)
    private int loslagos$isik(int renk) {
        return loslagos$menuKarakteri ? AnaMenu.karakterRengi() : renk;
    }
}