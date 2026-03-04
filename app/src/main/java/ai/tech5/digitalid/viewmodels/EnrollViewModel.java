package ai.tech5.digitalid.viewmodels;

import android.app.Application;
import android.text.TextUtils;
import android.util.Log;
import android.util.Size;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;


import com.google.gson.Gson;
import com.google.protobuf.InvalidProtocolBufferException;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Collectors;

import Tech5.OmniMatch.Common;
import Tech5.OmniMatch.JNI.DigitalId.FaceDigitalIdInstance;
import Tech5.OmniMatch.JNI.DigitalId.FaceDigitalIdNative;
import Tech5.OmniMatch.JNI.OmniMatchException;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorNNInstance;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorNNNative;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorPropFingerInstance;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorPropFingerNative;

import com.tech5.safetynet.R;

import ai.tech5.digitalid.models.BarCodeResponse;
import ai.tech5.digitalid.models.BarcodeParams;
import ai.tech5.digitalid.models.BarcodeTitle;
import ai.tech5.digitalid.models.Configuration;
import ai.tech5.digitalid.models.EmailParams;
import ai.tech5.digitalid.models.EncryptionParams;
import ai.tech5.digitalid.models.EnrollFields;
import ai.tech5.digitalid.models.FaceConfigForCryptGeneration;
import ai.tech5.digitalid.models.FaceParams;
import ai.tech5.digitalid.models.FingerParams;
import ai.tech5.digitalid.models.Pipeline;
import ai.tech5.digitalid.network.ApiClient;
import ai.tech5.digitalid.network.IdencodeService;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.utils.AppUtils;
import ai.tech5.digitalid.utils.Constants;
import ai.tech5.digitalid.utils.FileUtils;
import ai.tech5.digitalid.utils.FingerTypeByPosition;
import ai.tech5.digitalid.utils.Pin;
import ai.tech5.digitalid.utils.UiText;

import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class EnrollViewModel extends AndroidViewModel {
    private static final String TAG = EnrollViewModel.class.getSimpleName();
    private static final String NA = "N/A";
    private final SimpleDateFormat barcodeTitleFormat = new SimpleDateFormat("ddMMyy", Locale.ENGLISH);


    private final AppSharedPreference appSharedPreference;


    private Configuration configuration;
    private TemplateCreatorNNNative templateCreatorNNNative;
    private TemplateCreatorNNInstance templateCreatorNNInstance;

    private TemplateCreatorNNInstance templateCreatorNNFingerInstance;
    private TemplateCreatorPropFingerNative templateCreatorPropFingerNative;
    private TemplateCreatorPropFingerInstance templateCreatorPropFingerInstance;
    private FaceDigitalIdNative faceDigitalIdNative;
    private FaceDigitalIdInstance faceDigitalIdInstance;


    private final MutableLiveData<Boolean> isProcessing = new MutableLiveData<>();

    private final MutableLiveData<Boolean> isCryptographCreatedAndSaved = new MutableLiveData<>();

    private final MutableLiveData<UiText> errorMessage = new MutableLiveData<>();
    private final OmniMatchUtil omniMatchUtil;


    public EnrollViewModel(@NonNull Application application) {
        super(application);

        appSharedPreference = new AppSharedPreference(application);

        omniMatchUtil = new OmniMatchUtil();
    }


    public void setFingerNNInstance(TemplateCreatorNNInstance templateCreatorNNInstance) {
        this.templateCreatorNNFingerInstance = templateCreatorNNInstance;
    }


    public void init(Configuration configuration,
                     TemplateCreatorNNNative templateCreatorNNNative,
                     TemplateCreatorNNInstance templateCreatorNNInstance,
                     TemplateCreatorPropFingerNative templateCreatorPropFingerNative,
                     TemplateCreatorPropFingerInstance templateCreatorPropFingerInstance,
                     FaceDigitalIdNative faceDigitalIdNative,
                     FaceDigitalIdInstance faceDigitalIdInstance) {

        this.configuration = configuration;
        this.templateCreatorNNInstance = templateCreatorNNInstance;
        this.templateCreatorNNNative = templateCreatorNNNative;
        this.templateCreatorPropFingerNative = templateCreatorPropFingerNative;
        this.templateCreatorPropFingerInstance = templateCreatorPropFingerInstance;
        this.faceDigitalIdNative = faceDigitalIdNative;
        this.faceDigitalIdInstance = faceDigitalIdInstance;


    }


    public void enroll(EnrollFields enrollFields, byte[] faceImage, Map<Integer, byte[]> capturedFingerImages) {


        new Thread(() -> {

            isProcessing.postValue(true);

            try {
                Response<BarCodeResponse> response = createCryptograph(enrollFields, faceImage, capturedFingerImages);

                isProcessing.postValue(false);

                if (response.code() == 400) {

                    String errorString = null;

                    try (ResponseBody errorBody = response.errorBody()) {
                        if (errorBody != null) {
                            errorString = errorBody.string();
                        }

                    }


                    UiText errorResp = errorString == null ?
                            UiText.stringResource(R.string.network_activity_error) :
                            UiText.nonTranslatableString(errorString);


                    Log.d("TAG", "errorResp ui text :" + errorResp.asString(getApplication()));

                    errorMessage.postValue(errorResp);

                } else if (response.code() == 200 && response.body() != null && response.body().getImage() != null) {

                    saveBBCImage(enrollFields, response.body().getImage());

                } else {

                    errorMessage.postValue(UiText.stringResource(R.string.network_activity_error));

                }


            } catch (Exception e) {

                isProcessing.postValue(false);

                String errorString = null;

                if (e.getLocalizedMessage() != null) {
                    errorString = e.getLocalizedMessage();
                }

                UiText errorResp = errorString == null ?
                        UiText.stringResource(R.string.network_activity_error) :
                        UiText.nonTranslatableString(errorString);

                errorMessage.postValue(errorResp);
            }


        }).start();


    }


    public LiveData<Boolean> getIsProcessing() {
        return isProcessing;
    }

    public LiveData<Boolean> getIsCryptographCreatedAndSaved() {
        return isCryptographCreatedAndSaved;
    }

    public LiveData<UiText> getErrorMessage() {
        return errorMessage;
    }

    private void saveBBCImage(EnrollFields enrollFields, String base64Image) {

        new Thread(() -> {

            isProcessing.postValue(true);

            boolean isCryptographSaved = FileUtils.saveCryptographImage(getApplication(), AppUtils.getByteArray(base64Image),
                    getFileName(enrollFields.getName()) + ".png");


            isProcessing.postValue(false);

            if (isCryptographSaved) {

                isCryptographCreatedAndSaved.postValue(true);
            } else {

                errorMessage.postValue(UiText.stringResource(R.string.bbc_file_creation_error));
            }


        }).start();
    }


    public Response<BarCodeResponse> createCryptograph(EnrollFields enrollFields, byte[] faceImage, Map<Integer, byte[]> capturedFingerImages)
            throws IOException, OmniMatchException, NoSuchAlgorithmException {

        Log.d("TAG", "create cryptograph called");


        ArrayList<MultipartBody.Part> parts = new ArrayList<>();

        boolean hasFingers = false;

        Pipeline pipeline = new Pipeline();

        FaceConfigForCryptGeneration faceConfigForCryptGeneration = getFaceConfigForCryptGeneration();

        boolean includeFaceTemplate = faceConfigForCryptGeneration.isIncludeFaceTemplate();
        boolean includeCompressedImage = faceConfigForCryptGeneration.isIncludeCompressedImage();

        Log.d("TAG", "add face image");

        addFaceImage(faceConfigForCryptGeneration, parts, faceImage, pipeline);

        boolean includeDemographics = isIncludeDemographics();


        MultipartBody.Part demographics;
        String demographicsData = getDemographicData(enrollFields);

        if (includeDemographics && demographicsData != null) {

            FileUtils.saveFile(getApplication(), demographicsData.getBytes(), "demog.txt");

            demographics = AppUtils.byteArrayToMultipartFile("demog", demographicsData.getBytes(), "demo.json",
                    Constants.CONTENT_TYPE_APPLICATION_OCTET_STREAM);

            parts.add(demographics);

        }


        if (capturedFingerImages.size() > 0) {
            ArrayList<FingerParams> params = new ArrayList<>();
            addFingerImages(capturedFingerImages, parts, params);
            hasFingers = true;
            pipeline.setFingerParams(params);
        }


        pipeline.setBarcodeGenerationParameters(getBarcodeParams(enrollFields, hasFingers));
        pipeline.setEmailParams(getEmailParams(enrollFields));


        if (appSharedPreference.isSecurityPinFeatureEnabled()) {

            HashMap<String, ArrayList<EncryptionParams>> map = getEncryptionParamsMap(enrollFields, includeFaceTemplate,
                    includeCompressedImage, hasFingers, capturedFingerImages, parts);

            pipeline.setEncryption(map);

        }

        String pipelineJson = new Gson().toJson(pipeline);
        Log.d(TAG, "pipline" + pipelineJson);

        FileUtils.saveFile(getApplication(), pipelineJson.getBytes(), "pipeline.json");

        MultipartBody.Part pipelinePart = AppUtils.byteArrayToMultipartFile("pipeline", pipelineJson.getBytes(), "pipeline.json", Constants.CONTENT_TYPE_APPLICATION_JSON);

        parts.add(pipelinePart);

        Call<BarCodeResponse> call = ApiClient.getRetrofitInstance().create(IdencodeService.class).createBarCode(getApiUrl(), parts);

        return call.execute();


    }


    private void addFaceImage(FaceConfigForCryptGeneration faceConfigForCryptGeneration, ArrayList<MultipartBody.Part> parts, byte[] faceImage, Pipeline pipeline) throws OmniMatchException, IOException {


        boolean includeFaceTemplate = faceConfigForCryptGeneration.isIncludeFaceTemplate();
        boolean includeCompressedImage = faceConfigForCryptGeneration.isIncludeCompressedImage();
        int compressionLevel = faceConfigForCryptGeneration.getCompressionLevel();


        if (!(includeCompressedImage || includeFaceTemplate)) {
            return;
        }

        //process face on idencode server
        if (appSharedPreference.isBackEndProcessing()) {

            parts.add(AppUtils.byteArrayToMultipartFile("face_image", faceImage, "face_img.jpg", Constants.CONTENT_TYPE_IMAGE_JPG));
            FaceParams faceParams = new FaceParams(includeFaceTemplate, 0.6f, 1, includeCompressedImage, compressionLevel);
            pipeline.setFacePipeline(faceParams);

            return;

        }


        /// process face on device. on device template and compressed image creation

        if (includeCompressedImage) {

            byte[] compressedFace = omniMatchUtil.compressFaceImage(faceDigitalIdNative, faceDigitalIdInstance, faceImage, compressionLevel);

            if (compressedFace != null && compressedFace.length > 0) {

                FileUtils.saveFile(getApplication(), compressedFace, "compressed_face.dat");

                parts.add(AppUtils.byteArrayToMultipartFile("compressed_image", compressedFace, "compressed_image.dat", "application/octet-stream"));
            }
        }

        if (includeFaceTemplate) {

            byte[] faceTemplate = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNInstance, faceImage, Common.ImageFormat.JPEG);

            if (faceTemplate != null && faceTemplate.length > 0) {

                FileUtils.saveFile(getApplication(), faceTemplate, "face_template.dat");

                parts.add(AppUtils.byteArrayToMultipartFile("face_template", faceTemplate, "face_template.dat", "application/octet-stream"));
            }

        }


    }


    private String getApiUrl() {
        return appSharedPreference.getBaseUrl() + appSharedPreference.getApiCreateRequest();
    }


    private String getDemographicData(EnrollFields enrollFields) {

        List<String> demographics = new ArrayList<>();
        demographics.add(getString(enrollFields.getName()));
//        demographics.add(getStringWithDefaultValue(enrollFields.getDob()));
//        demographics.add(getString(enrollFields.getEmail()));
//        demographics.add(getStringWithDefaultValue(enrollFields.getRefId()));
        return TextUtils.join(",", demographics);

    }


    private String getFileName(String name) {
        return AppUtils.formatNameForBarcode(getString(name))
                + "_" + AppUtils.getDateTime();
    }

    private String getString(String filed) {
        return filed.trim();
    }

    //return default String N/A if empty
    private String getStringWithDefaultValue(String value) {
        if (!value.isEmpty()) {
            return value.trim();
        } else {
            return NA;
        }
    }


    private FaceConfigForCryptGeneration getFaceConfigForCryptGeneration() {

        boolean includeFaceTemplate = Constants.INCLUDE_FACE_TEMPLATE;
        boolean includeCompressedImage = Constants.INCLUDE_COMPRESSED_FACE;
        int compressionLevel = Constants.COMPRESSION_LEVEL;


        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getCompressedFaceImage() != null) {

            includeCompressedImage = configuration.getBarcodeGenerationParameters().getCompressedFaceImage().getQty() > 0;
            compressionLevel = AppUtils.getCompressionLevel(configuration.getBarcodeGenerationParameters().getCompressedFaceImage().getSize());

        }


        return new FaceConfigForCryptGeneration(includeFaceTemplate, includeCompressedImage, compressionLevel);


    }


    private boolean isIncludeDemographics() {


        boolean includeDemographics = Constants.INCLUDE_DEMOGRAPHICS;

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getDemographicData() != null) {

            includeDemographics = configuration.getBarcodeGenerationParameters().getDemographicData().getQty() > 0;
        }

        return includeDemographics;
    }


    private void addFingerImages(Map<Integer, byte[]> capturedFingerImages, ArrayList<MultipartBody.Part> parts,
                                 ArrayList<FingerParams> params) {

        if (capturedFingerImages.isEmpty()) {
            return;
        }

        //number of fingers to be added to cryptograph
        int numberFingersToAdd = getNumberOfFingersToAdd(capturedFingerImages);


        Map<Integer, byte[]> subMap = capturedFingerImages.entrySet()
                .stream()
                .limit(numberFingersToAdd)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        if (appSharedPreference.isBackEndProcessing()) {


            for (Map.Entry<Integer, byte[]> entry : subMap.entrySet()) {


                String fingerPosStr = AppUtils.getFingerPositionString(entry.getKey());
                byte[] image = entry.getValue();


                parts.add(AppUtils.byteArrayToMultipartFile(Constants.FINGER_IMAGE_KEY_PREFIX + fingerPosStr, image,

                        Constants.FINGER_IMAGE_KEY_PREFIX + fingerPosStr + ".bmp", Constants.CONTENT_TYPE_IMAGE_BMP));

                FingerParams fingerParam = new FingerParams();/**/
                fingerParam.setFieldId(Constants.FINGER_IMAGE_KEY_PREFIX + fingerPosStr);
                fingerParam.setFingerType(FingerTypeByPosition.getFingerPosition(entry.getKey()).toString());
                fingerParam.setMaxTemplateSize(getMaxTemplateSize());


                params.add(fingerParam);

            }


        } else {

            try {
                Map<Integer, byte[]> templatesMap = omniMatchUtil
                        .createMinexNistT5Templates(templateCreatorPropFingerNative, templateCreatorPropFingerInstance, subMap, Common.ImageFormat.WSQ, getMaxTemplateSize());


                for (Map.Entry<Integer, byte[]> entry : templatesMap.entrySet()) {


                    byte[] template = entry.getValue();
                    String fingerPosStr = AppUtils.getFingerPositionString(entry.getKey());


                    FileUtils.saveFile(getApplication(), template, Constants.FINGER_TEMPLATE_KEY_PREFIX + fingerPosStr + ".bin");
                    parts.add(AppUtils.byteArrayToMultipartFile(Constants.FINGER_TEMPLATE_KEY_PREFIX + fingerPosStr,
                            template, Constants.FINGER_TEMPLATE_KEY_PREFIX + fingerPosStr + ".bin", Constants.CONTENT_TYPE_APPLICATION_OCTET_STREAM));

                }

            } catch (OmniMatchException | InvalidProtocolBufferException e) {
                Log.e("TAG", "failed to create template");
            }


        }


    }


    public int getMaxTemplateSize() {

        int maxTemplateSize = Constants.MAX_FINGER_TEMPLATE_SIZE;
        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates() != null
                && configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().getSize() > 0) {

            maxTemplateSize = configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().getSize();
        }

        return maxTemplateSize;

    }


    //return max number of fingers to be added to cryptograph
    private int getNumberOfFingersToAdd(Map<Integer, byte[]> capturedFingerImages) {

        int totalFingers = capturedFingerImages.size();
        int numberFingersToAdd = totalFingers;
        int numFingersToAdd = Constants.NUM_FINGERS_TO_INCLUDE;

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates() != null) {
            numFingersToAdd = configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().getQty();
        }


        if (numFingersToAdd < totalFingers) {
            numberFingersToAdd = numFingersToAdd;
        }

        return numberFingersToAdd;
    }


    private BarcodeParams getBarcodeParams(EnrollFields enrollFields, boolean hasFingers) {

        BarcodeParams par = new BarcodeParams();

        Size size = getBarcodeSize();

        par.setBlockRows(size.getWidth());
        par.setBlockCols(size.getHeight());


        par.setEnforceSignature(appSharedPreference.isEnforceFeatureEnabled());


        int errorCorrection = getErrorCorrection();
        int gridSize = getGridSize();
        int thickness = getThickness();
        boolean hasExpiryDate = hasExpiryDate();

        par.setErrorCorrection(errorCorrection);
        par.setGridSize(gridSize);
        par.setThickness(thickness);

        if (hasExpiryDate) {
            par.setExpirationDate(getExpiryDateString(enrollFields));
        }


        if (appSharedPreference.isTitleEnabled()) {
            BarcodeTitle title = getBarcodeTitleParams(enrollFields, hasFingers, size.getWidth(), size.getHeight(), gridSize, thickness);
            par.setTitle(title);
        }
        return par;
    }


    private BarcodeTitle getBarcodeTitleParams(EnrollFields enrollFields, boolean hasFingers, int blockRows, int blockCols, int gridSize, int thickness) {

        String bio = "FD";
        if (hasFingers) {
            bio = "FDFP";
        }

        BarcodeTitle title = new BarcodeTitle();
        title.setText(AppUtils.formatNameForBarcode(getString(enrollFields.getName())) +
                barcodeTitleFormat.format(new Date()) + bio + AppUtils.formatTo2Digits(blockRows) + AppUtils.formatTo2Digits(blockCols) +
                AppUtils.formatTo2Digits(gridSize) + AppUtils.formatTo2Digits(thickness));

        title.setAlignment(Constants.BARCODE_TITLE_ALIGNMENT);
        title.setLocation(Constants.BARCODE_TITLE_LOCATION);
        title.setOffset(Constants.BARCODE_TITLE_OFFSET);

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getTitle() != null) {

            title.setAlignment(configuration.getBarcodeGenerationParameters().getTitle().getAlignment());
            title.setLocation(configuration.getBarcodeGenerationParameters().getTitle().getLocation());
            title.setOffset(configuration.getBarcodeGenerationParameters().getTitle().getOffset());
        }

        return title;
    }


    private EmailParams getEmailParams(EnrollFields enrollFields) {

        EmailParams emailParams = new EmailParams();
        emailParams.setEmailTo(getString(enrollFields.getEmail()));
        emailParams.setSubject("Your SSSL-Digital ID");

        return emailParams;
    }


    private HashMap<String, ArrayList<EncryptionParams>> getEncryptionParamsMap(EnrollFields enrollFields, boolean includeFaceTemplate,
                                                                                boolean includeCompressedImage,
                                                                                boolean hasFingers,
                                                                                Map<Integer, byte[]> capturedFingerImages,
                                                                                List<MultipartBody.Part> parts) throws NoSuchAlgorithmException {

        HashMap<String, ArrayList<EncryptionParams>> map = new HashMap<>();

        EncryptionParams encryptionParams = new EncryptionParams();
        encryptionParams.setKeyId(new Pin(enrollFields.getPin()).getKeyId());


        encryptionParams.setProviderId("aes");

        ArrayList<EncryptionParams> encryptionParamsList = new ArrayList<>();
        encryptionParamsList.add(encryptionParams);

        String extra = null;
        if (includeFaceTemplate) {
            map.put("face_template", encryptionParamsList);
            extra = "ft";
        } else if (includeCompressedImage) {
            map.put("compressed_image", encryptionParamsList);
            extra = "fi";
        } else if (hasFingers) {
            Map.Entry<Integer, byte[]> entry = capturedFingerImages.entrySet().iterator().next();
            String fingerPosStr = AppUtils.getFingerPositionString(entry.getKey());
            map.put(Constants.FINGER_TEMPLATE_KEY_PREFIX + fingerPosStr, encryptionParamsList);

            extra = String.valueOf(entry.getKey());

        }

        if (extra != null && extra.length() > 0) {
            parts.add(AppUtils.byteArrayToMultipartFile("extra", extra.getBytes(), "extra.txt", Constants.CONTENT_TYPE_APPLICATION_OCTET_STREAM));
        }

        return map;
    }


    private Size getBarcodeSize() {

        Size size = new Size(Constants.BLOCK_ROWS, Constants.BLOCK_COLS);

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null) {

            size = new Size(configuration.getBarcodeGenerationParameters().getBlockRows(),
                    configuration.getBarcodeGenerationParameters().getBlockCols());

        } else {
            if (!appSharedPreference.isCryptographFormatBox()) {
                size = new Size(Constants.BLOCK_ROWS_FOR_STRIP, Constants.BLOCK_COLS);

            }
        }


        return size;
    }

    private int getGridSize() {

        int gridSize = Constants.GRID_SIZE;

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null) {

            gridSize = configuration.getBarcodeGenerationParameters().getGridSize();
        }

        return gridSize;

    }

    private int getThickness() {

        int thickness = Constants.THICKNESS;
        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null) {
            thickness = configuration.getBarcodeGenerationParameters().getThickness();
        }
        return thickness;

    }

    private int getErrorCorrection() {

        int errorCorrection = Constants.ERROR_CORRECTION;

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getErrorCorrection() != null) {

            errorCorrection = configuration.getBarcodeGenerationParameters().getErrorCorrection().getValue();

        }
        return errorCorrection;

    }

    private boolean hasExpiryDate() {

        boolean hasExpiryDate = Constants.HAS_EXPIRY_DATE;

        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getExpirationDate() != null) {

            hasExpiryDate = configuration.getBarcodeGenerationParameters().getExpirationDate().isEnabled();
        }
        return hasExpiryDate;
    }


    private String getExpiryDateString(EnrollFields enrollFields) {
        try {

            Calendar c = Calendar.getInstance();
            c.setTime(new Date());
            c.add(Calendar.DATE, Integer.parseInt(enrollFields.getValidity()));

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault());
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));

            return sdf.format(c.getTime());


        } catch (Exception e) {
            return null;
        }
    }


}
