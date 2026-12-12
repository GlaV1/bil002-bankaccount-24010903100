package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.ParameterType;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Birden fazla feature dosyasının kullandığı ortak adımlar:
 * hesap açma (Given) ve sonuç kontrolleri (Then).
 *
 * Bir adım cümlesi yalnızca bir sınıfta tanımlanabilir; bu yüzden ortak cümleler burada toplanır.
 */
public class OrtakAdimlar {

    /** Senaryodaki iş dilindeki hata adını servisin fırlattığı istisna türüyle eşleştirir (Gereksinimler §7). */
    private static final Map<String, Class<? extends Exception>> HATA_TURLERI = Map.of(
            "geçersiz tutar", IllegalArgumentException.class,
            "geçersiz istek", IllegalArgumentException.class,
            "hesap bulunamadı", AccountNotFoundException.class,
            "hesap durumu", InvalidAccountStateException.class,
            "yetersiz bakiye", InsufficientBalanceException.class,
            "limit aşımı", LimitExceededException.class);

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    // ---------- Given: başlangıç durumu ----------

    @Given("aktif bir hesap mevcut ve bakiyesi {double} TL")
    public void aktifBirHesapMevcut(double bakiye) {
        baglam.setHesap(accountService.createAccount("BDD Müşteri", "STANDARD", bakiye));
    }

    /**
     * Özel parametre tipi {hesapTuru}: cümlede yalnızca STANDARD veya PREMIUM kelimesiyle eşleşir.
     * {word} kullansaydık "aktif bir hedef hesap ..." cümlesi de bu adıma uyardı (belirsiz adım hatası).
     */
    @ParameterType("STANDARD|PREMIUM")
    public String hesapTuru(String tur) {
        return tur;
    }

    @Given("aktif bir {hesapTuru} hesap mevcut ve bakiyesi {double} TL")
    public void aktifBirTurdeHesapMevcut(String hesapTuru, double bakiye) {
        baglam.setHesap(accountService.createAccount("BDD Müşteri", hesapTuru, bakiye));
    }

    @Given("dondurulmuş bir hesap mevcut")
    public void dondurulmusBirHesapMevcut() {
        dondurulmusBirHesapMevcutVeBakiyesi(250.0);
    }

    @Given("dondurulmuş bir hesap mevcut ve bakiyesi {double} TL")
    public void dondurulmusBirHesapMevcutVeBakiyesi(double bakiye) {
        baglam.setHesap(accountService.createAccount("BDD Müşteri", "STANDARD", bakiye));
        accountService.freezeAccount(baglam.getHesapNo());
    }

    /** Kapatmak için bakiye tam 0 olmalı (R-7.2), bu yüzden 0 TL ile açılıp kapatılır. */
    @Given("kapalı bir hesap mevcut")
    public void kapaliBirHesapMevcut() {
        baglam.setHesap(accountService.createAccount("BDD Müşteri", "STANDARD", 0.0));
        accountService.closeAccount(baglam.getHesapNo());
    }

    // ---------- Then: beklenen sonuç ----------

    @Then("hesabın durumu {word} olmalı")
    public void hesabinDurumuOlmali(String durum) {
        AccountStatus beklenen = AccountStatus.valueOf(durum);
        assertEquals(beklenen, accountService.getAccount(baglam.getHesapNo()).getStatus());
    }

    @Then("bakiye {double} TL olmalı")
    public void bakiyeOlmali(double beklenen) {
        assertEquals(beklenen, guncelBakiye(), 0.001);
    }

    @Then("işlem reddedilmeli")
    public void islemReddedilmeli() {
        assertNotNull(baglam.getYakalananHata(), "İşlemin reddedilmesi bekleniyordu ama başarılı oldu");
    }

    @Then("işlem {string} hatasıyla reddedilmeli")
    public void islemHatasiylaReddedilmeli(String hataAdi) {
        islemReddedilmeli();
        Class<? extends Exception> beklenenTur = HATA_TURLERI.get(hataAdi);
        assertNotNull(beklenenTur, "Bilinmeyen hata adı: " + hataAdi);
        assertInstanceOf(beklenenTur, baglam.getYakalananHata(),
                "Reddetme sebebi yanlış: " + baglam.getYakalananHata().getMessage());
    }

    @Then("bakiye değişmemeli")
    public void bakiyeDegismemeli() {
        assertEquals(baglam.getOncekiBakiye(), guncelBakiye(), 0.001);
    }

    @Then("işlem geçmişinde {word} kaydı bulunmalı")
    public void islemGecmisindeKayitBulunmali(String tip) {
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(baglam.getHesapNo()).stream()
                .anyMatch(t -> t.getType() == beklenenTip);
        assertTrue(varMi, "İşlem geçmişinde " + tip + " kaydı bulunamadı");
    }

    @Then("işlem geçmişinde {word} durumunda {word} kaydı bulunmalı")
    public void islemGecmisindeDurumluKayitBulunmali(String durum, String tip) {
        TransactionStatus beklenenDurum = TransactionStatus.valueOf(durum);
        TransactionType beklenenTip = TransactionType.valueOf(tip);
        boolean varMi = accountService.getTransactionHistory(baglam.getHesapNo()).stream()
                .anyMatch(t -> t.getType() == beklenenTip && t.getStatus() == beklenenDurum);
        assertTrue(varMi, "İşlem geçmişinde " + durum + " durumunda " + tip + " kaydı bulunamadı");
    }

    private double guncelBakiye() {
        return accountService.getAccount(baglam.getHesapNo()).getBalance();
    }
}
