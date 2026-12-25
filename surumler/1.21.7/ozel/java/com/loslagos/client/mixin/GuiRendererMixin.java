package com.loslagos.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.pip.GuiEntityRenderer;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.gui.render.state.pip.GuiEntityRenderState;
import net.minecraft.client.gui.render.state.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.MultiBufferSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Yalnız 1.21.6-1.21.7: vanilla aynı karede tek bir varlık önizleme dokusu kullanır; gardıropta 8 kart çizilince hepsi
 * sonuncuyu gösterir (1.21.8'de Fabric API bunu düzeltiyor, o sürümlerin Fabric API'sinde düzeltme yok).
 * Burada karedeki her varlık önizlemesi havuzdan kendi çizicisini (ve kendi dokusunu) alır.
 */
@Mixin(GuiRenderer.class)
public class GuiRendererMixin {
    @Shadow @Final private MultiBufferSource.BufferSource bufferSource;
    @Unique private final List<GuiEntityRenderer> loslagos$havuz = new ArrayList<>();
    @Unique private int loslagos$sira;

    @Inject(method = "preparePictureInPicture", at = @At("HEAD"))
    private void loslagos$kareBasi(CallbackInfo ci) {
        loslagos$sira = 0;
    }

    @Redirect(method = "preparePictureInPictureState", at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object loslagos$cizici(Map<Object, Object> harita, Object anahtar, PictureInPictureRenderState durum, int olcek) {
        Object vanilla = harita.get(anahtar);
        if (!(durum instanceof GuiEntityRenderState) || !(vanilla instanceof PictureInPictureRenderer<?>)) return vanilla;
        int i = loslagos$sira++;
        if (i == 0) return vanilla;
        while (loslagos$havuz.size() < i) {
            loslagos$havuz.add(new GuiEntityRenderer(bufferSource, Minecraft.getInstance().getEntityRenderDispatcher()));
        }
        return loslagos$havuz.get(i - 1);
    }
}
