package com.loslagos.client.mixin;

import com.loslagos.client.kozmetik.Emote;
import com.loslagos.client.uyum.OyuncuDurumu;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 1.21-1.21.1: emote animasyonlarını oyuncu modeline uygular (setupAnim varlık alır). */
@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void loslagos$emote(LivingEntity e, float a, float b, float yas, float c, float d, CallbackInfo ci) {
        Emote.uygula((PlayerModel) (Object) this, OyuncuDurumu.varliktan(e, yas));
    }
}
