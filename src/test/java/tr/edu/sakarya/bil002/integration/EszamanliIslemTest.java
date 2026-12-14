package tr.edu.sakarya.bil002.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Eşzamanlılık testleri: JMeter yük testinde (rapor Bölüm 7) bulunan kayıp güncelleme hatasını (H-15)
 * JUnit ile tekrarlanabilir hâle getirir. Aynı hesaba aynı anda birçok iş parçacığı (thread) işlem yapar.
 */
@SpringBootTest
class EszamanliIslemTest {

    private static final int IS_PARCACIGI = 20;
    private static final int ISLEM_SAYISI = 50;

    @Autowired
    private AccountService accountService;

    /** Reddedilen işlemlerin istisna türü → adet (rapor için: 500 hatalarının kaynağı). */
    private final Map<String, Integer> hataTurleri = new ConcurrentHashMap<>();

    /** Hepsi aynı anda başlasın diye: her iş parçacığı "başla" işaretini bekler. */
    private int ayniAndaCalistir(Runnable islem) throws Exception {
        ExecutorService havuz = Executors.newFixedThreadPool(IS_PARCACIGI);
        CountDownLatch basla = new CountDownLatch(1);
        AtomicInteger basarili = new AtomicInteger();
        List<Future<?>> isler = new ArrayList<>();
        for (int i = 0; i < IS_PARCACIGI; i++) {
            isler.add(havuz.submit(() -> {
                basla.await();
                for (int j = 0; j < ISLEM_SAYISI; j++) {
                    try {
                        islem.run();
                        basarili.incrementAndGet();
                    } catch (RuntimeException ex) {
                        hataTurleri.merge(ex.getClass().getSimpleName(), 1, Integer::sum);
                    }
                }
                return null;
            }));
        }
        basla.countDown();
        for (Future<?> is : isler) {
            is.get(60, TimeUnit.SECONDS);
        }
        havuz.shutdown();
        return basarili.get();
    }

    @Test
    @Tag("hata") // H-15: eşzamanlı yatırmalarda kayıp güncelleme (R-2.5)
    void deposit_eszamanli_hicbirYatirmaKaybolmamali() throws Exception {
        String no = accountService.createAccount("Eszamanli", "STANDARD", 0.0).getAccountNumber();

        int basarili = ayniAndaCalistir(() -> accountService.deposit(no, 10.0));

        double bakiye = accountService.findAccount(no).orElseThrow().getBalance();
        // R-2.5: her başarılı yatırma bakiyeye eklenmeli → bakiye = 10 x başarılı yatırma sayısı
        assertEquals(basarili * 10.0, bakiye, 0.001,
                "Başarılı yatırma: " + basarili + ", bakiye: " + bakiye + ", hatalar: " + hataTurleri);
    }

    @Test
    @Tag("hata") // H-15: eşzamanlı transferlerde para kayboluyor/oluşuyor (G-5, R-4.6)
    void transfer_eszamanliIkiYonlu_toplamParaKorunmali() throws Exception {
        String a = accountService.createAccount("A", "STANDARD", 10000.0).getAccountNumber();
        String b = accountService.createAccount("B", "STANDARD", 10000.0).getAccountNumber();
        AtomicInteger sira = new AtomicInteger();

        int basarili = ayniAndaCalistir(() -> {
            if (sira.incrementAndGet() % 2 == 0) {
                accountService.transfer(a, b, 1.0);
            } else {
                accountService.transfer(b, a, 1.0);
            }
        });

        double toplam = accountService.findAccount(a).orElseThrow().getBalance()
                + accountService.findAccount(b).orElseThrow().getBalance();
        assertTrue(basarili > 0, "Hiç transfer gerçekleşmedi");
        // G-5: transfer para yaratmaz/yok etmez → iki hesabın toplamı hep 20.000
        assertEquals(20000.0, toplam, 0.001, "Başarılı transfer: " + basarili + ", A+B: " + toplam + ", hatalar: " + hataTurleri);
    }
}
