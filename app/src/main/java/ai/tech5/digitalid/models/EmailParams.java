package ai.tech5.digitalid.models;


import com.google.gson.annotations.SerializedName;

public class EmailParams {

    @SerializedName("emailto")
    private String emailTo;


    @SerializedName("subject")
    private String subject;

    public String getEmailTo() {
        return emailTo;
    }

    public void setEmailTo(String emailTo) {
        this.emailTo = emailTo;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }
}
