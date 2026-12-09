package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceBlackBoxTest {

    @Autowired
    private AccountService accountService;

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    void deposit_gecerliMiktar_basarili() {
        // R-2.5: yeni bakiye = eski bakiye + amount
        Account hesap = accountService.createAccount("Test", "STANDARD", 100.0);

        Account sonuc = accountService.deposit(hesap.getAccountNumber(), 500.0);

        assertEquals(600.0, sonuc.getBalance(), 0.001);
    }

    @Test
    void deposit_sifirMiktar_reddedilmeli() {
        // TODO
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

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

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
    void withdraw_tamBakiye_cekilebilmeli() {
        // TODO
    }

    @Test
    void withdraw_bakiyedenFazla_reddedilmeli() {
        // TODO
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    void hesap_aktiftenDonduruldu() {
        // TODO
    }

    @Test
    void hesap_donduruldutanAktife() {
        // TODO
    }

    @Test
    void hesap_aktiftenKapali() {
        // TODO
    }

    @Test
    void hesap_kapaliHesapYenidenAcilamaz() {
        // TODO
    }

    @Test
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        // TODO
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    void transfer_ikisiDeAktif_basarili() {
        // TODO
    }

    @Test
    void transfer_kaynakDondurulmus_reddedilmeli() {
        // TODO
    }

    @Test
    void transfer_hedefDondurulmus_reddedilmeli() {
        // TODO
    }

    @Test
    void transfer_ayniHesap_reddedilmeli() {
        // TODO
    }
}
