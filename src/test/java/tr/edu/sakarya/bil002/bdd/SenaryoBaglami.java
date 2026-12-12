package tr.edu.sakarya.bil002.bdd;

import org.springframework.stereotype.Component;

import io.cucumber.spring.ScenarioScope;

import tr.edu.sakarya.bil002.model.Account;

/**
 * Bir senaryonun adımları arasında paylaşılan veriler (senaryo bağlamı).
 *
 * Farklı adım sınıfları (ParaYatirmaAdimlari, ParaCekmeAdimlari ...) aynı hesabı kullanabilsin diye
 * hesap bilgisi burada tutulur. @ScenarioScope sayesinde her senaryo için yeni bir nesne oluşur,
 * yani bir senaryonun hesabı bir sonraki senaryoya taşınmaz.
 */
@Component
@ScenarioScope
public class SenaryoBaglami {

    /** Senaryonun Given adımında açılan hesap. */
    private Account hesap;

    /** İşlem denenmeden hemen önceki bakiye ("bakiye değişmemeli" kontrolü için). */
    private double oncekiBakiye;

    /** Reddedilen işlemin fırlattığı istisna; işlem başarılıysa null kalır. */
    private Exception yakalananHata;

    /** Transfer senaryolarında parayı alan ikinci hesap. */
    private Account hedefHesap;

    /** Transfer denenmeden önce hedef hesabın bakiyesi. */
    private double oncekiHedefBakiye;

    public Account getHedefHesap() {
        return hedefHesap;
    }

    public void setHedefHesap(Account hedefHesap) {
        this.hedefHesap = hedefHesap;
    }

    public String getHedefHesapNo() {
        return hedefHesap.getAccountNumber();
    }

    public double getOncekiHedefBakiye() {
        return oncekiHedefBakiye;
    }

    public void setOncekiHedefBakiye(double oncekiHedefBakiye) {
        this.oncekiHedefBakiye = oncekiHedefBakiye;
    }

    public Account getHesap() {
        return hesap;
    }

    public void setHesap(Account hesap) {
        this.hesap = hesap;
    }

    public String getHesapNo() {
        return hesap.getAccountNumber();
    }

    public double getOncekiBakiye() {
        return oncekiBakiye;
    }

    public void setOncekiBakiye(double oncekiBakiye) {
        this.oncekiBakiye = oncekiBakiye;
    }

    public Exception getYakalananHata() {
        return yakalananHata;
    }

    public void setYakalananHata(Exception yakalananHata) {
        this.yakalananHata = yakalananHata;
    }
}
