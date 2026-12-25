package com.loslagos.client.mixin;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

/**
 * Başka bir çiziciyle (VulkanMod) çakışan menü mixin'lerini yüklemez: VulkanMod GUI çizim kodunu baştan yazdığı için
 * bu parçalar ona tutunamaz ve oyun açılırken çöker. Onlar olmadan menü yine çalışır (karakter düz önizlemeyle çizilir).
 */
public class LosLagosMixinEklentisi implements IMixinConfigPlugin {
    private static final Set<String> VULKANLA_CAKISAN = Set.of(
            "com.loslagos.client.mixin.PictureInPictureRendererMixin",
            "com.loslagos.client.mixin.GuiEntityRendererMixin");

    @Override
    public boolean shouldApplyMixin(String hedef, String mixin) {
        if (VULKANLA_CAKISAN.contains(mixin) && FabricLoader.getInstance().isModLoaded("vulkanmod")) return false;
        return true;
    }

    @Override public void onLoad(String paket) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> benim, Set<String> diger) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String h, ClassNode c, String m, IMixinInfo i) {}
    @Override public void postApply(String h, ClassNode c, String m, IMixinInfo i) {}
}