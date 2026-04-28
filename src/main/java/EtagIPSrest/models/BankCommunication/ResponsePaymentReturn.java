package EtagIPSrest.models.BankCommunication;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;


@JsonIgnoreProperties
public class ResponsePaymentReturn {

    @JsonProperty("creditTransferIdentificator")
    private String creditTransferIdentificator;

    @JsonProperty("terminalIdentificator")
    private String terminalIdentificator;

    @JsonProperty("approvalCode")
    private String approvalCode;

    @JsonProperty("statusCode")
    private String statusCode;

    @JsonProperty("statusDescription")
    private String statusDescription;

    @JsonProperty("creditTransferIdentificator")
    public String getCreditTransferIdentificator() {
        return creditTransferIdentificator;
    }

    @JsonProperty("creditTransferIdentificator")
    public void setCreditTransferIdentificator(String creditTransferIdentificator) {
        this.creditTransferIdentificator = creditTransferIdentificator;
    }


    @JsonProperty("terminalIdentificator")
    public String getTerminalIdentificator() {
        return terminalIdentificator;
    }

    @JsonProperty("terminalIdentificator")
    public void setTerminalIdentificator(String terminalIdentificator) {
        this.terminalIdentificator = terminalIdentificator;
    }


    @JsonProperty("approvalCode")
    public String getApprovalCode() {
        return approvalCode;
    }

    @JsonProperty("approvalCode")
    public void setApprovalCode(String approvalCode) {
        this.approvalCode = approvalCode;
    }

    @JsonProperty("statusCode")
    public String getStatusCode() {
        return statusCode;
    }

    @JsonProperty("statusCode")
    public void setStatusCode(String statusCode) {
        this.statusCode = statusCode;
    }

    @JsonProperty("statusDescription")
    public String getStatusDescription() {
        return statusDescription;
    }

    @JsonProperty("statusDescription")
    public void setStatusDescription(String statusDescription) {
        this.statusDescription = statusDescription;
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