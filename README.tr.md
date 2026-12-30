<h1 align="center">Satır Saati</h1>

<p align="center">
  <img src="docs/satir-saati.gif" width="100%" alt="Satır Saati’nde İstanbul gecesi, Çatalca, bir kitap sayfası, Göreme, Bursa ve Rize arasında geçiş">
</p>

<p align="center">
  <img alt="Android 6 ve üzeri" src="https://img.shields.io/badge/Android-6%2B-62e4db?style=flat-square&amp;labelColor=112638">
  <img alt="Java" src="https://img.shields.io/badge/Java-17-ffc34d?style=flat-square&amp;labelColor=112638">
  <img alt="41 kitap" src="https://img.shields.io/badge/kitap-41-ff805a?style=flat-square&amp;labelColor=112638">
  <img alt="12 özel silüet" src="https://img.shields.io/badge/sil%C3%BCet-12-91b6d1?style=flat-square&amp;labelColor=112638">
</p>

<p align="center">
  <a href="#kurulum">Kurulum</a> ·
  <a href="#konum">Konum</a> ·
  <a href="Dakikalar.csv">Dakika çizelgesi</a> ·
  <a href="Kaynaklar.md">Kitaplar</a> ·
  <a href="README.en.md">English</a>
</p>

**13.20’de Orhan Pamuk’un _Kar_ romanından bir satır okursun. 13.21’de Boğaz’dan bir vapur geçer.**

Satır Saati, yatay duran bir Android telefonu masa saatine dönüştürür. Her dakika telefonun yerel saatini kitap seçkisiyle karşılaştırır. Eşleşme varsa saat ifadesini kitap sayfasında vurgular. Diğer dakikalarda seçtiğin yerin hava durumunu ve hareketli manzarasını gösterir.

## Konum

Ekrana dokun ve **Konum** menüsünü aç. Hazır yerlerden birini seçebilir, şehir veya ilçe arayabilir ya da telefonun yaklaşık konumunu bir kez kullanabilirsin. Seçtiğin yer hava durumunu ve manzarayı belirler. Saat ve tarih telefona bağlı kalır.

![Çatalca’dan Tokyo’ya 12 ayrı piksel manzarası](docs/sehirler.png)

| Yer | Ekranda ne var? | Yer | Ekranda ne var? |
|---|---|---|---|
| Çatalca | Tarlalar ve dönen türbinler | İstanbul | Galata, köprü ve vapur |
| Ankara | Anıtkabir ve Atakule | İzmir | Saat Kulesi, palmiyeler ve yelkenli |
| Bursa | Uludağ ve teleferik | Göreme | Peribacaları ve balonlar |
| Antalya | Yivli Minare ve kıyı | Rize | Dağlar, sis ve çay bahçeleri |
| Amsterdam | Kanal evleri ve köprü | Paris | Eyfel Kulesi ve Seine |
| Londra | Saat kulesi ve Thames | Tokyo | Tokyo Kulesi, Fuji ve tren |

Yakın çevredeki yerler de ilgili çizimi kullanır. Örneğin Kadıköy’ü seçtiğinde İstanbul silüeti görünür. Bu bölgelerin dışında uygulama koordinatlara göre farklı yüksekliklerde binalar çizer. Bu son görünüm temsili bir şehir manzarasıdır.

Gündüz ve gece için güneş ve ay simgeleri var. Yağmur, kar ve sis manzaraya da yansır. Görsellerdeki sıcaklıklar ve saatler tanıtım için seçildi.

## Kitap saati

18 yazardan 41 kitap ve 94 kısa Türkçe alıntı. Günün yarısı belirsiz olan ifadeler 12 saat arayla iki kez eşleşebilir. 137 dakikada kitap sayfası, kalan 1.303 dakikada 128 × 60 piksellik gösterge açılır. Aynı dakikaya birden fazla alıntı denk geldiğinde uzun basarak diğerine geçebilirsin.

- **Dokun** ve kitap temasını, parlaklığı veya konumu değiştir.
- **Piksel ekranında uzun bas** ve hava verisinin saatini kontrol et.
- Uygulamadan çıkmak için kenardan kaydırarak Android’in gezinme düğmelerini aç.

## Kurulum

Android 6 veya daha yeni bir telefonda APK’yı aç. Telefonu yatay standa koy. Uygulama öndeyken ekran açık kalır. İlk açılışta varsayılan yer İstanbul’dur. 1.2’den güncelliyorsan önceki Çatalca veya İstanbul seçimin korunur.

### Kaynaktan derleme

JDK 17, Android SDK Platform 33, Build Tools 35.0.1, Bash, OpenSSL ve zip gerekir. SDK farklı bir dizindeyse `ANDROID_HOME` ayarla.

```bash
bash build.sh
adb -d install -r out/SatirSaati.apk
adb -d shell am start -W -n tr.akbayir.satirsaati/.ClockActivity
```

İlk yerel derlemede imza anahtarı `~/.satir-saati/` altında oluşturulur. Sonraki güncellemeler için anahtarı sakla. Aynı uygulamayı farklı anahtarla güncelleyemezsin.

### Testler

```bash
bash test.sh
```

Android SDK gerektirmeyen bu test, 1.440 dakikayı tarar ve [Dakikalar.csv](Dakikalar.csv) dosyasını yeniden üretir. 13 sahneyi 29 hava durumu girişinde, gündüz ve gece 5.278 kare üzerinden sınar. [GitHub Actions](.github/workflows/android.yml) ayrıca APK’yı derler ve çizelgenin güncel olup olmadığını kontrol eder.

## Veri ve gizlilik

Konum izni isteğe bağlıdır. Arama kutusuna yazdığın metin aramayı başlattığında Open-Meteo’ya gönderilir. Hazır yerleri ve aramayı izin vermeden kullanabilirsin. Yaklaşık konum seçeneği arka planda takip yapmaz.

[Hava ve konum verileri](docs/gizlilik.md) · [Katkı rehberi](CONTRIBUTING.md) · [Kitap kaynakları](Kaynaklar.md)

Hava verisi [Open-Meteo](https://open-meteo.com/) tarafından sağlanır. Yer araması [GeoNames](https://www.geonames.org/) verilerini kullanır. Kitap alıntılarının yazarları ve kaynakları ayrı listelenmiştir.
