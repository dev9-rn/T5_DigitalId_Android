package ai.tech5.digitalid.viewmodels;

import static ai.tech5.finger.utils.Utility.rotateBitmap;
import static ai.tech5.finger.utils.Utility.toYuvImage;
import static ai.tech5.finger.utils.Utility.yuvImageToBitmap;

import android.annotation.SuppressLint;
import android.app.Application;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.RectF;
import android.graphics.YuvImage;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.ImageProxy;
import androidx.camera.view.PreviewView;
import androidx.camera.view.transform.CoordinateTransform;
import androidx.camera.view.transform.ImageProxyTransformFactory;
import androidx.camera.view.transform.OutputTransform;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.protobuf.ByteString;
import com.tech5.safetynet.R;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.ref.WeakReference;
import java.security.GeneralSecurityException;
import java.util.List;

import Tech5.OmniMatch.Common;
import Tech5.OmniMatch.FaceCommon;
import Tech5.OmniMatch.FaceDetector;
import Tech5.OmniMatch.JNI.Detectors.FaceDetectorInstance;
import Tech5.OmniMatch.JNI.Detectors.FaceDetectorNative;
import Tech5.OmniMatch.JNI.Matchers.AuthMatcherInstance;
import Tech5.OmniMatch.JNI.Matchers.AuthMatcherNative;
import Tech5.OmniMatch.JNI.OmniMatchException;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorNNInstance;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorNNNative;
import Tech5.OmniMatch.MatcherCommon;
import ai.tech5.digitalid.camera.CameraException;
import ai.tech5.digitalid.camera.CameraHelper;
import ai.tech5.digitalid.camera.CameraListener;
import ai.tech5.digitalid.models.MatchResponse;
import ai.tech5.digitalid.models.Result;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.tlvdecoder.TLVDecodeException;
import ai.tech5.digitalid.tlvdecoder.TLVDecoderImplementation;
import ai.tech5.digitalid.ui.GraphicOverlay;
import ai.tech5.digitalid.utils.CryptographResultCode;
import ai.tech5.digitalid.utils.EncryptedFileUtils;
import ai.tech5.digitalid.utils.FileUtils;
import ai.tech5.digitalid.utils.SignatureVerifyException;
import ai.tech5.digitalid.utils.UiText;
import ai.tech5.sdk.abis.cryptograph.ResultCode;
import ai.tech5.sdk.abis.cryptograph.T5CryptoClient;


@androidx.camera.view.TransformExperimental
public class FaceLinkViewModel extends AndroidViewModel {

    private static final String TAG = FaceLinkViewModel.class.getSimpleName();


    public void setSource(OutputTransform source) {
        this.source = source;
    }

    public LiveData<Boolean> getIsPreviewingStarted() {
        return isPreviewingStarted;
    }

    private final MutableLiveData<Boolean> isPreviewingStarted = new MutableLiveData<>();

    private final MutableLiveData<Boolean> isDetectionCompleted = new MutableLiveData<>();

    private final MutableLiveData<UiText> detectionError = new MutableLiveData<>();

    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private final MutableLiveData<Integer> flashState = new MutableLiveData<>();

    private final MutableLiveData<MatchResponse> matchingResponse = new MutableLiveData<>();
    private final MutableLiveData<List<FaceCommon.DetectedFace>> detectedFaces = new MutableLiveData<>();

    T5CryptoClient t5CryptoClient;
    TLVDecoderImplementation tlvDecoderImplementation;
    private final Application application;
    private CameraHelper cameraHelper;

    private OutputTransform source;


    private boolean isDetected = false;


    private RectF cropRect;

    private Common.Image detectedImage = null;

    private byte[] faceTemplateFromCryptograph;
    private String demographics;


    private AppSharedPreference appSharedPreferences;

    private GraphicOverlay graphicOverlay;

    private int screenWidth;
    private int screenHeight;

    private boolean needUpdateGraphicOverlayImageSourceInfo = false;


    private TemplateCreatorNNNative templateCreatorNNNative = null;
    private TemplateCreatorNNInstance templateCreatorNNFaceLightInstance = null;
    private AuthMatcherInstance authMatcherInstance = null;
    private AuthMatcherNative authMatcherNative = null;

    private FaceDetectorNative faceDetectorNative;
    private FaceDetectorInstance faceDetectorInstance;

    private final EncryptedFileUtils encryptedFileUtils;


    private CryptographDecodeUtil cryptographDecodeUtil;

    private OmniMatchUtil omniMatchUtil;

    public FaceLinkViewModel(@NonNull Application application) {
        super(application);

        this.application = application;

        tlvDecoderImplementation = new TLVDecoderImplementation();


        encryptedFileUtils = new EncryptedFileUtils(application.getApplicationContext());


        omniMatchUtil = new OmniMatchUtil();


    }


    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Integer> getFlashState() {
        return flashState;
    }


    public LiveData<List<FaceCommon.DetectedFace>> getDetectedFaces() {
        return detectedFaces;
    }

    private String tid;

    public LiveData<Boolean> isDetectionCompleted() {
        return isDetectionCompleted;
    }


    public LiveData<UiText> getDetectionError(){
        return detectionError;
    }

    public LiveData<MatchResponse> getMatchingResponse() {
        return matchingResponse;
    }

    public void init(AppSharedPreference appSharedPreferences, GraphicOverlay graphicOverlay) {

        this.appSharedPreferences = appSharedPreferences;
        this.graphicOverlay = graphicOverlay;

        tid = String.valueOf(System.currentTimeMillis());

    }

    public void setDisplaySize(int width, int height) {
        this.screenHeight = height;
        this.screenWidth = width;

    }


    public void initOmniMatchInstances(TemplateCreatorNNNative templateCreatorNNNative,
                                       TemplateCreatorNNInstance templateCreatorNNInstance,
                                       AuthMatcherNative authMatcherNative,
                                       AuthMatcherInstance authMatcherInstance,
                                       FaceDetectorNative faceDetectorNative,
                                       FaceDetectorInstance faceDetectorInstance,
                                       T5CryptoClient t5CryptoClient) {
        this.templateCreatorNNNative = templateCreatorNNNative;
        this.templateCreatorNNFaceLightInstance = templateCreatorNNInstance;
        this.authMatcherNative = authMatcherNative;
        this.authMatcherInstance = authMatcherInstance;
        this.faceDetectorNative = faceDetectorNative;
        this.faceDetectorInstance = faceDetectorInstance;
        this.t5CryptoClient = t5CryptoClient;

        this.cryptographDecodeUtil = new CryptographDecodeUtil(t5CryptoClient, true);

    }

    public static byte[] compressFaceImage(Bitmap image, int compressRate) {


        try (ByteArrayOutputStream stream = new ByteArrayOutputStream()) {


            image.compress(Bitmap.CompressFormat.JPEG, compressRate, stream);
            return stream.toByteArray();

        } catch (Exception e) {
            Log.d(TAG, e.getLocalizedMessage());
        }

        return new byte[0];
    }


    public void toggleFlash() {

        cameraHelper.toggleFlash();

        flashState.postValue(cameraHelper.flashState());


    }


    public void startCapture(LifecycleOwner lifecycleOwner, PreviewView previewView) throws CameraException {


        startCamera(lifecycleOwner, previewView);

    }


    private void startCamera(LifecycleOwner lifecycleOwner, PreviewView previewView) throws CameraException {


        Log.d(TAG, "start camera " + previewView);


        cameraHelper = new CameraHelper.Builder()
                .context(application)
                .cameraListener(new CameraListenerImpl(this))
                .lifeCycleOwner(lifecycleOwner)
                .previewOn(previewView)
                .build();


        needUpdateGraphicOverlayImageSourceInfo = true;

        cameraHelper.start();


    }


    public void stopCamera() {

        if (cameraHelper != null) {

            cameraHelper.stop();
            cameraHelper = null;

        }

    }

    private class CameraListenerImpl implements CameraListener {


        private final WeakReference<FaceLinkViewModel> weakReference;


        public CameraListenerImpl(FaceLinkViewModel cameraViewModel) {
            weakReference = new WeakReference<>(cameraViewModel);
        }


        @Override
        public void onFrameAvailableForAnalysis(ImageProxy imageProxy) {


            long analysysStartTime = System.currentTimeMillis();


            isPreviewingStarted.postValue(true);

            if (source == null) {
                imageProxy.close();
                return;
            }


            if (needUpdateGraphicOverlayImageSourceInfo) {
                // ( boolean isImageFlipped = lensFacing == CameraSelector.LENS_FACING_FRONT)
                boolean isImageFlipped = false;
                int rotationDegrees = imageProxy.getImageInfo().getRotationDegrees();
                if (rotationDegrees == 0 || rotationDegrees == 180) {
                    graphicOverlay.setImageSourceInfo(imageProxy.getWidth(), imageProxy.getHeight(), isImageFlipped);


                } else {
                    graphicOverlay.setImageSourceInfo(imageProxy.getHeight(), imageProxy.getWidth(), isImageFlipped);
                }
                needUpdateGraphicOverlayImageSourceInfo = false;
            }


            Log.d(TAG, "Draw onFrameAvailableForAnalysis format" + imageProxy.getFormat() + " resolution: " + imageProxy.getWidth() + "X" + imageProxy.getHeight());

            FaceLinkViewModel cameraViewModel = weakReference.get();


            if (isDetected) {

                return;
            }

            try {


                if (cropRect == null) {


                    OutputTransform target = new ImageProxyTransformFactory().getOutputTransform(imageProxy);


                    // Build the transform from ImageAnalysis to PreviewView
                    CoordinateTransform coordinateTransform = new CoordinateTransform(source, target);


                    int minOfWidthAndHeight = Math.min(screenWidth, screenHeight);


                    Point centerOfCanvas = new Point(screenWidth / 2, screenHeight / 2);

                    float boxWidthInPercentage = appSharedPreferences.getBoxWidth() / 100f;


                    int widthOfRect = (int) (minOfWidthAndHeight * boxWidthInPercentage);

                    int heightOfRect = (int) (minOfWidthAndHeight * boxWidthInPercentage);


                    int startX = centerOfCanvas.x - (widthOfRect / 2);
                    int endX = centerOfCanvas.x + (widthOfRect / 2);


                    int startY = centerOfCanvas.y - (heightOfRect / 2);
                    int endY = centerOfCanvas.y + (heightOfRect / 2);


                    RectF rectF = new RectF();
                    rectF.top = startY;
                    rectF.left = startX;
                    rectF.right = endX;
                    rectF.bottom = endY;


                    coordinateTransform.mapRect(rectF);


                    cropRect = rectF;

                }


                @SuppressLint("UnsafeOptInUsageError") YuvImage yuvImage = toYuvImage(imageProxy.getImage());


                Bitmap bitmap = yuvImageToBitmap(yuvImage);

                Bitmap bitmapNotRotated = bitmap;

                if (imageProxy.getImageInfo().getRotationDegrees() != 0) {

                    bitmap = rotateBitmap(bitmap, imageProxy.getImageInfo().getRotationDegrees());
                }

                byte[] cameraFrame = compressFaceImage(bitmap, 100);

                //face detection
                Common.Image image = cameraViewModel.detect(cameraFrame);


                Result cryptoDetectionResult = null;
                if (image != null) {

                    detectedImage = image;


                    Bitmap bitmapCropped = Bitmap.createBitmap(bitmapNotRotated, (int) cropRect.left, (int) cropRect.top, (int) cropRect.width(), (int) cropRect.height());


                    byte[] croppedImageBytes = compressFaceImage(bitmapCropped, 100);


                    //cryptograph detection
                    cryptoDetectionResult = cryptographDecodeUtil.decodeBarcodeImage(croppedImageBytes, appSharedPreferences.getPublicKeyJson());

                    Log.d("TAG", "cryptoDetectionResult " + cryptoDetectionResult);


                    boolean isSuccess = (cryptoDetectionResult != null && cryptoDetectionResult.getFaceTemplate() != null);


                    if (appSharedPreferences.isDebugFeatureEnabled()) {
                        FileUtils.saveImage(getApplication(), tid, croppedImageBytes
                                , "cropped_" + System.currentTimeMillis() + "_" + (isSuccess ? "P" : "F") + ".jpg");
                    }


                }

                if (cryptoDetectionResult != null && cryptoDetectionResult.getResultCode() == ResultCode.successful && cryptoDetectionResult.getFaceTemplate() != null) {
                    faceTemplateFromCryptograph = cryptoDetectionResult.getFaceTemplate().getContent();
                    demographics = cryptoDetectionResult.getFaceLinkDemographics();
                }


                if (faceTemplateFromCryptograph != null && detectedImage != null) {
                    isDetected = true;

                    isDetectionCompleted.postValue(isDetected);
                }


                if (cryptoDetectionResult != null && cryptoDetectionResult.getResultCode() != ResultCode.errorDecode && cryptoDetectionResult.getResultCode() != ResultCode.successful) {
                    isDetected = true;

                    CryptographResultCode cryptographResultCode = new CryptographResultCode(cryptoDetectionResult.getResultCode());

                    detectionError.postValue(cryptographResultCode.getErrorDescription());
                }

            } catch (TLVDecodeException e) {
                isDetected = true;
                detectionError.postValue(UiText.stringResource(R.string.unable_to_decode, e.getLocalizedMessage()));
            } catch (SignatureVerifyException e) {
                isDetected = true;
                detectionError.postValue(UiText.stringResource(R.string.unable_to_verify_signature, e.getLocalizedMessage()));
            } catch (Exception e) {
                detectedFaces.postValue(null);
                Log.e(TAG, "exception in analysis " + e.getLocalizedMessage());

            } finally {

                Log.e(TAG, "Frame analysis time: " + (System.currentTimeMillis() - analysysStartTime));

                Log.e(TAG, "-------------------------------------------- ");
                imageProxy.close();
            }

        }

        @Override
        public void onPictureTaken(ImageProxy imageProxy) {
            Log.d("TAG", "onPicture taken ");
        }

        @Override
        public void onFailedToTakePicture(ImageCaptureException exception) {
            Log.d("TAG", "onPicture taken failed " + exception.getLocalizedMessage());
        }


    }

    public Common.Image detect(byte[] imagebytes) throws OmniMatchException, IOException {

        Log.d(TAG, "face detection strted :");


        Common.Image image = Common.Image.newBuilder().setBytes(ByteString.copyFrom(imagebytes)).setFormat(Common.ImageFormat.JPEG).build();


        FaceDetector.FaceDetectRequest faceDetectRequest = FaceDetector.FaceDetectRequest.newBuilder().addImages(image).build();
        FaceDetector.FaceDetectResponse faceDetectResponse = faceDetectorNative.Detect(faceDetectorInstance, faceDetectRequest);

        if (!faceDetectResponse.getResultCode().equals(Common.ResultCode.Success)) {

            detectedFaces.postValue(null);
            return null;
        }

        if (faceDetectResponse.getResultsCount() != 1) {

            detectedFaces.postValue(null);
            return null;
        }


        FaceDetector.FaceDetectResult faceDetectResult = faceDetectResponse.getResultsList().get(0);

        Log.d(TAG, "has nose tip :" + faceDetectResult.getDetected().getFaces(0).hasNoseTip());

        float eyedistance = faceDetectResult.getDetected().getFaces(0).getLeftEye().getX() - faceDetectResult.getDetected().getFaces(0).getRightEye().getX();
        eyedistance = Math.abs(eyedistance);
        Log.d(TAG, "eyedistance 2 :" + eyedistance);


        List<FaceCommon.DetectedFace> faces = faceDetectResult.getDetected().getFacesList();


        detectedFaces.postValue(faces);


        Log.d(TAG, "face confidence :" + faceDetectResult.getDetected().getFaces(0).getConfidence());


        int faceWidth = Math.abs(faceDetectResult.getDetected().getFaces(0).getBbox().getLeft() - faceDetectResult.getDetected().getFaces(0).getBbox().getRight());


        if (faceWidth >= appSharedPreferences.getMinFaceWidth() && faceWidth <= appSharedPreferences.getMaxFaceWidth()) {

            return faceDetectResult.getDetected().getFaces(0).getImage();
        }

        return null;


    }


    public void perfromMatching() {

        new Thread(() -> {


            try {

                Log.d("TAG", "detected image " + detectedImage.getFormat());

                String fileName = convertAndSave(detectedImage);


                byte[] faceTemplate1 = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNFaceLightInstance, detectedImage);

                float matchScore = 0f;
                MatcherCommon.RecordResult result = omniMatchUtil.matchFaceTemplates(authMatcherNative, authMatcherInstance, faceTemplate1, faceTemplateFromCryptograph);

                if (result != null) {

                    matchScore = result.getCandidate().getScores().getFace().getLogFAR();

                }

                MatchResponse matchResponse = new MatchResponse();

                matchResponse.setMatchScore(matchScore);
                matchResponse.setFaceImageFileName(fileName);
                if (demographics != null) {
                    matchResponse.setDemographics(demographics);

                }

                matchingResponse.postValue(matchResponse);

            } catch (Exception e) {

                errorMessage.postValue("Error in Matching :" + e.getLocalizedMessage());

            }

        }).start();


    }


    String convertAndSave(Common.Image image) throws GeneralSecurityException, IOException {


        if ((image.getFormat() == Common.ImageFormat.PNG) || (image.getFormat() == Common.ImageFormat.JPEG) || (image.getFormat() == Common.ImageFormat.BMP)) {

            byte[] pngData = image.getBytes().toByteArray();


            Log.d("TAG", "size of face image before encryption : " + pngData.length);

            String fileName = "Face_" + System.currentTimeMillis() + ".img";


            encryptedFileUtils.writeToEncryptedFile(pngData, fileName);


            return fileName;
        }

        return null;
    }


}