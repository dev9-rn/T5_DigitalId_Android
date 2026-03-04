package ai.tech5.digitalid.models;

public class Configuration {

    public BarCodeGenParams getBarcodeGenerationParameters() {
        return barcodeGenerationParameters;
    }

    public void setBarcodeGenerationParameters(BarCodeGenParams barcodeGenerationParameters) {
        this.barcodeGenerationParameters = barcodeGenerationParameters;
    }

    private BarCodeGenParams barcodeGenerationParameters;


}


