package tr.edu.sakarya.bil002.bdd;

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Hesap durumu geçişlerine özgü adımlar (dondurma, çözme, kapatma). Feature: hesap_durumu.feature
 *
 * Senaryolardaki durum adları Gereksinimler §4.2 tablosundakiyle aynıdır: ACTIVE, FROZEN, CLOSED.
 * İşlem adları: dondurma (freezeAccount), çözme (unfreezeAccount), kapatma (closeAccount).
 */
public class HesapDurumuAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private SenaryoBaglami baglam;

    /** İstenen durumda ve bakiyede bir hesap hazırlar. CLOSED hesap yalnızca 0 bakiyeyle hazırlanabilir (R-7.2). */
    @Given("{word} durumunda ve bakiyesi {double} TL olan bir hesap mevcut")
    public void durumluHesapMevcut(String durum, double bakiye) {
        baglam.setHesap(accountService.createAccount("BDD Müşteri", "STANDARD", bakiye));
        String hesapNo = baglam.getHesapNo();
        switch (durum) {
            case "ACTIVE":
                break;
            case "FROZEN":
                accountService.freezeAccount(hesapNo);
                break;
            case "CLOSED":
                accountService.closeAccount(hesapNo);
                break;
            default:
                throw new IllegalArgumentException("Bilinmeyen hesap durumu: " + durum);
        }
    }

    /** Başarılı olması beklenen durum işlemi: istisna gelirse senaryo kırmızı olur. */
    @When("hesaba {word} işlemi uygulanır")
    public void hesabaIslemUygulanir(String islem) {
        islemiYap(islem);
    }

    /** Reddedilmesi beklenen durum işlemi: istisna yakalanıp bağlama yazılır. */
    @When("hesaba {word} işlemi uygulanmaya çalışılır")
    public void hesabaIslemUygulanmayaCalisilir(String islem) {
        baglam.setOncekiBakiye(accountService.getAccount(baglam.getHesapNo()).getBalance());
        try {
            islemiYap(islem);
        } catch (Exception e) {
            baglam.setYakalananHata(e);
        }
    }

    /** İş dilindeki işlem adını servis metoduna çevirir. */
    private void islemiYap(String islem) {
        String hesapNo = baglam.getHesapNo();
        switch (islem) {
            case "dondurma":
                accountService.freezeAccount(hesapNo);
                break;
            case "çözme":
                accountService.unfreezeAccount(hesapNo);
                break;
            case "kapatma":
                accountService.closeAccount(hesapNo);
                break;
            default:
                throw new IllegalStateException("Bilinmeyen işlem adı (senaryo yazım hatası): " + islem);
        }
    }
}
