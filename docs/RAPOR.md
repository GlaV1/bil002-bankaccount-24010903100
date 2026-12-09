# BIL 002 Dönem Projesi Test Raporu

**Öğrenci Adı:**
**Öğrenci No:** 24010903100
**Tarih:**
**Repo URL:** https://github.com/GlaV1/bil002-bankaccount-24010903100

---

## 1. Statik Test Sonuçları
(SonarQube / Checkstyle bulguları)

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | | | | | |

---

## 2. Kara Kutu Test Vakaları

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---------|-------|----------|-------------|-------|
| EP-01 | | | | ✔ / ✘ |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------|-------------|----------|-------------|-------|
| BVA-01 | | | | | | ✔ / ✘ |

### 2.3 Karar Tablosu

| Koşul / Eylem | K1 | K2 | K3 | K4 | ... |
|---------------|----|----|----|----|-----|
| **Koşul:** | | | | | |
| **Eylem:** | | | | | |
| Test ID | | | | | |
| Sonuç | | | | | |

### 2.4 Durum Geçiş Tablosu

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---------|------------------|------|----------------|-------------------|-------|
| ST-01 | | | | | ✔ / ✘ |

---

## 3. Beyaz Kutu Test Sonuçları
(JaCoCo ekran görüntüsü ve açıklama)

- Branch Coverage: %
- Statement Coverage: %

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|-------|-------------|-------------|--------------|
| | | | |

---

## 4. TDD Uygulaması
(Hangi özellik için, nasıl uygulandı)

- **Özellik:**
- **Kırmızı (Red):** Yazılan başarısız test ve hata çıktısı
- **Yeşil (Green):** Testi geçiren en küçük kod değişikliği
- **Yeniden düzenleme (Refactor):** Yapılan iyileştirme
- **İlgili commit'ler:**

---

## 5. BDD Senaryoları
(Feature dosyalarının listesi ve açıklamaları)

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| | | | |

---

## 6. Entegrasyon ve API Testleri
(Postman koleksiyonu özeti)

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | | | | | ✔ / ✘ |

---

## 7. Performans Testi Sonuçları
(JMeter raporu özeti, grafik)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|------------------------|----------|-----------------------|--------|
| | | | | | |

---

## 8. CI/CD Pipeline
(GitHub Actions ekran görüntüsü)

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| H-01 | Reddedilen para yatırma/çekme denemeleri için FAILED işlem kaydı oluşturulmuyor | API (keşif), EP | Düşük |
| H-02 | 0 TL para yatırma isteği reddedilmiyor; kabul edilip SUCCESS kaydı oluşturuluyor | BVA, API (keşif) | Orta |

> Her hata için: ilgili gereksinim kodu (örn. R-3.4), hatayı yakalayan test metodu ve
> beklenen / gerçekleşen davranışı belirtin.

<!-- TASLAK: Yakalayan test metotları JUnit testleri yazıldıkça doldurulacak. -->

### H-01 — Reddedilen denemelerde FAILED işlem kaydı oluşmuyor

| Alan | Değer |
|---|---|
| **Açıklama** | Var olan bir hesapta sayısal bir tutarla yapılan ve iş kuralı nedeniyle reddedilen para yatırma/çekme denemeleri işlem geçmişine FAILED kaydı olarak yazılmıyor. |
| **İhlal edilen gereksinim** | R-2.7, R-3.8, §6 (dipnot ¹) |
| **Yeniden üretme adımları** | 1) `POST /api/accounts` → STANDARD, initialBalance 1000. 2) `POST /deposit` amount 500 → 200, bakiye 1500. 3a) `POST /deposit` amount -5 → 400. 3b) `POST /withdraw` amount 99999 → 422 "Yetersiz bakiye". 3c) `POST /deposit` amount 20000 → 422 "Tek seferlik para yatırma limiti aşıldı". 4) `GET /transactions`. |
| **Beklenen** | 3a ve 3c için DEPOSIT/FAILED, 3b için WITHDRAWAL/FAILED kaydı; `balanceAfter` = 1500 (değişmemiş bakiye). |
| **Gerçekleşen** | İşlem geçmişinde hiçbir FAILED kaydı yok; yalnızca başarılı işlemler listeleniyor. Bakiye doğru şekilde 1500 kalıyor (G-4 sağlanıyor). |
| **Kapsam notu** | Negatif tutar, yetersiz bakiye ve yatırma limiti aşımı sınıflarında API'de gözlendi. Servis katmanında yalnızca negatif tutar için JUnit ile doğrulandı. Dondurulmuş/kapalı hesap sınıfı henüz denenmedi. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.deposit_reddedilenDeneme_failedKaydiOlusmali` (`@Tag("hata")`). Çıktı: `expected: <1> but was: <0>` — servis -5 TL'yi doğru reddediyor (`IllegalArgumentException`) ama işlem geçmişinde kayıt yok. |
| **Hangi teknikle bulundu** | API keşif testi (Postman), Denklik Sınıfı Bölümleme (geçersiz tutar / yetersiz bakiye / limit aşımı sınıfları) |
| **Etki seviyesi** | Düşük — bakiye etkilenmiyor; kayıt/tutarlılık eksikliği |

### H-02 — 0 TL para yatırma kabul ediliyor

| Alan | Değer |
|---|---|
| **Açıklama** | Tutarı tam 0 olan para yatırma isteği reddedilmiyor; 200 OK dönüyor ve SUCCESS durumunda bir DEPOSIT kaydı oluşturuluyor. |
| **İhlal edilen gereksinim** | R-2.2 ("amount <= 0 (0 dahil) reddedilir"), §7 (geçersiz girdi → 400), R-2.7 |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (initialBalance 1000), 500 TL yatır → bakiye 1500. 2) `POST /api/accounts/{no}/deposit` gövde `{"amount":0}`. 3) `GET /api/accounts/{no}/transactions`. |
| **Beklenen** | 400 Bad Request; bakiye 1500; DEPOSIT/FAILED kaydı. |
| **Gerçekleşen** | 200 OK; bakiye 1500; DEPOSIT / amount 0 / **SUCCESS** kaydı oluştu. Karşılaştırma: aynı hesapta -5 TL doğru şekilde 400 ile reddediliyor → hata tam sınır değerde. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri` (`@Tag("hata")`). Çıktı: `Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.` |
| **Hangi teknikle bulundu** | Sınır Değer Analizi (alt sınır 0), API keşif testi |
| **Etki seviyesi** | Orta — sınır değerde yanlış davranış ve yanlış HTTP kodu; bakiye değişmiyor |

### Doğru çalıştığı gözlenen davranışlar (keşif testi)

| Senaryo | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|
| Hesap açma (STANDARD, 1000) | 201, ACTIVE, 10 haneli no | 201, ACTIVE, `5857101460` | ✔ |
| 500 TL yatırma | 200, bakiye 1500 | 200, bakiye 1500 | ✔ |
| -5 TL yatırma | 400, bakiye değişmez | 400, bakiye 1500 | ✔ (FAILED kaydı hariç → H-01) |
| 99999 TL çekme (bakiye 1500) | 422 | 422 "Yetersiz bakiye" | ✔ (FAILED kaydı hariç → H-01) |
| 20000 TL yatırma (STANDARD) | 422 | 422 "limit aşıldı: 10000.0 TL" | ✔ (FAILED kaydı hariç → H-01) |

---

## 10. Sonuç ve Değerlendirme
