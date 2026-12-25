# Los Lagos Client

Minecraft (Java, Fabric) için Türkçe arayüzlü client modu. Los Lagos launcher'ıyla birlikte kullanılmak üzere yazıldı, tek başına da çalışır.

## Özellikler

- Kendi ana menüsü ve ilk açılış tanıtım sihirbazı
- Ayar menüsü: **Sağ Shift**
- Gardırop: 30 pelerin ve küplerden yapılmış kıyafet/aksesuarlar
- Emote: **B**
- Blok çerçevesi, hareket bulanıklığı, FPS ve koordinat göstergesi

Arkadaş listesi, sohbet ve "şu an çalan" kutusu verisini Los Lagos launcher'ından alır. Launcher bu depoda değildir; onsuz bu bölümler boş kalır.

## Desteklenen sürümler

| Minecraft | Klasör | Java |
|---|---|---|
| 1.20.1 | `surumler/1.20.1` | 17 |
| 1.20.2 – 1.20.4 | `surumler/1.20.4` | 17 |
| 1.20.5 – 1.20.6 | `surumler/1.20.6` | 21 |
| 1.21 – 1.21.1 | `surumler/1.21.1` | 21 |
| 1.21.2 – 1.21.3 | `surumler/1.21.3` | 21 |
| 1.21.4 | `surumler/1.21.4` | 21 |
| 1.21.5 | `surumler/1.21.5` | 21 |
| 1.21.6 – 1.21.7 | `surumler/1.21.7` | 21 |
| 1.21.8 | `surumler/1.21.8` | 21 |
| 1.21.9 – 1.21.10 | `surumler/1.21.10` | 21 |
| 1.21.11 | kök klasör | 21 |
| 26.1.x | `surumler/26.1` | 25 |
| 26.2 | `surumler/26.2` | 25 |
| 26.3 | `surumler/26.3` | 25 |
| 26.4.x | `surumler/26.4` | 25 |

Java sütunu oyunu çalıştırmak içindir. Derlemek için bütün sürümlerde JDK 25 kullanın.

## Kurulum

1. [Fabric Loader](https://fabricmc.net/use/installer/) (0.20.1 veya üstü) kurun.
2. Aynı Minecraft sürümünün [Fabric API](https://modrinth.com/mod/fabric-api) dosyasını `mods` klasörüne koyun.
3. Derlediğiniz Los Lagos Client jar'ını da `mods` klasörüne koyun.

## Derleme

`JAVA_HOME` JDK 25'i göstermelidir. Komutlar Windows içindir; Linux ve macOS'ta `./gradlew` kullanın.

```powershell
.\gradlew.bat build
```

1.21.11 jar'ı `build/libs/` klasörüne çıkar. Başka bir sürüm için:

```powershell
.\gradlew.bat -p surumler\1.21.8 build
```

Jar `surumler/1.21.8/build/libs/` klasörüne çıkar.

## Kod düzeni

- `src/`: 1.21.11 için ana kaynak. Diğer sürümler de buradan üretilir.
- `surumler/<sürüm>/`: o sürüme özel ayarlar, metin değişimleri (`degisimler.txt`) ve dosyalar (`ozel/`). Ayrıntı: `surumler/ortak.gradle`.
- `araclar/`: simge, doku ve sesleri üreten betikler ile sürüm araçları.

## Lisans

Kod ve projeye ait görseller [MIT](LICENSE) lisanslıdır. Bunun dışında kalanlar:

- Poppins yazı tipi: [SIL Open Font License 1.1](src/client/resources/assets/loslagos/font/ofl.txt)
- Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`): Apache License 2.0

Arayüz düzeni OneClient'tan esinlenmiştir; OneClient kodu veya görseli içermez. Bu proje OneClient, Polyfrost, Mojang veya Microsoft ile bağlantılı değildir ve onlar tarafından onaylanmamıştır.
