package ai.tech5.digitalid.preferences;

import android.content.Context;
import android.content.SharedPreferences;

public class AppSharedPreference {


    //https://eval-idencode.tech5.tech/v1/

    //https://idencode-stage.tech5.tech:9080/v1/
    public static final String API_BASE_URL = "https://eval-idencode.tech5.tech/v1/";

    public  static  final String SEQR_ACCESS_TOKEN = "8Jl6YFB7Jm6dij0B0FgITuG4X3cvzcmvhhTGLHyV";

    public  static  final String SEQR_API_KEY = "GSka~2nu@D,knVOfz{+/RL1WMF{bka";

    public static final boolean DEFAULT_IS_BACKEND_PROCESSING = true;
    private static final String IS_RESOURCE_DELETED = "IS_RESOURCE_DELETED";
    private static final String BASE_URL = "BASE_URL";
    private static final String API_CREATE_REQUEST = "API_CREATE_REQUEST";
    private static final String CREATE_REQUEST = "enroll";

    private static final String ACCESS_TOKEN = "ACCESS_TOKEN";

    private static final String API_KEY = "API_KEY";

    public static final String GET_PUBLIC_KEYS_URL = "cryptograph/digitalSignature/publicKeys/jwks.json";


    private static final String USE_BACK_CAMERA_FOR_FACE = "USE_BACK_CAMERA_FOR_FACE";
    private static final boolean DEFAULT_VALUE_FOR_USE_BACK_CAMERA_FOR_FACE = false;
    private static final String IS_BACKEND_PROCESSING = "isBackendProcessing";

    private static final String IS_AUTO_CAPTURE = "IS_AUTO_CAPTURE";
    private static final boolean DEFAULT_AUTO_CAPTURE = true;
    private static final String IS_TITLE_ENABLED = "IS_TITLE_ENABLED";
    private static final boolean DEFAULT_IS_TITLE_ENABLED = false;
    private static final String IS_FACE_LIVENESS_ENABLED = "IS_FACE_LIVENESS_ENABLED";
    private static final boolean DEFAULT_VALUE_IS_FACE_LIVENESS_ENABLED = false;
    private static final String IS_FINGER_LIVENESS_ENABLED = "IS_FINGER_LIVENESS_ENABLED";
    private static final boolean DEFAULT_VALUE_IS_FINGER_LIVENESS_ENABLED = true;

    private static final String CRYPTOGRAPH_FORMAT = "CRYPTOGRAPH_FORMAT";
    private static final boolean DEFAULT_VALUE_IS_CRYPTOGRAPH_FORMAT_BOX = true;
    private static final String IS_SECURITY_FEATURE_ENABLED = "IS_SECURITY_FEATURE_ENABLED";
    private static final boolean DEFAULT_VALUE_IS_SECURITY_FEATURE_ENABLED = false;

    private static final String IS_ENFORCE_FEATURE_ENABLED = "IS_ENFORCE_FEATURE_ENABLED";

    private static final boolean DEFAULT_VALUE_IS_ENFORCE_FEATURE_ENABLED = false;

    private static final String IS_DEBUG_FEATURE_ENABLED = "IS_DEBUG_FEATURE_ENABLED";

    private static final boolean DEFAULT_VALUE_IS_DEBUG_FEATURE_ENABLED = false;


    private static final String BOX_WIDTH = "boxWidth";
    private static final String MAX_FACE_WIDTH = "faceWidthMaximum";
    private static final String MIN_FACE_WIDTH = "faceWidthMinimum";

    private static final int DEFAULT_BOX_WIDTH = 90;
    private static final int DEFAULT_MIN_FACE_WIDTH = 100;
    private static final int DEFAULT_MAX_FACE_WIDTH = 300;

    private static final String PUBLIC_KEY_JSON = "publicKeysJwsJson";

    public static final String API_ACCESS_TOKEN = "8Jl6YFB7Jm6dij0B0FgITuG4X3cvzcmvhhTGLHyV";

    public static final String API_API_KEY = "GSka~2nu@D,knVOfz{+/RL1WMF{bka";


    private final SharedPreferences sharedPref;


    public AppSharedPreference(Context context) {
        sharedPref = context.getSharedPreferences("idencode_prefs", Context.MODE_PRIVATE); //NOSONAR
    }

    public String getAccessToken(){return  (sharedPref.getString(ACCESS_TOKEN , API_ACCESS_TOKEN)); }

    public void setAccessToken(String accessToken) {

        sharedPref.edit().putString(ACCESS_TOKEN, accessToken).apply();

    }

    public String getApiKey(){return  (sharedPref.getString(API_KEY , API_API_KEY)); }

    public void setApiKey(String apiKey) {

        sharedPref.edit().putString(API_KEY, apiKey).apply();

    }

    public boolean isResourceDeleted() {
        return (sharedPref.getBoolean(IS_RESOURCE_DELETED, false));
    }


    public String getBaseUrl() {
        return (sharedPref.getString(BASE_URL, API_BASE_URL));
    }

    public void setBaseUrl(String baseUrl) {

        sharedPref.edit().putString(BASE_URL, baseUrl).apply();

    }


    public String getApiCreateRequest() {
        return (sharedPref.getString(API_CREATE_REQUEST, CREATE_REQUEST));
    }


    public boolean isAutoCapture() {
        return sharedPref.getBoolean(IS_AUTO_CAPTURE, DEFAULT_AUTO_CAPTURE);
    }

    public void setAutoCapture(boolean isAutoCapture) {
        sharedPref.edit().putBoolean(IS_AUTO_CAPTURE, isAutoCapture).apply();

    }

    public boolean isTitleEnabled() {
        return sharedPref.getBoolean(IS_TITLE_ENABLED, DEFAULT_IS_TITLE_ENABLED);
    }

    public void setIsTitleEnabled(boolean enableTitle) {
        sharedPref.edit().putBoolean(IS_TITLE_ENABLED, enableTitle).apply();

    }


    public boolean isBackEndProcessing() {
        return sharedPref.getBoolean(IS_BACKEND_PROCESSING, DEFAULT_IS_BACKEND_PROCESSING);
    }

    public void setIsBackendProcessing(boolean isBackendProcessing) {

        sharedPref.edit().putBoolean(IS_BACKEND_PROCESSING, isBackendProcessing).apply();
    }


    public boolean isUseBackCamera() {
        return sharedPref.getBoolean(USE_BACK_CAMERA_FOR_FACE, DEFAULT_VALUE_FOR_USE_BACK_CAMERA_FOR_FACE);
    }

    public void setUseBackCamera(boolean useBackCamera) {
        sharedPref.edit().putBoolean(USE_BACK_CAMERA_FOR_FACE, useBackCamera).apply();
    }


    public boolean isFaceLivenessEnabled() {
        return sharedPref.getBoolean(IS_FACE_LIVENESS_ENABLED, DEFAULT_VALUE_IS_FACE_LIVENESS_ENABLED);
    }

    public void setFaceLiveness(boolean isFaceLivenessEnabled) {
        sharedPref.edit().putBoolean(IS_FACE_LIVENESS_ENABLED, isFaceLivenessEnabled).apply();

    }

    public boolean isFingerLivenessEnabled() {
        return sharedPref.getBoolean(IS_FINGER_LIVENESS_ENABLED, DEFAULT_VALUE_IS_FINGER_LIVENESS_ENABLED);
    }

    public void setFingerLiveness(boolean isFingerLivenessEnabled) {
        sharedPref.edit().putBoolean(IS_FINGER_LIVENESS_ENABLED, isFingerLivenessEnabled).apply();

    }


    public boolean isCryptographFormatBox() {
        return sharedPref.getBoolean(CRYPTOGRAPH_FORMAT, DEFAULT_VALUE_IS_CRYPTOGRAPH_FORMAT_BOX);
    }


    public boolean isEnforceFeatureEnabled() {
        return sharedPref.getBoolean(IS_ENFORCE_FEATURE_ENABLED, DEFAULT_VALUE_IS_ENFORCE_FEATURE_ENABLED);
    }

    public void setIsEnforceFeatureEnabled(boolean isEnforcePinFeatureEnabled) {
        sharedPref.edit().putBoolean(IS_ENFORCE_FEATURE_ENABLED, isEnforcePinFeatureEnabled).apply();

    }

    public boolean isDebugFeatureEnabled() {
        return sharedPref.getBoolean(IS_DEBUG_FEATURE_ENABLED, DEFAULT_VALUE_IS_DEBUG_FEATURE_ENABLED);
    }

    public void setIsDebugFeatureEnabled(boolean isDebugFeatureEnabled) {
        sharedPref.edit().putBoolean(IS_DEBUG_FEATURE_ENABLED, isDebugFeatureEnabled).apply();

    }

    public boolean isSecurityPinFeatureEnabled() {
        return sharedPref.getBoolean(IS_SECURITY_FEATURE_ENABLED, DEFAULT_VALUE_IS_SECURITY_FEATURE_ENABLED);
    }

    public void setIsSecurityPinFeatureEnabled(boolean isSecurityPinFeatureEnabled) {
        sharedPref.edit().putBoolean(IS_SECURITY_FEATURE_ENABLED, isSecurityPinFeatureEnabled).apply();

    }


    public void setMinFaceWidth(int minFaceWidth) {

        sharedPref.edit().putInt(MIN_FACE_WIDTH, minFaceWidth).apply();

    }

    public int getMinFaceWidth() {
        return (sharedPref.getInt(MIN_FACE_WIDTH, DEFAULT_MIN_FACE_WIDTH));
    }


    public void setMaxFaceWidth(int maxFaceWidth) {

        sharedPref.edit().putInt(MAX_FACE_WIDTH, maxFaceWidth).apply();

    }

    public int getMaxFaceWidth() {
        return sharedPref.getInt(MAX_FACE_WIDTH, DEFAULT_MAX_FACE_WIDTH);
    }


    public void setBoxWidth(int boxWidth) {

        sharedPref.edit().putInt(BOX_WIDTH, boxWidth).apply();

    }

    public int getBoxWidth() {
        return (sharedPref.getInt(BOX_WIDTH, DEFAULT_BOX_WIDTH));
    }


    public void setPublicKeyJson(String json) {

        sharedPref.edit().putString(PUBLIC_KEY_JSON, json).apply();

    }

    public String getPublicKeyJson() {
        return (sharedPref.getString(PUBLIC_KEY_JSON, ""));
    }
}
