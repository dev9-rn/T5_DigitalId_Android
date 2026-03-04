package ai.tech5.digitalid.models;




import com.google.gson.annotations.SerializedName;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;



public class Pipeline {

    @SerializedName("encryption")

    private Map<String, ArrayList<EncryptionParams>> encryption;
    @SerializedName("facePipeline")
    private FaceParams facePipeline;
    @SerializedName("barcodeGenerationParameters")
    private BarcodeParams barcodeGenerationParameters;
    @SerializedName("emailSender")
    private EmailParams emailParams;
    @SerializedName("fingerPipelines")
    private List<FingerParams> fingerParams;

    public Map<String, ArrayList<EncryptionParams>> getEncryption() {
        return encryption;
    }

    public void setEncryption(Map<String, ArrayList<EncryptionParams>> encryption) {
        this.encryption = encryption;
    }

    public FaceParams getFacePipeline() {
        return facePipeline;
    }

    public void setFacePipeline(FaceParams facePipeline) {
        this.facePipeline = facePipeline;
    }

    public BarcodeParams getBarcodeGenerationParameters() {
        return barcodeGenerationParameters;
    }

    public void setBarcodeGenerationParameters(BarcodeParams barcodeGenerationParameters) {
        this.barcodeGenerationParameters = barcodeGenerationParameters;
    }

    public EmailParams getEmailParams() {
        return emailParams;
    }

    public void setEmailParams(EmailParams emailParams) {
        this.emailParams = emailParams;
    }

    public List<FingerParams> getFingerParams() {

        return fingerParams;
    }

    public void setFingerParams(List<FingerParams> fingerParams) {

        this.fingerParams = fingerParams;
    }


}
