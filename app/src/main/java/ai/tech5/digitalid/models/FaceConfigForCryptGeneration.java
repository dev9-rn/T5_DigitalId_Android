package ai.tech5.digitalid.models;

public class FaceConfigForCryptGeneration {

    private boolean includeFaceTemplate = true;
    private boolean includeCompressedImage = true;
    private int compressionLevel = 1;

    public boolean isIncludeFaceTemplate() {
        return includeFaceTemplate;
    }

    public void setIncludeFaceTemplate(boolean includeFaceTemplate) {
        this.includeFaceTemplate = includeFaceTemplate;
    }

    public boolean isIncludeCompressedImage() {
        return includeCompressedImage;
    }

    public void setIncludeCompressedImage(boolean includeCompressedImage) {
        this.includeCompressedImage = includeCompressedImage;
    }

    public int getCompressionLevel() {
        return compressionLevel;
    }

    public FaceConfigForCryptGeneration(boolean includeFaceTemplate, boolean includeCompressedImage, int compressionLevel) {
        this.includeFaceTemplate = includeFaceTemplate;
        this.includeCompressedImage = includeCompressedImage;
        this.compressionLevel = compressionLevel;
    }

    public void setCompressionLevel(int compressionLevel) {
        this.compressionLevel = compressionLevel;
    }
}
