package EtagIPSrest.models.BankCommunication;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;


public class RequestPaymentReturn {

    @SerializedName("creditTransferIdentificator")
    @Expose
    private String creditTransferIdentificator;

    @SerializedName("terminalIdentificator")
    @Expose
    private transient String terminalIdentificator;
  //private String terminalIdentificator;

    @SerializedName("creditTransferAmount")
    @Expose
    private String creditTransferAmount;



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