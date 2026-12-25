package com.loslagos.client.uyum;

import net.minecraft.resources.ResourceLocation;

/** 1.20.1'de olmayan net.minecraft.client.resources.PlayerSkin'in (1.20.2+) karşılığı. */
public record PlayerSkin(ResourceLocation texture, String textureUrl, ResourceLocation capeTexture,
                         ResourceLocation elytraTexture, Model model, boolean secure) {
    public enum Model {
        SLIM("slim"), WIDE("default");

        private final String ad;

        Model(String ad) { this.ad = ad; }

        public String id() { return ad; }

        public static Model coz(String ad) { return "slim".equals(ad) ? SLIM : WIDE; }
    }
}
