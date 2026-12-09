package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;

import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu testleri: kaynak kodu inceleyerek dal kapsama (branch coverage) hedefleyin.
 * Her if-else dalı için en az bir test olmalı. Kapsama raporu: mvn test → target/site/jacoco/index.html
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
class AccountServiceWhiteBoxTest {

    private static final double TOL = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private TransactionRepository transactionRepository;

    private Account hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Test", tur, bakiye);
    }

    // ===================== calculateInterest: oran seçimi (PREMIUM ? 5 : 3) =====================

    @Test
    void calculateInterest_standartHesap_dogruFaiz() {
        // Dal: oran = 3 (STANDARD). 12.000 TL için faiz tam lira çıktığından sonuç doğru: 12.030
        Account hesap = hesapAc("STANDARD", 12000.0);

        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());

        assertEquals(12030.0, sonuc.getBalance(), TOL);
    }

    @Test
    void calculateInterest_premiumHesap_dogruFaiz() {
        // Dal: oran = 5 (PREMIUM). 12.000 × 0,05 / 12 = 50
        Account hesap = hesapAc("PREMIUM", 12000.0);

        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());

        assertEquals(12050.0, sonuc.getBalance(), TOL);
    }

    @Tag("hata")
    @Test
    void calculateInterest_kucukBakiye_faizSifirOlmamali() {
        // R-8.3: 100 × 0,03 / 12 = 0,25 TL faiz. Kodda bakiye longValue() ile tam sayıya çevrilip
        // tamsayı bölmesi yapıldığı için küçük bakiyelerde faiz 0 çıkıyor. Rapor: H-08
        Account hesap = hesapAc("STANDARD", 100.0);

        Account sonuc = accountService.calculateInterest(hesap.getAccountNumber());

        assertEquals(100.25, sonuc.getBalance(), TOL);
    }

    // ===================== checkDailyWithdrawalLimit: STANDARD ve PREMIUM dalları =====================

    @Test
    void withdraw_gunlukLimitKontrol_standart() {
        // Dal: STANDARD, toplam <= 5000 (geçer) ve toplam > 5000 (reddedilir). Birikim kontrolü.
        Account hesap = hesapAc("STANDARD", 10000.0);
        String no = hesap.getAccountNumber();

        accountService.withdraw(no, 3000.0);
        accountService.withdraw(no, 2000.0);

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 1.0));
        assertEquals(5000.0, accountService.getAccount(no).getBalance(), TOL);
    }

    @Test
    void withdraw_gunlukLimitKontrol_premium() {
        // Dal: PREMIUM, toplam < 20000 (geçer: kara kutuda hiç kapsanmamış dal) ve toplam >= 20000 (reddedilir).
        Account hesap = hesapAc("PREMIUM", 30000.0);
        String no = hesap.getAccountNumber();

        accountService.withdraw(no, 5000.0);
        accountService.withdraw(no, 10000.0);

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 5000.01));
        assertEquals(15000.0, accountService.getAccount(no).getBalance(), TOL);
    }

    @Test
    void withdraw_bugunkuCekimlerLimiteSayilir() {
        // Bugünün çekimi (zaman damgası şimdi) toplama girmeli: 4000 + 1000,01 > 5000
        Account hesap = hesapAc("STANDARD", 20000.0);
        String no = hesap.getAccountNumber();
        transactionRepository.save(new Transaction(no, TransactionType.WITHDRAWAL, 4000.0, 16000.0,
                "Bugünkü çekim", TransactionStatus.SUCCESS));

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 1000.01));
    }

    @Tag("hata")
    @Test
    void withdraw_dunkuCekimlerGunlukLimiteSayilmamali() {
        // G-6 ve Bölüm 3: yalnızca o günün çekimleri toplanır; önceki günlerin çekimleri limite
        // dahil edilmez. Dünün 4000 TL'lik çekimi varken bugün 2000 TL çekilebilmeli. Rapor: H-12
        Account hesap = hesapAc("STANDARD", 20000.0);
        String no = hesap.getAccountNumber();
        Transaction dunku = new Transaction(no, TransactionType.WITHDRAWAL, 4000.0, 16000.0,
                "Dünkü çekim", TransactionStatus.SUCCESS);
        dunku.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunku);

        Account sonuc = accountService.withdraw(no, 2000.0);

        assertEquals(18000.0, sonuc.getBalance(), TOL);
    }

    // ===================== TransactionService.getDailyWithdrawalTotal: filtreler =====================

    @Test
    void getDailyWithdrawalTotal_yalnizBasariliCekimleriTopla() {
        // Toplama yalnızca WITHDRAWAL tipi ve SUCCESS durumu girmeli (başarısız ve transfer girmez).
        Account hesap = hesapAc("STANDARD", 0.0);
        String no = hesap.getAccountNumber();
        transactionRepository.save(new Transaction(no, TransactionType.WITHDRAWAL, 1000.0, 0.0,
                "başarılı çekim", TransactionStatus.SUCCESS));
        transactionRepository.save(new Transaction(no, TransactionType.WITHDRAWAL, 7000.0, 0.0,
                "başarısız çekim", TransactionStatus.FAILED));
        transactionRepository.save(new Transaction(no, TransactionType.TRANSFER, 5000.0, 0.0,
                "transfer", TransactionStatus.SUCCESS));

        assertEquals(1000.0, transactionService.getDailyWithdrawalTotal(no), TOL);
    }

    @Test
    void getDailyWithdrawalTotal_islemYoksa_sifir() {
        Account hesap = hesapAc("STANDARD", 0.0);

        assertEquals(0.0, transactionService.getDailyWithdrawalTotal(hesap.getAccountNumber()), TOL);
    }

    // ===================== amount == null dalları (deposit, withdraw, transfer) =====================

    @Test
    void deposit_nullTutar_reddedilmeli() {
        // Dal: amount == null (koşulun ilk yarısı)
        Account hesap = hesapAc("STANDARD", 100.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, null));

        assertEquals(100.0, accountService.getAccount(no).getBalance(), TOL);
    }

    @Test
    void withdraw_nullTutar_reddedilmeli() {
        Account hesap = hesapAc("STANDARD", 100.0);
        String no = hesap.getAccountNumber();

        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, null));

        assertEquals(100.0, accountService.getAccount(no).getBalance(), TOL);
    }

    @Test
    void transfer_nullTutar_reddedilmeli() {
        Account kaynak = hesapAc("STANDARD", 100.0);
        Account hedef = hesapAc("STANDARD", 0.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(
                kaynak.getAccountNumber(), hedef.getAccountNumber(), null));

        assertEquals(100.0, accountService.getAccount(kaynak.getAccountNumber()).getBalance(), TOL);
    }

    // ===================== findAccount ve getAllAccounts (hiç çağrılmayan metotlar) =====================

    @Test
    void findAccount_mevcutHesap_doluDoner() {
        Account hesap = hesapAc("STANDARD", 10.0);

        Optional<Account> bulunan = accountService.findAccount(hesap.getAccountNumber());

        assertTrue(bulunan.isPresent());
        assertEquals(hesap.getAccountNumber(), bulunan.get().getAccountNumber());
    }

    @Test
    void findAccount_olmayanHesap_bosDoner() {
        assertTrue(accountService.findAccount("0000000001").isEmpty());
    }

    @Test
    void getAllAccounts_yeniHesapListedeBulunur() {
        Account hesap = hesapAc("STANDARD", 10.0);

        List<Account> hepsi = accountService.getAllAccounts();

        assertTrue(hepsi.stream().anyMatch(a -> a.getAccountNumber().equals(hesap.getAccountNumber())));
    }

    // ===================== generateAccountNumber: benzersizlik kontrolü yok =====================

    @Tag("hata")
    @Test
    void createAccount_ayniRastgeleSayiUretilirse_numaraCakismamali() {
        // R-1.5: hiçbir koşulda iki hesap aynı numarayı almamalı. Kod rastgele sayı üretip veritabanında
        // var mı diye bakmıyor. Rastgele sayı üreticisini aynı tohumla kurarak çakışmayı zorluyoruz.
        // Rapor: H-13
        Object orijinal = ReflectionTestUtils.getField(accountService, "random");
        try {
            ReflectionTestUtils.setField(accountService, "random", new Random(42L));
            Account ilk = accountService.createAccount("Ali", "STANDARD", 0.0);
            ReflectionTestUtils.setField(accountService, "random", new Random(42L));
            Account ikinci = accountService.createAccount("Veli", "STANDARD", 0.0);

            assertNotEquals(ilk.getAccountNumber(), ikinci.getAccountNumber(),
                    "İki farklı hesap aynı numarayı aldı");
        } finally {
            ReflectionTestUtils.setField(accountService, "random", orijinal);
        }
    }
}
