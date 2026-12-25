package com.loslagos.client.mixin;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;

/** 1.21.2-1.21.4: render durumundan çizmek için (o sürümlerde dispatcher.render(state) yok) oyuncu çizicilerine erişim. */
@Mixin(EntityRenderDispatcher.class)
public interface EntityRenderDispatcherErisim {
    @Accessor("playerRenderers")
    Map<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> loslagos$oyuncuCizicileri();
}
