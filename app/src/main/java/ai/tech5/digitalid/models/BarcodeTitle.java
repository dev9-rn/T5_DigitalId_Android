package ai.tech5.digitalid.models;


import com.google.gson.annotations.SerializedName;

public class BarcodeTitle {


    @SerializedName("text")
    private String text;

    @SerializedName("location")
    private String location;

    @SerializedName("alignment")
    private String alignment;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getAlignment() {
        return alignment;
    }

    public void setAlignment(String alignment) {
        this.alignment = alignment;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    @SerializedName("offset")
    private int offset;
}
