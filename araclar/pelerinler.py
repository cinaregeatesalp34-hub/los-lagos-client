"""Los Lagos pelerinleri: 30 farklı, gölgeli piksel-art pelerin dokusu (64x32, Minecraft pelerin düzeni).
Her pelerin: renk geçişli + dokulu zemin, koyu kenar, ortada gölgeli motif.
Çalıştır: python araclar/pelerinler.py  → assets/loslagos/textures/kozmetik/pelerin/p00..p29.png + onizleme"""
import os, struct, zlib, random
import numpy as np

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
HEDEF = os.path.join(KOK, "src", "client", "resources", "assets", "loslagos", "textures", "kozmetik", "pelerin")
os.makedirs(HEDEF, exist_ok=True)


def png_yaz(yol, rgba):
    h, w, _ = rgba.shape
    ham = b"".join(b"\x00" + rgba[y].astype(np.uint8).tobytes() for y in range(h))
    def parca(t, v):
        return struct.pack(">I", len(v)) + t + v + struct.pack(">I", zlib.crc32(t + v) & 0xFFFFFFFF)
    with open(yol, "wb") as f:
        f.write(b"\x89PNG\r\n\x1a\n" + parca(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                + parca(b"IDAT", zlib.compress(ham, 9)) + parca(b"IEND", b""))


def hex2(c):
    return np.array([(c >> 16) & 255, (c >> 8) & 255, c & 255], float)


def kar(a, b, t):
    return a * (1 - t) + b * t


# Motifler: '.' boş; harfler palete göre. Genişlik ≤ 8, yükseklik ≤ 11.
M = {
    "creeper": ["........", ".KK..KK.", ".KK..KK.", "...KK...", "..KKKK..", "..KKKK..", "..K..K.."],
    "kazma": [".YYYYYY.", "YY.BB.YY", "Y..BB..Y", "...BB...", "...BB...", "...BB...", "...BB...", "...DD..."],
    "elmas": ["..CCCC..", ".CWWCCC.", "CWCCCCCD", "CCCCCCDD", ".CCCCDD.", "..CCDD..", "...DD..."],
    "kalp": [".PP..PP.", "PWPPPPPP", "PWPPPPPP", "PPPPPPPD", ".PPPPPD.", "..PPPD..", "...PD..."],
    "yildiz": ["...YY...", "...YY...", "YYYYYYYY", ".YYWYYY.", "..YYYY..", ".YY..YY.", "YY....YY"],
    "ay": ["..WWWW..", ".WWW....", "WWW.....", "WWW.....", "WWW.....", ".WWW....", "..WWWW.."],
    "gunes": ["Y..Y..Y.", ".YYYYY..", "YYOOOYY.", ".YOWOY..", "YYOOOYY.", ".YYYYY..", "Y..Y..Y."],
    "kartanesi": ["...W....", ".W.W.W..", "..WWW...", "WWWCWWW.", "..WWW...", ".W.W.W..", "...W...."],
    "cam": ["...Y....", "...G....", "..GGG...", ".GGRGG..", "..GGG...", ".GGGGG..", "GGYGGGG.", "...B...."],
    "alev": ["...R....", "..RO....", "..ROR...", ".ROYOR..", ".ROYYOR.", ".ROYYOR.", "..RYYR..", "...RR..."],
    "simsek": ["....YY..", "...YY...", "..YYYY..", "...YY...", "..YY....", ".YY.....", "YY......"],
    "tac": ["Y..Y..Y.", "YY.YY.YY", "YYYYYYYY", "YRYYGYRY", "YYYYYYYY", "DDDDDDDD"],
    "nota": ["...WWWW.", "...W..W.", "...W..W.", "...W..W.", ".WWW.WWW", "WWWWWWWW", ".WW..WW."],
    "goz": ["..WWWW..", ".WWBBWW.", "WWBKKBWW", "WWBKKBWW", ".WWBBWW.", "..WWWW.."],
    "kure": ["..CCCC..", ".CWCCCC.", "CCCKKCCD", "CCKKKKCD", "CCCKKCDD", ".CCCCDD.", "..CDDD.."],
    "mantar": ["..RRRR..", ".RWRRWR.", "RRRRWRRR", "RWRRRRRR", "..WWWW..", "..WWWW..", "..WWWW.."],
    "balik": ["........", "..OOO..O", ".OOWOOOO", "OOOOOOO.", ".OOOOOOO", "..OOO..O"],
    "kedi": ["O......O", "OO....OO", "OOOOOOOO", "OGOOOOGO", "OOOOOOOO", "OOOPPOOO", ".OOOOOO."],
    "tilki": ["O......O", "OO....OO", "OOOOOOOO", "OKOOOOKO", "WWOOOOWW", ".WWKKWW.", "..WWWW.."],
    "ari": ["..W..W..", ".WW..WW.", "..YYYY..", ".YKKKKY.", ".YYYYYY.", ".YKKKKY.", "..YYYY..", "...KK..."],
    "kristal": ["...CC...", "..CWCC..", "..CCCD..", ".CCWCCD.", ".CCCCDD.", "..CCDD..", "...DD..."],
    "capa": ["...WW...", "..W..W..", "...WW...", "WWWWWWWW", "...WW...", "W..WW..W", "WW.WW.WW", ".WWWWWW."],
    "dag": ["...W....", "..WWW...", ".WWGWW..", ".GGGGGW.", "GGGGGGGG", "GGDGGGDG"],
    "pasta": ["..Y..Y..", "..R..R..", ".WWWWWW.", ".PPPPPP.", ".WWWWWW.", ".PPPPPP.", ".WWWWWW."],
    "hediye": ["..G..G..", "...GG...", "RRRGGRRR", "RRRGGRRR", "GGGGGGGG", "RRRGGRRR", "RRRGGRRR"],
    "balkabagi": ["...G....", ".OOOOOO.", "OKOOOOKO", "OKKOOKKO", "OOOOOOOO", "OKOKKOKO", ".OOOOOO."],
    "kardanadam": ["..KKK...", ".KKKKK..", "..WWW...", ".WKWKW..", "..WOW...", ".WWWWW..", "WWKWWWW.", ".WWWWW.."],
    "ender": ["........", "PPP..PPP", "PWP..PWP", "........", "........", "........"],
    "ll": ["YY......", "YY......", "YY..YY..", "YY..YY..", "YYYYYY..", "YYYYYYYY", "....YYYY"],
    "kilic": ["......CW", ".....CW.", "....CW..", "...CW...", "D.CW....", ".DY.....", ".BD.....", "B..D...."],
}

# (ad, motif, üst zemin, alt zemin, kenar, palet, desen)
PELERIN = [
    ("Creeper", "creeper", 0x5DB44A, 0x2E7A2E, 0x1E4A1E, {"K": 0x0E1A0E}, "noktali"),
    ("Altın Kazma", "kazma", 0x2E6FD0, 0x1A3F8A, 0x10264F, {"Y": 0xF2C232, "B": 0x7A5230, "D": 0x4A3018}, "duz"),
    ("Elmas", "elmas", 0x1F2E4D, 0x0E1626, 0x08101C, {"C": 0x5FE6E0, "W": 0xE8FFFF, "D": 0x2AA6A6}, "yildizli"),
    ("Mor Kalp", "kalp", 0xF2EEF8, 0xD8D0EC, 0x5A2FA8, {"P": 0x7A3FD8, "W": 0xC8A8F8, "D": 0x4A1F98}, "cerceve"),
    ("Yıldız", "yildiz", 0x7A2FA8, 0x4A1270, 0x2E0848, {"Y": 0xF8D838, "W": 0xFFF6C8}, "duz"),
    ("Hilal", "ay", 0x1A2348, 0x0A0E24, 0x060818, {"W": 0xF0E8C8}, "yildizli"),
    ("Güneş", "gunes", 0xF0A030, 0xC8501E, 0x7A2A10, {"Y": 0xFFE060, "O": 0xF07818, "W": 0xFFFFFF}, "isinli"),
    ("Kar Tanesi", "kartanesi", 0x5A8AC8, 0x2A4A8A, 0x1A2E5A, {"W": 0xF4FAFF, "C": 0x9AD8FF}, "noktali"),
    ("Yılbaşı Çamı", "cam", 0xB8302A, 0x7A1A1A, 0x4A0E0E, {"G": 0x2E8A3A, "Y": 0xF8D838, "R": 0xF04848, "B": 0x6A4426}, "kar"),
    ("Alev", "alev", 0x2A1A16, 0x120A08, 0x080404, {"R": 0xD83018, "O": 0xF07818, "Y": 0xFFD848}, "kivilcim"),
    ("Şimşek", "simsek", 0x2A3A5A, 0x141E30, 0x0A1018, {"Y": 0xFFE848}, "yagmur"),
    ("Kraliyet", "tac", 0xB82A2A, 0x7A1414, 0x2A1A2A, {"Y": 0xF2C232, "R": 0xD83A3A, "G": 0x38C858, "D": 0x9A7A1A}, "cerceve"),
    ("Melodi", "nota", 0x2A2A3A, 0x14141E, 0x0A0A12, {"W": 0xF0F0F8}, "dalga"),
    ("Göz", "goz", 0xE89AB8, 0xC86A90, 0x7A2A5A, {"W": 0xFFFFFF, "B": 0x3A9A4A, "K": 0x101010}, "duz"),
    ("Ender Küresi", "kure", 0x1A3A3A, 0x0A1A1A, 0x061010, {"C": 0x3AB8A0, "W": 0xB8FFF0, "K": 0x0A2A24, "D": 0x1A6A5A}, "noktali"),
    ("Mantar", "mantar", 0x4A8A3A, 0x2A5A22, 0x183A12, {"R": 0xD83030, "W": 0xF4F0E8}, "cimen"),
    ("Balık", "balik", 0x2A9AD8, 0x1A5A9A, 0x0E3A6A, {"O": 0xF07818, "W": 0xFFFFFF}, "dalga"),
    ("Turuncu Kedi", "kedi", 0x8AC8E8, 0x5A98C8, 0x2A5A8A, {"O": 0xF09A3A, "G": 0x58C858, "P": 0xF0A0B0}, "duz"),
    ("Tilki", "tilki", 0x2E5A2A, 0x1A3A18, 0x0E220E, {"O": 0xE0702A, "K": 0x1A1A1A, "W": 0xF8F4EC}, "noktali"),
    ("Arı", "ari", 0x6AB8E8, 0x3A88C8, 0x1A4A7A, {"Y": 0xF8C828, "K": 0x1A1A1A, "W": 0xF0F8FF}, "petek"),
    ("Ametist", "kristal", 0x3A1A5A, 0x1E0A34, 0x12061E, {"C": 0xB878F0, "W": 0xF0D8FF, "D": 0x6A3AA8}, "yildizli"),
    ("Çapa", "capa", 0x1E3A6A, 0x0E1E3A, 0x08122A, {"W": 0xE8E0C8}, "dalga"),
    ("Karlı Dağ", "dag", 0x6A9AD8, 0x3A6AA8, 0x1A3A6A, {"W": 0xFFFFFF, "G": 0x5A6A7A, "D": 0x3A4A5A}, "kar"),
    ("Pasta", "pasta", 0x2A4AB8, 0x1A2A7A, 0x0E1A4A, {"Y": 0xF8D838, "R": 0xF05050, "W": 0xF8F4EC, "P": 0xE87AA8}, "konfeti"),
    ("Hediye", "hediye", 0x1E5A3A, 0x0E3A22, 0x082414, {"R": 0xD83030, "G": 0xF2C232}, "kar"),
    ("Balkabağı", "balkabagi", 0xD8A030, 0x9A6A1A, 0x5A3A0E, {"O": 0xF07818, "K": 0x2A1A0A, "G": 0x3A8A2A}, "duz"),
    ("Kardan Adam", "kardanadam", 0x5A6A6A, 0x3A4848, 0x222C2C, {"K": 0x1A1A1A, "W": 0xF4F8F8, "O": 0xF07818}, "kar"),
    ("Enderman", "ender", 0x1A1A1E, 0x08080A, 0x000000, {"P": 0xC85AF0, "W": 0xF8D8FF}, "noktali"),
    ("Los Lagos", "ll", 0x2E3A1A, 0x161E0C, 0xD8A93C, {"Y": 0xD8A93C}, "cerceve"),
    ("Kılıç", "kilic", 0x7A1A1A, 0x3A0A0A, 0x1E0404, {"C": 0x8ADCF0, "W": 0xE8FFFF, "D": 0x5A3A1A, "Y": 0xF2C232, "B": 0x3A2410}, "duz"),
]


def zemin(ust, alt, kenar, desen, rnd):
    a, b, k = hex2(ust), hex2(alt), hex2(kenar)
    img = np.zeros((16, 10, 3))
    for y in range(16):
        for x in range(10):
            c = kar(a, b, y / 15)
            c = c * (0.93 + rnd.random() * 0.12)  # kumaş dokusu
            if desen == "noktali" and (x * 7 + y * 3) % 11 == 0: c = c * 1.18
            if desen == "yildizli" and rnd.random() < 0.06: c = np.array([240, 240, 220.])
            if desen == "kar" and y >= 13 and rnd.random() < 0.6: c = np.array([236, 242, 248.]) * (0.92 + rnd.random() * 0.08)
            if desen == "kar" and y < 13 and rnd.random() < 0.05: c = np.array([240, 244, 250.])
            if desen == "dalga" and (y + (x // 2) % 2) % 4 == 0: c = c * 1.15
            if desen == "isinli" and (x - 5) ** 2 + (y - 6) ** 2 > 30 and (x + y) % 3 == 0: c = c * 1.12
            if desen == "kivilcim" and rnd.random() < 0.07: c = np.array([255, 160, 40.])
            if desen == "yagmur" and (x * 3 + y) % 7 == 0: c = c * 1.3
            if desen == "konfeti" and rnd.random() < 0.08: c = hex2([0xF05050, 0xF8D838, 0x58C858, 0x5AC8F0][rnd.randrange(4)])
            if desen == "cimen" and y >= 12: c = hex2(0x3A7A2A) * (0.9 + rnd.random() * 0.2)
            if desen == "petek" and (x + (y // 2) * 2) % 4 == 0 and y % 2 == 0: c = c * 1.15
            img[y, x] = c
    # kenar (1 piksel) + iç gölge
    for y in range(16):
        for x in range(10):
            if x == 0 or x == 9 or y == 0 or y == 15:
                img[y, x] = k * (0.9 + rnd.random() * 0.15)
            elif x == 1 or y == 1:
                img[y, x] = img[y, x] * 1.08
            elif x == 8 or y == 14:
                img[y, x] = img[y, x] * 0.86
    if desen == "cerceve":
        for y in range(2, 14):
            for x in (2, 7):
                pass
    return img


def motif(img, ad, palet):
    sat = M[ad]
    h, w = len(sat), max(len(s) for s in sat)
    ox, oy = 1 + (8 - w) // 2, 2 + (12 - h) // 2
    maske = np.zeros((16, 10), bool)
    for y, s in enumerate(sat):
        for x, ch in enumerate(s):
            if ch == ".": continue
            px, py = ox + x, oy + y
            if 0 < px < 9 and 0 < py < 15:
                c = hex2(palet[ch])
                # üstten ışık, alttan gölge
                c = c * (1.08 - 0.16 * (y / max(1, h - 1)))
                img[py, px] = c
                maske[py, px] = True
    # sağ-alt gölge
    for y in range(15, 0, -1):
        for x in range(9, 0, -1):
            if not maske[y, x] and maske[y - 1, x - 1] and 0 < x < 9 and 0 < y < 15:
                img[y, x] = img[y, x] * 0.62
    return img


def doku(i):
    ad, m, ust, alt, kenar, palet, desen = PELERIN[i]
    rnd = random.Random(1000 + i)
    on = motif(zemin(ust, alt, kenar, desen, rnd), m, palet)
    on = np.clip(on, 0, 255)
    rgba = np.zeros((32, 64, 4))
    # dış yüz (sırttan görünen) 1..10, iç yüz 12..21 (koyu düz)
    rgba[1:17, 1:11, :3] = on
    ic = np.clip(hex2(alt) * 0.7, 0, 255)
    rgba[1:17, 12:22, :3] = ic
    rgba[1:17, 0, :3] = on[:, 0] * 0.8
    rgba[1:17, 11, :3] = on[:, 9] * 0.8
    rgba[0, 1:11, :3] = on[0] * 0.9
    rgba[0, 11:21, :3] = on[15] * 0.8
    # elitra bölgesi
    for y in range(22):
        for x in range(22, 46):
            rgba[y, x, :3] = on[y % 16, (x - 22) % 10]
    rgba[:, :, 3] = 0
    rgba[0:17, 0:22, 3] = 255
    rgba[0:22, 22:46, 3] = 255
    rgba[0, 0, 3] = 0; rgba[0, 11, 3] = 0; rgba[0, 21, 3] = 0
    return rgba, on


onizlemeler = []
for i in range(len(PELERIN)):
    rgba, on = doku(i)
    png_yaz(os.path.join(HEDEF, "p%02d.png" % i), rgba)
    onizlemeler.append(on)

# önizleme sayfası (kontrol için): 6x5, 8 kat büyük
s = 8
sayfa = np.zeros((5 * (16 * s + 8), 6 * (10 * s + 8), 4))
for i, on in enumerate(onizlemeler):
    r, c = divmod(i, 6)
    blok = np.kron(on, np.ones((s, s, 1)))
    y0, x0 = r * (16 * s + 8), c * (10 * s + 8)
    sayfa[y0:y0 + 16 * s, x0:x0 + 10 * s, :3] = blok
    sayfa[y0:y0 + 16 * s, x0:x0 + 10 * s, 3] = 255
gecici = os.environ.get("ONIZLEME", os.path.join(os.environ.get("TEMP", "."), "pelerin-onizleme.png"))
png_yaz(gecici, sayfa)
print(len(PELERIN), "pelerin ->", HEDEF, "| önizleme:", gecici)
