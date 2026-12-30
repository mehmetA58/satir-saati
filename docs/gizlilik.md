# Hava durumu ve konum

- Hazır yer seçildiğinde uygulama o yerin sabit koordinatlarını kullanır.
- Arama başlatıldığında yalnızca yazılan yer adı ve arama ayarları [Open-Meteo yer arama servisine](https://open-meteo.com/en/docs/geocoding-api) gider. Yer adlarının kaynağı [GeoNames](https://www.geonames.org/) verileridir.
- “Yaklaşık konumumu kullan” seçildiğinde uygulama Android’den yaklaşık konum izni ister. Varsa son beş dakika içinde alınan konumu kullanır. Aksi halde bir kez konum ister ve 20 saniye sonra beklemeyi bırakır. Konum kapalıysa elle seçim yapılabilir. Hassas konum veya arka plan konumu istenmez.
- Hava durumu için iki ondalığa yuvarlanan enlem ve boylam HTTPS üzerinden [Open-Meteo](https://open-meteo.com/en/docs) servisine gönderilir. Seçili yerin adı, yuvarlanmış koordinatları, son hava bilgileri ve ekran ayarları uygulamanın yerel tercihlerinde tutulur. Başka yer seçilince önceki kayıt değiştirilir. Uygulama verilerini silmek tüm seçimleri sıfırlar.
- Otomatik seçimde tanınan bir bölge yoksa “Konumum” etiketi görünür. Telefon taşındığında yeni konum için seçimi tekrarla. Saat dilimini değiştirmek için telefonun sistem ayarlarını kullan.
- Uygulama açıkken 15 dakikadan eski hava verisi yenilenmeye çalışılır. Başarısız denemeden sonra en az 3 dakika beklenir. 35 dakikadan eski veriler “Son veri” etiketiyle görünür. Üç saat sonra sıcaklık kaldırılır. İnternetsiz kullanımda yeni konum araması ve canlı hava güncellemesi yapılamaz.
- Sıcaklık tam dereceye yuvarlanır, hava kodu Türkçe metne ve piksel simgesine dönüştürülür. [Veri lisansı](https://creativecommons.org/licenses/by/4.0/) · [Open-Meteo kullanım koşulları](https://open-meteo.com/en/terms)
