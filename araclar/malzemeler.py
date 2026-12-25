"""Los Lagos kozmetik malzemeleri: şapka, gözlük, eldiven vb. küplerin yüzeylerine giydirilen 16x16 piksel-art dokular.
Dokular açık tonlu (gri/beyaz) üretilir; oyunda eşyanın rengiyle çarpılır, böylece her renk varyantı aynı detayı taşır.
Her doku: malzemeye özgü desen (örgü, dikiş, fırça izi, kürk...) + üstten ışık + 1 piksellik koyu kenar (piksel-art hattı).
Çalıştır: python araclar/malzemeler.py  →  assets/loslagos/textures/kozmetik/malzeme/*.png + onizleme.png"""
import os, struct, zlib
import numpy as np

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEDEF = os.path.join(KOK, "src", "client", "resources", "assets", "loslagos", "textures", "kozmetik", "malzeme")
os.makedirs(HEDEF, exist_ok=True)
N = 16
rng = np.random.default_rng(1216)


def png_yaz(yol, rgba):
    h, w, _ = rgba.shape
    ham = b"".join(b"\x00" + np.clip(rgba[y], 0, 255).astype(np.uint8).tobytes() for y in range(h))
    def parca(t, v):
        return struct.pack(">I", len(v)) + t + v + struct.pack(">I", zlib.crc32(t + v) & 0xFFFFFFFF)
    with open(yol, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + parca(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + parca(b"IDAT", zlib.compress(ham, 9)) + parca(b"IEND", b""))


yy, xx = np.mgrid[0:N, 0:N].astype(float)
isik = 1.06 - 0.16 * (yy / (N - 1))              # üstten ışık
kenar = (xx == 0) | (yy == 0) | (xx == N - 1) | (yy == N - 1)


def bitir(ton, kenar_koyu=0.62, renk=(1, 1, 1), alfa=None):
    t = np.clip(ton * isik, 0, 1.15)
    t = np.where(kenar, t * kenar_koyu, t)
    rgb = np.stack([t * renk[0], t * renk[1], t * renk[2]], -1) * 235
    a = np.full((N, N, 1), 255.0) if alfa is None else alfa[..., None] * 255
    return np.concatenate([rgb, a], -1)


def lekeler(guc, boyut=2):
    """Minecraft yünü gibi 2x2'lik açık/koyu lekeler (örnek şapkadaki doku)."""
    k = rng.normal(0, guc, (N // boyut + 1, N // boyut + 1))
    return np.kron(k, np.ones((boyut, boyut)))[:N, :N]


def kumas():      # yün kumaş: 2x2 lekeler + ince örgü
    t = 0.84 + lekeler(0.07) + 0.03 * (((xx + yy) % 4) < 2) + rng.normal(0, 0.02, (N, N))
    return bitir(t, 0.7)


def orgu():       # bere/atkı örgüsü: dikey ilmek sıraları
    ilmek = np.abs(((xx % 4) - 1.5)) / 1.5
    t = 0.78 + 0.2 * (1 - ilmek) * (0.6 + 0.4 * ((yy % 2) == 0)) + rng.normal(0, 0.02, (N, N))
    return bitir(t, 0.7)


def deri():       # deri: yumuşak lekeler + kenarda dikiş
    t = 0.8 + 0.08 * np.sin(xx * 0.9 + yy * 0.4) * np.cos(yy * 0.7) + rng.normal(0, 0.035, (N, N))
    dikis = ((xx == 2) | (xx == N - 3) | (yy == 2) | (yy == N - 3)) & (((xx + yy) % 3) == 0)
    t = np.where(dikis, 1.08, t)
    return bitir(t, 0.55)


def metal():      # fırçalanmış metal: yatay çizgiler + parlak bant
    t = 0.74 + 0.06 * np.sin(yy * 2.1 + rng.normal(0, 0.6, (N, N))) + 0.28 * np.exp(-((yy - 4.5) ** 2) / 3.5)
    t += 0.12 * ((xx + yy) % 11 == 0)
    return bitir(t, 0.5)


def altin():      # parlak işlenmiş altın: ışık lekesi + oymalar
    t = 0.72 + 0.36 * np.exp(-(((xx - 5) ** 2) + ((yy - 4) ** 2)) / 14) + 0.05 * np.sin(xx * 1.3) * np.sin(yy * 1.3)
    oyma = ((xx % 6 == 3) & (yy % 6 == 3))
    t = np.where(oyma, t * 0.72, t)
    return bitir(t, 0.48, (1.0, 0.95, 0.78))


def cam():        # cam / lens: köşegen parlama, yarı saydam
    t = 0.55 + 0.1 * (yy / N) + 0.55 * (np.abs((xx - yy) - 3) < 1.2) + 0.3 * (np.abs((xx - yy) - 7) < 0.7)
    a = np.where(kenar, 1.0, 0.78)
    return bitir(t, 0.4, (0.92, 0.98, 1.0), a)


def kurk():       # kürk: buz beyazı, 2x2 gri-mavi lekeler, tek tük parlak tüy
    t = 0.9 + lekeler(0.06) + rng.normal(0, 0.025, (N, N))
    for _ in range(14):
        x, y = rng.integers(0, N, 2)
        t[y, x] = 1.1
    return bitir(t, 0.78, (0.93, 0.97, 1.04))


def kristal():    # kristal: yüzey kırılmaları, parlak çizgiler
    t = 0.7 + 0.25 * (((xx * 2 + yy) % 9) < 2) + 0.2 * (((xx - yy * 2) % 13) < 1.5) + 0.15 * (yy < 4)
    a = np.where(kenar, 1.0, 0.88)
    return bitir(t, 0.45, (0.95, 0.97, 1.0), a)


def plastik():    # pürüzsüz plastik/boya: tek parlak çizgi
    t = 0.86 + 0.22 * np.exp(-((yy - 3) ** 2) / 1.2) * (xx > 2) * (xx < N - 3) + rng.normal(0, 0.012, (N, N))
    return bitir(t, 0.58)


MALZEMELER = {"kumas": kumas, "orgu": orgu, "deri": deri, "metal": metal, "altin": altin,
              "cam": cam, "kurk": kurk, "kristal": kristal, "plastik": plastik}

if __name__ == "__main__":
    onizleme = np.zeros((N * 8, N * 8 * len(MALZEMELER), 4))
    for i, (ad, f) in enumerate(MALZEMELER.items()):
        r = f()
        png_yaz(os.path.join(HEDEF, ad + ".png"), r)
        buyuk = np.kron(r, np.ones((8, 8, 1)))
        onizleme[:, i * N * 8:(i + 1) * N * 8] = buyuk
    png_yaz(os.path.join(os.environ.get("TEMP", "."), "malzeme-onizleme.png"), onizleme)
    print("yazıldı:", ", ".join(MALZEMELER))
