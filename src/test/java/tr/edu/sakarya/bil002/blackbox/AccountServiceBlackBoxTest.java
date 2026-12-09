package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    /** G-2: ondalık karşılaştırmalarda izin verilen tolerans. */
    private static final double TOL = 0.001;

    /** §2.1: hesap numarasının ilk hanesi 0 olamaz, yani bu numara hiçbir zaman üretilmez. */
    private static final String OLMAYAN_HESAP = "0000000001";

    @Autowired
    private AccountService accountService;

    // ===================== YARDIMCI METOTLAR (tekrarı azaltır) =====================

    private Account hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Test", tur, bakiye);
    }

    private double bakiyeOku(String no) {
        return accountService.getAccount(no).getBalance();
    }

    private Account dondurulmusHesap(double bakiye) {
        Account hesap = hesapAc("STANDARD", bakiye);
        accountService.freezeAccount(hesap.getAccountNumber());
        return hesap;
    }

    /** CLOSED için bakiye tam 0 olmalı (R-7.2). */
    private Account kapaliHesap() {
        Account hesap = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(hesap.getAccountNumber());
        return hesap;
    }

    // ===================== HESAP AÇMA (R-1.x) — EP + BVA =====================

    @Test
    void createAccount_gecerliBilgiler_aktifVeNumaraliHesapUretir() {
        // R-1.6: hesap ACTIVE açılır. §2.1: numara 10 haneli, rakam, ilk hane 0 değil.
        Account hesap = hesapAc("STANDARD", 1000.0);

        assertEquals(AccountStatus.ACTIVE, hesap.getStatus());
        assertEquals(1000.0, hesap.getBalance(), TOL);
        assertTrue(hesap.getAccountNumber().matches("[1-9][0-9]{9}"));
    }

    @Test
    void createAccount_otuzHesap_numaralarBenzersiz() {
        // R-1.5: iki hesap aynı numarayı almamalı. (Eşzamanlı durum canlı serviste denenecek.)
        Set<String> numaralar = new HashSet<>();
        for (int i = 0; i < 30; i++) {
            String no = hesapAc("STANDARD", 0.0).getAccountNumber();
            assertTrue(no.matches("[1-9][0-9]{9}"), "Geçersiz numara: " + no);
            assertTrue(numaralar.add(no), "Aynı numara iki kez üretildi: " + no);
        }
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "     "})
    void createAccount_gecersizAd_reddedilmeli(String ad) {
        // R-1.1: null, boş veya yalnızca boşluk olan ad reddedilir.
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount(ad, "STANDARD", 100.0));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"standard", "Premium", "GOLD", "STANDARD "})
    void createAccount_gecersizTur_reddedilmeli(String tur) {
        // R-1.2: yalnızca "STANDARD" veya "PREMIUM" (büyük harf, birebir) geçerlidir.
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Test", tur, 100.0));
    }

    @Test
    void createAccount_bakiyeVerilmezse_sifirOlur() {
        // R-1.3: initialBalance null ise bakiye 0.0
        Account hesap = accountService.createAccount("Test", "STANDARD", null);

        assertEquals(0.0, hesap.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_reddedilmeli() {
        // Rapor: H-09
        // R-1.4: negatif reddedilir. BVA: sınırın hemen altı -0,01
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Test", "STANDARD", -0.01));
    }

    @Tag("hata")
    @Test
    void createAccount_negatifBaslangicBakiyesi_buyukDeger_reddedilmeli() {
        // R-1.4: -100 TL de reddedilmeli. -0,01 ile karşılaştırınca hatanın yalnızca sınırda mı,
        // yoksa her negatif değerde mi olduğu anlaşılır. Rapor: H-09
        assertThrows(IllegalArgumentException.class,
                () -> accountService.createAccount("Test", "STANDARD", -100.0));
    }

    @Test
    void createAccount_sifirBaslangicBakiyesi_kabulEdilmeli() {
        // R-1.4: 0 ve pozitif değerler kabul edilir. BVA: tam sınır 0
        Account hesap = accountService.createAccount("Test", "STANDARD", 0.0);

        assertEquals(0.0, hesap.getBalance(), TOL);
    }

    @Test
    void createAccount_acilistaIslemKaydiOlmaz() {
        // R-1.7 ve R-9.4: hesap açılışı kayıt üretmez, geçmiş boş liste döner.
        Account hesap = hesapAc("STANDARD", 500.0);

        assertTrue(accountService.getTransactionHistory(hesap.getAccountNumber()).isEmpty());
    }

    @Test
    void getAccount_olmayanHesap_bulunamadi() {
        // R-10.2: hesap yoksa 404 (AccountNotFoundException)
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount(OLMAYAN_HESAP));
    }

    // ===================== PARA YATIRMA — EP TESTLERİ =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        // R-2.5: yeni bakiye = eski bakiye + amount
        Account hesap = accountService.createAccount("Test", "STANDARD", 100.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 500.0);

        assertEquals(600.0, sonuc.getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // EP: "geçersiz tutar" sınıfının sıfır temsilcisi. R-2.2: amount <= 0 reddedilir.
        // Aynı hata H-02 (BVA testi de yakalar: deposit_sifirTL_sinirDegeri)
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));
        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void deposit_negatifMiktar_reddedilmeli() {
        // R-2.2: amount <= 0 reddedilir. G-4: reddedilen işlemde bakiye değişmez.
        Account hesap = accountService.createAccount("Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(no, -5.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Tag("hata")
    @Test
    void deposit_reddedilenDeneme_failedKaydiOlusmali() {
        // R-2.7 ve Bölüm 6 dipnot 1: geçersiz tutarla reddedilen yatırma denemesi
        // DEPOSIT tipinde FAILED kaydı bırakmalı. Rapor: H-01
        Account hesap = accountService.createAccount("Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(no, -5.0));

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size(), "Reddedilen denemenin FAILED kaydı oluşmalıydı");
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
    }

    @Test
    void deposit_dondurulmusHesap_reddedilmeli() {
        // R-2.3: FROZEN hesaba yatırma reddedilir (409). G-4: bakiye değişmez.
        Account hesap = accountService.createAccount("Test", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(no, 100.0));

        assertEquals(1000.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_kapaliHesap_reddedilmeli() {
        // R-2.3: CLOSED hesaba yatırma reddedilir (409).
        // Kapatmak için bakiye tam 0 olmalı (R-7.2), bu yüzden 0 TL ile açıyoruz.
        Account hesap = accountService.createAccount("Test", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.deposit(no, 100.0));

        assertEquals(0.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_olmayanHesap_bulunamadi() {
        // R-2.1: hesap yoksa 404
        assertThrows(AccountNotFoundException.class,
                () -> accountService.deposit(OLMAYAN_HESAP, 100.0));
    }

    @Test
    void deposit_basarili_islemKaydiOlusur() {
        // R-2.6 ve Bölüm 6: DEPOSIT / SUCCESS / balanceAfter = yeni bakiye
        Account hesap = hesapAc("STANDARD", 100.0);
        String no = hesap.getAccountNumber();

        accountService.deposit(no, 500.0);

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size());
        Transaction kayit = gecmis.get(0);
        assertEquals(TransactionType.DEPOSIT, kayit.getType());
        assertEquals(TransactionStatus.SUCCESS, kayit.getStatus());
        assertEquals(500.0, kayit.getAmount(), TOL);
        assertEquals(600.0, kayit.getBalanceAfter(), TOL);
    }

    @Tag("hata")
    @Test
    void deposit_limitAsimi_failedKaydiOlusmali() {
        // R-2.7: limit aşımıyla reddedilen yatırma FAILED kaydı bırakmalı. Rapor: H-01
        Account hesap = hesapAc("STANDARD", 0.0);
        String no = hesap.getAccountNumber();

        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 20000.0));

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size(), "Limit aşımı denemesinin FAILED kaydı oluşmalıydı");
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
    }

    @Tag("hata")
    @Test
    void deposit_dondurulmusHesap_failedKaydiOlusmali() {
        // Rapor: H-01
        // R-2.7 / dipnot 1: hesap durumu nedeniyle reddedilen deneme de FAILED kaydı bırakmalı.
        Account hesap = dondurulmusHesap(1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 100.0));

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size(), "Dondurulmuş hesap denemesinin FAILED kaydı oluşmalıydı");
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
    }

    // ===================== PARA YATIRMA — BVA TESTLERİ (sınırın altı / sınır / üstü) =====================

    @Tag("hata")
    @Test
    void deposit_sifirTL_sinirDegeri() {
        // R-2.2: amount <= 0 (0 dahil) reddedilir. Rapor: H-02
        Account hesap = accountService.createAccount("Test", "STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class,
                () -> accountService.deposit(hesap.getAccountNumber(), 0.0));
    }

    @Test
    void deposit_birKurus_minimumGecerli() {
        // G-1: en küçük birim 0,01 TL. R-2.2: sıfırdan büyük her tutar geçerlidir.
        Account hesap = accountService.createAccount("Test", "STANDARD", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 0.01);

        assertEquals(0.01, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumunAlti_9999_99TL() {
        // BVA: STANDARD limitinin bir kuruş altı kabul edilmeli.
        Account hesap = hesapAc("STANDARD", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 9999.99);

        assertEquals(9999.99, sonuc.getBalance(), TOL);
    }

    @Test
    void deposit_standartMaksimum_10000TL() {
        // Bölüm 3: limitler kapsayıcıdır; STANDARD hesaba tam 10.000,00 TL yatırılabilir.
        Account hesap = accountService.createAccount("Test", "STANDARD", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 10000.0);

        assertEquals(10000.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_standartMaksimumuAsan_10001TL() {
        // Bölüm 3 / R-2.4: 10.000,01 TL reddedilir (422). G-4: bakiye değişmez.
        // Sınırın hemen üstü (10.000,01) test ediliyor; metot adındaki 10001 yaklaşık değer.
        Account hesap = accountService.createAccount("Test", "STANDARD", 0.0);
        String no = hesap.getAccountNumber();

        assertThrows(LimitExceededException.class,
                () -> accountService.deposit(no, 10000.01));

        assertEquals(0.0, accountService.getAccount(no).getBalance(), 0.001);
    }

    @Test
    void deposit_premiumMaksimumunAlti_49999_99TL() {
        Account hesap = hesapAc("PREMIUM", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 49999.99);

        assertEquals(49999.99, sonuc.getBalance(), TOL);
    }

    @Test
    void deposit_premiumMaksimum_50000TL() {
        // Bölüm 3: PREMIUM'a tam 50.000,00 TL yatırılabilir.
        Account hesap = hesapAc("PREMIUM", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 50000.0);

        assertEquals(50000.0, sonuc.getBalance(), TOL);
    }

    @Test
    void deposit_premiumMaksimumuAsan_50000_01TL() {
        // Bölüm 3: PREMIUM'a 50.000,01 TL reddedilir (422). G-4: bakiye değişmez.
        Account hesap = hesapAc("PREMIUM", 0.0);
        String no = hesap.getAccountNumber();

        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 50000.01));

        assertEquals(0.0, bakiyeOku(no), TOL);
    }

    @Test
    void deposit_premium_standartLimitiniAsabilir() {
        // Karar tablosu (tür × tutar): 10.000,01 TL STANDARD'da reddedilir ama PREMIUM'da kabul edilir.
        Account hesap = hesapAc("PREMIUM", 0.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 10000.01);

        assertEquals(10000.01, sonuc.getBalance(), TOL);
    }

    // ===================== PARA ÇEKME — EP + BVA =====================

    @Test
    void withdraw_gecerliMiktar_basarili() {
        // R-3.6: yeni bakiye = eski bakiye - amount
        Account hesap = hesapAc("STANDARD", 1000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 200.0);

        assertEquals(800.0, sonuc.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void withdraw_tamBakiye_cekilebilmeli() {
        // Rapor: H-11
        // R-3.4: bakiyenin tamamı çekilebilir, çekim sonrası bakiye 0 olur. BVA: tam sınır
        Account hesap = hesapAc("STANDARD", 1000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 1000.0);

        assertEquals(0.0, sonuc.getBalance(), TOL);
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // R-3.4: bakiyeden fazla çekim reddedilir (422). BVA: sınırın bir kuruş üstü.
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 1000.01));

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void withdraw_bakiyeninBirKurusAlti_cekilebilmeli() {
        // BVA: sınırın altı. 999,99 çekilince 0,01 kalmalı.
        Account hesap = hesapAc("STANDARD", 1000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 999.99);

        assertEquals(0.01, sonuc.getBalance(), TOL);
    }

    @Test
    void withdraw_birKurus_minimumGecerli() {
        Account hesap = hesapAc("STANDARD", 1000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 0.01);

        assertEquals(999.99, sonuc.getBalance(), TOL);
    }

    @Test
    void withdraw_sifirTL_reddedilmeli() {
        // R-3.2: amount <= 0 (0 dahil) reddedilir. BVA: alt sınır 0
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, 0.0));

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void withdraw_negatifMiktar_reddedilmeli() {
        // R-3.2
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, -5.0));

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Tag("hata")
    @Test
    void withdraw_dondurulmusHesap_reddedilmeli() {
        // Rapor: H-03
        // R-3.3: FROZEN hesaptan çekim reddedilir (409).
        Account hesap = dondurulmusHesap(1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.withdraw(no, 100.0));

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void withdraw_kapaliHesap_reddedilmeli() {
        // R-3.3: CLOSED hesaptan çekim reddedilir. Kapalı hesapta bakiye 0 olduğundan
        // 409 (durum) ile 422 (bakiye) ayrımı gereksinimde belirtilmediği için yalnızca ret doğrulanır.
        Account hesap = kapaliHesap();
        String no = hesap.getAccountNumber();

        assertThrows(RuntimeException.class, () -> accountService.withdraw(no, 100.0));

        assertEquals(0.0, bakiyeOku(no), TOL);
    }

    @Test
    void withdraw_olmayanHesap_bulunamadi() {
        // R-3.1
        assertThrows(AccountNotFoundException.class,
                () -> accountService.withdraw(OLMAYAN_HESAP, 100.0));
    }

    @Test
    void withdraw_basarili_islemKaydiOlusur() {
        // R-3.7 ve Bölüm 6: WITHDRAWAL / SUCCESS / balanceAfter = yeni bakiye
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        accountService.withdraw(no, 200.0);

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size());
        Transaction kayit = gecmis.get(0);
        assertEquals(TransactionType.WITHDRAWAL, kayit.getType());
        assertEquals(TransactionStatus.SUCCESS, kayit.getStatus());
        assertEquals(200.0, kayit.getAmount(), TOL);
        assertEquals(800.0, kayit.getBalanceAfter(), TOL);
    }

    @Tag("hata")
    @Test
    void withdraw_yetersizBakiye_failedKaydiOlusmali() {
        // R-3.8: yetersiz bakiyeyle reddedilen çekim WITHDRAWAL/FAILED kaydı bırakmalı. Rapor: H-01
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 99999.0));

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size(), "Reddedilen çekimin FAILED kaydı oluşmalıydı");
        assertEquals(TransactionStatus.FAILED, gecmis.get(0).getStatus());
    }

    // ===================== GÜNLÜK ÇEKİM LİMİTİ — karar tablosu (tür × tutar) + BVA =====================

    @Test
    void gunlukLimit_standart_4999_99_cekilebilmeli() {
        // BVA: STANDARD limiti 5.000, sınırın altı
        Account hesap = hesapAc("STANDARD", 10000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 4999.99);

        assertEquals(5000.01, sonuc.getBalance(), TOL);
    }

    @Test
    void gunlukLimit_standart_tam5000_cekilebilmeli() {
        // Bölüm 3: bir günde toplam tam 5.000,00 TL çekilebilir (kapsayıcı).
        Account hesap = hesapAc("STANDARD", 10000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 5000.0);

        assertEquals(5000.0, sonuc.getBalance(), TOL);
    }

    @Test
    void gunlukLimit_standart_5000_01_reddedilmeli() {
        // Bölüm 3 / R-3.5: 5.000,01 TL reddedilir (422). Bakiye yeterli, sebep yalnızca limit.
        Account hesap = hesapAc("STANDARD", 10000.0);
        String no = hesap.getAccountNumber();

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 5000.01));

        assertEquals(10000.0, bakiyeOku(no), TOL);
    }

    @Test
    void gunlukLimit_standart_ikiCekimToplami5000_kabulEdilmeli() {
        // Kontrol: (bugünkü çekimler + yeni çekim) <= limit. 3000 + 2000 = 5000 sınırda kabul.
        Account hesap = hesapAc("STANDARD", 10000.0);
        String no = hesap.getAccountNumber();

        accountService.withdraw(no, 3000.0);
        Account sonuc = accountService.withdraw(no, 2000.0);

        assertEquals(5000.0, sonuc.getBalance(), TOL);
    }

    @Test
    void gunlukLimit_standart_ikinciCekimLimitiAsarsa_reddedilmeli() {
        // 3000 + 2000,01 = 5000,01 > 5000: ikinci çekim reddedilmeli, bakiye 7000 kalmalı.
        Account hesap = hesapAc("STANDARD", 10000.0);
        String no = hesap.getAccountNumber();
        accountService.withdraw(no, 3000.0);

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 2000.01));

        assertEquals(7000.0, bakiyeOku(no), TOL);
    }

    @Tag("hata")
    @Test
    void gunlukLimit_premium_tam20000_cekilebilmeli() {
        // Rapor: H-10
        // Bölüm 3: PREMIUM günlük limiti 20.000 (kapsayıcı). STANDARD limitinden bağımsız olmalı.
        Account hesap = hesapAc("PREMIUM", 30000.0);

        Account sonuc = accountService.withdraw(hesap.getAccountNumber(), 20000.0);

        assertEquals(10000.0, sonuc.getBalance(), TOL);
    }

    @Test
    void gunlukLimit_premium_20000_01_reddedilmeli() {
        Account hesap = hesapAc("PREMIUM", 30000.0);
        String no = hesap.getAccountNumber();

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 20000.01));

        assertEquals(30000.0, bakiyeOku(no), TOL);
    }

    @Test
    void gunlukLimit_transferLimiteDahilDegil() {
        // R-4.8 ve Bölüm 3: transferler günlük çekim limitine sayılmaz.
        // 4000 TL transfer + 5000 TL çekim, çekim kabul edilmeli.
        Account kaynak = hesapAc("STANDARD", 10000.0);
        Account hedef = hesapAc("STANDARD", 0.0);
        String no = kaynak.getAccountNumber();
        accountService.transfer(no, hedef.getAccountNumber(), 4000.0);

        Account sonuc = accountService.withdraw(no, 5000.0);

        assertEquals(1000.0, sonuc.getBalance(), TOL);
    }

    @Test
    void gunlukLimit_basarisizDenemeLimiteDahilDegil() {
        // Bölüm 3: başarısız denemeler limite sayılmaz. 5000,01 reddedilir, ardından 5000 çekilebilmeli.
        Account hesap = hesapAc("STANDARD", 10000.0);
        String no = hesap.getAccountNumber();
        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 5000.01));

        Account sonuc = accountService.withdraw(no, 5000.0);

        assertEquals(5000.0, sonuc.getBalance(), TOL);
    }

    // ===================== DURUM GEÇİŞ TESTLERİ — §4.2 tablosunun 11 satırı =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // Satır 1 / R-5.2: ACTIVE --freeze--> FROZEN, bakiye korunur
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        Account sonuc = accountService.freezeAccount(no);

        assertEquals(AccountStatus.FROZEN, sonuc.getStatus());
        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void hesap_aktifHesapDondurmaKaldirma_reddedilmeli() {
        // Satır 2 / R-6.1: ACTIVE --unfreeze--> reddedilir (409), durum ACTIVE kalır
        Account hesap = hesapAc("STANDARD", 100.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));

        assertEquals(AccountStatus.ACTIVE, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_aktiftenKapali() {
        // Satır 3 / R-7.3: ACTIVE --close (bakiye = 0)--> CLOSED
        Account hesap = hesapAc("STANDARD", 0.0);

        Account sonuc = accountService.closeAccount(hesap.getAccountNumber());

        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_aktifHesapBakiyeliKapatma_reddedilmeli() {
        // Rapor: H-07
        // Satır 4 / R-7.2: ACTIVE --close (bakiye != 0)--> reddedilir (409), durum ACTIVE kalır
        Account hesap = hesapAc("STANDARD", 100.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));

        assertEquals(AccountStatus.ACTIVE, accountService.getAccount(no).getStatus());
        assertEquals(100.0, bakiyeOku(no), TOL);
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusHesapTekrarDondurma_reddedilmeli() {
        // Rapor: H-06
        // Satır 5 / R-5.1: FROZEN --freeze--> reddedilir (409)
        Account hesap = dondurulmusHesap(100.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));

        assertEquals(AccountStatus.FROZEN, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_donduruldutanAktife() {
        // Satır 6 / R-6.2: FROZEN --unfreeze--> ACTIVE, bakiye korunur
        Account hesap = dondurulmusHesap(1000.0);
        String no = hesap.getAccountNumber();

        Account sonuc = accountService.unfreezeAccount(no);

        assertEquals(AccountStatus.ACTIVE, sonuc.getStatus());
        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // Satır 7: FROZEN --close (bakiye = 0)--> CLOSED
        Account hesap = dondurulmusHesap(0.0);

        Account sonuc = accountService.closeAccount(hesap.getAccountNumber());

        assertEquals(AccountStatus.CLOSED, sonuc.getStatus());
    }

    @Tag("hata")
    @Test
    void hesap_dondurulmusHesapBakiyeliKapatma_reddedilmeli() {
        // Rapor: H-07
        // Satır 8: FROZEN --close (bakiye != 0)--> reddedilir (409), durum FROZEN kalır
        Account hesap = dondurulmusHesap(100.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));

        assertEquals(AccountStatus.FROZEN, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_kapaliHesapDondurma_reddedilmeli() {
        // Satır 9: CLOSED --freeze--> reddedilir (409)
        Account hesap = kapaliHesap();
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no));

        assertEquals(AccountStatus.CLOSED, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // Satır 10 / R-7.4: CLOSED --unfreeze--> reddedilir (409), kapalı hesap tekrar açılamaz
        Account hesap = kapaliHesap();
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no));

        assertEquals(AccountStatus.CLOSED, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_kapaliHesapTekrarKapatma_reddedilmeli() {
        // Satır 11 / R-7.1: CLOSED --close--> reddedilir (409)
        Account hesap = kapaliHesap();
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no));

        assertEquals(AccountStatus.CLOSED, accountService.getAccount(no).getStatus());
    }

    @Test
    void hesap_olmayanHesapDondurma_bulunamadi() {
        // §7: hesap yoksa 404
        assertThrows(AccountNotFoundException.class, () -> accountService.freezeAccount(OLMAYAN_HESAP));
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // K1 / R-4.6: kaynaktan amount düşülür, hedefe amount eklenir.
        Account kaynak = hesapAc("STANDARD", 1000.0);
        Account hedef = hesapAc("STANDARD", 0.0);

        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 300.0);

        assertEquals(700.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
        assertEquals(300.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Test
    void transfer_basarili_ikiHesaptaDaIslemKaydiOlusur() {
        // R-4.7 ve Bölüm 6: her iki hesap için TRANSFER / SUCCESS kaydı, balanceAfter = o hesabın yeni bakiyesi
        Account kaynak = hesapAc("STANDARD", 1000.0);
        Account hedef = hesapAc("STANDARD", 0.0);

        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 300.0);

        List<Transaction> kaynakGecmis = accountService.getTransactionHistory(kaynak.getAccountNumber());
        List<Transaction> hedefGecmis = accountService.getTransactionHistory(hedef.getAccountNumber());
        assertEquals(1, kaynakGecmis.size(), "Kaynak hesapta TRANSFER kaydı olmalı");
        assertEquals(1, hedefGecmis.size(), "Hedef hesapta TRANSFER kaydı olmalı");
        assertEquals(TransactionType.TRANSFER, kaynakGecmis.get(0).getType());
        assertEquals(TransactionStatus.SUCCESS, kaynakGecmis.get(0).getStatus());
        assertEquals(700.0, kaynakGecmis.get(0).getBalanceAfter(), TOL);
        assertEquals(TransactionType.TRANSFER, hedefGecmis.get(0).getType());
        assertEquals(TransactionStatus.SUCCESS, hedefGecmis.get(0).getStatus());
        assertEquals(300.0, hedefGecmis.get(0).getBalanceAfter(), TOL);
    }

    @Test
    void transfer_tamBakiye_aktarilabilmeli() {
        // R-4.5: bakiyenin tamamı transfer edilebilir. BVA: tam sınır
        Account kaynak = hesapAc("STANDARD", 500.0);
        Account hedef = hesapAc("STANDARD", 0.0);

        accountService.transfer(kaynak.getAccountNumber(), hedef.getAccountNumber(), 500.0);

        assertEquals(0.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
        assertEquals(500.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Test
    void transfer_bakiyedenFazla_reddedilmeli() {
        // K7 / R-4.5: yetersiz bakiye (422). BVA: sınırın bir kuruş üstü. G-5: iki bakiye de değişmez.
        Account kaynak = hesapAc("STANDARD", 500.0);
        Account hedef = hesapAc("STANDARD", 100.0);

        assertThrows(InsufficientBalanceException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), 500.01));

        assertEquals(500.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
        assertEquals(100.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // K2 / R-4.3: kaynak FROZEN ise reddedilir (409). G-5: iki bakiye de değişmez.
        Account kaynak = dondurulmusHesap(1000.0);
        Account hedef = hesapAc("STANDARD", 100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));

        assertEquals(1000.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
        assertEquals(100.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Tag("hata")
    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // Rapor: H-04
        // K4 / R-4.3: hedef FROZEN ise reddedilir (409). G-5 atomiklik: kaynaktan para düşmemeli!
        Account kaynak = hesapAc("STANDARD", 1000.0);
        Account hedef = dondurulmusHesap(100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));

        assertEquals(1000.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
        assertEquals(100.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Test
    void transfer_kaynakKapali_reddedilmeli() {
        // K3 / R-4.3: kaynak CLOSED ise reddedilir. Bakiye 0 olduğundan 409 / 422 ayrımı
        // gereksinimde belirtilmediği için yalnızca ret doğrulanır.
        Account kaynak = kapaliHesap();
        Account hedef = hesapAc("STANDARD", 100.0);

        assertThrows(RuntimeException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), 50.0));

        assertEquals(100.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Tag("hata")
    @Test
    void transfer_hedefKapali_reddedilmeli() {
        // Rapor: H-04
        // K5 / R-4.3: hedef CLOSED ise reddedilir (409). G-5: kaynaktan para düşmemeli.
        Account kaynak = hesapAc("STANDARD", 1000.0);
        Account hedef = kapaliHesap();

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), 100.0));

        assertEquals(1000.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
    }

    @Tag("hata")
    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // Rapor: H-05
        // K6 / R-4.4: aynı hesaba transfer reddedilir (400). Bakiye değişmez.
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(no, no, 100.0));

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void transfer_ayniHesap_bakiyeKorunmali() {
        // G-4: aynı hesaba transfer ret de edilse edilmese de para yoktan var olmamalı, kaybolmamalı.
        // Hata (H-05) ayrı testte; burada yalnızca bakiyenin 1000 kaldığını doğruluyoruz.
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        try {
            accountService.transfer(no, no, 100.0);
        } catch (IllegalArgumentException beklenenRet) {
            // ret edilmesi doğru davranış, devam
        }

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void transfer_sifirTutar_reddedilmeli() {
        // K8 / R-4.1: amount > 0 olmalı. BVA: alt sınır 0
        Account kaynak = hesapAc("STANDARD", 1000.0);
        Account hedef = hesapAc("STANDARD", 0.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), 0.0));

        assertEquals(1000.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
    }

    @Test
    void transfer_negatifTutar_reddedilmeli() {
        // K9 / R-4.1
        Account kaynak = hesapAc("STANDARD", 1000.0);
        Account hedef = hesapAc("STANDARD", 0.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), -5.0));

        assertEquals(1000.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
        assertEquals(0.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Test
    void transfer_kaynakYok_bulunamadi() {
        // K10 / R-4.2
        Account hedef = hesapAc("STANDARD", 100.0);

        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(
                OLMAYAN_HESAP, hedef.getAccountNumber(), 50.0));

        assertEquals(100.0, bakiyeOku(hedef.getAccountNumber()), TOL);
    }

    @Test
    void transfer_hedefYok_bulunamadi() {
        // K11 / R-4.2. G-5: hedef yoksa kaynaktan para düşmemeli.
        Account kaynak = hesapAc("STANDARD", 1000.0);

        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), OLMAYAN_HESAP, 50.0));

        assertEquals(1000.0, bakiyeOku(kaynak.getAccountNumber()), TOL);
    }

    // ===================== FAİZ (R-8.x) — hocanın örnek tablosu =====================

    @Tag("hata")
    @ParameterizedTest
    @CsvSource({
        "STANDARD, 1000.00, 1002.50",
        "PREMIUM, 1000.00, 1004.17",
        "PREMIUM, 2500.50, 2510.92"
    })
    void interest_kurusluFaiz_dogruHesaplanmali(String tur, double baslangic, double beklenen) {
        // R-8.3: aylık faiz kuruşa (2 ondalık) yuvarlanır. Hocanın örnek tablosundaki, faizi
        // kuruşlu çıkan satırlar. Rapor: H-08
        Account hesap = hesapAc(tur, baslangic);

        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());

        assertEquals(beklenen, sonuc.getBalance(), TOL);
    }

    @ParameterizedTest
    @CsvSource({
        "STANDARD, 12000.00, 12030.00",
        "STANDARD, 0.00, 0.00"
    })
    void interest_tamLiraliFaiz_dogruHesaplanmali(String tur, double baslangic, double beklenen) {
        // R-8.2, R-8.4: faizi tam lira çıkan satırlar doğru hesaplanıyor (hata yalnızca kuruşlu faizde).
        Account hesap = hesapAc(tur, baslangic);

        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());

        assertEquals(beklenen, sonuc.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void interest_basarili_interestKaydiOlusur() {
        // Rapor: H-08
        // R-8.5: INTEREST / SUCCESS kaydı, amount = faiz tutarı
        Account hesap = hesapAc("STANDARD", 1000.0);
        String no = hesap.getAccountNumber();

        accountService.calculateInterest(no);

        List<Transaction> gecmis = accountService.getTransactionHistory(no);
        assertEquals(1, gecmis.size());
        assertEquals(TransactionType.INTEREST, gecmis.get(0).getType());
        assertEquals(TransactionStatus.SUCCESS, gecmis.get(0).getStatus());
        assertEquals(2.50, gecmis.get(0).getAmount(), TOL);
    }

    @Test
    void interest_dondurulmusHesap_reddedilmeli() {
        // R-8.1: FROZEN hesaba faiz uygulanmaz (409). Bakiye değişmez.
        Account hesap = dondurulmusHesap(1000.0);
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.calculateInterest(no));

        assertEquals(1000.0, bakiyeOku(no), TOL);
    }

    @Test
    void interest_kapaliHesap_reddedilmeli() {
        // R-8.1: CLOSED hesaba faiz uygulanmaz (409).
        Account hesap = kapaliHesap();
        String no = hesap.getAccountNumber();

        assertThrows(InvalidAccountStateException.class, () -> accountService.calculateInterest(no));
    }

    @Test
    void interest_olmayanHesap_bulunamadi() {
        assertThrows(AccountNotFoundException.class,
                () -> accountService.calculateInterest(OLMAYAN_HESAP));
    }

    // ===================== İŞLEM GEÇMİŞİ (R-9.x) =====================

    @Test
    void history_enYeniIslemIlkSirada() {
        // R-9.3: tarihe göre azalan sıralama (en yeni ilk)
        Account hesap = hesapAc("STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        accountService.deposit(no, 100.0);
        accountService.deposit(no, 200.0);

        List<Transaction> gecmis = accountService.getTransactionHistory(no);

        assertEquals(2, gecmis.size());
        assertEquals(200.0, gecmis.get(0).getAmount(), TOL);
        assertEquals(100.0, gecmis.get(1).getAmount(), TOL);
    }

    @Test
    void history_olmayanHesap_bulunamadi() {
        // R-9.1
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getTransactionHistory(OLMAYAN_HESAP));
    }

    @Test
    void history_dondurulmusHesapSorgulanabilir() {
        // R-9.4 ve §4.3: hesap durumu sorgulamayı engellemez. Hata fırlatmadan boş liste dönmeli.
        Account hesap = dondurulmusHesap(100.0);

        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());

        assertTrue(gecmis.isEmpty());
    }

    @Test
    void history_kapaliHesapSorgulanabilir() {
        // R-9.4 ve §4.3
        Account hesap = kapaliHesap();

        List<Transaction> gecmis = accountService.getTransactionHistory(hesap.getAccountNumber());

        assertTrue(gecmis.isEmpty());
    }
}
