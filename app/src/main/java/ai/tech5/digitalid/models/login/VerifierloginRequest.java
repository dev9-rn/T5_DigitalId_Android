package ai.tech5.digitalid.models.login;

import com.google.gson.annotations.SerializedName;

public class VerifierloginRequest {

    @SerializedName("username")
    public String username;

    @SerializedName("password")
    public String password;

    public VerifierloginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
