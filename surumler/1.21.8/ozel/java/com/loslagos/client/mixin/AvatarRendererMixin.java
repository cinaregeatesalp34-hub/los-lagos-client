package com.loslagos.client.mixin;

import com.loslagos.client.kozmetik.Kozmetik;
import com.loslagos.client.kozmetik.Pelerin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 1.21.2-1.21.8 sürümü (orada AvatarRenderer yerine PlayerRenderer var).
 * Yerel oyuncu gardıroptan pelerin giydiyse skinine o pelerini takar.
 * (İsim etiketi gizleme yalnız eski canlı menü dünyası içindi; menü dünyası artık açılmadığı için burada yok.)
 */
@Mixin(PlayerRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V", at = @At("TAIL"))
    private void loslagos$pelerin(AbstractClientPlayer e, PlayerRenderState s, float t, CallbackInfo ci) {
        var mc = Minecraft.getInstance();
        if (mc.player == null || e != mc.player || s.skin == null) return;
        Kozmetik.Esya p = Kozmetik.giyilenler(s).get(Kozmetik.Kategori.PELERIN);
        if (p != null) {
            s.skin = Pelerin.taki(s.skin, p);
            s.showCape = true;
        }
    }
}
