"""Los Lagos Client menü sesleri: yumuşak, 'premium' tık ve üzerine gelme sesleri (WAV -> OGG, ffmpeg ile)."""
import subprocess, sys, wave, os
import numpy as np

SR = 48000
kok = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
hedef = os.path.join(kok, "src", "client", "resources", "assets", "loslagos", "sounds", "ui")
os.makedirs(hedef, exist_ok=True)
gecici = os.path.join(os.environ.get("TEMP", "."), "loslagos-ses")
os.makedirs(gecici, exist_ok=True)


def zarf(n, atak, sonum):
    t = np.arange(n) / SR
    z = np.exp(-t / sonum)
    a = int(atak * SR)
    if a > 0:
        z[:a] *= np.linspace(0, 1, a)
    return z


def tik():
    n = int(0.09 * SR)
    t = np.arange(n) / SR
    govde = np.sin(2 * np.pi * 1850 * t) * zarf(n, 0.0008, 0.012) * 0.55
    alt = np.sin(2 * np.pi * 620 * t) * zarf(n, 0.001, 0.02) * 0.35
    rng = np.random.default_rng(3)
    gurultu = rng.standard_normal(n)
    gurultu = np.convolve(gurultu, np.ones(6) / 6, mode="same") * zarf(n, 0.0002, 0.003) * 0.25
    return govde + alt + gurultu


def uzerine():
    n = int(0.05 * SR)
    t = np.arange(n) / SR
    return np.sin(2 * np.pi * 2900 * t) * zarf(n, 0.001, 0.007) * 0.22 + np.sin(2 * np.pi * 1450 * t) * zarf(n, 0.001, 0.01) * 0.12


def sekme():
    n = int(0.12 * SR)
    t = np.arange(n) / SR
    f = 1400 + 500 * (t / t[-1])
    faz = 2 * np.pi * np.cumsum(f) / SR
    return np.sin(faz) * zarf(n, 0.002, 0.025) * 0.4


def yaz(ad, x):
    x = x / max(1e-6, np.max(np.abs(x))) * 0.8
    veri = (x * 32767).astype(np.int16)
    wav = os.path.join(gecici, ad + ".wav")
    with wave.open(wav, "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(SR); w.writeframes(veri.tobytes())
    ogg = os.path.join(hedef, ad + ".ogg")
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", wav, "-c:a", "libvorbis", "-q:a", "6", ogg], check=True)
    os.remove(wav)


yaz("tik", tik())
yaz("uzerine", uzerine())
yaz("sekme", sekme())
os.rmdir(gecici)
print("sesler:", hedef)
