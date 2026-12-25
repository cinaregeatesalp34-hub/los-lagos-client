package com.loslagos.client;

import com.loslagos.client.ekran.AnaMenu;
import com.loslagos.client.ekran.AyarEkrani;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LosLagosClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("Los Lagos");
    public static KeyMapping MENU, EMOTE;

    @Override
    public void onInitializeClient() {
        // Zoom artık Zoomify modunda (yumuşak geçişli, C tuşu); bizim sert zoom kaldırıldı.
        KeyMapping.Category kategori = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("loslagos", "genel"));
        MENU = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.loslagos.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, kategori));

        EMOTE = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.loslagos.emote", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_B, kategori));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (MENU.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new AyarEkrani(null));
            }
            while (EMOTE.consumeClick()) com.loslagos.client.kozmetik.Emote.baslat();
            MenuDunyasi.tik(mc);
            Paylasim.tik(mc);
            Sosyal.tik(mc);
        });

        // Gardırop eşyalarını oyuncu çizicisine ekle
        net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback.EVENT.register((tur, cizici, yardimci, baglam) -> {
            if (cizici instanceof net.minecraft.client.renderer.entity.player.AvatarRenderer<?> a) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                var katman = new com.loslagos.client.kozmetik.KozmetikKatmani((net.minecraft.client.renderer.entity.RenderLayerParent) a);
                yardimci.register(katman);
            }
        });

        // Vanilla ana menü yerine Los Lagos ana menüsü
        ScreenEvents.AFTER_INIT.register((mc, ekran, g, y) -> {
            if (ekran instanceof TitleScreen && Ayarlar.al().ozelMenu) {
                mc.execute(() -> { if (mc.screen == ekran) mc.setScreen(new AnaMenu()); });
            }
        });
        Paylasim.kur();
        Gosterge.kur();
        Otomatik.kur();
        LOG.info("Los Lagos Client hazır");
    }
}
