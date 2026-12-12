package tr.edu.sakarya.bil002.bdd;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Para yatırmaya özgü adımlar (When).
 * Hesap açma ve sonuç kontrolü adımları OrtakAdimlar sınıfındadır.
 */
public class ParaYatirmaAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** Başarılı olması beklenen yatırma: istisna gelirse senaryo kırmızı olur. */
    @When("hesaba {double} TL yatırılır")
    public void hesabaParaYatirilir(double tutar) {
        accountService.deposit(baglam.getHesapNo(), tutar);
    }

    /** Reddedilmesi beklenen yatırma: istisna yakalanıp bağlama yazılır, Then adımı kontrol eder. */
    @When("hesaba {double} TL yatırılmaya çalışılır")
    public void hesabaParaYatirilmayaCalisilir(double tutar) {
        baglam.setOncekiBakiye(accountService.getAccount(baglam.getHesapNo()).getBalance());
        try {
            accountService.deposit(baglam.getHesapNo(), tutar);
        } catch (Exception e) {
            baglam.setYakalananHata(e);
        }
    }
}
