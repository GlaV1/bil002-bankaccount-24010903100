package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** /api/transactions uç noktalarının (transfer, işlem geçmişi) entegrasyon testleri. */
@SpringBootTest
@AutoConfigureMockMvc
class TransactionControllerIntegrationTest {

    private static final String OLMAYAN_HESAP = "0000000001";

    @Autowired
    private MockMvc mockMvc;

    private String hesapAc(double bakiye) throws Exception {
        String json = "{\"ownerName\":\"Ali\",\"accountType\":\"STANDARD\",\"initialBalance\":" + bakiye + "}";
        String yanit = mockMvc.perform(post("/api/accounts")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(yanit, "$.accountNumber");
    }

    private String transferJson(String kaynak, String hedef, double miktar) {
        return "{\"fromAccount\":\"" + kaynak + "\",\"toAccount\":\"" + hedef + "\",\"amount\":" + miktar + "}";
    }

    @Test
    void transfer_gecerli_200VeBakiyelerGuncellenmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON).content(transferJson(kaynak, hedef, 300.0)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fromAccount").value(kaynak))
                .andExpect(jsonPath("$.toAccount").value(hedef))
                .andExpect(jsonPath("$.amount").value(300.0));

        mockMvc.perform(get("/api/accounts/" + kaynak)).andExpect(jsonPath("$.balance").value(700.0));
        mockMvc.perform(get("/api/accounts/" + hedef)).andExpect(jsonPath("$.balance").value(300.0));
    }

    @Test
    void transfer_yetersizBakiye_422Donmeli() throws Exception {
        String kaynak = hesapAc(100.0);
        String hedef = hesapAc(0.0);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON).content(transferJson(kaynak, hedef, 500.0)))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(get("/api/accounts/" + kaynak)).andExpect(jsonPath("$.balance").value(100.0));
        mockMvc.perform(get("/api/accounts/" + hedef)).andExpect(jsonPath("$.balance").value(0.0));
    }

    @Test
    void transfer_olmayanHedef_404Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON).content(transferJson(kaynak, OLMAYAN_HESAP, 100.0)))
                .andExpect(status().isNotFound());
    }

    @Test
    void transfer_hedefEksik_400Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String json = "{\"fromAccount\":\"" + kaynak + "\",\"amount\":100.0}";

        mockMvc.perform(post("/api/transactions/transfer")
                        .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void history_alternatifYol_200Donmeli() throws Exception {
        String kaynak = hesapAc(1000.0);
        String hedef = hesapAc(0.0);
        mockMvc.perform(post("/api/transactions/transfer")
                .contentType(MediaType.APPLICATION_JSON).content(transferJson(kaynak, hedef, 250.0)));

        mockMvc.perform(get("/api/transactions/" + hedef))
                .andExpect(status().isOk())
                // R-4.7: hedef hesapta da TRANSFER tipinde SUCCESS kaydı oluşur
                .andExpect(jsonPath("$[0].type").value("TRANSFER"))
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[0].amount").value(250.0))
                .andExpect(jsonPath("$[0].balanceAfter").value(250.0));
    }
}
