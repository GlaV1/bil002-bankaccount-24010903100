package tr.edu.sakarya.bil002.bdd;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Faiz hesaplamaya özgü adımlar. Feature: faiz.feature
 */
public class FaizAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** Başarılı olması beklenen faiz uygulaması. */
    @When("aylık faiz uygulanır")
    public void aylikFaizUygulanir() {
        accountService.calculateInterest(baglam.getHesapNo());
    }

    /** Reddedilmesi beklenen faiz uygulaması: istisna yakalanıp bağlama yazılır. */
    @When("aylık faiz uygulanmaya çalışılır")
    public void aylikFaizUygulanmayaCalisilir() {
        baglam.setOncekiBakiye(accountService.getAccount(baglam.getHesapNo()).getBalance());
        try {
            accountService.calculateInterest(baglam.getHesapNo());
        } catch (Exception e) {
            baglam.setYakalananHata(e);
        }
    }

    /** R-8.5: INTEREST kaydının tutarı faiz tutarına eşit olmalı (0,001 tolerans, G-2). */
    @Then("işlem geçmişinde {double} TL tutarında INTEREST kaydı bulunmalı")
    public void interestKaydiBulunmali(double faiz) {
        boolean varMi = accountService.getTransactionHistory(baglam.getHesapNo()).stream()
                .anyMatch(t -> t.getType() == TransactionType.INTEREST
                        && t.getStatus() == TransactionStatus.SUCCESS
                        && Math.abs(t.getAmount() - faiz) < 0.001);
        assertTrue(varMi, "İşlem geçmişinde " + faiz + " TL tutarında başarılı INTEREST kaydı bulunamadı");
    }
}
