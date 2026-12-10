package tr.edu.sakarya.bil002.integration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * TDD: yeni özellik olan GET /api/accounts/{no}/summary (hesap özeti) için testler.
 * Bu testler özellik yazılmadan ÖNCE yazıldı (kırmızı adım).
 */
@SpringBootTest
@AutoConfigureMockMvc
class AccountSummaryTddTest {

    /** §2.1: ilk hanesi 0 olan numara hiç üretilmez, yani bu hesap kesinlikle yoktur. */
    private static final String OLMAYAN_HESAP = "0000000001";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AccountService accountService;

    @Test
    void summary_yatirmaVeCekimSonrasi_toplamlarDogruDonmeli() throws Exception {
        Account hesap = accountService.createAccount("Ayse", "STANDARD", 1000.0);
        String no = hesap.getAccountNumber();
        accountService.deposit(no, 500.0);
        accountService.deposit(no, 300.0);
        accountService.withdraw(no, 200.0);

        mockMvc.perform(get("/api/accounts/" + no + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no))
                .andExpect(jsonPath("$.totalDeposited").value(800.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(200.0))
                .andExpect(jsonPath("$.transactionCount").value(3));
    }

    @Test
    void summary_hicIslemYok_sifirlarDonmeli() throws Exception {
        Account hesap = accountService.createAccount("Mehmet", "PREMIUM", 50.0);
        String no = hesap.getAccountNumber();

        mockMvc.perform(get("/api/accounts/" + no + "/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalDeposited").value(0.0))
                .andExpect(jsonPath("$.totalWithdrawn").value(0.0))
                .andExpect(jsonPath("$.transactionCount").value(0));
    }

    @Test
    void summary_olmayanHesap_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + OLMAYAN_HESAP + "/summary"))
                .andExpect(status().isNotFound());
    }
}
