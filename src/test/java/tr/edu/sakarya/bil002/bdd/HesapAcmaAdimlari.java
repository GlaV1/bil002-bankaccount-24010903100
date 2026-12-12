package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Hesap açmaya özgü adımlar. Feature: hesap_acma.feature
 *
 * Ad ve hesap türü tırnak içinde yazılır ({string}); böylece boş ad ("") ve boşluklu ad ("   ") de
 * senaryoda ifade edilebilir.
 */
public class HesapAcmaAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** Art arda açılan hesapların numaraları (R-1.5 senaryosu için). Her senaryoda yeni nesne, yani boş liste. */
    private final List<String> acilanNumaralar = new ArrayList<>();

    @When("{string} adına {string} türünde {double} TL bakiyeyle hesap açılır")
    public void hesapAcilir(String ad, String tur, double bakiye) {
        baglam.setHesap(accountService.createAccount(ad, tur, bakiye));
    }

    /** R-1.3: başlangıç bakiyesi verilmezse (null) bakiye 0 kabul edilir. */
    @When("{string} adına {string} türünde başlangıç bakiyesi belirtilmeden hesap açılır")
    public void bakiyesizHesapAcilir(String ad, String tur) {
        baglam.setHesap(accountService.createAccount(ad, tur, null));
    }

    @When("{string} adına {string} türünde {double} TL bakiyeyle hesap açılmaya çalışılır")
    public void hesapAcilmayaCalisilir(String ad, String tur, double bakiye) {
        try {
            baglam.setHesap(accountService.createAccount(ad, tur, bakiye));
        } catch (Exception e) {
            baglam.setYakalananHata(e);
        }
    }

    @When("{int} hesap art arda açılır")
    public void hesaplarArtArdaAcilir(int adet) {
        for (int i = 0; i < adet; i++) {
            acilanNumaralar.add(accountService.createAccount("BDD Müşteri " + i, "STANDARD", 0.0).getAccountNumber());
        }
    }

    /** §2.1: 10 haneli, yalnızca rakam, ilk hanesi 0 olmayan numara. */
    @Then("hesap numarası 10 haneli olmalı ve 0 ile başlamamalı")
    public void hesapNumarasiGecerliOlmali() {
        String no = baglam.getHesapNo();
        assertTrue(no.matches("[1-9][0-9]{9}"), "Geçersiz hesap numarası: " + no);
    }

    /** R-1.7: hesap açılışı için işlem kaydı oluşturulmaz. */
    @Then("hesabın işlem geçmişi boş olmalı")
    public void islemGecmisiBosOlmali() {
        assertTrue(accountService.getTransactionHistory(baglam.getHesapNo()).isEmpty(),
                "Hesap açılışında işlem kaydı oluşmamalıydı");
    }

    /** R-1.5: numaralar benzersiz olmalı. Set (küme) tekrarları atar; boyut aynıysa tekrar yoktur. */
    @Then("tüm hesap numaraları farklı olmalı")
    public void tumNumaralarFarkliOlmali() {
        assertEquals(acilanNumaralar.size(), new HashSet<>(acilanNumaralar).size(),
                "Aynı numarayı alan hesaplar var: " + acilanNumaralar);
    }
}
