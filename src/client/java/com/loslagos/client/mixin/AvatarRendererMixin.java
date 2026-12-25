package com.loslagos.client.mixin;

import com.loslagos.client.kozmetik.Kozmetik;
import com.loslagos.client.kozmetik.Pelerin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Yerel oyuncu gardıroptan pelerin giydiyse skinine o pelerini takar. */
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void loslagos$pelerin(Avatar e, AvatarRenderState s, float t, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || e != mc.player || s.skin == null) return;
        Kozmetik.Esya p = Kozmetik.giyilenler(s).get(Kozmetik.Kategori.PELERIN);
        if (p != null) {
            s.skin = Pelerin.taki(s.skin, p);
            s.showCape = true;
        }
    }

    /** Canlı menü dünyasında kendi oyuncumuzun Minecraft isim etiketi görünsün. */
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("RETURN"), cancellable = true)
    private void loslagos$isim(Avatar e, double mesafe, CallbackInfoReturnable<Boolean> cir) {
        if (com.loslagos.client.MenuDunyasi.kameraSabit() && e == Minecraft.getInstance().player) cir.setReturnValue(false); // etiketi menü net çizer
    }
}
