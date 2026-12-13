package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Entegrasyon testleri: HTTP katmanından veritabanına kadar tüm akışı test edin.
 * Endpoint ve durum kodları için docs/API.md belgesine bakın.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class AccountControllerIntegrationTest {

    /** §2.1: ilk hanesi 0 olan numara hiç üretilmez, yani bu hesap kesinlikle yoktur. */
    private static final String OLMAYAN_HESAP = "0000000001";

    @Autowired
    private MockMvc mockMvc;

    // ---------------------------------------------------------------- yardımcılar

    /** POST /api/accounts ile hesap açar, yanıttaki hesap numarasını döndürür. */
    private String hesapAc(String ad, String tur, double bakiye) throws Exception {
        String json = "{\"ownerName\":\"" + ad + "\",\"accountType\":\"" + tur
                + "\",\"initialBalance\":" + bakiye + "}";
        String yanit = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(yanit, "$.accountNumber");
    }

    private String tutar(double miktar) {
        return "{\"amount\":" + miktar + "}";
    }

    // ---------------------------------------------------------------- hesap açma

    @Test
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        String json = "{\"ownerName\":\"Ayşe Yılmaz\",\"accountType\":\"STANDARD\",\"initialBalance\":1000.0}";

        mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ownerName").value("Ayşe Yılmaz"))
                .andExpect(jsonPath("$.balance").value(1000.0))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.accountType").value("STANDARD"))
                .andExpect(jsonPath("$.accountNumber").value(org.hamcrest.Matchers.matchesPattern("[1-9][0-9]{9}")));
    }

    @Test
    void createAccount_bosAd_400Donmeli() throws Exception {
        String json = "{\"ownerName\":\"\",\"accountType\":\"STANDARD\",\"initialBalance\":100.0}";

        mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/api/accounts"));
    }

    @Test
    void createAccount_gecersizTur_400Donmeli() throws Exception {
        String json = "{\"ownerName\":\"Ali\",\"accountType\":\"GOLD\",\"initialBalance\":100.0}";

        mockMvc.perform(post("/api/accounts").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    // ---------------------------------------------------------------- hesap sorgulama

    @Test
    void getAccount_varOlanHesap_200Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 250.0);

        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.balance").value(250.0));
    }

    @Test
    @Tag("hata") // H-14: olmayan hesap için 404 yerine boş gövdeli 200 dönüyor (§7)
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + OLMAYAN_HESAP))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/api/accounts/" + OLMAYAN_HESAP));
    }

    @Test
    void getAllAccounts_200VeDiziDonmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 0.0);

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[?(@.accountNumber == '" + no + "')]").exists());
    }

    // ---------------------------------------------------------------- para yatırma

    @Test
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content(tutar(500.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500.0));
    }

    @Test
    void deposit_dondurulmusHesap_409Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 1000.0);
        mockMvc.perform(post("/api/accounts/" + no + "/freeze")).andExpect(status().isOk());

        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content(tutar(500.0)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));

        // G-4: hata durumunda bakiye değişmez
        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    @Test
    void deposit_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(post("/api/accounts/" + OLMAYAN_HESAP + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content(tutar(500.0)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deposit_tutarYok_400Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deposit_bozukJson_400Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"amount\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    // ---------------------------------------------------------------- para çekme

    @Test
    void withdraw_yeterliBakiye_200Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + no + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON).content(tutar(200.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(800.0));
    }

    @Test
    void withdraw_yetersizBakiye_422Donmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 1000.0);

        mockMvc.perform(post("/api/accounts/" + no + "/withdraw")
                        .contentType(MediaType.APPLICATION_JSON).content(tutar(5000.0)))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));

        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(jsonPath("$.balance").value(1000.0));
    }

    // ---------------------------------------------------------------- işlem geçmişi

    @Test
    void transactions_yatirmaSonrasi_kayitDonmeli() throws Exception {
        String no = hesapAc("Ali", "STANDARD", 0.0);
        mockMvc.perform(post("/api/accounts/" + no + "/deposit")
                .contentType(MediaType.APPLICATION_JSON).content(tutar(300.0)));

        mockMvc.perform(get("/api/accounts/" + no + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].type").value("DEPOSIT"))
                .andExpect(jsonPath("$[0].amount").value(300.0));
    }

    @Test
    void transactions_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + OLMAYAN_HESAP + "/transactions"))
                .andExpect(status().isNotFound());
    }
}
