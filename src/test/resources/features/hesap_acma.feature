# Gereksinimler §5.1 (R-1.1 – R-1.7) ve §2.1 (hesap numarası biçimi)
# Adım tanımları: OrtakAdimlar.java, HesapAcmaAdimlari.java

Feature: Hesap Açma
  Müşteri, geçerli bilgilerle yeni bir banka hesabı açabilmek istiyor

  # R-1.4 (0 ve pozitif bakiye kabul), R-1.5 / §2.1 (numara biçimi), R-1.6 (ACTIVE), R-1.7 (kayıt yok)
  Scenario Outline: Geçerli bilgilerle hesap açılmalı
    When "<ad>" adına "<tür>" türünde <bakiye> TL bakiyeyle hesap açılır
    Then hesabın durumu ACTIVE olmalı
    And bakiye <bakiye> TL olmalı
    And hesap numarası 10 haneli olmalı ve 0 ile başlamamalı
    And hesabın işlem geçmişi boş olmalı

    Examples:
      | ad          | tür      | bakiye  |
      | Ayşe Yılmaz | STANDARD | 0       |
      | Mehmet Kaya | PREMIUM  | 1500.75 |

  # R-1.3: başlangıç bakiyesi verilmezse 0 kabul edilir
  Scenario: Başlangıç bakiyesi verilmeden hesap açılabilmeli
    When "Ali Demir" adına "STANDARD" türünde başlangıç bakiyesi belirtilmeden hesap açılır
    Then bakiye 0 TL olmalı
    And hesabın durumu ACTIVE olmalı

  # R-1.1: ad boş olamaz
  Scenario: Boş adla hesap açılmamalı
    When "" adına "STANDARD" türünde 100 TL bakiyeyle hesap açılmaya çalışılır
    Then işlem "geçersiz istek" hatasıyla reddedilmeli

  # R-1.1: ad yalnızca boşluklardan oluşamaz
  # (Gherkin tablo hücrelerindeki boşlukları sildiği için bu durum tabloyla değil ayrı senaryoyla yazıldı)
  Scenario: Yalnızca boşluktan oluşan adla hesap açılmamalı
    When "   " adına "STANDARD" türünde 100 TL bakiyeyle hesap açılmaya çalışılır
    Then işlem "geçersiz istek" hatasıyla reddedilmeli

  # R-1.2: tür yalnızca "STANDARD" veya "PREMIUM" (büyük harf, birebir)
  Scenario Outline: Geçersiz hesap türüyle hesap açılmamalı
    When "Ali Demir" adına "<tür>" türünde 100 TL bakiyeyle hesap açılmaya çalışılır
    Then işlem "geçersiz istek" hatasıyla reddedilmeli

    Examples:
      | tür      |
      | standard |
      | Premium  |
      | GOLD     |
      |          |

  # R-1.4: negatif başlangıç bakiyesi reddedilir (sınır değer: -0,01)
  @hata
  Scenario Outline: Negatif başlangıç bakiyesiyle hesap açılmamalı (H-09)
    When "Ali Demir" adına "STANDARD" türünde <bakiye> TL bakiyeyle hesap açılmaya çalışılır
    Then işlem "geçersiz istek" hatasıyla reddedilmeli

    Examples:
      | bakiye |
      | -0.01  |
      | -100   |

  # R-1.5: hesap numaraları benzersiz olmalı
  Scenario: Art arda açılan hesaplar farklı numara almalı
    When 50 hesap art arda açılır
    Then tüm hesap numaraları farklı olmalı
