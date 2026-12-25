package com.loslagos.client.uyum;

/** 26.3+: Util.OS.openPath/openUri kaldırıldı. Los Lagos yalnız Windows'ta çalıştığı için Gezgin ile açılır. */
public final class Ac {
    private Ac() {}

    public static void openPath(Object yol) {
        calistir(yol.toString());
    }

    public static void openUri(Object adres) {
        calistir(adres.toString());
    }

    private static void calistir(String s) {
        try {
            new ProcessBuilder("explorer.exe", s).start();
        } catch (Exception e) {
            com.loslagos.client.LosLagosClient.LOG.warn("Açılamadı: {}", s, e);
        }
    }
}
