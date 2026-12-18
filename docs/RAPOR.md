# BIL 002 Dönem Projesi Test Raporu

**Sakarya Uygulamalı Bilimler Üniversitesi — BIL 002 Yazılım Doğrulama ve Sınama**

| | |
|---|---|
| **Öğrenci Adı Soyadı** | Serhat Ay |
| **Öğrenci No** | 24010903100 |
| **Tarih** | 18 Aralık 2026 |
| **Kısım 1 Repo URL (BankAccount)** | [https://github.com/GlaV1/bil002-bankaccount-24010903100](https://github.com/GlaV1/bil002-bankaccount-24010903100) |
| **Kısım 2 Repo URL (Selenium + Cucumber)** | [https://github.com/GlaV1/bil002-selenium-cucumber-24010903100](https://github.com/GlaV1/bil002-selenium-cucumber-24010903100) |

Bölüm 1–10 Kısım 1'i (BankAccount API testleri), en sondaki **Kısım 2** başlığı ise Selenium + Cucumber
çalışmasını kapsar.

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

Statik test, kodu **çalıştırmadan** inceler. `src/main/java` (23 dosya) üç araçla ve elle kod incelemesiyle tarandı;
pom.xml değiştirilmedi, ek araçlar komut satırından bir kerelik çalıştırıldı:

| Araç | Komut / kural seti | Bulgu | Ham çıktı |
|------|--------------------|-------|-----------|
| Checkstyle 10.17 (proje kuralı) | `mvn checkstyle:check` (`checkstyle.xml`) | **0** | CI'da `checkstyle-report` artefaktı |
| Checkstyle 10.17 (sıkı) | `sun_checks.xml` / `google_checks.xml` | 541 / 660 | `docs/statik/checkstyle-sun-google-ozet.txt` |
| PMD 7.7 | `maven-pmd-plugin:3.26.0:pmd` (varsayılan kurallar) | 1 | `docs/statik/pmd.xml` |
| SpotBugs 4.8.6 | `spotbugs-maven-plugin:4.8.6.6:spotbugs` | 1 | `docs/statik/spotbugs.xml` |
| Kod incelemesi (manuel) | Gereksinimlerle satır satır karşılaştırma | 5 | Bölüm 3.3, Bölüm 9 |

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|------|-------------|---------------|------|-------|
| 1 | PMD | `AccountService.java:200` | `UnusedFormalParameter`: `validateTransferParties(source, target)` metodunda `target` hiç kullanılmıyor | **Yüksek** | Hedef hesabın durumu kontrol edilmiyor demektir: **H-04**'ün kök nedeni (R-4.3) |
| 2 | SpotBugs | `AccountService.java:172` | `ICAST_IDIV_CAST_TO_DOUBLE`: tam sayı bölmesinin sonucu `double`'a atanıyor | **Yüksek** | `longValue() * oran / 100 / 12` tam sayı bölmesi yapar, kuruşlar atılır: **H-08**'in kök nedeni (R-8.3–R-8.5) |
| 3 | İnceleme | `Account.java:31` | Para tutarı `Double` ile tutuluyor | Bilgi | Gereksinimler §2.1 bakiyeyi `Double` olarak tanımladığı için gereksinim ihlali değildir. Yine de ikili kayan nokta 0,1 + 0,2 ≠ 0,3 sorununa açıktır; para için `BigDecimal` önerilir (bulunan hatalara doğrudan yol açmadı) |
| 4 | İnceleme | `Account.java` (sınıf) ve `AccountService.java:86,102,122,126` | `@Version` yok; bakiye oku-değiştir-yaz ile güncelleniyor | **Kritik** | Eşzamanlı isteklerde kayıp güncelleme: **H-15** (performans testiyle doğrulandı) |
| 5 | İnceleme | `AccountController.java:51` | `.orElse(ResponseEntity.ok(null))` | Orta | Bulunamayan hesapta 404 yerine boş 200: **H-14** |
| 6 | İnceleme | `AccountService.java:207` ve `:223` | `>=` karşılaştırmaları (`amount >= balance`, `total >= limit`) | Orta | Sınırın kendisi reddediliyor: **H-11**, **H-10** (BVA ile doğrulandı) |
| 7 | İnceleme | `AccountService.java:234` | Rastgele numara üretiliyor, benzersizlik kontrolü yok | Düşük | **H-13** (beyaz kutu testiyle doğrulandı) |
| 8 | Checkstyle (sun) | `AccountService.java:171-172`, `:234` | `MagicNumber`: `5`, `3`, `100`, `12`, `1_000_000_000L` | Düşük | Faiz oranları ve sabitler isimlendirilmemiş; okunabilirlik. Hata değil |
| 9 | Checkstyle (sun) | `BankAccountApplication.java:6` | `HideUtilityClassConstructor` | Bilgi | Spring Boot ana sınıfı için yanlış alarm (false positive) |
| 10 | Checkstyle (sun/google) | tüm dosyalar | `FinalParameters` (125), `MissingJavadocMethod` (118), `Indentation` (545, google 2 boşluk ister) … | Bilgi | Stil kuralları; projenin kendi kuralı 4 boşluk ve Javadoc'suz yazımı seçtiği için gürültü sayıldı |

**Yorum:**

- Projenin kendi Checkstyle kuralı 0 ihlal verdi, ama bu yalnızca **biçim** doğruluğudur;
  hiçbir kasıtlı hatayı yakalamaz. Sıkı kural setlerindeki 1.200'e yakın bulgunun da neredeyse
  tamamı biçim gürültüsüdür.
- Hata bulan statik bulgular **anlam** üzerine çalışan araçlardan geldi: PMD (kullanılmayan
  parametre → H-04) ve SpotBugs (tam sayı bölmesi → H-08). Bu iki hata kod hiç çalıştırılmadan
  bulunabildi; testler daha sonra davranışı doğruladı.
- Sınır (`>=`), eşzamanlılık (`@Version` yok) ve HTTP durum kodu hataları araçların kural
  kapsamında değildir; bunları gereksinimleri bilen bir insanın kod incelemesi bulur.

---

## 2. Kara Kutu Test Vakaları

> Tüm testler `src/test/java/tr/edu/sakarya/bil002/blackbox/AccountServiceBlackBoxTest.java`
> dosyasındadır ve yalnızca Gereksinimler belgesine bakılarak yazılmıştır. Toplam 97 test
> çalıştırması vardır (82 tekil test + 4 parametreli testin 15 çalıştırması); bunların 21'i `@Tag("hata")` ile işaretli olup 11 farklı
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

Beyaz kutu testleri `src/test/java/tr/edu/sakarya/bil002/whitebox/AccountServiceWhiteBoxTest.java`
dosyasındadır. Kapsama verisi JaCoCo ile ölçülmüştür (`mvn test`, rapor: `target/site/jacoco/index.html`);
CSV çıktısı `docs/kapsama/jacoco.csv` olarak repoya eklenmiştir. Ekran görüntüleri aşağıdadır.

**service paketi özeti** (0 / 48 dal kaçırıldı, %100):

![JaCoCo service paketi kapsama özeti](img/jacoco-service.png)

**AccountService metot bazında** (her metot %100 dal ve satır kapsamı):

![JaCoCo AccountService metot bazlı kapsama](img/jacoco-accountservice.png)

### 3.1 Kapsama sonuçları (`service` paketi)

| Ölçüm | Kara kutu testleri sonrası | Beyaz kutu testleri sonrası (tüm testler) |
|---|---|---|
| **Dal kapsamı (Branch Coverage)** | %91,7 (44 / 48) | **%100 (48 / 48)** |
| **Satır kapsamı (Statement Coverage)** | %98,3 (119 / 121) | **%100 (121 / 121)** |

Hedef (dal kapsamı ≥ %80) kara kutu testleriyle zaten aşılmıştı. Beyaz kutu aşamasında kalan boşlukları
kapatmak ve zamana/şansa bağlı kuralları sınamak için kod incelendi.

**Kara kutu sonrasında kapsanmayan dallar ve nedenleri:**

| Satır | Kapsanmayan | Neden kapsanmadı | Kapatan test |
|---|---|---|---|
| `AccountService:80` (`deposit`) | `amount == null` | Kara kutuda gereksinimden türeyen bir null tutar senaryosu yazılmamıştı | `deposit_nullTutar_reddedilmeli` |
| `AccountService:96` (`withdraw`) | `amount == null` | Aynı | `withdraw_nullTutar_reddedilmeli` |
| `AccountService:111` (`transfer`) | `amount == null` | Aynı | `transfer_nullTutar_reddedilmeli` |
| `AccountService:223` (`checkDailyWithdrawalLimit`) | PREMIUM, toplam < 20.000 (limit altı) | Kara kutuda PREMIUM hesapta normal bir çekim denenmemişti | `withdraw_gunlukLimitKontrol_premium` |
| `AccountService:62` (`findAccount`) | Metodun tamamı | Hiçbir kara kutu testi çağırmıyordu | `findAccount_mevcutHesap_doluDoner`, `findAccount_olmayanHesap_bosDoner` |
| `AccountService:73` (`getAllAccounts`) | Metodun tamamı | Aynı | `getAllAccounts_yeniHesapListedeBulunur` |

Şu an kapsanamayan dal yoktur.

> **Önemli not:** %100 dal kapsamına rağmen `service` paketinde 14 hata bulunmaktadır (H-01 – H-13 ve H-15). Kapsama yalnızca **var olan**
> kodun çalıştırıldığını gösterir; **hiç yazılmamış kontrolleri** (örneğin hedef hesabın durumu, bakiye kontrolü
> ya da tekrar dondurma engeli) göstermez. Bu yüzden kapsama tek başına kalite ölçüsü değildir.

### 3.2 Metot – dal – test eşleşmesi

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|---|---|---|---|
| `createAccount` | `ownerName == null` | `createAccount_gecersizAd_reddedilmeli` | ✔ |
| `createAccount` | `ownerName.isBlank()` (boş ve boşluk) | `createAccount_gecersizAd_reddedilmeli` | ✔ |
| `createAccount` | Tür STANDARD / PREMIUM geçerli | `createAccount_gecerliBilgiler_aktifVeNumaraliHesapUretir`, `deposit_premiumMaksimum_50000TL` | ✔ |
| `createAccount` | Tür geçersiz (null, GOLD, küçük harf) | `createAccount_gecersizTur_reddedilmeli` | ✔ |
| `createAccount` | `initialBalance == null` / `!= null` | `createAccount_bakiyeVerilmezse_sifirOlur`, `createAccount_gecerliBilgiler_...` | ✔ |
| `findAccount` | Bulundu / bulunamadı | `findAccount_mevcutHesap_doluDoner`, `findAccount_olmayanHesap_bosDoner` | ✔ |
| `getAccount` | Bulundu / `AccountNotFoundException` | `getAccount_olmayanHesap_bulunamadi`, `deposit_gecerliMiktar_basarili` | ✔ |
| `getAllAccounts` | Liste dönüşü | `getAllAccounts_yeniHesapListedeBulunur` | ✔ |
| `deposit` | `amount == null` | `deposit_nullTutar_reddedilmeli` | ✔ |
| `deposit` | `amount < 0` doğru / yanlış | `deposit_negatifMiktar_reddedilmeli`, `deposit_gecerliMiktar_basarili` | ✔ |
| `deposit` | Koşulun sınırı (`amount == 0`) | `deposit_sifirTL_sinirDegeri` (✘ H-02) | ✔ |
| `deposit` → `requireActive` | ACTIVE / FROZEN / CLOSED | `deposit_gecerliMiktar_basarili`, `deposit_dondurulmusHesap_reddedilmeli`, `deposit_kapaliHesap_reddedilmeli` | ✔ |
| `deposit` → `checkDepositLimit` | STANDARD / PREMIUM limiti | `deposit_standartMaksimum_10000TL`, `deposit_premiumMaksimum_50000TL` | ✔ |
| `deposit` → `checkDepositLimit` | `amount > limit` doğru / yanlış | `deposit_standartMaksimumuAsan_10001TL`, `deposit_premiumMaksimumuAsan_50000_01TL` | ✔ |
| `withdraw` | `amount == null` | `withdraw_nullTutar_reddedilmeli` | ✔ |
| `withdraw` | `amount <= 0` doğru / yanlış | `withdraw_sifirTL_reddedilmeli`, `withdraw_negatifMiktar_reddedilmeli`, `withdraw_gecerliMiktar_basarili` | ✔ |
| `withdraw` | Hesap durumu kontrolü | `withdraw_dondurulmusHesap_reddedilmeli` (✘ H-03: koda hiç yazılmamış) | ✔ (dal yok) |
| `withdraw` → `ensureSufficientBalance` | `amount >= balance` doğru / yanlış | `withdraw_bakiyedenFazla_reddedilmeli`, `withdraw_tamBakiye_cekilebilmeli` (✘ H-11) | ✔ |
| `withdraw` → `checkDailyWithdrawalLimit` | PREMIUM: `total >= 20000` doğru / yanlış | `gunlukLimit_premium_20000_01_reddedilmeli`, `withdraw_gunlukLimitKontrol_premium` | ✔ |
| `withdraw` → `checkDailyWithdrawalLimit` | STANDARD: `total > 5000` doğru / yanlış | `gunlukLimit_standart_5000_01_reddedilmeli`, `gunlukLimit_standart_tam5000_cekilebilmeli` | ✔ |
| `transfer` | `amount == null` | `transfer_nullTutar_reddedilmeli` | ✔ |
| `transfer` | `amount <= 0` doğru / yanlış | `transfer_sifirTutar_reddedilmeli`, `transfer_negatifTutar_reddedilmeli`, `transfer_ikisiDeAktif_basarili` | ✔ |
| `transfer` → `validateTransferParties` | Kaynak ACTIVE değil | `transfer_kaynakDondurulmus_reddedilmeli` | ✔ |
| `transfer` → `validateTransferParties` | Hedef kontrolü | `transfer_hedefDondurulmus_reddedilmeli` (✘ H-04: koda hiç yazılmamış) | ✔ (dal yok) |
| `transfer` | `source.getBalance() < amount` doğru / yanlış | `transfer_bakiyedenFazla_reddedilmeli`, `transfer_tamBakiye_aktarilabilmeli` | ✔ |
| `transfer` | Aynı hesap kontrolü | `transfer_ayniHesap_reddedilmeli` (✘ H-05: koda hiç yazılmamış) | ✔ (dal yok) |
| `freezeAccount` | `status == CLOSED` doğru / yanlış | `hesap_kapaliHesapDondurma_reddedilmeli`, `hesap_aktiftenDonduruldu` | ✔ |
| `freezeAccount` | `status == FROZEN` kontrolü | `hesap_dondurulmusHesapTekrarDondurma_reddedilmeli` (✘ H-06: koda hiç yazılmamış) | ✔ (dal yok) |
| `unfreezeAccount` | `status != FROZEN` doğru / yanlış | `hesap_aktifHesapDondurmaKaldirma_reddedilmeli`, `hesap_kapaliHesapYenidenAcilamaz`, `hesap_donduruldutanAktife` | ✔ |
| `closeAccount` | `status == CLOSED` doğru / yanlış | `hesap_kapaliHesapTekrarKapatma_reddedilmeli`, `hesap_aktiftenKapali` | ✔ |
| `closeAccount` | Bakiye kontrolü | `hesap_aktifHesapBakiyeliKapatma_reddedilmeli` (✘ H-07: koda hiç yazılmamış) | ✔ (dal yok) |
| `calculateInterest` | Oran: PREMIUM (5) / STANDARD (3) | `calculateInterest_premiumHesap_dogruFaiz`, `calculateInterest_standartHesap_dogruFaiz` | ✔ |
| `calculateInterest` | Hesap durumu (`requireActive`) | `interest_dondurulmusHesap_reddedilmeli`, `interest_kapaliHesap_reddedilmeli` | ✔ |
| `calculateInterest` | Faiz hesabı (tamsayı bölmesi) | `calculateInterest_kucukBakiye_faizSifirOlmamali` (✘ H-08) | ✔ |
| `getTransactionHistory` | Hesap var / yok | `history_enYeniIslemIlkSirada`, `history_olmayanHesap_bulunamadi` | ✔ |
| `generateAccountNumber` | Benzersizlik kontrolü | `createAccount_ayniRastgeleSayiUretilirse_numaraCakismamali` (✘ H-13: koda hiç yazılmamış) | ✔ (dal yok) |
| `TransactionService.record` | Kayıt oluşturma (her zaman SUCCESS) | `deposit_basarili_islemKaydiOlusur`, `withdraw_basarili_islemKaydiOlusur` | ✔ |
| `TransactionService.getDailyWithdrawalTotal` | Tip ve durum filtresi | `getDailyWithdrawalTotal_yalnizBasariliCekimleriTopla`, `getDailyWithdrawalTotal_islemYoksa_sifir` | ✔ |
| `TransactionService.getDailyWithdrawalTotal` | Tarih filtresi | `withdraw_dunkuCekimlerGunlukLimiteSayilmamali` (✘ H-12: koda hiç yazılmamış) | ✔ (dal yok) |

### 3.3 Kod incelemesiyle bulunan kök nedenler

Kod okunduktan sonra kara kutuda bulunan hataların nedenleri netleşti; iki yeni hata (H-12, H-13) bulundu.
Kasıtlı hataların çoğu "yanlış yazılmış kontrol" (`<` yerine `<=`) ya da "hiç yazılmamış kontrol" biçimindedir.

| Hata | Konum | Kök neden |
|---|---|---|
| H-01 | `TransactionService.record` (29–35) | Metot her zaman `TransactionStatus.SUCCESS` ile kayıt yazıyor; hiçbir yerde FAILED kaydı oluşturulmuyor |
| H-02 | `AccountService.deposit` (80) | `amount < 0` yazılmış; olması gereken `amount <= 0` (`withdraw` 96. satırda doğru yazılmış) |
| H-03 | `AccountService.withdraw` (94–107) | `requireActive(account)` çağrısı yok (`deposit` 83. satırda var) |
| H-04 | `validateTransferParties` (200–204) | Yalnızca `source` kontrol ediliyor; `target` parametresi hiç kullanılmıyor |
| H-05 | `AccountService.transfer` (110–131) | Kaynak ve hedef hesap numarasının eşitliği kontrol edilmiyor |
| H-06 | `freezeAccount` (134–142) | Yalnızca CLOSED kontrol ediliyor; FROZEN kontrolü yok (R-5.1: hesap ACTIVE olmalı) |
| H-07 | `closeAccount` (156–164) | Bakiyenin sıfır olması kontrol edilmiyor |
| H-08 | `calculateInterest` (171–172) | `getBalance().longValue() * annualRate / 100 / 12`: bakiye tam sayıya çevriliyor ve tamsayı bölmesi yapılıyor; kuruş kısmı kayboluyor, yuvarlama da yok |
| H-09 | `createAccount` (46–59) | `initialBalance` için negatiflik kontrolü yok |
| H-10 | `checkDailyWithdrawalLimit` (223) | PREMIUM için `total >= limit` yazılmış; olması gereken `total > limit` (STANDARD 227. satırda `>` doğru) |
| H-11 | `ensureSufficientBalance` (206–210) | `amount >= balance` yazılmış; olması gereken `amount > balance` |
| H-12 | `TransactionService.getDailyWithdrawalTotal` (43–50) | Başarılı çekimler tarih filtresi olmadan toplanıyor; önceki günlerin çekimleri de limite sayılıyor |
| H-13 | `generateAccountNumber` (233–236), `Account.accountNumber` | Numara rastgele üretiliyor, veritabanında var mı diye bakılmıyor; sütunda `unique` kısıtı da yok |

> **Not:** H-05'te bakiyenin değişmemesi (kaynak ve hedef aynı hesap olduğunda düşme ve ekleme birbirini
> götürür) bu kodla uyumludur. Eşzamanlı isteklerde bakiye tutarsızlığı (okuma-değiştirme-yazma, kilit yok)
> JMeter ile hem yerelde hem canlı serviste sınandı ve doğrulandı: **H-15** (Bölüm 7).

---

## 4. TDD Uygulaması
**Özellik:** Hesap özeti, `GET /api/accounts/{accountNumber}/summary` (Ödev Rehberi 5.3'te önerilen
özelliklerden ilki). Bu özellik uygulamada daha önce yoktu; mevcut kasıtlı hatalara dokunulmadı.

`docs/GEREKSINIMLER.md` bu özelliği tanımlamadığı için davranışı biz belirledik:

| Alan | Tanım |
|------|-------|
| `accountNumber` | Sorgulanan hesap numarası |
| `totalDeposited` | `SUCCESS` durumundaki `DEPOSIT` işlemlerinin tutar toplamı |
| `totalWithdrawn` | `SUCCESS` durumundaki `WITHDRAWAL` işlemlerinin tutar toplamı |
| `transactionCount` | Hesabın işlem geçmişindeki toplam kayıt sayısı (R-9.2 ile aynı liste) |
| Hesap yoksa | `404 Not Found` (mevcut `AccountNotFoundException` akışı) |

Kapsam kararları: Transfer (`TRANSFER`) ve faiz (`INTEREST`) kayıtları "yatırılan / çekilen"
toplamlarına katılmaz; özellik tarifinde yalnızca para yatırma ve çekme geçtiği için bu ayrım
korunmuştur. Hesap açılış bakiyesi bir işlem kaydı olmadığından (R-1.7) toplama girmez.

**Testler:** `src/test/java/tr/edu/sakarya/bil002/integration/AccountSummaryTddTest.java`
(`@SpringBootTest` + `MockMvc`, her testte yeni hesap açılır).

| Test | Senaryo | Beklenen |
|------|---------|----------|
| `summary_yatirmaVeCekimSonrasi_toplamlarDogruDonmeli` | 1000 TL ile hesap aç; 500 ve 300 yatır, 200 çek | 200; yatırılan 800, çekilen 200, işlem sayısı 3 |
| `summary_hicIslemYok_sifirlarDonmeli` | 50 TL ile hesap aç, işlem yapma | 200; tüm değerler 0 |
| `summary_olmayanHesap_404Donmeli` | Olmayan numara (`0000000001`, §2.1) | 404 |

### 4.1 Kırmızı (Red): commit `20785e6`

Testler, endpoint yazılmadan önce yazıldı ve çalıştırıldı. İki test başarısız oldu:

```
[ERROR] Tests run: 3, Failures: 2, Errors: 0, Skipped: 0
AccountSummaryTddTest.summary_hicIslemYok_sifirlarDonmeli:55 Status expected:<200> but was:<404>
AccountSummaryTddTest.summary_yatirmaVeCekimSonrasi_toplamlarDogruDonmeli:42 Status expected:<200> but was:<404>
Body = {"status":404,"error":"Not Found",
        "message":"No static resource api/accounts/5729364282/summary.", ...}
```

Hata mesajı ("No static resource") testlerin **doğru sebeple** kırmızı olduğunu gösterir: adres
henüz yoktur. 404 testi bu aşamada geçmiştir, ancak yanlış sebeple (adres hiç olmadığı için). Yeşil
adımdan sonra aynı 404, uygulamanın "hesap bulunamadı" akışından gelmektedir.

### 4.2 Yeşil (Green): commit `a8da602`

`AccountController`'a `getSummary` metodu eklendi. Metot, mevcut `getTransactionHistory` ile geçmişi
alır (hesap yoksa bu metot zaten `AccountNotFoundException` fırlatır, yani 404 döner), bir `for`
döngüsüyle `DEPOSIT` ve `WITHDRAWAL` tutarlarını toplar ve sonucu bir `Map` olarak döndürür.
Hesaplama bilerek controller'da, en kısa yoldan yazıldı. Sonuç: `Tests run: 3, Failures: 0`.

### 4.3 Yeniden düzenleme (Refactor): commit `1ca90aa`

Davranış değiştirilmeden yapılan iyileştirmeler:

- Hesaplama, iş mantığının yeri olan servis katmanına taşındı: `TransactionService.getSummary` ve
  tekrarı önleyen yardımcı `sumSuccessful(history, type)` metodu (stream + filter + sum).
- `AccountService.getAccountSummary`, mevcut `getTransactionHistory` ile aynı kalıpta önce hesabın
  varlığını doğrular, sonra özeti `TransactionService`'ten alır.
- Belirsiz `Map<String, Object>` yerine tipli bir DTO yazıldı: `dto/AccountSummary`.
- Controller metodu tek satıra indi.

Test dosyası bu adımda **değiştirilmedi**. Düzenlemeden sonra tüm testler yeniden çalıştırıldı:
`mvn test -DexcludedGroups=hata` yeşil (TDD testleri 3/3), `mvn checkstyle:check` temiz.

**İlgili commit'ler:**

| Adım | Commit | Mesaj |
|------|--------|-------|
| Kırmızı | `20785e6` | `test(red): hesap özeti için başarısız test` |
| Yeşil | `a8da602` | `feat(green): hesap özeti endpoint'i` |
| Düzenleme | `1ca90aa` | `refactor: özet hesaplamasını TransactionService'e taşı` |

---

## 5. BDD Senaryoları
Senaryolar Cucumber 7 ile Gherkin dilinde, **iş diliyle** ve yalnızca `docs/GEREKSINIMLER.md`'ye bakılarak
(kara kutu) yazıldı. Her senaryonun üstünde ilgili gereksinim kodu yorum olarak yer alır.
Feature dosyaları `src/test/resources/features/`, adım tanımları `src/test/java/tr/edu/sakarya/bil002/bdd/`
altındadır. Senaryolar gerçek servis katmanı ve H2 veritabanı üzerinde çalışır (`@SpringBootTest`), her
senaryoda yeni hesap açılır.

**Adım tanımlarının yapısı:**

| Sınıf | Görev |
|-------|-------|
| `SenaryoBaglami` | Bir senaryonun adımları arasında paylaşılan veri (hesap, hedef hesap, önceki bakiye, yakalanan hata). `@ScenarioScope` ile her senaryoda yeniden oluşturulur. |
| `OrtakAdimlar` | Tüm feature'ların kullandığı `Given` (hesap açma) ve `Then` (bakiye, ret sebebi, işlem kaydı) adımları. İş dilindeki hata adları ("yetersiz bakiye", "limit aşımı" ...) §7'deki hata gruplarına eşlenir; böylece yalnızca reddedilip reddedilmediği değil, **doğru sebeple** reddedildiği de doğrulanır. |
| `ParaYatirmaAdimlari`, `ParaCekmeAdimlari`, `TransferAdimlari`, `HesapDurumuAdimlari`, `FaizAdimlari`, `HesapAcmaAdimlari` | İşleme özgü `When` adımları (ve yalnızca o işleme ait `Then` adımları). "... çekilir" başarılı olması beklenen, "... çekilmeye çalışılır" reddedilmesi beklenen işlemi ifade eder. |

Sınır değerler ve hesap türleri için `Scenario Outline` + `Examples` kullanıldı. Hatayı yakalayan
örnek satırları ayrı bir `@hata` etiketli `Examples` tablosuna alındı. Böylece aynı senaryonun doğru
çalışan satırları CI'da yeşil kalırken hatalı satır `@hata` grubunda raporlanır.

| Feature Dosyası | Senaryo Sayısı¹ | Açıklama | Sonuç |
|-----------------|----------------|----------|-------|
| `para_cekme.feature` | 9 (14 çalıştırma) | R-3.x ve §3: geçerli çekim, bakiye sınırı (0,01 / 999,99 / tam bakiye), bakiyeden fazla çekim, sıfır/negatif tutar, günlük limit (STANDARD 5.000 / PREMIUM 20.000, +0,01), aynı gündeki çekimlerin toplamı, dondurulmuş hesap, FAILED kaydı | 10 geçti, 4 `@hata`: **H-11** (tam bakiye), **H-10** (PREMIUM tam limit), **H-03** (dondurulmuş hesap), **H-01** (FAILED kaydı yok) |
| `transfer.feature` | 9 (13 çalıştırma) | R-4.x: iki hesaba yansıma ve TRANSFER kayıtları, kaynak bakiye sınırı (tam bakiye dahil), yetersiz bakiye, sıfır/negatif tutar, dondurulmuş kaynak, dondurulmuş/kapalı hedef, aynı hesaba transfer, olmayan hesap, transferin günlük çekim limitine dahil olmaması (R-4.8) | 10 geçti, 3 `@hata`: **H-04** (dondurulmuş ve kapalı hedef), **H-05** (aynı hesap) |
| `hesap_durumu.feature` | 4 (13 çalıştırma) | §4.2 durum geçiş tablosunun **11 satırının tamamı** iki `Scenario Outline` ile (4 izin verilen, 7 reddedilen geçiş; reddedilende durum ve bakiyenin değişmediği de kontrol edilir), dondurması kaldırılan hesaba yeniden yatırma, kapalı hesaba yatırma (R-7.4) | 10 geçti, 3 `@hata`: **H-06** (FROZEN hesabı tekrar dondurma), **H-07** (ACTIVE ve FROZEN bakiyeli hesabı kapatma) |
| `faiz.feature` | 3 (7 çalıştırma) | §5.8 örnek tablosunun 5 satırı (yeni bakiye ve INTEREST kaydının tutarı), dondurulmuş ve kapalı hesaba faiz (R-8.1) | 4 geçti, 3 `@hata`: **H-08** (kuruşlu faiz tam liraya yuvarlanıyor: 2,50 → 2,00; 4,17 → 4,00; 10,42 → 10,00) |
| `hesap_acma.feature` | 7 (12 çalıştırma) | R-1.x: geçerli açılış (ACTIVE, bakiye, 10 haneli ve 0 ile başlamayan numara, işlem kaydı yok), bakiyesiz açılış (R-1.3), boş ve yalnızca boşluk ad, geçersiz tür (`standard`, `Premium`, `GOLD`, boş), negatif başlangıç bakiyesi (-0,01 / -100), art arda açılan 50 hesabın numara benzersizliği | 10 geçti, 2 `@hata`: **H-09** (negatif başlangıç bakiyesi) |
| **Toplam** | **32 (59 çalıştırma)** | | **44 geçti, 15 `@hata` senaryosu ile 10 farklı hata yakalandı** (H-01, H-03 – H-11) |

¹ "Senaryo sayısı" dosyada yazılı `Scenario` / `Scenario Outline` sayısıdır; parantez içindeki sayı,
`Examples` satırlarıyla birlikte Cucumber'ın çalıştırdığı senaryo sayısıdır. Örnek dosya
(`ornek_senaryo.feature`, 2 senaryo) tabloya dahil edilmemiştir, ancak yeni adım yapısıyla birlikte
çalışmaya devam etmektedir.

**Gözlem:** Tam bakiyeyi *transfer etmek* kabul edilirken (`transfer.feature`, 1000 TL satırı geçti) tam
bakiyeyi *çekmek* reddedilmektedir (H-11). Bu, H-11'in genel bir bakiye kontrolü hatası değil, yalnızca
para çekme işlemine ait bir karşılaştırma hatası olduğunu gösterir.

**Kapsam notu:** R-1.1'deki `ownerName = null` durumu Gherkin'de doğal bir iş cümlesiyle ifade
edilemediği için BDD'de yazılmadı; servis katmanında kara kutu testleriyle sınanmıştır. H-02 (0 TL
yatırma) ve H-12 / H-13 (zaman ve rastgele sayı kontrolü gerektiren beyaz kutu bulguları) BDD
kapsamı dışında bırakıldı. Art arda açılan 50 hesabın farklı numara alması senaryosu geçmiştir;
bu, H-13'ün olmadığını değil, çakışmanın normal koşullarda nadir olduğunu gösterir (bkz. H-13).

**Çalıştırma:** `mvn test -Dtest=CucumberRunnerTest -DexcludedGroups=hata` → 46 senaryo (örnek dosyanın
2 senaryosu dahil), hepsi geçti; `mvn test -Dtest=CucumberRunnerTest -Dgroups=hata` → 15 senaryo, hepsi
beklendiği gibi başarısız. HTML rapor: `target/cucumber-report.html`.

---

## 6. Entegrasyon ve API Testleri

Birim testler (Bölüm 2–3) servis katmanını doğrudan çağırır. Controller, JSON dönüşümü, `@Valid` doğrulaması
ve istisnaların HTTP koduna çevrilmesi (`GlobalExceptionHandler`) bu testlerde hiç çalışmaz. Entegrasyon
testleri isteği HTTP katmanından gönderir ve zincirin tamamını (Controller → Service → Repository → H2)
birlikte sınar. Beklenen durum kodları `GEREKSINIMLER.md` §7 ve `API.md`'den alınmıştır.

### 6.1 MockMvc testleri (JUnit)

`src/test/java/tr/edu/sakarya/bil002/integration/` altında iki sınıf vardır. `@SpringBootTest` +
`@AutoConfigureMockMvc` ile uygulama tam olarak yüklenir, istekler sunucu açılmadan MockMvc ile gönderilir.
Her test kendi hesabını **API üzerinden** açar (`POST /api/accounts`) ve numarayı yanıttan okur. Hata
dönen isteklerden sonra `GET` ile bakiyenin değişmediği de doğrulanır (G-4).

| Test ID | Test | Metot | Endpoint | Beklenen | Gerçekleşen | Sonuç |
|---------|------|-------|----------|----------|-------------|-------|
| IT-01 | `createAccount_gecerliIstek_201Donmeli` | POST | `/api/accounts` | 201, alanlar ve numara biçimi (§2.1) | 201 | ✔ |
| IT-02 | `createAccount_bosAd_400Donmeli` | POST | `/api/accounts` | 400 + §7 hata gövdesi | 400 | ✔ |
| IT-03 | `createAccount_gecersizTur_400Donmeli` | POST | `/api/accounts` | 400 | 400 | ✔ |
| IT-04 | `getAccount_varOlanHesap_200Donmeli` | GET | `/api/accounts/{no}` | 200 | 200 | ✔ |
| IT-05 | `getAccount_bulunamayan_404Donmeli` `@hata` | GET | `/api/accounts/0000000001` | 404 | **200 (boş gövde)** | ✘ **H-14** |
| IT-06 | `getAllAccounts_200VeDiziDonmeli` | GET | `/api/accounts` | 200, dizi | 200 | ✔ |
| IT-07 | `deposit_aktifHesap_200Donmeli` | POST | `/{no}/deposit` | 200, bakiye 1500 | 200 | ✔ |
| IT-08 | `deposit_dondurulmusHesap_409Donmeli` | POST | `/{no}/deposit` | 409, bakiye değişmez | 409 | ✔ |
| IT-09 | `deposit_olmayanHesap_404Donmeli` | POST | `/{no}/deposit` | 404 | 404 | ✔ |
| IT-10 | `deposit_tutarYok_400Donmeli` | POST | `/{no}/deposit` | 400 (eksik alan) | 400 | ✔ |
| IT-11 | `deposit_bozukJson_400Donmeli` | POST | `/{no}/deposit` | 400 (bozuk JSON) | 400 | ✔ |
| IT-12 | `withdraw_yeterliBakiye_200Donmeli` | POST | `/{no}/withdraw` | 200, bakiye 800 | 200 | ✔ |
| IT-13 | `withdraw_yetersizBakiye_422Donmeli` | POST | `/{no}/withdraw` | 422, bakiye değişmez | 422 | ✔ |
| IT-14 | `transactions_yatirmaSonrasi_kayitDonmeli` | GET | `/{no}/transactions` | 200, DEPOSIT kaydı | 200 | ✔ |
| IT-15 | `transactions_olmayanHesap_404Donmeli` | GET | `/{no}/transactions` | 404 | 404 | ✔ |
| IT-16 | `transfer_gecerli_200VeBakiyelerGuncellenmeli` | POST | `/api/transactions/transfer` | 200, bakiyeler 700 / 300 | 200 | ✔ |
| IT-17 | `transfer_yetersizBakiye_422Donmeli` | POST | `/api/transactions/transfer` | 422, iki bakiye değişmez | 422 | ✔ |
| IT-18 | `transfer_olmayanHedef_404Donmeli` | POST | `/api/transactions/transfer` | 404 | 404 | ✔ |
| IT-19 | `transfer_hedefEksik_400Donmeli` | POST | `/api/transactions/transfer` | 400 | 400 | ✔ |
| IT-20 | `history_alternatifYol_200Donmeli` | GET | `/api/transactions/{no}` | 200, TRANSFER / SUCCESS (R-4.7) | 200 | ✔ |

IT-01 … IT-15 `AccountControllerIntegrationTest`, IT-16 … IT-20 `TransactionControllerIntegrationTest`
sınıfındadır. 20 testten 19'u geçer. IT-05 yeni bir hata (**H-14**) yakalar: servis katmanı doğru
çalıştığı için bu hata kara kutu, beyaz kutu ve BDD testlerinde görünmez, yalnızca HTTP katmanında ortaya
çıkar.

### 6.2 Postman koleksiyonu

Koleksiyon `docs/postman/bankaccount.postman_collection.json`, ortam dosyası
`docs/postman/bankaccount.postman_environment.json` (`baseUrl`, `accountNumber`, `targetAccount`). Uygulama
yerelde (`mvn spring-boot:run`, `http://localhost:8080`) çalışırken Collection Runner ile sırayla çalıştırılır.

- Her istekte `pm.test(...)` ile en az bir doğrulama vardır: durum kodu, gövde alanları ve hata isteklerinde
  §7 hata formatı (`status`, `message`, `path`).
- API-01 ve API-02'de açılan hesapların numarası `pm.environment.set(...)` ile ortam değişkenine yazılır.
  Sonraki istekler `{{accountNumber}}` ve `{{targetAccount}}` ile bu numaraları kullanır.
- Klasör 1 (ana akış) yeşil olmalıdır. Klasör 2 bilinen hataları API üzerinden doğrular: testler
  gereksinimdeki **doğru** davranışı bekler, bu yüzden kırmızı olmaları hatanın varlığını gösterir.

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod | Sonuç |
|---------|-------|----------|--------------|-----------------|-------|
| API-01 | POST | `/api/accounts` (STANDARD, 1000) | 201 | 201 | ✔ |
| API-02 | POST | `/api/accounts` (PREMIUM, bakiye yok) | 201 | 201 | ✔ |
| API-03 | GET | `/api/accounts/{{accountNumber}}` | 200 | 200 | ✔ |
| API-04 | GET | `/api/accounts` | 200 | 200 | ✔ |
| API-05 | POST | `/{{accountNumber}}/deposit` (500) | 200 | 200 | ✔ |
| API-06 | POST | `/{{accountNumber}}/withdraw` (200) | 200 | 200 | ✔ |
| API-07 | POST | `/api/transactions/transfer` (300) | 200 | 200 | ✔ |
| API-08 | GET | `/api/accounts/{{targetAccount}}` | 200 | 200 | ✔ |
| API-09 | GET | `/{{accountNumber}}/transactions` | 200 | 200 | ✔ |
| API-10 | GET | `/api/transactions/{{targetAccount}}` | 200 | 200 | ✔ |
| API-11 | POST | `/{{accountNumber}}/freeze` | 200 | 200 | ✔ |
| API-12 | POST | `/{{accountNumber}}/deposit` (FROZEN) | 409 | 409 | ✔ |
| API-13 | POST | `/{{accountNumber}}/unfreeze` | 200 | 200 | ✔ |
| API-14 | POST | `/{{accountNumber}}/withdraw` (5000) | 422 | 422 | ✔ |
| API-15 | POST | `/api/accounts` (boş ad) | 400 | 400 | ✔ |
| API-16 | POST | `/{{accountNumber}}/deposit` (bozuk JSON) | 400 | 400 | ✔ |
| API-17 | POST | `/0000000001/deposit` | 404 | 404 | ✔ |
| API-18 | GET | `/api/accounts/0000000001` [H-14] | 404 | beklenen gelmedi | ✘ H-14 |
| API-19 | POST | `/{{accountNumber}}/deposit` (0 TL) [H-02] | 400 | beklenen gelmedi | ✘ H-02 |
| API-20 | POST | `/api/accounts` (−100) [H-09] | 400 | beklenen gelmedi | ✘ H-09 |
| API-21 | POST | `/api/transactions/transfer` (aynı hesap) [H-05] | 400 | beklenen gelmedi | ✘ H-05 |
| API-22 | POST | `/{{accountNumber}}/close` (bakiye 1000) [H-07] | 409 | beklenen gelmedi | ✘ H-07 |

**Sonuç (14 Aralık 2026, Collection Runner, ortam "BankAccount Local"):** 22 istek, 40 doğrulama, 0 çalışma hatası, ortalama yanıt süresi 30 ms. Klasör 1'in 17 isteğindeki 35 doğrulamanın tamamı geçti. Klasör 2'nin 5 doğrulamasının tamamı beklendiği gibi kırmızı oldu; böylece H-02, H-05, H-07, H-09 ve H-14 API üzerinden de doğrulandı.

![Postman Runner sonucu (1/2)](img/postman-runner-1.png)

![Postman Runner sonucu (2/2)](img/postman-runner-2.png)

---

## 7. Performans Testi Sonuçları

Test planı `performans/bankaccount-yuk-testi.jmx` (Apache JMeter 5.6.3). Sonuçlar
`performans/sonuclar/yerel/` altındadır: ham sonuçlar `sonuc.csv`, JMeter HTML raporu `html-rapor/index.html`.
Test GUI'siz modda çalıştırıldı:

```
jmeter -n -t performans/bankaccount-yuk-testi.jmx -Jusers=50 -Jduration=60 -Jrampup=10 -Jthink=100 \
       -l performans/sonuclar/yerel/sonuc.csv -e -o performans/sonuclar/yerel/html-rapor
```

Hedef sunucu, kullanıcı sayısı ve süre `-J` parametreleriyle verilir (varsayılan `http://localhost:8080`).
Canlı servis için `-Jprotocol=https -Jhost=... -Jport=443 -Jprefix=/s/<TOKEN>` kullanılır; token plan
dosyasına yazılmaz.

### 7.1 Test planının yapısı

Thread grupları **sırayla** çalışır (`serialize_threadgroups`):

| Grup | Ne yapar |
|------|----------|
| 0 – Hazırlık (setUp) | 1 kullanıcı: ortak hesap (bakiye 0) ve transfer hesapları A, B (10.000'er TL) açılır; numaralar tüm gruplarla paylaşılır. |
| 1 – Senaryo A | **50 kullanıcı, 60 sn** (10 sn'de kademeli artış, istekler arası 100 ms düşünme süresi): **aynı** ortak hesaba 10 TL yatırma + bakiye sorgulama. Her 200 yanıtı sayılır. |
| 2 – Senaryo B | **50 kullanıcı, 60 sn**: **aynı iki hesap** arasında eşzamanlı 1 TL transfer (A→B ve B→A). |
| 3 – Kontrol (tearDown) | Bakiye tutarlılığı: (A) ortak bakiye = 10 × başarılı yatırma sayısı = SUCCESS kayıtlarının toplamı; (B) A + B = 20.000 (G-5). |

Her istekte durum kodu doğrulaması (Response Assertion), kontrol adımlarında Groovy ile tutarlılık
doğrulaması (JSR223 Assertion) vardır.

### 7.2 Sonuçlar (14 Aralık 2026, yerel sunucu)

| Senaryo | Kullanıcı Sayısı | İstek Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | 99p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|--------------|------------------------|----------|----------|-----------------------|--------|
| A1 Para yatırma | 50 | 12.605 | 3,30 | 5 | 7 | 210,4 | 0,01 |
| A2 Bakiye sorgulama | 50 | 12.582 | 1,95 | 3 | 6 | 210,6 | 0,00 |
| B1 Transfer A→B | 50 | 12.639 | 3,68 | 6 | 8 | 211,0 | 13,60 |
| B2 Transfer B→A | 50 | 12.617 | 3,68 | 6 | 8 | 211,0 | 13,40 |
| **Toplam** | 50 | **50.450** | **3,16** | **6** | **8** | **416,0** | **6,77** |

![JMeter HTML rapor özeti](img/jmeter-ozet.png)

**Tutarlılık kontrolleri (tearDown):**

| Kontrol | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------------|-------|
| Senaryo A: ortak hesap bakiyesi | 12.604 başarılı yatırma × 10 = **126.040 TL** (SUCCESS kayıt toplamı da 126.040) | **28.140 TL** | ✘ 97.900 TL (%78) kayıp |
| Senaryo B: A + B | **20.000 TL** | **19.988 TL** (A = 9.962, B = 10.026) | ✘ 12 TL kayıp |

### 7.3 Yorum

- **Darboğaz yok.** 50 eşzamanlı kullanıcıda ortalama yanıt süresi 3,16 ms, 90. persentil 6 ms, en kötü
  durumda 164 ms (tek seferlik, 12.600 kayıtlık işlem geçmişini döndüren kontrol isteği). Sistem saniyede
  416 isteği sorunsuz karşıladı. Yanıt süreleri test boyunca düz seyretti; yük arttıkça bozulma gözlenmedi.
  (Uygulama ve JMeter aynı makinede, bellek içi H2 veritabanıyla çalıştı; ağ gecikmesi yoktur.)
- **Eşzamanlılık ciddi bir hataya yol açtı (H-15).** Performans iyi, ancak **doğruluk** bozuluyor:
  - Senaryo A'da sunucuya ulaşan 12.604 yatırmanın tamamı `200 OK` aldı ve her biri için `SUCCESS` işlem kaydı oluştu, ama
    bakiyeye yansıyan para yalnızca %22'si. Kod bakiyeyi "oku → topla → yaz" şeklinde günceller
    (`account.setBalance(account.getBalance() + amount)`); kilit veya sürüm (`@Version`) kontrolü yoktur.
    Aynı anda okuyan iki istekten sonra yazan öncekinin güncellemesini ezer (**kayıp güncelleme**, *lost
    update*). Müşteriye "başarılı" denen para kaybolur (R-2.5).
  - Senaryo B'de iki hesabın toplamı değişti: para yok oldu (başka bir denemede 77 TL **oluştuğu** da
    gözlendi). Bu G-5'in (atomiklik) ihlalidir. Ayrıca transferlerin %13,5'i **500** döndü: veritabanı
    satır kilidi alınamadığında oluşan `CannotAcquireLockException` (JUnit testinde tespit edildi) hiçbir
    istisna işleyicisine uymadığı için "beklenmeyen sunucu hatası" olarak dönüyor. §7'ye göre 500 yalnızca
    beklenmeyen hatalar içindir.
- **Ölçüm notu:** İlk denemede düşünme süresi yoktu (kullanıcı başına art arda istek, ~5.700 istek/sn).
  Bu durumda JMeter tarafında `java.net.BindException` (Windows'ta istemci portlarının tükenmesi) hataları
  oluştu; bunlar uygulamanın değil test ortamının sınırıdır. Gerçekçi olması için kullanıcı başına istekler
  arasına 100 ms düşünme süresi eklendi; son çalıştırmada bu hata 50.450 istekte 1 kez görüldü.
- Hatanın tekrarlanabilir olması için ayrıca `EszamanliIslemTest` (JUnit, `@Tag("hata")`) yazıldı:
  20 iş parçacığı × 50 işlemde 1.000 başarılı yatırmaya karşın bakiye 1.260 TL (beklenen 10.000) çıktı;
  transferlerde toplam 19.996 TL çıktı ve 443 işlem `CannotAcquireLockException` ile reddedildi.

### 7.4 Canlı servis (15 Aralık 2026)

Aynı test planı, hiçbir değişiklik yapılmadan yalnızca sunucu parametreleriyle canlı servise karşı
çalıştırıldı (50 kullanıcı × 60 sn, 10 sn ramp-up, 100 ms düşünme süresi):

```
jmeter -n -t performans/bankaccount-yuk-testi.jmx -l sonuc.csv -e -o html-rapor \
       -Jprotocol=https -Jhost=lab.mykucukkara.com -Jport=443 -Jprefix=/s/<TOKEN>
```

Token yalnızca komut satırında verildi; `performans/sonuclar/canli/` altındaki çıktılarda geçtiği her
yer `<TOKEN>` ile değiştirildi.

| Senaryo | Kullanıcı Sayısı | İstek Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | 99p (ms) | Throughput (istek/sn) | Hata % |
|---------|------------------|--------------|------------------------|----------|----------|-----------------------|--------|
| A1 Para yatırma | 50 | 6.794 | 95,08 | 104 | 126 | 113,2 | 0,00 |
| A2 Bakiye sorgulama | 50 | 6.764 | 92,72 | 99 | 119 | 113,5 | 0,00 |
| B1 Transfer A→B | 50 | 6.701 | 97,84 | 106 | 173 | 111,7 | 3,81 |
| B2 Transfer B→A | 50 | 6.677 | 97,61 | 105 | 176 | 111,9 | 3,94 |
| **Toplam** | 50 | **26.943** | **95,8** | **103** | **148** | **220,8** | **1,93** |

![JMeter HTML rapor özeti, canlı servis](img/jmeter-canli-ozet.png)

| Kontrol | Beklenen | Gerçekleşen | Sonuç |
|---------|----------|-------------|-------|
| Senaryo A: ortak hesap bakiyesi | 6.794 başarılı yatırma × 10 = **67.940 TL** (SUCCESS kayıt toplamı da 67.940) | **43.910 TL** | ✘ 24.030 TL (%35) kayıp |
| Senaryo B: A + B | **20.000 TL** | **19.940 TL** (A = 9.979, B = 9.961) | ✘ 60 TL kayıp |

**Yerel ile canlı karşılaştırması:**

| Ölçüt | Yerel | Canlı | Yorum |
|-------|-------|-------|-------|
| Ort. yanıt süresi | 3,16 ms | 95,8 ms | Fark ağ gecikmesidir: canlıda en hızlı istek bile 84 ms (gidiş-dönüş süresi). Sunucunun kendi işlem süresi ikisinde de birkaç ms |
| 90p / 99p | 6 / 8 ms | 103 / 148 ms | 90p ortalamaya çok yakın: yanıt süreleri dağılmıyor, kuyruk birikmiyor |
| Throughput | 416 istek/sn | 220,8 istek/sn | Her kullanıcı bir yanıtı bekleyip sonra 100 ms düşündüğü için, yanıt 95 ms uzayınca kullanıcı başına istek sayısı yaklaşık yarıya iner. Yani düşüş sunucudan değil, istemci modelinden kaynaklanıyor |
| Transfer 500 oranı | %13,5 | %3,9 | İstekler ağ gecikmesiyle seyreldiği için aynı anda kilit çakışması daha az |
| Senaryo A kaybı | %78 | %35 | Daha az çakışma → daha az kayıp, ama hata **canlıda da kesin** |
| Senaryo B | 12 TL kayıp | 60 TL kayıp | Toplam para korunmuyor (G-5) |

**Yorum:**

- **Darboğaz yok.** 50 eşzamanlı kullanıcıda yanıt süreleri test boyunca düz kaldı (en kötü 345 ms, o da
  ilk istekte TLS bağlantısı kurulurken). Canlıda ölçülen sürenin neredeyse tamamı ağ gecikmesidir.
- **H-15 canlı serviste de doğrulandı.** Kayıp güncelleme yerel ortama özgü değil; uygulamanın kendi
  hatasıdır. Gecikme çakışmaları seyrelttiği için kayıp oranı düştü ama sıfıra inmedi.
- **Ölçüm notu (dürüstlük):** İlk canlı denemede Git Bash, `-Jprefix=/s/...` parametresini Windows yolu
  sanıp `S:/...` biçimine çevirdi; tüm istekler yanlış adrese gidip 404 aldı. Bu çalıştırma geçersiz
  sayılıp silindi, `MSYS_NO_PATHCONV=1` ile tekrarlandı. Tablodaki sonuçlar ikinci çalıştırmanındır.

**Canlı serviste hata doğrulaması:** Yük testinden sonra API'den denenebilen hatalar, her biri için yeni
hesap açılarak birkaç istekle (toplam ~40 istek) canlı serviste tekrar denendi:

| Hata | İstek | Beklenen | Canlı servis | Sonuç |
|------|-------|----------|--------------|-------|
| H-01 | 20.000 TL yatırma (limit aşımı), sonra işlem geçmişi | FAILED kaydı | Boş liste | ✘ tekrarlandı |
| H-02 | 0 TL yatırma | 400 | 200 | ✘ tekrarlandı |
| H-03 | FROZEN hesaptan 100 TL çekim | 409 | 200 | ✘ tekrarlandı |
| H-04 | FROZEN hedefe 100 TL transfer | 409 | 200 | ✘ tekrarlandı |
| H-05 | Aynı hesaba transfer | 400 | 200 | ✘ tekrarlandı |
| H-06 | FROZEN hesabı tekrar dondurma | 409 | 200 | ✘ tekrarlandı |
| H-07 | 1.000 TL bakiyeli hesabı kapatma | 409 | 200 | ✘ tekrarlandı |
| H-08 | 1.000 TL STANDARD hesapta faiz | 1.002,50 | 1.002,00 | ✘ tekrarlandı |
| H-09 | −100 TL başlangıç bakiyesi | 400 | 201 | ✘ tekrarlandı |
| H-10 | PREMIUM'dan 20.000 TL çekim | 200 | 422 | ✘ tekrarlandı |
| H-11 | 500 TL bakiyeden 500 TL çekim | 200 | 422 | ✘ tekrarlandı |
| H-14 | `GET /api/accounts/0000000001` | 404 | 200 | ✘ tekrarlandı |
| H-15 | JMeter Senaryo A ve B | Bakiye tutarlı | %35 kayıp, 60 TL kayıp | ✘ tekrarlandı |

H-12 (önceki günlerin çekimleri) ve H-13 (numara çakışması) API'den doğrulanamaz: biri tarihin
ilerlemesini, diğeri 9 milyarda bir olasılıklı çakışmayı gerektirir. Bunlar beyaz kutu testleriyle
kanıtlanmıştır (Bölüm 3).

---

## 8. CI/CD Pipeline

Pipeline (`.github/workflows/ci.yml`) `main` ve `develop` dallarına yapılan her push'ta GitHub
Actions'ta çalışır. Adımlar silinmedi; sırası:

| # | Adım | Ne yapar | Kırmızıya çevirir mi? |
|---|------|----------|-----------------------|
| 1 | Checkout, Java 17, Maven cache | Ortamı hazırlar | Evet |
| 2 | Checkstyle kontrolü | `mvn checkstyle:check`, biçim kuralları | **Evet** |
| 3 | Derleme | `mvn compile` | **Evet** |
| 4 | Testleri çalıştır | `mvn test -DexcludedGroups=hata`, hatayı yakalamayan tüm testler | **Evet** |
| 5 | Bulunan hata testleri | `mvn test -Dgroups=hata`, kırmızı olmaları beklenir (`continue-on-error`) | Hayır |
| 6 | Hata testleri özeti | Surefire XML'lerini sayıp Summary sayfasına yazar | Hayır |
| 7 | JaCoCo raporu + artefaktlar | `jacoco-report`, `surefire-reports`, `checkstyle-report` yüklenir | Hayır |

**Ekran görüntüsündeki çalışma:** commit `d37f091`, çalışma #10, süre 1 dk 10 sn, sonuç **Success**. Bu commit'ten
sonraki commit'ler (`5504b52`, `bc99947`, `82db6e1`, `7986e28`) yalnızca rapor, görsel ve performans sonuç
dosyalarını değiştirir; `src/` altında değişiklik yoktur.

![GitHub Actions çalışması](img/ci-pipeline.png)

| Test grubu | Ana testler (yeşil olmalı) | `@hata` testleri (kırmızı olmalı) |
|------------|---------------------------:|----------------------------------:|
| Kara kutu (`AccountServiceBlackBoxTest`) | 76 | 21 |
| Beyaz kutu (`AccountServiceWhiteBoxTest`) | 13 | 3 |
| TDD (`AccountSummaryTddTest`) | 3 | 0 |
| MockMvc (`AccountController…`, `TransactionController…`) | 19 | 1 |
| Eşzamanlılık (`EszamanliIslemTest`) | 0 | 2 |
| BDD (Cucumber senaryoları) | 46 | 15 |
| **Toplam** | **157 geçti, 0 kaldı** | **42 / 42 kırmızı** |

Summary sayfasındaki `@hata` özeti (adım 6'nın çıktısı):

> **Bulunan hata testleri (@hata)**
>
> - Toplam: **42**
> - Hatayı yakalayan (kırmızı): **42**
> - Geçen (hata artık yakalanmıyor olabilir): **0**

**Yorum:**

- Ana test adımı 157/157 yeşil olduğu için pipeline yeşildir; `-DexcludedGroups=hata` sayesinde
  kasıtlı hataları gösteren testler pipeline'ı kırmızıya çevirmez ama silinmez de.
- 42 `@hata` testinin **hepsi** kırmızı: her biri gerçekten bir hatayı yakalıyor. Bir gün geçen
  sayısı 0'dan büyük olursa ya hata düzeltilmiştir ya da test yanlış yazılmıştır; özet bunu ilk
  bakışta gösterir.
- Ekran görüntüsündeki "Annotations: 1 error / exit code 1" uyarısı adım 5'ten gelir: `@hata`
  testleri kırmızı olduğu için Maven 1 koduyla çıkar, `continue-on-error` bunu iş sonucuna
  yansıtmaz. Yani beklenen bir durumdur.
- İlk commit'ten bu yana **tüm pipeline çalışmaları yeşil** (Actions sekmesi). Checkstyle push'tan önce yerelde
  `mvn checkstyle:check` ile de çalıştırıldı; hiçbir push biçim ya da test hatasıyla kırmızıya düşmedi.

---

## 9. Bulunan Hatalar

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---------|----------|------------------------|---------------|
| H-01 | Reddedilen işlemler için FAILED işlem kaydı oluşturulmuyor | API (keşif), EP | Düşük |
| H-02 | 0 TL para yatırma kabul ediliyor | BVA, API (keşif) | Orta |
| H-03 | Dondurulmuş (FROZEN) hesaptan para çekme reddedilmiyor | EP, durum tablosu | Yüksek |
| H-04 | Transfer, hedef hesabın durumunu kontrol etmiyor (FROZEN ve CLOSED hedefe transfer yapılabiliyor) | Karar tablosu, statik analiz (PMD) | Yüksek |
| H-05 | Aynı hesaba transfer reddedilmiyor | Karar tablosu | Yüksek |
| H-06 | Zaten dondurulmuş hesap tekrar dondurulabiliyor | Durum geçişi | Yüksek |
| H-07 | Bakiyesi olan hesap kapatılabiliyor (ACTIVE ve FROZEN) | Durum geçişi | Kritik |
| H-08 | Aylık faiz kuruşa değil tam liraya yuvarlanıyor | Gereksinim örnek tablosu, statik analiz (SpotBugs) | Kritik |
| H-09 | Negatif başlangıç bakiyesi ile hesap açılabiliyor | BVA, EP | Yüksek |
| H-10 | PREMIUM hesaptan günlük limitin tamamı (20.000 TL) çekilemiyor | BVA | Orta |
| H-11 | Hesaptaki tam bakiye çekilemiyor | BVA | Orta |
| H-12 | Önceki günlerin çekimleri günlük limite sayılıyor | Beyaz kutu | Yüksek |
| H-13 | Hesap numarası benzersizliği garanti edilmiyor | Beyaz kutu | Yüksek |
| H-14 | Olmayan hesap sorgulanınca 404 yerine boş gövdeli 200 dönüyor | Entegrasyon (MockMvc) | Orta |
| H-15 | Eşzamanlı işlemlerde bakiye güncellemeleri kayboluyor (kayıp güncelleme); transferde para yok oluyor/oluşuyor, bir kısmı 500 dönüyor | Performans (JMeter), JUnit eşzamanlılık testi | Kritik |

> **Doğrulama durumu:** H-01 ve H-02 hem Postman (API) hem JUnit (servis katmanı) ile doğrulandı.
> H-02, H-05, H-07, H-09 ve H-14 ayrıca Postman koleksiyonunun 2. klasöründe (API-18 … API-22) API
> üzerinden doğrulandı (Bölüm 6.2); H-14 ayrıca MockMvc ile yakalandı (Bölüm 6.1). Diğerleri servis
> katmanında JUnit ile doğrulanmıştır. **Canlı serviste** H-12 ve H-13 dışındaki 13 hatanın tamamı
> tekrarlandı (Bölüm 7.4).
> Her hatanın yakalayan testi `@Tag("hata")` ile işaretlidir.

### H-01 — Reddedilen işlemlerde FAILED işlem kaydı oluşmuyor

| Alan | Değer |
|---|---|
| **Açıklama** | Var olan bir hesapta sayısal bir tutarla yapılan ve iş kuralı nedeniyle reddedilen yatırma/çekme denemeleri işlem geçmişine FAILED kaydı olarak yazılmıyor. |
| **İhlal edilen gereksinim** | R-2.7, R-3.8, §6 (dipnot ¹) |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) Reddedilecek bir işlem yap: `deposit` -5 TL (400), `deposit` 20.000 TL (422), `withdraw` 99.999 TL (422), ya da FROZEN hesaba `deposit` (409). 3) İşlem geçmişini sorgula (`GET /api/accounts/{no}/transactions`). |
| **Beklenen** | Her ret için DEPOSIT veya WITHDRAWAL tipinde FAILED kaydı; `balanceAfter` değişmemiş bakiye. |
| **Gerçekleşen** | Hiçbir ret sebebinde FAILED kaydı oluşmuyor; geçmiş boş kalıyor. Bakiye doğru şekilde korunuyor (G-4 sağlanıyor). Postman'de -5 TL, 99.999 TL çekme ve 20.000 TL yatırma ile de gözlendi. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.deposit_reddedilenDeneme_failedKaydiOlusmali`, `deposit_limitAsimi_failedKaydiOlusmali`, `deposit_dondurulmusHesap_failedKaydiOlusmali`, `withdraw_yetersizBakiye_failedKaydiOlusmali`; BDD: `para_cekme.feature` "Reddedilen çekim işlem geçmişine FAILED olarak yazılmalı" |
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
| **Yakalayan test** | `AccountServiceBlackBoxTest.withdraw_dondurulmusHesap_reddedilmeli`; BDD: `para_cekme.feature` "Dondurulmuş hesaptan para çekme reddedilmeli" |
| **Hangi teknikle bulundu** | Denklik Sınıfı (hesap durumu), durum tablosu (§4.3) |
| **Etki seviyesi** | Yüksek: yasaklı işleme izin veriliyor (iş kuralı atlanıyor) |

### H-04 — Transfer, hedef hesabın durumunu kontrol etmiyor

| Alan | Değer |
|---|---|
| **Açıklama** | Hedef hesap FROZEN ya da CLOSED iken transfer reddedilmiyor. Kaynak hesabın durumu ise doğru kontrol ediliyor (kaynak FROZEN testi geçti). |
| **İhlal edilen gereksinim** | R-4.3 ("her iki hesap da ACTIVE olmalıdır"), §4.3 (transfer alma ✘), §7 (409) |
| **Yeniden üretme adımları** | 1) A hesabı aç (1000 TL), B hesabı aç. 2) B'yi dondur (ya da bakiye 0 iken kapat). 3) `POST /api/transactions/transfer` A → B, 100 TL. |
| **Beklenen** | 409 Conflict; A'nın ve B'nin bakiyesi değişmez. |
| **Gerçekleşen** | İstisna fırlatılmadı, transfer reddedilmedi. Canlı serviste de istek `200 OK` ile kabul edildi (Bölüm 7.4). |
| **Yakalayan test** | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli`, `transfer_hedefKapali_reddedilmeli`; BDD: `transfer.feature` "Aktif olmayan hedef hesaba transfer reddedilmeli" (dondurulmuş ve kapalı satırları) |
| **Hangi teknikle bulundu** | Karar tablosu (kaynak durumu × hedef durumu); statik analizde PMD `UnusedFormalParameter` aynı kök nedeni gösterdi (Bölüm 1) |
| **Etki seviyesi** | Yüksek: yasaklı işleme izin veriliyor (iş kuralı atlanıyor) |

### H-05 — Aynı hesaba transfer reddedilmiyor

| Alan | Değer |
|---|---|
| **Açıklama** | Kaynak ve hedef aynı hesap olduğunda transfer reddedilmiyor. Bakiye değişmiyor (`transfer_ayniHesap_bakiyeKorunmali` geçti), yani para kaybı veya yoktan para oluşması yok. |
| **İhlal edilen gereksinim** | R-4.4, §7 (aynı hesaba transfer → 400) |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) `POST /api/transactions/transfer` gövde `fromAccount` = `toAccount` = hesap no, `amount` 100. |
| **Beklenen** | 400 Bad Request; bakiye 1000. |
| **Gerçekleşen** | İstisna fırlatılmadı; transfer kabul edildi. Bakiye 1000 kaldı. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli`; BDD: `transfer.feature` "Hesabın kendisine transfer reddedilmeli" |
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
| **Yakalayan test** | `AccountServiceBlackBoxTest.hesap_dondurulmusHesapTekrarDondurma_reddedilmeli`; BDD: `hesap_durumu.feature` "İzin verilmeyen durum geçişi reddedilmeli" (FROZEN + dondurma satırı) |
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
| **Yakalayan test** | `AccountServiceBlackBoxTest.hesap_aktifHesapBakiyeliKapatma_reddedilmeli`, `hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli`; BDD: `hesap_durumu.feature` "İzin verilmeyen durum geçişi reddedilmeli" (ACTIVE ve FROZEN + kapatma, bakiye 500 satırları) |
| **Hangi teknikle bulundu** | Durum geçiş testi (§4.2 tablosunun 4. ve 8. satırları) |
| **Etki seviyesi** | Kritik: para kaybı (müşterinin bakiyesi erişilemez hesapta kalıyor) |

### H-08 — Aylık faiz tam liraya yuvarlanıyor

| Alan | Değer |
|---|---|
| **Açıklama** | Faiz kuruşa (2 ondalık) yuvarlanması gerekirken tam liraya yuvarlanıyor. Faizi zaten tam lira çıkan örneklerde (12.000 TL, 0 TL) sonuç doğru, kuruşlu çıkan her örnekte yanlış. |
| **İhlal edilen gereksinim** | R-8.3, R-8.4, R-8.5 |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (1000 TL). 2) `POST /api/accounts/{no}/interest`. 3) Bakiye ve işlem geçmişini sorgula. |
| **Beklenen** | Faiz 2,50 TL; yeni bakiye 1.002,50; INTEREST kaydında amount 2,50. |
| **Gerçekleşen** | Faiz 2,00 TL; yeni bakiye 1.002,00; INTEREST kaydında amount 2,00. PREMIUM 1.000 TL: beklenen 1.004,17, gerçekleşen 1.004,00. PREMIUM 2.500,50 TL: beklenen 2.510,92, gerçekleşen 2.510,50. STANDARD 100 TL: beklenen faiz 0,25 (bakiye 100,25), gerçekleşen faiz 0 (bakiye 100,00); bakiye tamsayıya çevrildiği için küçük bakiyelerde faiz tamamen siliniyor. |
| **Yakalayan test** | `AccountServiceBlackBoxTest.interest_kurusluFaiz_dogruHesaplanmali` (3 satır), `interest_basarili_interestKaydiOlusur`; beyaz kutu: `AccountServiceWhiteBoxTest.calculateInterest_kucukBakiye_faizSifirOlmamali`; BDD: `faiz.feature` "Aylık faiz gereksinimdeki örnek tabloyla aynı hesaplanmalı" (kuruşlu 3 satır) |
| **Hangi teknikle bulundu** | Gereksinim §5.8 örnek tablosu (beklenen değer doğrudan belgeden); sebebi beyaz kutuda kod incelemesiyle doğrulandı (tamsayı bölmesi); statik analizde SpotBugs `ICAST_IDIV_CAST_TO_DOUBLE` aynı satırı işaretledi (Bölüm 1) |
| **Etki seviyesi** | Kritik: yanlış bakiye; müşteri aleyhine kuruş kaybı |

### H-09 — Negatif başlangıç bakiyesiyle hesap açılabiliyor

| Alan | Değer |
|---|---|
| **Açıklama** | `initialBalance` negatif olduğunda hesap reddedilmiyor. Hata yalnızca sınırda değil: hem -0,01 hem -100 kabul ediliyor, yani tüm negatif değerler. |
| **İhlal edilen gereksinim** | R-1.4, §7 (negatif başlangıç bakiyesi → 400) |
| **Yeniden üretme adımları** | `POST /api/accounts` gövde `{"ownerName":"Test","accountType":"STANDARD","initialBalance":-100}` |
| **Beklenen** | 400 Bad Request; hesap oluşmaz. |
| **Gerçekleşen** | Servis katmanında istisna fırlatılmadı, negatif bakiyeli hesap oluştu. API'de de `400` yerine `201 Created` döndü (Postman API-20, canlı servis Bölüm 7.4). |
| **Yakalayan test** | `AccountServiceBlackBoxTest.createAccount_negatifBaslangicBakiyesi_reddedilmeli` (-0,01), `createAccount_negatifBaslangicBakiyesi_buyukDeger_reddedilmeli` (-100); BDD: `hesap_acma.feature` "Negatif başlangıç bakiyesiyle hesap açılmamalı" |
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
| **Yakalayan test** | `AccountServiceBlackBoxTest.gunlukLimit_premium_tam20000_cekilebilmeli`; BDD: `para_cekme.feature` "Günlük limitin tamamı tek seferde çekilebilmeli" (PREMIUM satırı) |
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
| **Yakalayan test** | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli`; BDD: `para_cekme.feature` "Bakiyeyi aşmayan çekim kabul edilmeli" (tam bakiye satırı) |
| **Hangi teknikle bulundu** | Sınır Değer Analizi (üst sınır: bakiye) |
| **Etki seviyesi** | Orta: sınır değerde yanlış davranış ve yanlış hata kodu |

### H-12 — Önceki günlerin çekimleri günlük limite sayılıyor

| Alan | Değer |
|---|---|
| **Açıklama** | Günlük çekim limiti hesaplanırken yalnızca o günün çekimleri değil, hesabın geçmişteki tüm başarılı çekimleri toplanıyor. Bir hesap, toplam çekimi limite ulaştıktan sonra sonraki günlerde de çekim yapamıyor. |
| **İhlal edilen gereksinim** | G-6 ("Gün" 00:00:00 – 23:59:59), Bölüm 3 ("Önceki günlerin çekimleri limite dahil edilmez. Her gün limit sıfırlanır.") |
| **Yeniden üretme adımları** | 1) STANDARD hesap aç (20.000 TL). 2) Dün tarihli 4.000 TL'lik başarılı bir WITHDRAWAL kaydı oluştur (testte `TransactionRepository` ile zaman damgası bir gün geriye çekildi). 3) Bugün 2.000 TL çek. |
| **Beklenen** | Bugünün toplamı 2.000 ≤ 5.000, çekim başarılı; bakiye 18.000. |
| **Gerçekleşen** | `LimitExceededException`: "Günlük çekim limiti aşıldı: 5000.0 TL" (4.000 + 2.000 = 6.000 toplandı). |
| **Yakalayan test** | `AccountServiceWhiteBoxTest.withdraw_dunkuCekimlerGunlukLimiteSayilmamali` |
| **Hangi teknikle bulundu** | Beyaz kutu (kod incelemesi: `getDailyWithdrawalTotal` tarih almıyor). Gerçek bir gün beklenemeyeceği için başlangıç verisi doğrudan veritabanına yazılarak zaman kontrol edildi |
| **Etki seviyesi** | Yüksek: iş kuralı yanlış uygulanıyor; müşteri haklı çekimi yapamıyor |

### H-13 — Hesap numarası benzersizliği garanti edilmiyor

| Alan | Değer |
|---|---|
| **Açıklama** | Hesap numarası rastgele üretiliyor ancak aynı numaranın daha önce verilip verilmediği kontrol edilmiyor; `accountNumber` sütununda `unique` kısıtı da yok. Rastgele sayı çakışırsa iki hesap aynı numarayı alıyor. |
| **İhlal edilen gereksinim** | R-1.5 ("Hiçbir koşulda (eşzamanlı istekler dahil) iki hesap aynı numarayı almamalıdır"), §2.1 |
| **Yeniden üretme adımları** | Testte rastgele sayı üreticisi aynı tohumla (`Random(42)`) iki kez kurularak çakışma zorlandı; ardından iki hesap açıldı. |
| **Beklenen** | İki hesabın numaraları farklı. |
| **Gerçekleşen** | İki hesap aynı numarayı aldı (`6867200891`); hata fırlatılmadı. |
| **Yakalayan test** | `AccountServiceWhiteBoxTest.createAccount_ayniRastgeleSayiUretilirse_numaraCakismamali` |
| **Hangi teknikle bulundu** | Beyaz kutu (kod incelemesi: `generateAccountNumber` kontrolsüz; `Account` sütununda `unique` yok) |
| **Etki seviyesi** | Yüksek: iş kuralı (benzersizlik) garanti edilmiyor; iki hesap aynı numarayı paylaşırsa o numaraya yapılan işlemlerin hangi hesaba gideceği belirsiz kalır (çakışma sonrası davranış ayrıca doğrulanmadı). Olasılık düşük olsa da gereksinim "hiçbir koşulda" diyor |

### H-14 — Olmayan hesap sorgulanınca 404 yerine boş gövdeli 200 dönüyor

| Alan | Değer |
|---|---|
| **Açıklama** | `GET /api/accounts/{accountNumber}` var olmayan bir hesap için `404 Not Found` ve §7 formatında hata gövdesi yerine `200 OK` ve boş gövde döndürüyor. İstemci, isteğin başarılı olduğunu sanıp boş yanıtı işlemeye çalışır. |
| **İhlal edilen gereksinim** | §7 ("Hesap bulunamadı → `404 Not Found`", hata gövdesi formatı), `API.md` (GET hesap bilgisi, Hatalar: `404`) |
| **Yeniden üretme adımları** | `GET /api/accounts/0000000001` (§2.1'e göre 0 ile başlayan numara hiç üretilmediği için bu hesap kesinlikle yoktur). |
| **Beklenen** | `404`, gövde `{"status":404,"error":"Not Found",...,"path":"/api/accounts/0000000001"}` |
| **Gerçekleşen** | `200`, gövde boş |
| **Yakalayan test** | `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli` (IT-05) |
| **Hangi teknikle bulundu** | Entegrasyon testi (MockMvc). Kök neden kod incelemesiyle doğrulandı: `AccountController.getAccount` metodu `findAccount(...)` sonucunu `.orElse(ResponseEntity.ok(null))` ile karşılıyor; `AccountNotFoundException` fırlatılmadığı için `GlobalExceptionHandler` devreye girmiyor. Aynı olmayan hesapla `/deposit`, `/transactions` ve `/transfer` doğru şekilde 404 döndürüyor, çünkü bunlar servisteki `getAccount(...)` üzerinden istisna fırlatıyor. |
| **Etki seviyesi** | Orta: veri bozulmuyor, ancak API sözleşmesi ihlal ediliyor; istemciler "hesap yok" durumunu ayırt edemiyor |

### H-15 — Eşzamanlı işlemlerde kayıp güncelleme

| Alan | Değer |
|---|---|
| **Açıklama** | Aynı hesaba aynı anda yapılan işlemlerde bakiye güncellemeleri birbirini eziyor. Yatırmalar `200 OK` ve `SUCCESS` kaydı alıyor ama bakiyeye yansımıyor. İki hesap arasında eşzamanlı transferlerde toplam para değişiyor; bir kısmı `500` ile dönüyor. |
| **İhlal edilen gereksinim** | R-2.5 (yeni bakiye = eski bakiye + amount), R-4.6, G-5 (transfer atomikliği), §7 (500 yalnızca beklenmeyen hatalar için). Kayıtlar ile bakiye arasındaki tutarsızlık, işlem geçmişinin güvenilirliğini de bozuyor. |
| **Yeniden üretme adımları** | (1) JMeter: `performans/bankaccount-yuk-testi.jmx`, 50 kullanıcı × 60 sn aynı hesaba 10 TL yatırma; aynı iki hesap arasında iki yönlü 1 TL transfer. (2) JUnit: `EszamanliIslemTest`, 20 iş parçacığı × 50 işlem. |
| **Beklenen** | Bakiye = 10 × başarılı yatırma sayısı; A + B = 20.000 TL; işlem ya başarılı olur ya da §7'deki kodlardan biriyle reddedilir. |
| **Gerçekleşen** | JMeter: 12.604 başarılı yatırma, beklenen 126.040 TL, bakiye **28.140 TL**; transfer sonrası A + B = **19.988 TL**; transferlerin %13,5'i **500**. JUnit: 1.000 başarılı yatırma, bakiye **1.260 TL**; A + B = 19.996 TL, 443 transfer `CannotAcquireLockException`. |
| **Yakalayan test** | `EszamanliIslemTest.deposit_eszamanli_hicbirYatirmaKaybolmamali`, `EszamanliIslemTest.transfer_eszamanliIkiYonlu_toplamParaKorunmali`; JMeter planındaki tearDown kontrolleri |
| **Hangi teknikle bulundu** | Performans/yük testi (JMeter tearDown'daki tutarlılık kontrolleri). Kök neden kod incelemesiyle doğrulandı: `deposit`, `withdraw`, `transfer` bakiyeyi `setBalance(getBalance() ± amount)` ile okuyup yazıyor; `Account`'ta `@Version` (iyimser kilit) veya `SELECT ... FOR UPDATE` (kötümser kilit) yok. Kilit alınamadığında oluşan `CannotAcquireLockException` için `GlobalExceptionHandler`'da eşleme olmadığından 500 dönüyor. |
| **Etki seviyesi** | Kritik: müşteriye "başarılı" denen para kayboluyor, transferde para yok oluyor veya yoktan oluşuyor. Gerçek bir bankada en ağır hata türü |

### Doğru çalıştığı gözlenen davranışlar

| Alan | Gözlem |
|---|---|
| Yatırma limitleri | STANDARD (10.000) ve PREMIUM (50.000) için sınırın altı, sınır ve üstü doğru; tür bazlı limit doğru ayrışıyor |
| Günlük çekim limiti | STANDARD için doğru. Transferler ve başarısız denemeler limite sayılmıyor (R-4.8, Bölüm 3) |
| Durum geçişleri | §4.2'nin 11 satırından 8'i doğru çalışıyor (ST-01, 02, 03, 06, 07, 09, 10, 11); 3'ü hatalı (ST-04, 05, 08) |
| Transfer atomikliği | Hedef hesap yoksa kaynaktan para düşmüyor (G-5); yetersiz bakiyede iki bakiye de korunuyor |
| Hesap açma | Ad, tür doğrulamaları, bakiye varsayılanı, ACTIVE durum doğru; numara 10 haneli ve 0 ile başlamıyor (benzersizlik garanti edilmiyor, bkz. H-13) |
| İşlem geçmişi | Sıralama, boş liste, durumdan bağımsız sorgulama doğru |
| Faiz | FROZEN/CLOSED hesapta reddi doğru; formül tam lira sonuçlarında doğru |

---

## 10. Sonuç ve Değerlendirme

Toplam **15 hata** bulundu: 3 kritik (H-07, H-08, H-15), 7 yüksek, 4 orta, 1 düşük. Hepsinin
yakalayan testi `@hata` etiketli ve CI'da kırmızı (Bölüm 8).

### 10.1 Hangi teknik hangi tür hatayı buldu?

| Teknik | Bulduğu hatalar | Bulduğu hata türü |
|--------|-----------------|-------------------|
| Denklik sınıfı (EP) | H-01, H-03, H-09 | Geçersiz sınıfın kabul edilmesi (negatif bakiye, FROZEN hesaptan çekim), eksik kayıt |
| Sınır değer analizi (BVA) | H-02, H-09, H-10, H-11 | `<` / `<=` karışıklığı: sınırın kendisinin yanlış tarafta kalması |
| Karar tablosu | H-04, H-05, H-10 | Koşul **birleşimlerinin** atlanması (hedef durumu, aynı hesap); hesap türü × tutar tablosunda PREMIUM limit satırı |
| Durum geçişi | H-03, H-06, H-07 | Yasak geçişlere izin verilmesi (FROZEN→FROZEN, bakiyeli kapatma) |
| Gereksinim örnek tablosu | H-08 | Hesaplama/yuvarlama hatası |
| Beyaz kutu (kod + kapsama) | H-12, H-13 | Kara kutuda görünmeyen gizli durum: tarih filtresi, rastgele numara çakışması |
| Statik analiz | H-04, H-08 (kök neden) | Kullanılmayan parametre, tam sayı bölmesi; kod çalıştırılmadan |
| BDD | H-01, H-03 … H-11 (10 hata) | Yeni hata bulmadı; bulunanları iş diliyle, gereksinim sahibinin okuyabileceği biçimde belgeledi |
| Entegrasyon (MockMvc, Postman) | H-14; H-02, H-05, H-07, H-09 API'de doğrulandı | Katmanlar arası hata: servis doğru, HTTP yanıtı yanlış |
| Performans (JMeter) | H-15 | Eşzamanlılık: kayıp güncelleme, para kaybı |

### 10.2 Yalnızca belirli bir teknikle bulunabilen hatalar

- **H-12 ve H-13 → yalnızca beyaz kutu.** H-12 dünkü çekimlerin bugüne sayılmasıdır; testte tarih
  ilerletilemediği için kara kutudan görünmez, `getDailyWithdrawalTotal`'ı okuyunca görülür. H-13 ise
  iki hesap arasında yaklaşık 9 milyarda bir olasılıklı çakışmadır; rastgele denemeyle yakalanmaz, kodda kontrolün **olmadığını**
  görmek gerekir.
- **H-14 → yalnızca entegrasyon testi.** Servis katmanı doğru çalışır (`findAccount` boş `Optional`
  döner); hata controller'daki `orElse(ok(null))` satırındadır. Servisi doğrudan çağıran birim
  testlerinin hiçbiri HTTP durum koduna bakmadığı için bunu göremez.
- **H-15 → yalnızca performans/eşzamanlılık testi.** Diğer bütün testler istekleri sırayla gönderir;
  sırayla gönderilen isteklerde kayıp güncelleme hiç oluşmaz. Hata ancak aynı hesaba **aynı anda**
  istek geldiğinde ortaya çıkar. Projenin en ağır hatasının (para kaybı) en son teknikle bulunması
  dikkat çekicidir.
- **H-08 → örnek tablo olmadan zor.** Faizi tam lira çıkan bakiyelerde (12.000 TL) sonuç doğrudur;
  yalnızca kuruşlu sonuç beklenen bir örnekle karşılaştırınca hata görünür.

Genel gözlem: kara kutu teknikleri **kuralların yanlış yazılmasını** (sınır, koşul, durum), beyaz
kutu **gizli durumu**, entegrasyon **katmanlar arası** uyumsuzluğu, performans testi **zamanlama**
hatalarını buluyor. Hiçbir teknik tek başına yetmiyor; 15 hatanın 4'ü (H-12, H-13, H-14, H-15) kara kutu
aşaması bittikten sonra, başka tekniklerle bulundu.

### 10.3 Projeye yeniden başlasaydım

1. **Eşzamanlılık testini en başa alırdım.** En kritik hata (H-15) en sona kaldı. Para hesaplayan bir
   sistemde "aynı hesaba aynı anda 2 istek" testi kara kutu aşamasında bile yazılabilirdi.
2. **Statik analizi (PMD/SpotBugs) ilk gün çalıştırırdım.** İki dakikada H-04 ve H-08'in kök nedenini
   gösteriyorlar; kara kutu testlerine nereden bakacağımı önceden söylerlerdi.
3. **Test verisini baştan merkezileştirirdim.** Her testte yeni hesap açma kuralı doğru ama hesap açma
   kodu birkaç sınıfta tekrarlandı; ortak bir yardımcı sınıf (test fixture) daha az tekrar demek.
4. **Rapor tablolarını testlerle birlikte doldururdum.** Satır numaraları TDD'den sonra kaydı ve
   Bölüm 3.3'ü sonradan düzeltmek zorunda kaldım.
5. **Canlı servisi erken kullanırdım.** Yerel ve canlı ortam farkı (ağ gecikmesi, canlı örneğin ~180 dakika
   sonra kapanması) son günlere bırakılınca risk oluşturuyor.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

**Repo:** https://github.com/GlaV1/bil002-selenium-cucumber-24010903100
(Java 17, Maven, Selenium 4.27, Cucumber 7.18, JUnit 5; feature dosyaları Türkçe Gherkin, `# language: tr`)

## K2.1 Seçilen Uygulama

- **Site:** https://the-internet.herokuapp.com

- **Neden seçildi:**
  - Test otomasyonu alıştırması için yapılmış, herkese açık ve kararlı bir site; CAPTCHA, 2FA veya ödeme yok.
  - Giriş için yalnızca sitenin kendi demo hesabı (`tomsmith` / `SuperSecretPassword!`, giriş sayfasında yazılı)
    kullanılır.
  - **Dynamic Loading** sayfaları, içeriği geç gelen bir arayüzde açık beklemenin (explicit wait) gerekliliğini
    doğrudan gösterir.
  - Birbirinden farklı üç işlev sunar.
- **Test edilen akışlar:**

  1. Giriş ve oturum: `/login` → `/secure` → çıkış, geçersiz giriş, yetkisiz erişim
  2. Dinamik içerik: `/dynamic_loading/1` (gizli eleman) ve `/dynamic_loading/2` (sonradan eklenen eleman)
  3. Açılır menü: `/dropdown`

## K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|-----------------|---------------:|-----------------|-------------------|---------------|
| `giris.feature` | 4 (8 çalıştırma) | 2 pozitif / 6 negatif | ✔ 5 satır | Geçerli giriş; geçersiz giriş (kayıtsız kullanıcı, yanlış şifre, büyük harf, boş şifre, iki alan boş); çıkış; giriş yapmadan `/secure` erişimi |
| `dinamik_yukleme.feature` | 3 (4 çalıştırma) | 2 pozitif / 2 negatif | ✔ 2 satır | Başlat'tan sonra "Hello World!" yüklenir (iki örnek); başlatmadan önce metin görünmez (1. örnekte gizli, 2. örnekte DOM'da yok) |
| `acilir_menu.feature` | 3 (4 çalıştırma) | 4 pozitif | ✔ 2 satır | Başlangıçta seçim yok ve 3 seçenek; Option 1 / Option 2 seçimi; seçimi değiştirme |
| **Toplam** | **10 (16 çalıştırma)** | **8 / 8** | **3** | |

"Senaryo sayısı" dosyada yazılı `Senaryo` / `Senaryo taslağı` sayısıdır; parantez içindeki sayı, `Örnekler`
satırlarıyla birlikte çalışan senaryo sayısıdır. Pozitif/negatif sayımı çalıştırma bazındadır.

Geçersiz giriş satırları denklik sınıfı mantığıyla seçildi (geçerli ad + yanlış şifre, geçersiz ad, boş alan,
harf duyarlılığı). Beklenen mesajlar yazılmadan önce sitede tek tek denenip doğrulandı.

## K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|-------------|----------------------------------|
| `BasePage` (soyut) | Tüm sayfaların atası. `WebDriverWait` (10 sn) ve bekleyen yardımcılar: `gorunurBekle`, `tikla`, `yaz`, `metin`; sitenin her sayfasındaki bildirim kutusu (`#flash`) |
| `LoginPage` | `/login`: kullanıcı adı, şifre, giriş düğmesi, başlık; `ac()`, `girisYap()`, `acikMi()` |
| `SecureAreaPage` | `/secure`: başlık, çıkış bağlantısı; `acikMi()`, `cikisYap()`, `dogrudanGit()` |
| `DynamicLoadingPage` | `/dynamic_loading/{1,2}`: Start düğmesi, yükleme çubuğu, sonuç; `baslat()`, `sonucuBekleVeOku()`, `sonucDomdaVarMi()` |
| `DropdownPage` | `/dropdown`: `<select>` (Selenium `Select`); `sec()`, `seciliSecenek()`, `secenekSayisi()` |

- Locator'lar (`By.id`, `By.cssSelector`) yalnızca page sınıflarında `private static final` alan olarak durur.
  Adım tanımlarında (`GirisAdimlari`, `DinamikYuklemeAdimlari`, `AcilirMenuAdimlari`) hiç locator yoktur.
- Yardımcı sınıflar: `TarayiciYonetici` (Chrome'u açar/kapatır, headless ayarı), `Hooks` (`@Before`: her
  senaryoda temiz tarayıcı; `@After`: başarısız senaryoda ekran görüntüsü, ardından tarayıcıyı kapatma),
  `CucumberTestRunner` (`@Suite` + `@SelectClasspathResource("features")`).

## K2.4 Bekleme (Wait) Stratejisi

- `Thread.sleep` hiçbir yerde yoktur. Örtük bekleme bilerek kapatıldı (`implicitlyWait(Duration.ZERO)`), çünkü
  açık bekleme ile karışınca bekleme süreleri öngörülemez olur.
- Tüm beklemeler `BasePage`'deki tek `WebDriverWait` (en fazla 10 sn) üzerinden yapılır:

| Nerede | Koşul (`ExpectedConditions`) | Neden |
|--------|------------------------------|-------|
| Her eleman okuma/yazma (`gorunurBekle`, `yaz`, `metin`) | `visibilityOfElementLocated` | Eleman DOM'da olsa da görünmeden kullanılmasın |
| Her tıklama (`tikla`) | `elementToBeClickable` | Görünür ama henüz etkin olmayan düğmeye tıklanmasın |
| `SecureAreaPage.acikMi()` | `urlContains("/secure")` | Giriş sonrası yönlendirme bitmeden kontrol yapılmasın |
| `DynamicLoadingPage.sonucuBekleVeOku()` | `invisibilityOfElementLocated(#loading)`, sonra `metin()` üzerinden `visibilityOfElementLocated(#finish h4)` | Yükleme yaklaşık 5 sn sürer; sabit bekleme ya gereksiz yavaşlatır ya da süre yetmezse testi rastgele kırmızı yapar |

- "Eleman olmamalı" kontrollerinde beklemeden `findElements(...)` kullanıldı; boş liste döndürür, istisna fırlatmaz.

## K2.5 Karşılaşılan Sorunlar ve Çözümler

| Sorun | Belirti | Çözüm |
|-------|---------|-------|
| Koşucu bulunamadı | `mvn test` → BUILD SUCCESS ama **0 test** | Surefire varsayılan olarak yalnızca `*Test` adlı sınıfları arar; `pom.xml`'e `<include>**/CucumberTestRunner.java</include>` eklendi |
| Geç gelen içerik (dinamik yükleme) | Sonuç elemanı hemen yok ya da gizli | `invisibilityOfElementLocated` + `visibilityOfElementLocated` ile açık bekleme |
| Olmayan elemanı kontrol etmek | `findElement` olmayan elemanda `NoSuchElementException` fırlatır | `findElements(...).isEmpty()` |
| Bildirim metnine karışan "×" | `getText()` kapatma işaretini de döndürüyor | Yalnızca ilk satır alındı |
| Tekrarlanan locator | `#flash` iki sayfada ayrı tanımlıydı | `BasePage`'e taşındı |
| Testin gerçekten doğruladığından emin olmak | Tüm senaryolar ilk seferde yeşil | Bir beklenen mesaj bilerek bozuldu: senaryo `expected: <Yanlis beklenen mesaj> but was: <You logged into a secure area!>` ile kırmızı oldu, ekran görüntüsü `target/ekran-goruntuleri/` altına kaydedildi; değişiklik geri alındı |

## K2.6 Çalıştırma Sonucu

```
mvn test -Dheadless=true
[INFO] Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

![Cucumber HTML raporu](img/kisim2-cucumber-raporu.png)

- Yerelde (Windows 11, Chrome) ve GitHub Actions'ta (Ubuntu, headless Chrome) **16/16 senaryo geçti**.
- Cucumber HTML raporu repoda `docs/cucumber-raporu.html` olarak duruyor; her push'ta CI tarafından da
  artefakt olarak üretiliyor.
- Bonus maddeler: başarısız senaryoda ekran görüntüsü (`Hooks`), `-Dheadless=true` parametresi, GitHub
  Actions iş akışı (`.github/workflows/ui-testleri.yml`, README'de durum rozeti), Cucumber HTML raporu.

