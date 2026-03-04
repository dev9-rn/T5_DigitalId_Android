package ai.tech5.digitalid.models;

public class FingerParams {

    private String fieldId;

    private  String templateType = "NistT5";

   private int maxTemplateSize;

    public int getMaxTemplateSize() {
        return maxTemplateSize;
    }

    public void setMaxTemplateSize(int maxTemplateSize) {
        this.maxTemplateSize = maxTemplateSize;
    }

    public String getFieldId() {
        return fieldId;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }

    public String getFingerType() {
        return fingerType;
    }

    public void setFingerType(String fingerType) {
        this.fingerType = fingerType;
    }

    private String fingerType;

    public String getTemplateType() {
        return templateType;
    }
}
