package tr.edu.sakarya.bil002.bdd;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Para çekmeye özgü adımlar (When). Feature: para_cekme.feature
 */
public class ParaCekmeAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** Başarılı olması beklenen çekim: istisna gelirse senaryo kırmızı olur. */
    @When("hesaptan {double} TL çekilir")
    public void hesaptanParaCekilir(double tutar) {
        accountService.withdraw(baglam.getHesapNo(), tutar);
    }

    /** Reddedilmesi beklenen çekim: istisna yakalanıp bağlama yazılır, Then adımı kontrol eder. */
    @When("hesaptan {double} TL çekilmeye çalışılır")
    public void hesaptanParaCekilmeyeCalisilir(double tutar) {
        baglam.setOncekiBakiye(accountService.getAccount(baglam.getHesapNo()).getBalance());
        try {
            accountService.withdraw(baglam.getHesapNo(), tutar);
        } catch (Exception e) {
            baglam.setYakalananHata(e);
        }
    }
}
