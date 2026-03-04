package ai.tech5.digitalid.models;


import com.google.gson.annotations.SerializedName;

public class EncryptionParams {

    @SerializedName("provider_id")

    private String providerId;



    public String getProviderId() {
        return providerId;
    }

    public void setProviderId(String providerId) {
        this.providerId = providerId;
    }

    public String getKeyId() {
        return keyId;
    }

    public void setKeyId(String keyId) {
        this.keyId = keyId;
    }

    @SerializedName("key_id")
    private String keyId;
}
