# Gereksinimler §4.2 (durum geçiş tablosu, 11 satırın tamamı), R-5.x, R-6.x, R-7.x
# Adım tanımları: OrtakAdimlar.java, HesapDurumuAdimlari.java, ParaYatirmaAdimlari.java
# İşlemler: dondurma = freezeAccount, çözme = unfreezeAccount, kapatma = closeAccount

Feature: Hesap Durumu Yönetimi
  Banka, hesapları dondurup çözebilmek ve kapatabilmek istiyor; geçişler kurallara uymalı

  # §4.2 tablosundaki başarılı geçişler (4 satır), R-5.2 / R-6.2: bakiye değişmez
  Scenario Outline: İzin verilen durum geçişi gerçekleşmeli
    Given <mevcut> durumunda ve bakiyesi <bakiye> TL olan bir hesap mevcut
    When hesaba <işlem> işlemi uygulanır
    Then hesabın durumu <yeni> olmalı
    And bakiye <bakiye> TL olmalı

    Examples:
      | mevcut | bakiye | işlem    | yeni   |
      | ACTIVE | 500    | dondurma | FROZEN |
      | ACTIVE | 0      | kapatma  | CLOSED |
      | FROZEN | 500    | çözme    | ACTIVE |
      | FROZEN | 0      | kapatma  | CLOSED |

  # §4.2 tablosundaki reddedilen geçişler (7 satır), G-4: durum ve bakiye değişmez, §7: 409
  Scenario Outline: İzin verilmeyen durum geçişi reddedilmeli
    Given <mevcut> durumunda ve bakiyesi <bakiye> TL olan bir hesap mevcut
    When hesaba <işlem> işlemi uygulanmaya çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And hesabın durumu <mevcut> olmalı
    And bakiye değişmemeli

    Examples: Doğru reddedilen geçişler
      | mevcut | bakiye | işlem    |
      | ACTIVE | 500    | çözme    |
      | CLOSED | 0      | dondurma |
      | CLOSED | 0      | çözme    |
      | CLOSED | 0      | kapatma  |

    @hata
    Examples: Dondurulmuş hesabı tekrar dondurma (H-06)
      | mevcut | bakiye | işlem    |
      | FROZEN | 500    | dondurma |

    @hata
    Examples: Bakiyesi olan hesabı kapatma (H-07)
      | mevcut | bakiye | işlem   |
      | ACTIVE | 500    | kapatma |
      | FROZEN | 500    | kapatma |

  # R-6.2, §4.3: dondurma kaldırılınca hesap yeniden işlem yapabilir
  Scenario: Dondurması kaldırılan hesaba yeniden para yatırılabilmeli
    Given dondurulmuş bir hesap mevcut ve bakiyesi 500 TL
    And hesaba çözme işlemi uygulanır
    When hesaba 100 TL yatırılır
    Then bakiye 600 TL olmalı
    And hesabın durumu ACTIVE olmalı

  # R-7.4, §4.3: kapalı hesap son durumdur, para yatırılamaz
  Scenario: Kapalı hesaba para yatırma reddedilmeli
    Given kapalı bir hesap mevcut
    When hesaba 100 TL yatırılmaya çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And bakiye değişmemeli
    And hesabın durumu CLOSED olmalı
