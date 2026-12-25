package com.loslagos.client.mixin;

import com.loslagos.client.Ayarlar;
import com.loslagos.client.Skin;
import com.loslagos.client.kozmetik.Kozmetik;
import com.loslagos.client.kozmetik.Pelerin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Yerel oyuncunun skini: gardıroptaki pelerini takar (Wavey Capes dahil tüm pelerin çizicileri görür) ve
 * çevrimdışı açılışta varsayılan skin yerine oyuncunun gerçek skinini kullanır.
 */
@Mixin(AbstractClientPlayer.class)
public class AbstractClientPlayerMixin {
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void loslagos$skin(CallbackInfoReturnable<PlayerSkin> cir) {
        var mc = Minecraft.getInstance();
        if ((Object) this != mc.player) return;
        PlayerSkin s = cir.getReturnValue();
        if (s == null) return;
        PlayerSkin yerel = Skin.yerelSkin();
        if (yerel != null) s = new PlayerSkin(yerel.body(), s.cape(), s.elytra(), yerel.model(), s.secure());
        else if (s.body().texturePath().getPath().startsWith("entity/player/")) {
            PlayerSkin bizim = Skin.al();
            if (bizim != null && !bizim.body().texturePath().getPath().startsWith("entity/player/"))
                s = new PlayerSkin(bizim.body(), s.cape(), s.elytra(), bizim.model(), s.secure());
        }
        Kozmetik.Esya p = Kozmetik.coz(Ayarlar.al().giyilen()).get(Kozmetik.Kategori.PELERIN);
        if (p != null) s = Pelerin.taki(s, p);
        cir.setReturnValue(s);
    }
}
