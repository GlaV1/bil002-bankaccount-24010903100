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

> Tüm testler `src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java`
> dosyasındadır ve yalnızca Gereksinimler belgesine bakılarak yazılmıştır. Toplam 97 test
> çalıştırması vardır (3 parametreli test); bunların 21'i `@Tag("hata")` ile işaretli olup 11 farklı
> hatayı yakalar. **Sonuç sütunu:** ✔ = uygulama gereksinime uygun davrandı, ✘ = sapma bulundu
> (hata numarası parantez içinde). Test ID'leri "Test Metodu" sütunundaki metot adlarıyla eşleşir.

### 2.1 Denklik Sınıfı Tablosu

| Test ID | Giriş (denklik sınıfı) | Beklenen | Gerçekleşen | Sonuç | Test Metodu |
|---|---|---|---|---|---|
| EP-01 | Yatırma, geçerli tutar (500) | Bakiye 100 → 600 (R-2.5) | 600 | ✔ | `deposit_gecerliMiktar_basarili` |
| EP-02 | Yatırma, geçersiz tutar: sıfır | Reddedilir (R-2.2) | Kabul edildi | ✘ (H-02) | `deposit_sifirMiktar_reddedilmeli` |
| EP-03 | Yatırma, geçersiz tutar: negatif (-5) | `IllegalArgumentException`, bakiye korunur (R-2.2, G-4) | Beklendiği gibi | ✔ | `deposit_negatifMiktar_reddedilmeli` |
| EP-04 | Yatırma, hesap FROZEN | Reddedilir (409), bakiye korunur (R-2.3) | Beklendiği gibi | ✔ | `deposit_dondurulmusHesap_reddedilmeli` |
| EP-05 | Yatırma, hesap CLOSED | Reddedilir (409) (R-2.3) | Beklendiği gibi | ✔ | `deposit_kapaliHesap_reddedilmeli` |
| EP-06 | Yatırma, olmayan hesap | `AccountNotFoundException` (R-2.1) | Beklendiği gibi | ✔ | `deposit_olmayanHesap_bulunamadi` |
| EP-07 | Yatırma reddi (negatif tutar), işlem kaydı | 1 adet FAILED kaydı (R-2.7) | 0 kayıt | ✘ (H-01) | `deposit_reddedilenDeneme_failedKaydiOlusmali` |
| EP-08 | Yatırma reddi (limit aşımı), işlem kaydı | 1 adet FAILED kaydı (R-2.7) | 0 kayıt | ✘ (H-01) | `deposit_limitAsimi_failedKaydiOlusmali` |
| EP-09 | Yatırma reddi (FROZEN hesap), işlem kaydı | 1 adet FAILED kaydı (R-2.7) | 0 kayıt | ✘ (H-01) | `deposit_dondurulmusHesap_failedKaydiOlusmali` |
| EP-10 | Başarılı yatırma, işlem kaydı | DEPOSIT / SUCCESS / balanceAfter = 600 (R-2.6) | Beklendiği gibi | ✔ | `deposit_basarili_islemKaydiOlusur` |
| EP-11 | Çekme, geçerli tutar (200) | Bakiye 1000 → 800 (R-3.6) | 800 | ✔ | `withdraw_gecerliMiktar_basarili` |
| EP-12 | Çekme, negatif tutar | Reddedilir, bakiye korunur (R-3.2) | Beklendiği gibi | ✔ | `withdraw_negatifMiktar_reddedilmeli` |
| EP-13 | Çekme, hesap FROZEN | Reddedilir (409) (R-3.3) | Reddedilmedi | ✘ (H-03) | `withdraw_dondurulmusHesap_reddedilmeli` |
| EP-14 | Çekme, hesap CLOSED | Reddedilir (R-3.3) | Beklendiği gibi | ✔ | `withdraw_kapaliHesap_reddedilmeli` |
| EP-15 | Çekme, olmayan hesap | `AccountNotFoundException` (R-3.1) | Beklendiği gibi | ✔ | `withdraw_olmayanHesap_bulunamadi` |
| EP-16 | Çekme reddi (yetersiz bakiye), işlem kaydı | 1 adet FAILED kaydı (R-3.8) | 0 kayıt | ✘ (H-01) | `withdraw_yetersizBakiye_failedKaydiOlusmali` |
| EP-17 | Başarılı çekme, işlem kaydı | WITHDRAWAL / SUCCESS / balanceAfter = 800 (R-3.7) | Beklendiği gibi | ✔ | `withdraw_basarili_islemKaydiOlusur` |
| EP-18 | Hesap açma, geçersiz ad (null, boş, boşluk) | `IllegalArgumentException` (R-1.1) | Beklendiği gibi (4 değer) | ✔ | `createAccount_gecersizAd_reddedilmeli` |
| EP-19 | Hesap açma, geçersiz tür (null, boş, standard, Premium, GOLD, "STANDARD ") | `IllegalArgumentException` (R-1.2) | Beklendiği gibi (6 değer) | ✔ | `createAccount_gecersizTur_reddedilmeli` |
| EP-20 | Hesap açma, bakiye verilmedi (null) | Bakiye 0.0 (R-1.3) | 0.0 | ✔ | `createAccount_bakiyeVerilmezse_sifirOlur` |
| EP-21 | Hesap açma, negatif başlangıç bakiyesi (-100) | Reddedilir (R-1.4) | Kabul edildi | ✘ (H-09) | `createAccount_negatifBaslangicBakiyesi_buyukDeger_reddedilmeli` |
| EP-22 | Hesap açma, geçerli bilgiler | ACTIVE, 10 haneli numara, ilk hane ≠ 0 (R-1.6, §2.1) | Beklendiği gibi | ✔ | `createAccount_gecerliBilgiler_aktifVeNumaraliHesapUretir` |
| EP-23 | 30 hesap açma, numara benzersizliği | Hepsi farklı (R-1.5) | Beklendiği gibi | ✔ | `createAccount_otuzHesap_numaralarBenzersiz` |
| EP-24 | Hesap açılışında işlem kaydı | Kayıt oluşmaz (R-1.7) | Beklendiği gibi | ✔ | `createAccount_acilistaIslemKaydiOlmaz` |
| EP-25 | Hesap sorgulama, olmayan hesap | `AccountNotFoundException` (R-10.2) | Beklendiği gibi | ✔ | `getAccount_olmayanHesap_bulunamadi` |
| EP-26 | Faiz, hesap FROZEN | Reddedilir (R-8.1) | Beklendiği gibi | ✔ | `interest_dondurulmusHesap_reddedilmeli` |
| EP-27 | Faiz, hesap CLOSED | Reddedilir (R-8.1) | Beklendiği gibi | ✔ | `interest_kapaliHesap_reddedilmeli` |
| EP-28 | Faiz, olmayan hesap | `AccountNotFoundException` | Beklendiği gibi | ✔ | `interest_olmayanHesap_bulunamadi` |
| EP-29 | İşlem geçmişi sıralaması | En yeni işlem ilk sırada (R-9.3) | Beklendiği gibi | ✔ | `history_enYeniIslemIlkSirada` |
| EP-30 | İşlem geçmişi, olmayan hesap | `AccountNotFoundException` (R-9.1) | Beklendiği gibi | ✔ | `history_olmayanHesap_bulunamadi` |
| EP-31 | İşlem geçmişi, FROZEN ve CLOSED hesap | Sorgulanabilir, boş liste (R-9.4) | Beklendiği gibi | ✔ | `history_dondurulmusHesapSorgulanabilir`, `history_kapaliHesapSorgulanabilir` |

### 2.2 Sınır Değer Analizi Tablosu

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç | Test Metodu |
|---|---|---|---|---|---|---|---|
| BVA-01 | Yatırma tutarı | Alt: 0 | 0,00 | Reddedilir (R-2.2) | Kabul edildi | ✘ (H-02) | `deposit_sifirTL_sinirDegeri` |
| BVA-02 | Yatırma tutarı | Alt: 0 (üstü) | 0,01 | Kabul | Kabul | ✔ | `deposit_birKurus_minimumGecerli` |
| BVA-03 | Yatırma tutarı (STANDARD) | Üst: 10.000 (altı) | 9.999,99 | Kabul | Kabul | ✔ | `deposit_standartMaksimumunAlti_9999_99TL` |
| BVA-04 | Yatırma tutarı (STANDARD) | Üst: 10.000 | 10.000,00 | Kabul (kapsayıcı) | Kabul | ✔ | `deposit_standartMaksimum_10000TL` |
| BVA-05 | Yatırma tutarı (STANDARD) | Üst: 10.000 (üstü) | 10.000,01 | `LimitExceededException` (422) | Reddedildi | ✔ | `deposit_standartMaksimumuAsan_10001TL` |
| BVA-06 | Yatırma tutarı (PREMIUM) | Üst: 50.000 (altı) | 49.999,99 | Kabul | Kabul | ✔ | `deposit_premiumMaksimumunAlti_49999_99TL` |
| BVA-07 | Yatırma tutarı (PREMIUM) | Üst: 50.000 | 50.000,00 | Kabul | Kabul | ✔ | `deposit_premiumMaksimum_50000TL` |
| BVA-08 | Yatırma tutarı (PREMIUM) | Üst: 50.000 (üstü) | 50.000,01 | `LimitExceededException` | Reddedildi | ✔ | `deposit_premiumMaksimumuAsan_50000_01TL` |
| BVA-09 | Yatırma limiti, tür etkisi | STANDARD limitinin üstü | PREMIUM'a 10.000,01 | Kabul (limit 50.000) | Kabul | ✔ | `deposit_premium_standartLimitiniAsabilir` |
| BVA-10 | Çekme tutarı | Alt: 0 | 0,00 | Reddedilir (R-3.2) | Reddedildi | ✔ | `withdraw_sifirTL_reddedilmeli` |
| BVA-11 | Çekme tutarı | Alt: 0 (üstü) | 0,01 | Kabul | Kabul | ✔ | `withdraw_birKurus_minimumGecerli` |
| BVA-12 | Çekme tutarı (bakiye 1000) | Üst: bakiye (altı) | 999,99 | Kabul, kalan 0,01 | Kabul | ✔ | `withdraw_bakiyeninBirKurusAlti_cekilebilmeli` |
| BVA-13 | Çekme tutarı (bakiye 1000) | Üst: bakiye | 1.000,00 | Kabul, kalan 0 (R-3.4) | `InsufficientBalanceException` | ✘ (H-11) | `withdraw_tamBakiye_cekilebilmeli` |
| BVA-14 | Çekme tutarı (bakiye 1000) | Üst: bakiye (üstü) | 1.000,01 | `InsufficientBalanceException` (422) | Reddedildi | ✔ | `withdraw_bakiyedenFazla_reddedilmeli` |
| BVA-15 | Günlük çekim (STANDARD) | 5.000 (altı) | 4.999,99 | Kabul | Kabul | ✔ | `gunlukLimit_standart_4999_99_cekilebilmeli` |
| BVA-16 | Günlük çekim (STANDARD) | 5.000 | 5.000,00 | Kabul (kapsayıcı) | Kabul | ✔ | `gunlukLimit_standart_tam5000_cekilebilmeli` |
| BVA-17 | Günlük çekim (STANDARD) | 5.000 (üstü) | 5.000,01 | `LimitExceededException` | Reddedildi | ✔ | `gunlukLimit_standart_5000_01_reddedilmeli` |
| BVA-18 | Günlük çekim toplamı (STANDARD) | 5.000 | 3.000 + 2.000 | İkincisi kabul | Kabul | ✔ | `gunlukLimit_standart_ikiCekimToplami5000_kabulEdilmeli` |
| BVA-19 | Günlük çekim toplamı (STANDARD) | 5.000 (üstü) | 3.000 + 2.000,01 | İkincisi reddedilir | Reddedildi | ✔ | `gunlukLimit_standart_ikinciCekimLimitiAsarsa_reddedilmeli` |
| BVA-20 | Günlük çekim (PREMIUM) | 20.000 | 20.000,00 | Kabul (kapsayıcı) | `LimitExceededException` | ✘ (H-10) | `gunlukLimit_premium_tam20000_cekilebilmeli` |
| BVA-21 | Günlük çekim (PREMIUM) | 20.000 (üstü) | 20.000,01 | `LimitExceededException` | Reddedildi | ✔ | `gunlukLimit_premium_20000_01_reddedilmeli` |
| BVA-22 | Başlangıç bakiyesi | Alt: 0 (altı) | -0,01 | Reddedilir (R-1.4) | Kabul edildi | ✘ (H-09) | `createAccount_negatifBaslangicBakiyesi_reddedilmeli` |
| BVA-23 | Başlangıç bakiyesi | Alt: 0 | 0,00 | Kabul | Kabul | ✔ | `createAccount_sifirBaslangicBakiyesi_kabulEdilmeli` |
| BVA-24 | Transfer tutarı (bakiye 500) | Üst: bakiye | 500,00 | Kabul (R-4.5) | Kabul | ✔ | `transfer_tamBakiye_aktarilabilmeli` |
| BVA-25 | Transfer tutarı (bakiye 500) | Üst: bakiye (üstü) | 500,01 | `InsufficientBalanceException` | Reddedildi | ✔ | `transfer_bakiyedenFazla_reddedilmeli` |
| BVA-26 | Transfer tutarı | Alt: 0 | 0,00 | Reddedilir (R-4.1) | Reddedildi | ✔ | `transfer_sifirTutar_reddedilmeli` |

> Not: Üst limit kontrollerinde sınırın bir kuruş altı, sınır ve bir kuruş üstü üçlüsü uygulanmıştır
> (G-1: en küçük birim 0,01 TL). PREMIUM günlük çekim limitinde 19.999,99 değeri ayrıca denenmemiştir.

### 2.3 Karar Tabloları

**Transfer kuralları** (kaynak durumu × hedef durumu × aynı hesap × bakiye × tutar):

| Kural | Kaynak | Hedef | Aynı hesap | Bakiye yeterli | Tutar > 0 | Beklenen | Gerçekleşen | Sonuç | Test Metodu |
|---|---|---|---|---|---|---|---|---|---|
| K1 | ACTIVE | ACTIVE | Hayır | Evet | Evet | Başarılı, bakiyeler güncellenir | Beklendiği gibi | ✔ | `transfer_ikisiDeAktif_basarili` |
| K1b | ACTIVE | ACTIVE | Hayır | Evet | Evet | Her iki hesapta TRANSFER/SUCCESS kaydı (R-4.7) | Beklendiği gibi | ✔ | `transfer_basarili_ikiHesaptaDaIslemKaydiOlusur` |
| K2 | FROZEN | ACTIVE | Hayır | Evet | Evet | Reddedilir (409) | Beklendiği gibi | ✔ | `transfer_kaynakDondurulmus_reddedilmeli` |
| K3 | CLOSED | ACTIVE | Hayır | Hayır (0) | Evet | Reddedilir | Beklendiği gibi | ✔ | `transfer_kaynakKapali_reddedilmeli` |
| K4 | ACTIVE | FROZEN | Hayır | Evet | Evet | Reddedilir (409) | Reddedilmedi | ✘ (H-04) | `transfer_hedefDondurulmus_reddedilmeli` |
| K5 | ACTIVE | CLOSED | Hayır | Evet | Evet | Reddedilir (409) | Reddedilmedi | ✘ (H-04) | `transfer_hedefKapali_reddedilmeli` |
| K6 | ACTIVE | Aynı hesap | Evet | Evet | Evet | Reddedilir (400) | Reddedilmedi | ✘ (H-05) | `transfer_ayniHesap_reddedilmeli` |
| K6b | ACTIVE | Aynı hesap | Evet | Evet | Evet | Bakiye değişmez | Bakiye 1000 kaldı | ✔ | `transfer_ayniHesap_bakiyeKorunmali` |
| K7 | ACTIVE | ACTIVE | Hayır | Hayır | Evet | Reddedilir (422), bakiyeler korunur | Beklendiği gibi | ✔ | `transfer_bakiyedenFazla_reddedilmeli` |
| K8 | ACTIVE | ACTIVE | Hayır | Evet | Hayır (0) | Reddedilir (400) | Beklendiği gibi | ✔ | `transfer_sifirTutar_reddedilmeli` |
| K9 | ACTIVE | ACTIVE | Hayır | Evet | Hayır (-5) | Reddedilir (400) | Beklendiği gibi | ✔ | `transfer_negatifTutar_reddedilmeli` |
| K10 | Yok | ACTIVE | Hayır | – | Evet | `AccountNotFoundException` (404) | Beklendiği gibi | ✔ | `transfer_kaynakYok_bulunamadi` |
| K11 | ACTIVE | Yok | Hayır | Evet | Evet | 404, kaynak bakiyesi korunur (G-5) | Beklendiği gibi | ✔ | `transfer_hedefYok_bulunamadi` |

**Limit kuralları** (hesap türü × tutar):

| Hesap türü | İşlem | Tutar | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|
| STANDARD | Yatırma | 10.000,00 | Kabul | Kabul | ✔ |
| STANDARD | Yatırma | 10.000,01 | Reddedilir (422) | Reddedildi | ✔ |
| PREMIUM | Yatırma | 10.000,01 | Kabul | Kabul | ✔ |
| PREMIUM | Yatırma | 50.000,00 | Kabul | Kabul | ✔ |
| PREMIUM | Yatırma | 50.000,01 | Reddedilir (422) | Reddedildi | ✔ |
| STANDARD | Günlük çekim | 5.000,00 | Kabul | Kabul | ✔ |
| STANDARD | Günlük çekim | 5.000,01 | Reddedilir (422) | Reddedildi | ✔ |
| PREMIUM | Günlük çekim | 20.000,00 | Kabul | Reddedildi | ✘ (H-10) |
| PREMIUM | Günlük çekim | 20.000,01 | Reddedilir (422) | Reddedildi | ✔ |
| STANDARD | Çekim (transfer sonrası) | 4.000 transfer + 5.000 çekim | Kabul (R-4.8) | Kabul | ✔ (`gunlukLimit_transferLimiteDahilDegil`) |
| STANDARD | Çekim (başarısız deneme sonrası) | 5.000,01 reddi + 5.000 çekim | Kabul (Bölüm 3) | Kabul | ✔ (`gunlukLimit_basarisizDenemeLimiteDahilDegil`) |

### 2.4 Durum Geçiş Tablosu (Gereksinimler §4.2, 11 satırın tamamı)

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç | Test Metodu |
|---|---|---|---|---|---|---|
| ST-01 | ACTIVE | freeze | FROZEN, bakiye korunur | FROZEN | ✔ | `hesap_aktiftenDonduruldu` |
| ST-02 | ACTIVE | unfreeze | Reddedilir, ACTIVE kalır | Reddedildi | ✔ | `hesap_aktifHesapDondurmaKaldirma_reddedilmeli` |
| ST-03 | ACTIVE | close (bakiye = 0) | CLOSED | CLOSED | ✔ | `hesap_aktiftenKapali` |
| ST-04 | ACTIVE | close (bakiye ≠ 0) | Reddedilir, ACTIVE kalır | Kapatma reddedilmedi | ✘ (H-07) | `hesap_aktifHesapBakiyeliKapatma_reddedilmeli` |
| ST-05 | FROZEN | freeze | Reddedilir, FROZEN kalır | Reddedilmedi | ✘ (H-06) | `hesap_dondurulmusHesapTekrarDondurma_reddedilmeli` |
| ST-06 | FROZEN | unfreeze | ACTIVE, bakiye korunur | ACTIVE | ✔ | `hesap_donduruldutanAktife` |
| ST-07 | FROZEN | close (bakiye = 0) | CLOSED | CLOSED | ✔ | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` |
| ST-08 | FROZEN | close (bakiye ≠ 0) | Reddedilir, FROZEN kalır | Kapatma reddedilmedi | ✘ (H-07) | `hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli` |
| ST-09 | CLOSED | freeze | Reddedilir, CLOSED kalır | Reddedildi | ✔ | `hesap_kapaliHesapDondurma_reddedilmeli` |
| ST-10 | CLOSED | unfreeze | Reddedilir, CLOSED kalır | Reddedildi | ✔ | `hesap_kapaliHesapYenidenAcilamaz` |
| ST-11 | CLOSED | close | Reddedilir, CLOSED kalır | Reddedildi | ✔ | `hesap_kapaliHesapTekrarKapatma_reddedilmeli` |
| ST-12 | (olmayan hesap) | freeze | `AccountNotFoundException` (404) | Beklendiği gibi | ✔ | `hesap_olmayanHesapDondurma_bulunamadi` |

### 2.5 Faiz Hesaplama (Gereksinimler §5.8 örnek tablosu)

| Test ID | Hesap türü | Bakiye | Beklenen yeni bakiye | Gerçekleşen | Sonuç | Test Metodu |
|---|---|---|---|---|---|---|
| FZ-01 | STANDARD | 1.000,00 | 1.002,50 | 1.002,00 | ✘ (H-08) | `interest_kurusluFaiz_dogruHesaplanmali` |
| FZ-02 | PREMIUM | 1.000,00 | 1.004,17 | 1.004,00 | ✘ (H-08) | `interest_kurusluFaiz_dogruHesaplanmali` |
| FZ-03 | STANDARD | 12.000,00 | 12.030,00 | 12.030,00 | ✔ | `interest_tamLiraliFaiz_dogruHesaplanmali` |
| FZ-04 | PREMIUM | 2.500,50 | 2.510,92 | 2.510,50 | ✘ (H-08) | `interest_kurusluFaiz_dogruHesaplanmali` |
| FZ-05 | STANDARD | 0,00 | 0,00 | 0,00 | ✔ | `interest_tamLiraliFaiz_dogruHesaplanmali` |
| FZ-06 | STANDARD | 1.000,00 | INTEREST/SUCCESS kaydı, tutar 2,50 (R-8.5) | Kayıt var, tutar 2,00 | ✘ (H-08) | `interest_basarili_interestKaydiOlusur` |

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
| H-01 | Reddedilen işlemler için FAILED işlem kaydı oluşturulmuyor | API (keşif), EP | Düşük |
| H-02 | 0 TL para yatırma kabul ediliyor | BVA, API (keşif) | Orta |
| H-03 | Dondurulmuş (FROZEN) hesaptan para çekme reddedilmiyor | EP, durum tablosu | Yüksek |
| H-04 | Transfer, hedef hesabın durumunu kontrol etmiyor (FROZEN ve CLOSED hedefe transfer yapılabiliyor) | Karar tablosu | Yüksek |
| H-05 | Aynı hesaba transfer reddedilmiyor | Karar tablosu | Yüksek |
| H-06 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | Durum geçişi | Yüksek |
| H-07 | Bakiyesi olan hesap kapatılabiliyor (ACTIVE ve FROZEN) | Durum geçişi | Kritik |
| H-08 | Aylık faiz kuruşa değil tam liraya yuvarlanıyor | Gereksinim örnek tablosu | Kritik |
| H-09 | Negatif başlangıç bakiyesi ile hesap açılabiliyor | BVA, EP | Yüksek |
| H-10 | PREMIUM hesaptan günlük limitin tamamı (20.000 TL) çekilemiyor | BVA | Orta |
| H-11 | Hesaptaki tam bakiye çekilemiyor | BVA | Orta |

> **Doğrulama durumu:** H-01 ve H-02 hem Postman (API) hem JUnit (servis katmanı) ile doğrulandı.
> H-03 – H-11 şu an servis katmanında JUnit ile doğrulanmıştır; API ve canlı servis (Bölüm 5.9)
> doğrulaması yapıldıkça bu bölüme eklenecektir. Her hatanın yakalayan testi `@Tag("hata")` ile
> işaretlidir.

### H-01 — Reddedilen işlemlerde FAILED işlem kaydı oluşmuyor

| Alan | Değer |
|---|---|
| **Açıklama** | Var olan bir hesapta sayısal bir tutarla yapılan ve iş kuralı nedeniyle reddedilen yatırma/çekme denemeleri işlem geçmişine FAILED kaydı olarak yazılmıyor. |
| **İhlal edilen gereksinim** | R-2.7, R-3.8, §6 (dipnot ¹) |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) Reddedilecek bir işlem yap: `deposit` -5 TL (400), `deposit` 20.000 TL (422), `withdraw` 99.999 TL (422), ya da FROZEN hesaba `deposit` (409). 3) İşlem geçmişini sorgula (`GET /api/accounts/{no}/transactions`). |
| **Beklenen** | Her ret için DEPOSIT veya WITHDRAWAL tipinde FAILED kaydı; `balanceAfter` değişmemiş bakiye. |
| **Gerçekleşen** | Hiçbir ret sebebinde FAILED kaydı oluşmuyor; geçmiş boş kalıyor. Bakiye doğru şekilde korunuyor (G-4 sağlanıyor). Postman'de -5 TL, 99.999 TL çekme ve 20.000 TL yatırma ile de gözlendi. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.deposit_reddedilenDeneme_failedKaydiOlusmali`, `deposit_limitAsimi_failedKaydiOlusmali`, `deposit_dondurulmusHesap_failedKaydiOlusmali`, `withdraw_yetersizBakiye_failedKaydiOlusmali` |
| **Hangi teknikle bulundu** | API keşif testi (Postman), Denklik Sınıfı Bölümleme (geçersiz tutar, limit aşımı, hesap durumu, yetersiz bakiye sınıfları) |
| **Etki seviyesi** | Düşük: bakiye etkilenmiyor; kayıt/tutarlılık eksikliği |

### H-02 — 0 TL para yatırma kabul ediliyor

| Alan | Değer |
|---|---|
| **Açıklama** | Tutarı tam 0 olan para yatırma isteği reddedilmiyor; 200 OK dönüyor ve SUCCESS durumunda bir DEPOSIT kaydı oluşturuluyor. |
| **İhlal edilen gereksinim** | R-2.2 ("amount <= 0 (0 dahil) reddedilir"), §7 (geçersiz girdi → 400) |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç. 2) `POST /api/accounts/{no}/deposit` gövde `{"amount":0}`. 3) İşlem geçmişini sorgula. |
| **Beklenen** | 400 Bad Request; bakiye değişmez. |
| **Gerçekleşen** | 200 OK; DEPOSIT / amount 0 / SUCCESS kaydı oluştu. Aynı hesapta -5 TL doğru şekilde 400 ile reddediliyor; hata tam sınır değerde. Çekmede ise 0 TL doğru reddediliyor (`withdraw_sifirTL_reddedilmeli` geçti). |
| **Yakalayan test** | `AccountServiceBlackBoxTest.deposit_sifirTL_sinirDegeri`, `deposit_sifirMiktar_reddedilmeli` |
| **Hangi teknikle bulundu** | Sınır Değer Analizi (alt sınır 0), API keşif testi |
| **Etki seviyesi** | Orta: sınır değerde yanlış davranış ve yanlış HTTP kodu; bakiye değişmiyor |

### H-03 — Dondurulmuş hesaptan para çekilebiliyor

| Alan | Değer |
|---|---|
| **Açıklama** | FROZEN durumdaki bir hesaptan para çekme isteği reddedilmiyor. Aynı hesaba yatırma ise doğru şekilde reddediliyor. |
| **İhlal edilen gereksinim** | R-3.3, §4.3 (FROZEN hesapta çekme ✘), §7 (409) |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) `POST /freeze`. 3) `POST /withdraw` gövde `{"amount":100}`. |
| **Beklenen** | 409 Conflict (`InvalidAccountStateException`); bakiye 1000 kalır. |
| **Gerçekleşen** | İstisna fırlatılmadı, çekim reddedilmedi. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.withdraw_dondurulmusHesap_reddedilmeli` |
| **Hangi teknikle bulundu** | Denklik Sınıfı (hesap durumu), durum tablosu (§4.3) |
| **Etki seviyesi** | Yüksek: yasaklı işleme izin veriliyor (iş kuralı atlanıyor) |

### H-04 — Transfer, hedef hesabın durumunu kontrol etmiyor

| Alan | Değer |
|---|---|
| **Açıklama** | Hedef hesap FROZEN ya da CLOSED iken transfer reddedilmiyor. Kaynak hesabın durumu ise doğru kontrol ediliyor (kaynak FROZEN testi geçti). |
| **İhlal edilen gereksinim** | R-4.3 ("her iki hesap da ACTIVE olmalıdır"), §4.3 (transfer alma ✘), §7 (409) |
| **Yeniden üretme adımları** | 1) A hesabı aç (1000 TL), B hesabı aç. 2) B'yi dondur (ya da bakiye 0 iken kapat). 3) `POST /api/transactions/transfer` A → B, 100 TL. |
| **Beklenen** | 409 Conflict; A'nın ve B'nin bakiyesi değişmez. |
| **Gerçekleşen** | İstisna fırlatılmadı, transfer reddedilmedi. Bakiyelerin son durumu API/canlı servis doğrulamasında ayrıca kaydedilecek. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli`, `transfer_hedefKapali_reddedilmeli` |
| **Hangi teknikle bulundu** | Karar tablosu (kaynak durumu × hedef durumu) |
| **Etki seviyesi** | Yüksek: yasaklı işleme izin veriliyor (iş kuralı atlanıyor) |

### H-05 — Aynı hesaba transfer reddedilmiyor

| Alan | Değer |
|---|---|
| **Açıklama** | Kaynak ve hedef aynı hesap olduğunda transfer reddedilmiyor. Bakiye değişmiyor (`transfer_ayniHesap_bakiyeKorunmali` geçti), yani para kaybı veya yoktan para oluşması yok. |
| **İhlal edilen gereksinim** | R-4.4, §7 (aynı hesaba transfer → 400) |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) `POST /api/transactions/transfer` gövde `fromAccount` = `toAccount` = hesap no, `amount` 100. |
| **Beklenen** | 400 Bad Request; bakiye 1000. |
| **Gerçekleşen** | İstisna fırlatılmadı; transfer kabul edildi. Bakiye 1000 kaldı. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli` |
| **Hangi teknikle bulundu** | Karar tablosu (aynı hesap koşulu) |
| **Etki seviyesi** | Yüksek: yasaklı işleme izin veriliyor (iş kuralı atlanıyor); bakiye etkilenmiyor |

### H-06 — Dondurulmuş hesap tekrar dondurulabiliyor

| Alan | Değer |
|---|---|
| **Açıklama** | FROZEN durumdaki hesap için `freezeAccount` reddedilmiyor. |
| **İhlal edilen gereksinim** | R-5.1, §4.2 (satır 5: FROZEN + freeze → reddedilir), §7 (409) |
| **Yeniden üretme adımları** | 1) Hesap aç. 2) `POST /freeze`. 3) Tekrar `POST /freeze`. |
| **Beklenen** | 409 Conflict; durum FROZEN kalır. |
| **Gerçekleşen** | İstisna fırlatılmadı, ikinci dondurma kabul edildi. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.hesap_dondurulmusHesapTekrarDondurma_reddedilmeli` |
| **Hangi teknikle bulundu** | Durum geçiş testi (§4.2 tablosunun 5. satırı) |
| **Etki seviyesi** | Yüksek: tablodaki yasaklı bir geçişe izin veriliyor |

### H-07 — Bakiyesi olan hesap kapatılabiliyor

| Alan | Değer |
|---|---|
| **Açıklama** | Bakiyesi sıfırdan farklı olan ACTIVE ve FROZEN hesaplar kapatılabiliyor. CLOSED hesapta hiçbir işlem yapılamadığı ve hesap tekrar açılamadığı için (§4.3, R-7.4) bakiye erişilemez hale geliyor; kapatma sonrası bakiyenin kendisi ayrıca doğrulanmadı. |
| **İhlal edilen gereksinim** | R-7.2 ("müşterinin parası kaybolmamalıdır"), §4.2 (satır 4 ve 8), §7 (409) |
| **Yeniden üretme adımları** | 1) Hesap aç (100 TL). 2) `POST /close`. (FROZEN için önce `POST /freeze`.) |
| **Beklenen** | 409 Conflict; durum ACTIVE (veya FROZEN) kalır. |
| **Gerçekleşen** | İstisna fırlatılmadı, kapatma kabul edildi. Bakiye 0 iken kapatma doğru çalışıyor (ST-03 ve ST-07 geçti). |
| **Yakalayan test** | `AccountServiceBlackBoxTest.hesap_aktifHesapBakiyeliKapatma_reddedilmeli`, `hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli` |
| **Hangi teknikle bulundu** | Durum geçiş testi (§4.2 tablosunun 4. ve 8. satırları) |
| **Etki seviyesi** | Kritik: para kaybı (müşterinin bakiyesi erişilemez hesapta kalıyor) |

### H-08 — Aylık faiz tam liraya yuvarlanıyor

| Alan | Değer |
|---|---|
| **Açıklama** | Faiz kuruşa (2 ondalık) yuvarlanması gerekirken tam liraya yuvarlanıyor. Faizi zaten tam lira çıkan örneklerde (12.000 TL, 0 TL) sonuç doğru, kuruşlu çıkan her örnekte yanlış. |
| **İhlal edilen gereksinim** | R-8.3, R-8.4, R-8.5 |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) `POST /api/accounts/{no}/interest`. 3) Bakiye ve işlem geçmişini sorgula. |
| **Beklenen** | Faiz 2,50 TL; yeni bakiye 1.002,50; INTEREST kaydında amount 2,50. |
| **Gerçekleşen** | Faiz 2,00 TL; yeni bakiye 1.002,00; INTEREST kaydında amount 2,00. PREMIUM 1.000 TL: beklenen 1.004,17, gerçekleşen 1.004,00. PREMIUM 2.500,50 TL: beklenen 2.510,92, gerçekleşen 2.510,50. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.interest_kurusluFaiz_dogruHesaplanmali` (3 satır), `interest_basarili_interestKaydiOlusur` |
| **Hangi teknikle bulundu** | Gereksinim §5.8 örnek tablosu (beklenen değer doğrudan belgeden) |
| **Etki seviyesi** | Kritik: yanlış bakiye; müşteri aleyhine kuruş kaybı |

### H-09 — Negatif başlangıç bakiyesiyle hesap açılabiliyor

| Alan | Değer |
|---|---|
| **Açıklama** | `initialBalance` negatif olduğunda hesap reddedilmiyor. Hata yalnızca sınırda değil: hem -0,01 hem -100 kabul ediliyor, yani tüm negatif değerler. |
| **İhlal edilen gereksinim** | R-1.4, §7 (negatif başlangıç bakiyesi → 400) |
| **Yeniden üretme adımları** | `POST /api/accounts` gövde `{"ownerName":"Test","accountType":"STANDARD","initialBalance":-100}` |
| **Beklenen** | 400 Bad Request; hesap oluşmaz. |
| **Gerçekleşen** | Servis katmanında istisna fırlatılmadı, negatif bakiyeli hesap oluştu. API katmanındaki davranış ayrıca doğrulanacak. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.createAccount_negatifBaslangicBakiyesi_reddedilmeli` (-0,01), `createAccount_negatifBaslangicBakiyesi_buyukDeger_reddedilmeli` (-100) |
| **Hangi teknikle bulundu** | Sınır Değer Analizi (-0,01) ve Denklik Sınıfı (-100): ikisi birlikte hatanın tüm negatif sınıfta olduğunu gösterdi |
| **Etki seviyesi** | Yüksek: yasaklı girdiye izin veriliyor (iş kuralı atlanıyor) |

### H-10 — PREMIUM günlük çekim limitinin tamamı çekilemiyor

| Alan | Değer |
|---|---|
| **Açıklama** | PREMIUM hesaptan bir günde tam 20.000,00 TL çekilmek istendiğinde `LimitExceededException` ("Günlük çekim limiti aşıldı: 20000.0 TL") fırlatılıyor. Limitler kapsayıcı olmalı. STANDARD hesapta tam 5.000 TL çekimi doğru çalışıyor. |
| **İhlal edilen gereksinim** | Bölüm 3 ("Bir PREMIUM hesaptan bir gün içinde toplam tam 20.000,00 TL çekilebilir"), R-3.5 |
| **Yeniden üretme adımları** | 1) PREMIUM hesap aç (30.000 TL). 2) `POST /withdraw` gövde `{"amount":20000}`. |
| **Beklenen** | 200 OK; bakiye 10.000. |
| **Gerçekleşen** | 422 Unprocessable Entity (servis katmanında `LimitExceededException`). |
| **Yakalayan test** | `AccountServiceBlackBoxTest.gunlukLimit_premium_tam20000_cekilebilmeli` |
| **Hangi teknikle bulundu** | Sınır Değer Analizi, karar tablosu (hesap türü × tutar) |
| **Etki seviyesi** | Orta: sınır değerde yanlış davranış |

### H-11 — Hesaptaki tam bakiye çekilemiyor

| Alan | Değer |
|---|---|
| **Açıklama** | Bakiyenin tamamı çekilmek istendiğinde `InsufficientBalanceException` fırlatılıyor. Transferde tam bakiye aktarımı doğru çalışıyor (`transfer_tamBakiye_aktarilabilmeli` geçti). |
| **İhlal edilen gereksinim** | R-3.4 ("Bakiyenin tamamı çekilebilir"), §7 |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) `POST /withdraw` gövde `{"amount":1000}`. |
| **Beklenen** | 200 OK; bakiye 0. |
| **Gerçekleşen** | 422 Unprocessable Entity, "Yetersiz bakiye" (servis katmanında `InsufficientBalanceException`). |
| **Yakalayan test** | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli` |
| **Hangi teknikle bulundu** | Sınır Değer Analizi (üst sınır: bakiye) |
| **Etki seviyesi** | Orta: sınır değerde yanlış davranış ve yanlış hata kodu |

### Doğru çalıştığı gözlenen davranışlar

| Alan | Gözlem |
|---|---|
| Yatırma limitleri | STANDARD (10.000) ve PREMIUM (50.000) için sınırın altı, sınır ve üstü doğru; tür bazlı limit doğru ayrışıyor |
| Günlük çekim limiti | STANDARD için doğru. Transferler ve başarısız denemeler limite sayılmıyor (R-4.8, Bölüm 3) |
| Durum geçişleri | §4.2'nin 11 satırından 8'i doğru çalışıyor (ST-01, 02, 03, 06, 07, 09, 10, 11); 3'ü hatalı (ST-04, 05, 08) |
| Transfer atomikliği | Hedef hesap yoksa kaynaktan para düşmüyor (G-5); yetersiz bakiyede iki bakiye de korunuyor |
| Hesap açma | Ad, tür doğrulamaları, bakiye varsayılanı, ACTIVE durum, 10 haneli benzersiz numara doğru |
| İşlem geçmişi | Sıralama, boş liste, durumdan bağımsız sorgulama doğru |
| Faiz | FROZEN/CLOSED hesapta reddi doğru; formül tam lira sonuçlarında doğru |

---

## 10. Sonuç ve Değerlendirme
