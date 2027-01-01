# EEMHaber ⚡

**Elektrik-Elektronik Mühendisliği & Büyük Yarı İletken Firmaları Haber Akışı ve Bursa / Balıkesir İş İlanları** (Yerel Android — Kotlin + Jetpack Compose + Material 3)

## Özellikler (v1.2.0)

### 1. Canlı Haber Akışı (19 Kaynak) & Otomatik İngilizce → Türkçe Çeviri
- **Büyük Yarı İletken Firmaları & Çip Sektörü (9 kaynak):** NVIDIA, AMD, Intel, Arm, Semiconductor Engineering, SemiWiki, Chips and Cheese, Electronics Weekly ve TSMC/ASML/Qualcomm/Infineon/ST/TI/NXP/Micron derleme akışı.
- **Türkçe EEM Kaynakları (5 kaynak):** Elektrikport, Enerji Günlüğü, Google Haberler (EEM & Gömülü/PLC), DonanımHaber (mühendislik/yarı iletken filtreli).
- **Uluslararası Mühendislik & Güç Elektroniği (5 kaynak):** IEEE Spectrum, EE Times, Power Electronics News, CNX Software, Hackaday.
- **Otomatik EN → TR Çeviri (ML Kit + Çevrimiçi Yedek):**
  - İngilizce başlık, özet ve tam makale metni otomatik olarak Türkçeye çevrilip cihazda Room önbelleğine kaydedilir (`TR Çeviri` etiketiyle).
  - Haber detay ekranında tek dokunuşla **`Türkçe Çeviri`** / **`Orijinal (EN)`** geçişi bulunur.
  - Üst çubuktaki çeviri simgesinden veya Ayarlar'dan açılıp kapatılabilir.

### 2. Bursa & Balıkesir EEM İş İlanları
- **Şehir seçici:** `Tümü` | `Bursa` | `Balıkesir`.
- **Bursa ilçe & OSB filtreleri:** `Nilüfer`, `Osmangazi`, `Yıldırım`, `İnegöl`, `Gemlik`, `Mustafakemalpaşa`, `NOSAB`, `DOSAB`, `BOSB`, `Demirtaş OSB`, `Hasanağa OSB`, `Ulutek Teknopark`.
- **Balıkesir ilçe & OSB filtreleri:** `Altıeylül`, `Karesi`, `Bandırma`, `Edremit`, `Gönen`, `Susurluk`, `Burhaniye`, `Ayvalık`, `Balıkesir OSB`, `Bandırma OSB`, `Gönen OSB`, `BAÜN Teknokent`.
- **Canlı RSS + Hızlı Portal Aramaları:** Kariyer.net, LinkedIn, İŞKUR, Indeed ve Youthall seçili şehre göre açılır.
- **İlan ekleme / düzenleme / silme:** Uygulama içinden Bursa veya Balıkesir için yeni iş ilanı yayınlanabilir.

### 3. APK Yeniden Yüklemeden Otomatik Güncelleme (OTA + Self-Updater)
- **Uzaktan RSS & Bölge İlan Kataloğu (`remote/`):** Uygulama [remote/feeds.json](remote/feeds.json) ve [remote/bursa_jobs.json](remote/bursa_jobs.json) dosyalarını GitHub'dan otomatik çeker.
- **Arka Plan Senkronizasyonu (`WorkManager`):** Ayarlar'dan seçilen sıklığa göre (`Kapalı` / `1s` / `3s` / `6s` / `12s`) haberleri, çevirileri, kaynak listesini ve sürüm kontrolünü arka planda günceller.
- **Tek Tuşla APK Güncelleyici:** GitHub Releases'te daha yeni bir `v*` sürümü yayınlandığında uygulama üst bildirim kartıyla uyarır; yeni APK'yı uygulama içinden indirip kurulum ekranını açar.

## İndirme & Kurulum
1. [Releases](https://github.com/SemihTanis16/EEMHaber/releases/latest) sayfasından en güncel `EEMHaber-v*.apk` dosyasını indirin.
2. Android cihazınızda **Bilinmeyen kaynaklardan yükleme** iznini onaylayarak kurun (`Android 8.0+`, `minSdk 26`).

## Tek Dosyalık HTML İnternet Sitesi (`web/index.html`)
Kurulum veya sunucu gerektirmeden doğrudan tarayıcıda (PC ve telefon) açılabilen bağımsız HTML sürümüdür:
- `web/index.html` — 19 haber kaynağı, 16 yarı iletken firması filtresi, otomatik EN → TR çeviri, Bursa & Balıkesir iş ilanları, özel ilan ekleme/düzenleme, kaydedilenler ve açık/koyu tema içerir.
- `scripts/fetch_feeds.py` — Canlı RSS haber ve iş ilanı akışlarını toplayıp İngilizce haberleri Türkçeye çevirerek `remote/live_news.json` ve `remote/live_jobs.json` dosyalarını üretir (yalnızca Python 3 standart kütüphanesi).
- `.github/workflows/update-web-feeds.yml` — Canlı JSON akışlarını 3 saatte bir otomatik yeniler; HTML sayfasındaki **Canlı Yenile** düğmesi güncel veriyi doğrudan çeker.

## Yerel Derleme
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```

