// 1.20.1 sürümü: PlayerSkin yok; skin/model/pelerin ayrı yöntemlerden gelir. Ana kaynak: src/.../mixin/AbstractClientPlayerMixin.java
package com.loslagos.client.mixin;

import com.loslagos.client.Ayarlar;
import com.loslagos.client.Skin;
import com.loslagos.client.kozmetik.Kozmetik;
import com.loslagos.client.kozmetik.Pelerin;
import com.loslagos.client.uyum.PlayerSkin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Yerel oyuncunun skini: gardıroptaki pelerini takar ve çevrimdışı açılışta varsayılan skin yerine oyuncunun
 * gerçek skinini kullanır.
 */
@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    private boolean loslagos$yerelMi() {
        return (Object) this == Minecraft.getInstance().player;
    }

    /** Varsayılan skin yerine geçecek skin (yoksa null). */
    private PlayerSkin loslagos$bizim(ResourceLocation simdiki) {
        PlayerSkin yerel = Skin.yerelSkin();
        if (yerel != null) return yerel;
        if (simdiki != null && simdiki.getPath().startsWith("textures/entity/player/")) {
            PlayerSkin b = Skin.al();
            if (b != null && !b.texture().getPath().startsWith("textures/entity/player/")) return b;
        }
        return null;
    }

    private static Kozmetik.Esya loslagos$pelerin() {
        return Kozmetik.coz(Ayarlar.al().giyilen()).get(Kozmetik.Kategori.PELERIN);
    }

    @Inject(method = "getSkinTextureLocation", at = @At("RETURN"), cancellable = true)
    private void loslagos$skin(CallbackInfoReturnable<ResourceLocation> cir) {
        if (!loslagos$yerelMi()) return;
        PlayerSkin b = loslagos$bizim(cir.getReturnValue());
        if (b != null) cir.setReturnValue(b.texture());
    }

    @Inject(method = "getModelName", at = @At("RETURN"), cancellable = true)
    private void loslagos$model(CallbackInfoReturnable<String> cir) {
        if (!loslagos$yerelMi()) return;
        PlayerSkin b = Skin.yerelSkin();
        if (b == null) {
            b = Skin.al();
            if (b == null || !b.texture().equals(((AbstractClientPlayer) (Object) this).getSkinTextureLocation())) return;
        }
        cir.setReturnValue(b.model().id());
    }

    @Inject(method = {"getCloakTextureLocation", "getElytraTextureLocation"}, at = @At("RETURN"), cancellable = true)
    private void loslagos$pelerinDokusu(CallbackInfoReturnable<ResourceLocation> cir) {
        if (!loslagos$yerelMi()) return;
        Kozmetik.Esya p = loslagos$pelerin();
        if (p != null) cir.setReturnValue(Pelerin.doku(p));
    }

    @Inject(method = {"isCapeLoaded", "isElytraLoaded"}, at = @At("RETURN"), cancellable = true)
    private void loslagos$pelerinVar(CallbackInfoReturnable<Boolean> cir) {
        if (loslagos$yerelMi() && loslagos$pelerin() != null) cir.setReturnValue(true);
    }
}
