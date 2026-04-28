package EtagIPSrest.models.BankCommunication;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

/*@JsonPropertyOrder({
        "userId",
        "tid",

})*/

public class RequestToken {

    @SerializedName("userId")
    @Expose
    private String userId;

    @SerializedName("tid")
    @Expose
    private String tId;



    public String getUserId() {
        return userId;
    }


    public void setUserId(String userId) {
        this.userId = userId;
    }



    public String getTId() {
        return tId;
    }


    public void setTId(String tId) {
        this.tId = tId;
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