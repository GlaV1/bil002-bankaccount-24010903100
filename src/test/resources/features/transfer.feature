# Gereksinimler §5.4 (R-4.1 – R-4.8)
# Adım tanımları: OrtakAdimlar.java, TransferAdimlari.java, ParaCekmeAdimlari.java
# "hesap" = parayı gönderen (kaynak) hesap, "hedef hesap" = parayı alan hesap

Feature: Hesaplar Arası Transfer
  Müşteri, hesabındaki parayı başka bir hesaba kurallara uygun şekilde göndermek istiyor

  # R-4.6, R-4.7: kaynaktan düşülür, hedefe eklenir, iki hesaba da TRANSFER kaydı
  Scenario: Geçerli transfer iki hesaba da doğru yansımalı
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And aktif bir hedef hesap mevcut ve bakiyesi 500 TL
    When hedef hesaba 300 TL transfer edilir
    Then bakiye 700 TL olmalı
    And hedef hesabın bakiyesi 800 TL olmalı
    And işlem geçmişinde SUCCESS durumunda TRANSFER kaydı bulunmalı
    And hedef hesabın işlem geçmişinde SUCCESS durumunda TRANSFER kaydı bulunmalı

  # R-4.5: bakiyenin tamamı transfer edilebilir (sınır değer analizi)
  Scenario Outline: Kaynak bakiyeyi aşmayan transfer kabul edilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And aktif bir hedef hesap mevcut ve bakiyesi 0 TL
    When hedef hesaba <tutar> TL transfer edilir
    Then bakiye <kalan> TL olmalı
    And hedef hesabın bakiyesi <tutar> TL olmalı

    Examples:
      | tutar  | kalan  |
      | 0.01   | 999.99 |
      | 999.99 | 0.01   |
      | 1000   | 0      |

  # R-4.5: bakiyeden fazla transfer reddedilir, G-4/G-5: iki bakiye de değişmez
  Scenario: Yetersiz bakiyeyle transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And aktif bir hedef hesap mevcut ve bakiyesi 500 TL
    When hedef hesaba 1000.01 TL transfer edilmeye çalışılır
    Then işlem "yetersiz bakiye" hatasıyla reddedilmeli
    And bakiye değişmemeli
    And hedef hesabın bakiyesi değişmemeli

  # R-4.1: tutar kesinlikle sıfırdan büyük olmalı
  Scenario Outline: Sıfır ve negatif tutarlı transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And aktif bir hedef hesap mevcut ve bakiyesi 500 TL
    When hedef hesaba <tutar> TL transfer edilmeye çalışılır
    Then işlem "geçersiz tutar" hatasıyla reddedilmeli
    And bakiye değişmemeli
    And hedef hesabın bakiyesi değişmemeli

    Examples:
      | tutar |
      | 0     |
      | -100  |

  # R-4.3: kaynak hesap ACTIVE olmalı
  Scenario: Dondurulmuş hesaptan transfer reddedilmeli
    Given dondurulmuş bir hesap mevcut ve bakiyesi 1000 TL
    And aktif bir hedef hesap mevcut ve bakiyesi 500 TL
    When hedef hesaba 100 TL transfer edilmeye çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And bakiye değişmemeli
    And hedef hesabın bakiyesi değişmemeli

  # R-4.3: hedef hesap da ACTIVE olmalı
  Scenario Outline: Aktif olmayan hedef hesaba transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    And <durum> bir hedef hesap mevcut
    When hedef hesaba 100 TL transfer edilmeye çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And bakiye değişmemeli
    And hedef hesabın bakiyesi değişmemeli

    @hata
    Examples: Dondurulmuş ve kapalı hedef (H-04)
      | durum       |
      | dondurulmuş |
      | kapalı      |

  # R-4.4: aynı hesaba transfer reddedilir
  @hata
  Scenario: Hesabın kendisine transfer reddedilmeli (H-05)
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When hesabın kendisine 100 TL transfer edilmeye çalışılır
    Then işlem "geçersiz istek" hatasıyla reddedilmeli
    And bakiye değişmemeli

  # R-4.2: hedef hesap mevcut olmalı
  Scenario: Var olmayan hesaba transfer reddedilmeli
    Given aktif bir hesap mevcut ve bakiyesi 1000 TL
    When olmayan bir hesaba 100 TL transfer edilmeye çalışılır
    Then işlem "hesap bulunamadı" hatasıyla reddedilmeli
    And bakiye değişmemeli

  # R-4.8: transfer günlük çekim limitine dahil edilmez
  Scenario: Transfer günlük çekim limitini doldurmamalı
    Given aktif bir STANDARD hesap mevcut ve bakiyesi 30000 TL
    And aktif bir hedef hesap mevcut ve bakiyesi 0 TL
    And hedef hesaba 6000 TL transfer edilir
    When hesaptan 5000 TL çekilir
    Then bakiye 19000 TL olmalı
