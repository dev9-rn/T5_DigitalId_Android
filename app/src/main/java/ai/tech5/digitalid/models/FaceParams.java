package ai.tech5.digitalid.models;


import com.google.gson.annotations.SerializedName;

public class FaceParams {


    @SerializedName("performTemplateExtraction")
    private boolean performTemplateExtraction;
    @SerializedName("faceDetectorConfidence")
    private float faceDetectorConfidence = 0.6f;
    @SerializedName("faceSelectorAlg")
    private int faceSelectorAlg = 1;
    @SerializedName("performCompression")
    private boolean performCompression;
    @SerializedName("compressionLevel")
    private int compressionLevel;

    public FaceParams(boolean performTemplateExtraction, float faceDetectorConfidence, int faceSelectorAlg, boolean performCompression, int compressionLevel) {


        this.performTemplateExtraction = performTemplateExtraction;
        this.faceDetectorConfidence = faceDetectorConfidence;
        this.faceSelectorAlg = faceSelectorAlg;
        this.performCompression = performCompression;
        this.compressionLevel = compressionLevel;
    }

    public boolean isPerformTemplateExtraction() {
        return performTemplateExtraction;
    }

    public void setPerformTemplateExtraction(boolean performTemplateExtraction) {
        this.performTemplateExtraction = performTemplateExtraction;
    }

    public float getFaceDetectorConfidence() {
        return faceDetectorConfidence;
    }

    public void setFaceDetectorConfidence(float faceDetectorConfidence) {
        this.faceDetectorConfidence = faceDetectorConfidence;
    }

    public int getFaceSelectorAlg() {
        return faceSelectorAlg;
    }

    public void setFaceSelectorAlg(int faceSelectorAlg) {
        this.faceSelectorAlg = faceSelectorAlg;
    }

    public boolean isPerformCompression() {
        return performCompression;
    }

    public void setPerformCompression(boolean performCompression) {
        this.performCompression = performCompression;
    }

    public int getCompressionLevel() {
        return compressionLevel;
    }

    public void setCompressionLevel(int compressionLevel) {
        this.compressionLevel = compressionLevel;
    }
}
