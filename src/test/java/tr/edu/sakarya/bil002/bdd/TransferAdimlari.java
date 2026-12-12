package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Transfere özgü adımlar. Feature: transfer.feature
 *
 * Kaynak hesap OrtakAdimlar'daki "aktif bir hesap mevcut ..." adımıyla açılır (baglam.hesap).
 * Hedef hesap bu sınıftaki adımlarla açılır (baglam.hedefHesap).
 */
public class TransferAdimlari {

    /** Var olmayan hesap numarası: §2.1'e göre ilk hane 0 olamaz, yani sistem bu numarayı hiç üretmez. */
    private static final String OLMAYAN_HESAP_NO = "0000000000";

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    // ---------- Given: hedef hesap ----------

    @Given("aktif bir hedef hesap mevcut ve bakiyesi {double} TL")
    public void aktifBirHedefHesapMevcut(double bakiye) {
        baglam.setHedefHesap(accountService.createAccount("BDD Alıcı", "STANDARD", bakiye));
    }

    /** "dondurulmuş" veya "kapalı" bir hedef hesap açar. Kapatmak için bakiye 0 olmalı (R-7.2). */
    @Given("{word} bir hedef hesap mevcut")
    public void durumluHedefHesapMevcut(String durum) {
        Account hedef = accountService.createAccount("BDD Alıcı", "STANDARD", 0.0);
        if ("dondurulmuş".equals(durum)) {
            accountService.freezeAccount(hedef.getAccountNumber());
        } else if ("kapalı".equals(durum)) {
            accountService.closeAccount(hedef.getAccountNumber());
        } else {
            throw new IllegalArgumentException("Bilinmeyen hesap durumu: " + durum);
        }
        baglam.setHedefHesap(hedef);
    }

    // ---------- When: transfer ----------

    @When("hedef hesaba {double} TL transfer edilir")
    public void hedefHesabaTransferEdilir(double tutar) {
        accountService.transfer(baglam.getHesapNo(), baglam.getHedefHesapNo(), tutar);
    }

    @When("hedef hesaba {double} TL transfer edilmeye çalışılır")
    public void hedefHesabaTransferEdilmeyeCalisilir(double tutar) {
        baglam.setOncekiHedefBakiye(bakiyesi(baglam.getHedefHesapNo()));
        transferDene(baglam.getHedefHesapNo(), tutar);
    }

    @When("hesabın kendisine {double} TL transfer edilmeye çalışılır")
    public void hesabinKendisineTransferEdilmeyeCalisilir(double tutar) {
        transferDene(baglam.getHesapNo(), tutar);
    }

    @When("olmayan bir hesaba {double} TL transfer edilmeye çalışılır")
    public void olmayanHesabaTransferEdilmeyeCalisilir(double tutar) {
        transferDene(OLMAYAN_HESAP_NO, tutar);
    }

    /** Kaynak hesaptan verilen hesaba transferi dener; hata gelirse bağlama yazar. */
    private void transferDene(String hedefNo, double tutar) {
        baglam.setOncekiBakiye(bakiyesi(baglam.getHesapNo()));
        try {
            accountService.transfer(baglam.getHesapNo(), hedefNo, tutar);
        } catch (Exception e) {
            baglam.setYakalananHata(e);
        }
    }

    // ---------- Then: hedef hesabın sonucu ----------

    @Then("hedef hesabın bakiyesi {double} TL olmalı")
    public void hedefHesabinBakiyesiOlmali(double beklenen) {
        assertEquals(beklenen, bakiyesi(baglam.getHedefHesapNo()), 0.001);
    }

    @Then("hedef hesabın bakiyesi değişmemeli")
    public void hedefHesabinBakiyesiDegismemeli() {
        assertEquals(baglam.getOncekiHedefBakiye(), bakiyesi(baglam.getHedefHesapNo()), 0.001);
    }

    @Then("hedef hesabın işlem geçmişinde SUCCESS durumunda TRANSFER kaydı bulunmalı")
    public void hedefHesabinGecmisindeTransferKaydiBulunmali() {
        boolean varMi = accountService.getTransactionHistory(baglam.getHedefHesapNo()).stream()
                .anyMatch(t -> t.getType() == TransactionType.TRANSFER
                        && t.getStatus() == TransactionStatus.SUCCESS);
        assertTrue(varMi, "Hedef hesabın işlem geçmişinde başarılı TRANSFER kaydı bulunamadı");
    }

    private double bakiyesi(String hesapNo) {
        return accountService.getAccount(hesapNo).getBalance();
    }
}
