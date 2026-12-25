# Play Store Yayın Rehberi

Adımları sırayla yap; her adım bir öncekine dayanıyor. Play Console menü adları
sende biraz farklı görünebilir, o yüzden İngilizcelerini de yazdım.

Metinler: [`store-assets/MAGAZA_METINLERI.md`](store-assets/MAGAZA_METINLERI.md) ·
Görseller: [`store-assets/README.md`](store-assets/README.md)

## 1. Yüklenecek dosyayı (AAB) oluştur

Proje klasöründe `eggtimer-release.jks` ve `keystore.properties` dosyaların hazır
olmalı (yoksa `keystore.properties.example` dosyasının başındaki adımlar).

```bash
git checkout master
git pull
./gradlew bundleRelease
```

Çıktı: `app/build/outputs/bundle/release/app-release.aab`

- Derlerken Android Studio'da başka bir derleme çalışmasın, bilgisayarı zorluyor.
- `eggtimer-release.jks` dosyasının ve şifresinin bir kopyasını bilgisayar dışında da
  sakla. Kaybolursa Play Console'dan yeni yükleme anahtarı istemen gerekir ve
  güncellemen gecikir. Bu dosyaları kimseyle paylaşma, git'e ekleme.

## 2. Hesabı hazırla

- [ ] Kimlik doğrulaması tamam
- [ ] Android telefon doğrulaması: Play Console mobil uygulamasından, Android 10 ya da
      üstü gerçek bir telefonla
- [ ] İletişim e-postası: mağaza sayfasında **herkese görünür**
- [ ] AB tacir beyanı (trader status): *Account details > About you*. Son tarih
      1 Şubat 2027. Reklamsız, ücretsiz bir hobi uygulaması "tacir değil" seçeneğine
      uyar; tacir seçilirse telefon ve adres de herkese görünür.

## 3. Uygulamayı oluştur (Create app)

| Alan | Değer |
|---|---|
| Uygulama adı | `Egg Timer: Soft & Hard Boiled` |
| Varsayılan dil | English (United States); Türkçe 5. adımda ekleniyor |
| Tür | Uygulama (oyun değil) |
| Ücret | Ücretsiz (sonradan ücretliye çevrilemez) |

Varsayılan dilin İngilizce olması, Türkçe bilmeyen kullanıcıların da sayfayı
anlaması için. Türkiye'dekiler Türkçe sayfayı görür.

## 4. Uygulama içeriği formları (App content)

| Form | Cevap |
|---|---|
| Gizlilik politikası | `https://t-t-chopper.github.io/Egg_Timer/privacy-policy.html` |
| Uygulama erişimi | Her şey özel erişim olmadan kullanılabiliyor |
| Reklamlar | Hayır |
| İçerik derecelendirmesi | Oyun değil, yardımcı uygulama; soruların hepsine Hayır |
| Hedef kitle | 13-15, 16-17 ve 18+ |
| Veri güvenliği | Veri toplanmıyor, paylaşılmıyor |
| Reklam kimliği | Hayır |
| Devlet / finans / sağlık / haber | Hiçbiri |
| Tam zamanlı alarm (exact alarm) | Evet, temel işlev zamanlayıcı (gerekçe aşağıda) |

**Tam zamanlı alarm gerekçesi:**

> The core function of the app is a cooking timer. The user starts a countdown for
> boiling an egg and must be alerted at the exact time it ends; an alarm that is a few
> minutes late means an overcooked egg. The permission is used only for the timer the
> user starts.

**Hedef kitle hakkında:** İnceleme "sevimli çizimler çocuklara hitap ediyor" derse
9-12 yaş grubunu da eklemek yeter; uygulamada reklam ve veri toplama yok.

## 5. Mağaza sayfası (Store listing)

- [ ] İngilizce metinler ve `store-assets/en/` görselleri
- [ ] Türkçe çeviri ekle: Türkçe metinler ve `store-assets/tr/` görselleri
- [ ] Simge: `store-assets/ic_playstore_512.png` (iki dilde de aynı)
- [ ] Kategori: Yiyecek ve İçecek (Food & Drink)
- [ ] Yapay zekâ beyanı: simge ve tanıtım görseli yapay zekâ yardımıyla çizildi. Yükleme
      ekranındaki kutuyu bu görseller için işaretle.

## 6. Önce kendi telefonunda dene (Internal testing)

AAB'yi ilk olarak **dahili teste** yükle ve test kullanıcısı olarak kendini ekle.

> Play'den kurmadan önce telefonundaki Android Studio sürümünü kaldır. İkisi farklı
> anahtarla imzalı olduğu için üst üste kurulmaz.

- [ ] Uygulama açılıyor, dil doğru
- [ ] 3-4 dakikalık bir süre başlat, uygulamayı son kullanılanlardan at, telefonu kilitle:
      alarm zamanında çalıyor
- [ ] Bildirimdeki "Sustur" sesi kesiyor, uygulamaya dönünce yeniden çalmıyor
- [ ] Ayarlardaki gizlilik politikası bağlantısı açılıyor

## 7. Kapalı test (Closed testing)

Yeni kişisel hesaplarda zorunlu: **en az 12 kişi, 14 gün kesintisiz** testte kalmalı.

- [ ] 15-20 kişinin Gmail adresiyle bir e-posta listesi oluştur (biri çıkarsa sayaç
      bozulmasın)
- [ ] Testin ülkelerine Türkiye'yi ekle, yoksa kimse indiremez
- [ ] AAB'yi yükle, incelemeye gönder
- [ ] Yayınlanınca katılım bağlantısını paylaş: herkes önce "testçi ol" demeli, sonra
      Play'den kurmalı
- [ ] Testçilerden kısa geri bildirim iste ve not al; üretim başvurusunda soruluyor
- [ ] Bu sürede en az bir güncelleme yayınla (geri bildirimle ilgilendiğini gösterir)

## 8. Üretime geçiş

14 gün dolunca Play Console'da **Apply for production** düğmesi açılır. Test, uygulama
ve hazırlık hakkındaki soruları cevapla. İnceleme genellikle 7 gün içinde biter; onay
gelince aynı AAB'yi üretime al.

## Her güncellemede

`app/build.gradle.kts` içinde `versionCode` her seferinde 1 artmalı, `versionName`
kullanıcıya görünen sürümdür. Aynı `versionCode` ikinci kez yüklenemez.

## Nisan 2027'den sonra

Yeni sürümler için en az 3 katlanabilir ekran görüntüsü zorunlu oluyor. Hazır:
`store-assets/tr/katlanabilir/` ve `store-assets/en/katlanabilir/`.

## Kaynaklar

- [Tam zamanlı alarm izni](https://support.google.com/googleplay/android-developer/answer/16558241)
- [Görsel ölçüleri](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)
- [Hedef kitle](https://support.google.com/googleplay/android-developer/answer/9867159?hl=en)
- [Kapalı test kuralı](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- [Telefon doğrulaması](https://support.google.com/googleplay/android-developer/answer/14316361?hl=en)
- [Tacir beyanı](https://support.google.com/googleplay/android-developer/answer/17594752?hl=en)
- [Yapay zekâ beyanı](https://support.google.com/googleplay/android-developer/answer/17262077?hl=en)
- [Yükleme anahtarını yenilemek](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)
- [Katlanabilir ekran kuralı](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards)
