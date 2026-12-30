# EEMHaber ⚡

**Elektrik-Elektronik Mühendisliği & Büyük Yarı İletken Firmaları Haber Akışı ve Bursa İş İlanları** (Yerel Android — Kotlin + Jetpack Compose + Material 3)

## Özellikler

### 1. Canlı Haber Akışı (19 Kaynak)
- **Büyük Yarı İletken Firmaları & Çip Sektörü (9 kaynak):**
  - NVIDIA Newsroom, AMD Newsroom, Intel Newsroom, Arm Newsroom
  - Semiconductor Engineering, SemiWiki, Chips and Cheese, Electronics Weekly
  - TSMC, ASML, Qualcomm, Infineon, STMicroelectronics, Texas Instruments, NXP ve Micron derleme akışı
- **Türkçe EEM Kaynakları (5 kaynak):** Elektrikport, Enerji Günlüğü, Google Haberler (EEM & Gömülü/PLC), DonanımHaber (mühendislik/yarı iletken filtreli)
- **Uluslararası Mühendislik & Güç Elektroniği (5 kaynak):** IEEE Spectrum, EE Times, Power Electronics News, CNX Software, Hackaday
- **Alt dal ve firma filtreleri:** `Yarı İletken`, `Güç/Enerji`, `Gömülü/PCB`, `Otomasyon`, `Haberleşme/RF`, `Otomotiv/EV`, `YZ & Robotik` + hızlı çip üreticisi seçici (`NVIDIA`, `TSMC`, `AMD`, `Intel`, `Arm`, `ASML`, `Qualcomm`, `Infineon`, `ST`, `TI`, `NXP`, `Samsung`, `Micron` vb.)
- **Uygulama içi okuyucu:** Yazı boyutu (`A-` / `A+`), `WebView` site görünümü, Custom Tabs tarayıcı desteği, yer imi ve tek tuşla paylaşım.

### 2. Bursa EEM İş İlanları
- **Hızlı arama bağlantıları:** Kariyer.net, LinkedIn, İŞKUR, Indeed ve Youthall (Bursa EEM filtreli).
- **İlçe & OSB filtreleri:** `Nilüfer`, `Osmangazi`, `Yıldırım`, `İnegöl`, `Gemlik`, `Mustafakemalpaşa`, `NOSAB`, `DOSAB`, `BOSB`, `Demirtaş OSB`, `Hasanağa OSB`, `Ulutek Teknopark`.
- **Detaylı filtreler:** Deneyim (`Stajyer`, `Yeni Mezun`, `Deneyimli`, `Kıdemli`), çalışma şekli (`Tam Zamanlı`, `Hibrit`, `Uzaktan`, `Staj`) ve kaynak türü.
- **İlan ekleme / düzenleme / silme:** Uygulama içinden doğrudan Bursa iş ilanı yayınlanabilir.

### 3. APK Yeniden Yüklemeden Otomatik Güncelleme (OTA + Self-Updater)
- **Uzaktan RSS & Bursa İlan Kataloğu (`remote/`):** Uygulama, [remote/feeds.json](remote/feeds.json) ve [remote/bursa_jobs.json](remote/bursa_jobs.json) dosyalarını GitHub'dan otomatik çeker. Yeni bir haber kaynağı veya Bursa ilan rehberi eklendiğinde **APK'yı yeniden kurmanız gerekmez**.
- **Arka Plan Senkronizasyonu (`WorkManager`):** Ayarlar'dan seçilen sıklığa göre (`Kapalı` / `1s` / `3s` / `6s` / `12s`) haberleri, kaynak listesini ve sürüm kontrolünü arka planda otomatik günceller.
- **Tek Tuşla APK Güncelleyici:** GitHub Releases'te daha yeni bir `v*` sürümü yayınlandığında uygulama üst bildirim kartıyla uyarır; yeni APK'yı uygulama içinden indirip kurulum ekranını açar.

## İndirme & Kurulum
1. [Releases](https://github.com/SemihTanis16/EEMHaber/releases/latest) sayfasından en güncel `EEMHaber-v*.apk` dosyasını indirin.
2. Android cihazınızda **Bilinmeyen kaynaklardan yükleme** iznini onaylayarak kurun (`Android 8.0+`, `minSdk 26`).

## Yerel Derleme
```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleRelease
```
> İmzalı sürüm derlemek için proje kökünde `keystore.properties` oluşturabilirsiniz (`.gitignore` kapsamında dışarıda tutulur).

## OTA Kaynak Ekleme (Kod Değiştirmeden)
- Yeni RSS haber kaynağı eklemek için `remote/feeds.json` dosyasını GitHub üzerinde düzenleyin.
- Yeni Bursa rehber ilanı eklemek için `remote/bursa_jobs.json` dosyasını güncelleyin.
- Uygulama kodu değiştiğinde `v1.x.y` etiketi (tag) gönderin; GitHub Actions otomatik test edip APK'yı Releases altında yayınlar.
