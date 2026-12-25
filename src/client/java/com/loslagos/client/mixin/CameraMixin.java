package com.loslagos.client.mixin;

import com.loslagos.client.MenuDunyasi;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Canlı menü dünyasında kamera sahneye sabitlenir; oyuncu "üçüncü şahıs" gibi çizilir ve karda durur. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yaw, float pitch);
    @Shadow protected abstract void setPosition(double x, double y, double z);

    @Inject(method = "setup", at = @At("TAIL"))
    private void loslagos$menuKamerasi(Level level, Entity e, boolean ayrik, boolean ayna, float tik, CallbackInfo ci) {
        if (!MenuDunyasi.kameraSabit()) return;
        this.detached = true;
        setPosition(MenuDunyasi.KX, MenuDunyasi.KY, MenuDunyasi.KZ);
        setRotation(MenuDunyasi.KYAW, MenuDunyasi.KPITCH);
    }
}
