package ai.tech5.digitalid.models;


import com.google.gson.annotations.SerializedName;

public class BarCodeGenParams {

    private int blockCols;
    private int blockRows;
    private int gridSize;
    private int thickness;
    private String style;

    private BarcodeTitle title;
    private ExpiryDate expirationDate;
    private ErrorCorrection errorCorrection;

    @SerializedName("cryptographID")
    private QuantityAndSize cryptographId;
    private QuantityAndSize compressedFaceImage;
    private QuantityAndSize faceBiometricTemplate;
    private QuantityAndSize fingerprintBiometricTemplates;
    private QuantityAndSize voiceBiometricTemplate;
    private QuantityAndSize demographicData;
    private QuantityAndSize digitalCertificate;
    private QuantityAndSize extra;

    public int getBlockCols() {
        return blockCols;
    }

    public void setBlockCols(int blockCols) {
        this.blockCols = blockCols;
    }

    public int getBlockRows() {
        return blockRows;
    }

    public void setBlockRows(int blockRows) {
        this.blockRows = blockRows;
    }

    public int getGridSize() {
        return gridSize;
    }

    public void setGridSize(int gridSize) {
        this.gridSize = gridSize;
    }

    public int getThickness() {
        return thickness;
    }

    public void setThickness(int thickness) {
        this.thickness = thickness;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public BarcodeTitle getTitle() {
        return title;
    }

    public void setTitle(BarcodeTitle title) {
        this.title = title;
    }

    public ExpiryDate getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(ExpiryDate expirationDate) {
        this.expirationDate = expirationDate;
    }

    public ErrorCorrection getErrorCorrection() {
        return errorCorrection;
    }

    public void setErrorCorrection(ErrorCorrection errorCorrection) {
        this.errorCorrection = errorCorrection;
    }

    public QuantityAndSize getCryptographId() {
        return cryptographId;
    }

    public void setCryptographId(QuantityAndSize cryptographId) {
        this.cryptographId = cryptographId;
    }

    public QuantityAndSize getCompressedFaceImage() {
        return compressedFaceImage;
    }

    public void setCompressedFaceImage(QuantityAndSize compressedFaceImage) {
        this.compressedFaceImage = compressedFaceImage;
    }

    public QuantityAndSize getFaceBiometricTemplate() {
        return faceBiometricTemplate;
    }

    public void setFaceBiometricTemplate(QuantityAndSize faceBiometricTemplate) {
        this.faceBiometricTemplate = faceBiometricTemplate;
    }

    public QuantityAndSize getFingerprintBiometricTemplates() {
        return fingerprintBiometricTemplates;
    }

    public void setFingerprintBiometricTemplates(QuantityAndSize fingerprintBiometricTemplates) {
        this.fingerprintBiometricTemplates = fingerprintBiometricTemplates;
    }

    public QuantityAndSize getVoiceBiometricTemplate() {
        return voiceBiometricTemplate;
    }

    public void setVoiceBiometricTemplate(QuantityAndSize voiceBiometricTemplate) {
        this.voiceBiometricTemplate = voiceBiometricTemplate;
    }

    public QuantityAndSize getDemographicData() {
        return demographicData;
    }

    public void setDemographicData(QuantityAndSize demographicData) {
        this.demographicData = demographicData;
    }

    public QuantityAndSize getDigitalCertificate() {
        return digitalCertificate;
    }

    public void setDigitalCertificate(QuantityAndSize digitalCertificate) {
        this.digitalCertificate = digitalCertificate;
    }

    public QuantityAndSize getExtra() {
        return extra;
    }

    public void setExtra(QuantityAndSize extra) {
        this.extra = extra;
    }

    public QuantityAndSize getBinaryBlob() {
        return binaryBlob;
    }

    public void setBinaryBlob(QuantityAndSize binaryBlob) {
        this.binaryBlob = binaryBlob;
    }

    private QuantityAndSize binaryBlob;
}