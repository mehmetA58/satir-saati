# Katkıda bulunma

## Yeni bir silüet

1. `src/Place.java` içinde sahneyi ve merkez koordinatlarını ekle. Yarıçap kilometredir. Birden çok bölge eşleşirse en yakın merkez kullanılır.
2. `src/Skyline.java` içinde 128 × 60 ızgaranın 40–59 satırlarına çiz. Hareketi kare sayısına bağla. Uygulama saniyede sekiz kare çizer.
3. `Test.java` içindeki konum ve çizim kontrollerini güncelle. `bash test.sh` çalıştır.
4. Önizlemeyi güncellemek için `tools/Preview.java` içindeki örnekleri ve galeri ölçülerini düzenle. JDK ve FFmpeg kuruluysa `bash tools/preview.sh` ile görselleri oluşturabilirsin.

## Türkçe alıntı

Kitap için `assets/books.txt` içine `kod|kitap|yazar`, alıntı için `assets/quotes.txt` içine `HH:mm|kod|kadran|metin` ekle. Vurgulanacak zaman ifadesini iki yıldız arasına al. Günün yarısı belliyse 24, belirsizse 12 kullan. Saati değiştirme. Kaynağı [Kaynaklar.md](Kaynaklar.md) dosyasına ekle ve paylaşım iznini kontrol et.

## Kontrol

`bash test.sh` ile çizelgeyi yenile, ardından `bash build.sh` çalıştır. Değişiklikle birlikte ilgili testleri gönder. APK, imza anahtarı, parola ve kişisel konum bilgilerini repoya ekleme.
