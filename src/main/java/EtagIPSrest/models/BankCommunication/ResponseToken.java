package EtagIPSrest.models.BankCommunication;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;

@JsonPropertyOrder({
        "userId",
        "tid",

})

public class ResponseToken {

    @JsonProperty("sessionToken")
    private String sessionToken;
    @JsonProperty("tokenExpiriyTime")
    private String tokenExpiriyTime;


    @JsonProperty("sessionToken")
    public String getSessionToken() {
        return sessionToken;
    }


    @JsonProperty("sessionToken")
    public void setSessionToken(String sessionToken) {
        this.sessionToken = sessionToken;
    }


    @JsonProperty("tokenExpiriyTime")
    public String getTtokenExpiriyTime() {
        return tokenExpiriyTime;
    }


    @JsonProperty("tokenExpiriyTime")
    public void setTokenExpiriyTime(String tokenExpiriyTime) {
        this.tokenExpiriyTime = tokenExpiriyTime;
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