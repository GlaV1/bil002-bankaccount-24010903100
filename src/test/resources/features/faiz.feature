# Gereksinimler §5.8 (R-8.1 – R-8.5) ve örnek tablosu
# aylık faiz = bakiye × yıllık oran / 12, kuruşa yuvarlanır (2 ondalık, yarım yukarı)
# Adım tanımları: OrtakAdimlar.java, FaizAdimlari.java

Feature: Aylık Faiz Hesaplama
  Banka, aktif hesaplara hesap türüne göre aylık faizi doğru tutarla eklemek istiyor

  # §5.8 örnek tablosunun 5 satırı: R-8.2 (oran), R-8.3 (yuvarlama), R-8.4 (bakiyeye ekleme), R-8.5 (kayıt)
  Scenario Outline: Aylık faiz gereksinimdeki örnek tabloyla aynı hesaplanmalı
    Given aktif bir <tür> hesap mevcut ve bakiyesi <bakiye> TL
    When aylık faiz uygulanır
    Then bakiye <yeni bakiye> TL olmalı
    And işlem geçmişinde <faiz> TL tutarında INTEREST kaydı bulunmalı

    Examples: Tam liralık faizler
      | tür      | bakiye | faiz | yeni bakiye |
      | STANDARD | 12000  | 30   | 12030       |
      | STANDARD | 0      | 0    | 0           |

    @hata
    Examples: Kuruşlu faizler (H-08)
      | tür      | bakiye  | faiz  | yeni bakiye |
      | STANDARD | 1000    | 2.50  | 1002.50     |
      | PREMIUM  | 1000    | 4.17  | 1004.17     |
      | PREMIUM  | 2500.50 | 10.42 | 2510.92     |

  # R-8.1: FROZEN ve CLOSED hesaplara faiz uygulanmaz
  Scenario: Dondurulmuş hesaba faiz uygulanmamalı
    Given dondurulmuş bir hesap mevcut ve bakiyesi 1000 TL
    When aylık faiz uygulanmaya çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And bakiye değişmemeli

  Scenario: Kapalı hesaba faiz uygulanmamalı
    Given kapalı bir hesap mevcut
    When aylık faiz uygulanmaya çalışılır
    Then işlem "hesap durumu" hatasıyla reddedilmeli
    And bakiye değişmemeli
