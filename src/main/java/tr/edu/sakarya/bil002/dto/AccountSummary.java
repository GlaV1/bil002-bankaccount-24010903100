package tr.edu.sakarya.bil002.dto;

/**
 * GET /api/accounts/{no}/summary cevabı: hesabın işlem özeti.
 * TDD bölümünde eklenen yeni özellik.
 */
public class AccountSummary {

    private final String accountNumber;
    private final double totalDeposited;
    private final double totalWithdrawn;
    private final int transactionCount;

    public AccountSummary(String accountNumber, double totalDeposited, double totalWithdrawn,
                          int transactionCount) {
        this.accountNumber = accountNumber;
        this.totalDeposited = totalDeposited;
        this.totalWithdrawn = totalWithdrawn;
        this.transactionCount = transactionCount;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getTotalDeposited() {
        return totalDeposited;
    }

    public double getTotalWithdrawn() {
        return totalWithdrawn;
    }

    public int getTransactionCount() {
        return transactionCount;
    }
}
