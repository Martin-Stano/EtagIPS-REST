package EtagIPSrest.models.BankCommunication;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class RequestToPay {

    @SerializedName("creditTransferIdentificator")
    @Expose
    private String creditTransferIdentificator;

    @SerializedName("terminalIdentificator")
    @Expose
    private String terminalIdentificator;

    @SerializedName("creditTransferAmount")
    @Expose
    private String creditTransferAmount;

    @SerializedName("creditTransferAmountCurrency")
    @Expose
    private String creditTransferAmountCurrency;

    @SerializedName("debtorAccountNumber")
    @Expose
    private String debtorAccountNumber;

    @SerializedName("oneTimeCode")
    @Expose
    private String oneTimeCode;

    @SerializedName("debtorReference")
    @Expose
    private String debtorReference;

    @SerializedName("debtorName")
    @Expose
    private String debtorName;

    @SerializedName("debtorAddress")
    @Expose
    private String debtorAddress;

    @SerializedName("paymentPurpose")
    @Expose
    private String paymentPurpose;



    public String getCreditTransferIdentificator() {
        return creditTransferIdentificator;
    }


    public void setCreditTransferIdentificator(String creditTransferIdentificator) {
        this.creditTransferIdentificator = creditTransferIdentificator;
    }



    public String getTerminalIdentificator() {
        return terminalIdentificator;
    }


    public void setTerminalIdentificator(String terminalIdentificator) {
        this.terminalIdentificator = terminalIdentificator;
    }



    public String getCreditTransferAmount() {
        return creditTransferAmount;
    }


    public void setCreditTransferAmount(String creditTransferAmount) {
        this.creditTransferAmount = creditTransferAmount;
    }

    public String getCreditTransferAmountCurrency() {
        return creditTransferAmountCurrency;
    }

    public void setCreditTransferAmountCurrency(String creditTransferAmountCurrency) {
        this.creditTransferAmountCurrency = creditTransferAmountCurrency;
    }

    public String getDebtorAccountNumber() {
        return debtorAccountNumber;
    }

    public void setDebtorAccountNumber(String debtorAccountNumber) {
        this.debtorAccountNumber = debtorAccountNumber;
    }

    public String getOneTimeCode() {
        return oneTimeCode;
    }

    public void setOneTimeCode(String oneTimeCode) {
        this.oneTimeCode = oneTimeCode;
    }

    public String getDebtorReference() {
        return debtorReference;
    }

    public void setDebtorReference(String debtorReference) {
        this.debtorReference = debtorReference;
    }

    public String getDebtorName() {
        return debtorName;
    }

    public void setDebtorName(String debtorName) {
        this.debtorName = debtorName;
    }

    public String getDebtorAddress() {
        return debtorAddress;
    }

    public void setDebtorAddress(String debtorAddress) {
        this.debtorAddress = debtorAddress;
    }

    public String getPaymentPurpose() {
        return paymentPurpose;
    }

    public void setPaymentPurpose(String paymentPurpose) {
        this.paymentPurpose = paymentPurpose;
    }

    public void readFromQRtext(String QRtext){
        System.out.println("Usao u readFromQRtext:");
        RequestToPay requestToPay=new RequestToPay();
        String[] splitString = QRtext.split("\\|");
        for (String s: splitString) {
            //Do your stuff here
            System.out.println(s);
            String[] tmpString = s.split(":");

            switch(tmpString[0]){
                case "O":
                    this.setDebtorAccountNumber(tmpString[1]);
                    break;
                case "P":
                    this.setDebtorName(tmpString[1]);
                    break;
                case "RK":
                    this.setDebtorReference(tmpString[1]);
                    break;
                case "JS":
                    this.setOneTimeCode(tmpString[1]);
                    break;
            }

        }



    }

/*  @JsonAnyGetter
    public Map<String, Object> getAdditionalProperties() {
        return this.additionalProperties;
    }

    @JsonAnySetter
    public void setAdditionalProperty(String name, Object value) {
        this.additionalProperties.put(name, value);
    }
*/
}