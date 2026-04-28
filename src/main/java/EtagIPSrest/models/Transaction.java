package EtagIPSrest.models;



/**
 * Created by marti on 1/28/2025.
 */
public class Transaction {

    private Double amount;
    private String creditTransferIdentificator;

    public Transaction() {
    }

    public Transaction(Double amount, String creditTransferIdentificator) {
        super();
        this.amount = amount;
        this.creditTransferIdentificator=creditTransferIdentificator;

    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getCreditTransferIdentificator() {
        return creditTransferIdentificator;
    }

    public void setCreditTransferIdentificator(String creditTransferIdentificator) {
        this.creditTransferIdentificator = creditTransferIdentificator;
    }
}
