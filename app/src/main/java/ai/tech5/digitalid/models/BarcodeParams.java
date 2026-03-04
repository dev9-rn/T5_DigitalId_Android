package ai.tech5.digitalid.models;


import com.google.gson.annotations.SerializedName;

public class BarcodeParams {

    @SerializedName("blockCols")
    private int blockCols = 4;
    @SerializedName("blockRows")
    private int blockRows = 4;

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

    public int getErrorCorrection() {
        return errorCorrection;
    }

    public void setErrorCorrection(int errorCorrection) {
        this.errorCorrection = errorCorrection;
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

    public BarcodeTitle getTitle() {
        return title;
    }

    public void setTitle(BarcodeTitle title) {
        this.title = title;
    }

    public String getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(String expirationDate) {
        this.expirationDate = expirationDate;
    }

    @SerializedName("errorCorrection")
    private int errorCorrection = 10;
    @SerializedName("gridSize")
    private int gridSize = 6;
    @SerializedName("thickness")
    private int thickness = 2;
    @SerializedName("title")
    private BarcodeTitle title;

    @SerializedName("expirationdate")
    private String expirationDate;


    @SerializedName("enforceSignature")
    private boolean enforceSignature;

    public boolean isEnforceSignature() {
        return enforceSignature;
    }

    public void setEnforceSignature(boolean enforceSignature) {
        this.enforceSignature = enforceSignature;
    }
}

