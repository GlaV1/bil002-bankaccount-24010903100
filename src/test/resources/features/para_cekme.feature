# Gereksinimler §5.3 (R-3.1 – R-3.8) ve §3 (günlük çekim limitleri)
# Adım tanımları: OrtakAdimlar.java, ParaCekmeAdimlari.java

Feature: Para Çekme
  Müşteri, hesabındaki parayı kurallara uygun şekilde çekebilmek istiyor

  # R-3.6, R-3.7
  Scenario: Geçerli miktarda para çekme
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan 300 TL çekilir
    Then bakiye 700 TL olmalı
    And işlem geçmişinde SUCCESS durumunda WITHDRAWAL kaydı bulunmalı

  # R-3.4: bakiyenin tamamı çekilebilir (sınır değer analizi)
  Scenario Outline: Bakiyeyi aşmayan çekim kabul edilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan <tutar> TL çekilir
    Then bakiye <kalan> TL olmalı

    Examples: Bakiyenin altındaki tutarlar
      | tutar  | kalan  |
      | 0.01   | 999.99 |
      | 999.99 | 0.01   |

    @hata
    Examples: Tam bakiye (H-11)
      | tutar | kalan |
      | 1000  | 0     |

  # R-3.4: bakiyeden fazla çekim reddedilir, R-3.8 / G-4: bakiye değişmez
  Scenario: Bakiyeden fazla çekim reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan 1000.01 TL çekilmeye çalışılır
    Then işlem "yetersiz bakiye" hatasıyla reddedilmeli
    And bakiye değişmemeli

  # R-3.2: tutar kesinlikle sıfırdan büyük olmalı
  Scenario Outline: Sıfır ve negatif tutar reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "geçersiz tutar" hatasıyla reddedilmeli
    And bakiye değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -50   |

  # §3: günlük limit kapsayıcıdır (STANDARD 5.000 TL, PREMIUM 20.000 TL)
  Scenario Outline: Günlük limitin tamamı tek seferde çekilebilmeli
    Given aktif bir <tur> hesap mevcut ve bakiyesi 30000 TL
    When hesaptan <limit> TL çekilir
    Then bakiye <kalan> TL olmalı

    Examples:
      | tur      | limit | kalan |
      | STANDARD | 5000  | 25000 |

    @hata
    Examples: PREMIUM tam limit (H-10)
      | tur     | limit | kalan |
      | PREMIUM | 20000 | 10000 |

  # §3: günlük limiti bir kuruş aşan çekim reddedilir
  Scenario Outline: Günlük limiti aşan çekim reddedilmeli
    Given aktif bir <tur> hesap mevcut ve bakiyesi 30000 TL
    When hesaptan <tutar> TL çekilmeye çalışılır
    Then işlem "limit aşımı" hatasıyla reddedilmeli
    And bakiye değişmemeli

    Examples:
      | tur      | tutar    |
      | STANDARD | 5000.01  |
      | PREMIUM  | 20000.01 |

  # §3: aynı gün yapılan çekimler toplanır
  Scenario: Aynı gündeki çekimlerin toplamı limiti aşamaz
    Given aktif bir STANDARD hesap mevcut ve bakiyesi 30000 TL
    And hesaptan 3000 TL çekilir
    When hesaptan 2000.01 TL çekilmeye çalışılır
    Then işlem "limit aşımı" hatasıyla reddedilmeli
    And bakiye 27000 TL olmalı

  # R-3.3, §4.3: dondurulmuş hesaptan çekim yapılamaz
  @hata
  Scenario: Dondurulmuş hesaptan para çekme reddedilmeli (H-03)
    Given dondurulmuş bir hesap mevcut ve bakiyesi 500 TL
    When hesaptan 100 TL çekilmeye çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And bakiye değişmemeli

  # R-3.8, §6: reddedilen çekim için FAILED kaydı oluşur
  @hata
  Scenario: Reddedilen çekim işlem geçmişine FAILED olarak yazılmalı (H-01)
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesaptan 5000 TL çekilmeye çalışılır
    Then işlem reddedilmeli
    And işlem geçmişinde FAILED durumunda WITHDRAWAL kaydı bulunmalı
