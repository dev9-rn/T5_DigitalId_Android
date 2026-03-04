package ai.tech5.digitalid.ui;

import static ai.tech5.digitalid.utils.AppUtils.isValidEmail;
import static ai.tech5.digitalid.utils.AppUtils.showMessage;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.phoenixcapture.camerakit.FaceBox;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentEnrollBinding;

import ai.tech5.digitalid.dialog.DatePickerFragment;
import ai.tech5.digitalid.dialog.FacePreviewDialog;
import ai.tech5.digitalid.dialog.PinDialog;
import ai.tech5.digitalid.dialog.PreviewDialogListener;
import ai.tech5.digitalid.models.Configuration;
import ai.tech5.digitalid.models.EnrollFields;
import ai.tech5.digitalid.utils.FileUtils;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.viewmodels.EnrollViewModel;
import ai.tech5.digitalid.viewmodels.SharedViewModel;
import ai.tech5.finger.utils.FingerCaptureResult;
import ai.tech5.finger.utils.SegmentationMode;
import cn.pedant.SweetAlert.SweetAlertDialog;

public class EnrollFragment extends BaseFaceAndFingerCaptureFragment {


    private FragmentEnrollBinding binding;

    private AppSharedPreference appSharedPreference;
    private SweetAlertDialog sweetAlertDialog;
    private EnrollViewModel enrollViewModel;
    private byte[] faceImage;
    private String pin;
    LinkedHashMap<Integer, byte[]> capturedFingerImages = new LinkedHashMap<>();

    private final DateFormat appDateFormat = new SimpleDateFormat("dd-MMM-yyyy", Locale.ENGLISH);


    private final DatePickerDialog.OnDateSetListener onDobSetListener = (DatePicker view, int year, int monthOfYear,
                                                                         int dayOfMonth) -> {
        Calendar newDate = Calendar.getInstance();
        newDate.set(year, monthOfYear, dayOfMonth);
        binding.etDob.setText(appDateFormat.format(newDate
                .getTime()));

    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEnrollBinding.inflate(inflater, container, false);

        appSharedPreference = new AppSharedPreference(requireContext());

        binding.spValidityList.setSelection(5);
        Configuration configuration = FileUtils.loadConfiguration(requireContext());


        SharedViewModel sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        enrollViewModel = new ViewModelProvider(EnrollFragment.this).get(EnrollViewModel.class);
        enrollViewModel.init(configuration,
                sharedViewModel.getTemplateCreatorNNNative(),
                sharedViewModel.getTemplateCreatorNNFaceLightInstance(),
                sharedViewModel.getTemplateCreatorPropFingerNative(),
                sharedViewModel.getTemplateCreatorPropFingerInstance(),
                sharedViewModel.getFaceDigitalIdNative(),
                sharedViewModel.getFaceDigitalIdInstance());

        enrollViewModel.setFingerNNInstance(sharedViewModel.getTemplateCreatorNNFingerLightInstance());


        if (configuration == null || configuration.getBarcodeGenerationParameters() == null ||
                configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates() == null ||
                configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().getQty() == 0) {
            binding.fingerCaptureLayout.setVisibility(View.GONE);

        }


        if (configuration != null
                && configuration.getBarcodeGenerationParameters() != null
                && configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates() != null
                && configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().getQty() == 0) {
            binding.fingerCaptureLayout.setVisibility(View.GONE);
        }


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        binding.etDob.setOnClickListener((View v) -> onDobDateClicked());
        binding.btnCaptureFace.setOnClickListener(v -> startFaceCapture());
        binding.btnCaptureFinger.setOnClickListener(v -> captureFingers(getFingerSegmentationMode()));
        binding.btnEnroll.setOnClickListener(v -> onEnrollClicked());


        enrollViewModel.getIsProcessing().observe(getViewLifecycleOwner(), aBoolean -> showProgressDialog(Boolean.TRUE.equals(aBoolean)));

        enrollViewModel.getErrorMessage().observe(getViewLifecycleOwner(), uiText -> {

            if (uiText == null) {
                return;
            }


            Log.d("TAG","failure msg : "+ uiText);

            showFailureAlert(uiText.asString(requireContext()));

        });

        enrollViewModel.getIsCryptographCreatedAndSaved().observe(getViewLifecycleOwner(), aBoolean -> {

            if (Boolean.TRUE.equals(aBoolean)) {

                showSuccessAlert(getResources().getString(R.string.crypto_saved));


            }

        });
    }


    private void onEnrollClicked() {

        if (isValidData() && faceImage != null) {

            pin = null;
            if (appSharedPreference.isSecurityPinFeatureEnabled()) {

                showPinDialog();
            } else {
                enroll();
            }

        } else {

            if (!isValidData()) {
                showMessage(requireContext(), getString(R.string.fill_data));
            } else if (faceImage == null) {
                showMessage(requireContext(), "Please add face image");
            }
        }
    }

    private boolean isValidData() {
        boolean isValid = true;
        if (isEmpty(binding.etName)) {
            isValid = false;
            binding.etName.setError("Name should not be empty");
        }

        if (!isValidEmail(getString(binding.etEmail))) {
            isValid = false;
            binding.etEmail.setError("Please enter valid Email Id");
        }


        if (binding.spValidityList.getSelectedItemPosition() == 0) {
            isValid = false;
            showMessage(requireContext(), "Select Barcode Validity");
        }
        return isValid;
    }


    private void enroll() {

        EnrollFields enrollFields = new EnrollFields();
        String SsslNameStr = "Name : "+binding.etName.getText().toString();
        if(!binding.etDob.getText().toString().matches("")){
            SsslNameStr = SsslNameStr+" | DOB : "+binding.etDob.getText().toString();
        }
        if(!binding.etEmail.getText().toString().matches("")){
            SsslNameStr = SsslNameStr+" | Email ID : "+binding.etEmail.getText().toString();
        }
        if(!binding.etRefId.getText().toString().matches("")){
            SsslNameStr = SsslNameStr+" | Ref ID : "+binding.etRefId.getText().toString();
        }
        Log.d("Tag" , "Name String" + SsslNameStr);
        enrollFields.setName(SsslNameStr);

//        enrollFields.setName(binding.etName.getText().toString());
//        enrollFields.setDob(binding.etDob.getText().toString());
        enrollFields.setEmail(binding.etEmail.getText().toString());
//        enrollFields.setRefId(binding.etRefId.getText().toString());

        enrollFields.setPin(pin);
        enrollFields.setValidity(binding.spValidityList.getSelectedItem().toString());

        enrollViewModel.enroll(enrollFields, faceImage, capturedFingerImages);
    }


    public void onDobDateClicked() {

        if (binding.etDob.length() > 0) {
            try {
                Date date = appDateFormat.parse(binding.etDob.getText().toString());
                showDatePicker(date);
            } catch (ParseException pe) {

                showDatePicker(null);

            }


        } else {
            showDatePicker(null);
        }

    }


    private void showDatePicker(Date date) {

        DatePickerFragment datePickerFragment = new DatePickerFragment();

        datePickerFragment.showDatePicker(date, getChildFragmentManager(), onDobSetListener);
    }


    private void showPinDialog() {
        PinDialog pinDialog = new PinDialog();
        pinDialog.showPinDialog(requireActivity(), (boolean isValidPin, String passcode) -> {

            if (isValidPin) {
                pin = passcode;
                enroll();
            } else {
                Toast.makeText(requireContext(), getResources().getString(R.string.invalid_pin), Toast.LENGTH_LONG).show();
            }
        });
    }


    @Override
    public void onFaceCaptured(byte[] bytes, FaceBox faceBox) {
        if (bytes != null && bytes.length > 0) {
            boolean isLivenessPassed = true;
            String livenessMessage = null;
            if (appSharedPreference.isFaceLivenessEnabled() && faceBox.mLiveness < 0.5) {
                isLivenessPassed = false;
                livenessMessage = "Face liveness failed (" + faceBox.mLiveness + ")";
            }

            if (isLivenessPassed) {
                showPreviewDialog(bytes);
            } else {
                Toast.makeText(requireContext(), livenessMessage, Toast.LENGTH_LONG).show();
            }
        }
    }


    private void showPreviewDialog(byte[] faceImageBytes) {

        FacePreviewDialog facePreviewDialog = new FacePreviewDialog();
        facePreviewDialog.showPreviewDialog(requireActivity(), faceImageBytes, new PreviewDialogListener() {
            @Override
            public void onRetakeFaceImage() {
                startFaceCapture();
            }

            @Override
            public void onAcceptFaceImage() {

                faceImage = faceImageBytes;

            }
        });
    }


    @Override
    public void onSuccess(FingerCaptureResult result) {


        if (result != null && !result.fingers.isEmpty()) {


            for (int i = 0; i < result.fingers.size(); i++) {
                capturedFingerImages.put(result.fingers.get(i).pos, result.fingers.get(i).fingerImage);

            }

            if (capturedFingerImages.size() > 0) {
                Map<Integer, byte[]> treeMap = new TreeMap<>(capturedFingerImages);
                Collections.reverseOrder();
                capturedFingerImages.clear();
                capturedFingerImages.putAll(treeMap);
            }
        }

    }


    public SegmentationMode getFingerSegmentationMode() {

        if (binding.spFingerSelection.getSelectedItemPosition() == 0) {
            return SegmentationMode.SEGMENTATION_MODE_LEFT_SLAP;
        } else if (binding.spFingerSelection.getSelectedItemPosition() == 1) {
            return SegmentationMode.SEGMENTATION_MODE_RIGHT_SLAP;
        } else if (binding.spFingerSelection.getSelectedItemPosition() == 2) {
            return SegmentationMode.SEGMENTATION_MODE_LEFT_THUMB;
        } else if (binding.spFingerSelection.getSelectedItemPosition() == 3) {
            return SegmentationMode.SEGMENTATION_MODE_RIGHT_THUMB;
        }

        return SegmentationMode.SEGMENTATION_MODE_LEFT_SLAP;

    }


    private void showSuccessAlert(String message) {

        sweetAlertDialog = new SweetAlertDialog(requireContext(), SweetAlertDialog.SUCCESS_TYPE);
        sweetAlertDialog.setTitleText(getResources().getString(R.string.app_name))
                .setContentText(message)
                .setConfirmText("OK")
                .setConfirmClickListener(sweetAlertDialog -> {

                    sweetAlertDialog.dismiss();
                    NavHostFragment.findNavController(EnrollFragment.this)
                            .navigate(R.id.action_enroll_fragment_to_home_fragment);

                })

                .show();


    }

    private void showFailureAlert(String message) {


        sweetAlertDialog = new SweetAlertDialog(requireContext(), SweetAlertDialog.WARNING_TYPE);

        sweetAlertDialog.setTitleText(getResources().getString(R.string.app_name))
                .setContentText(message)
                .show();


    }


    private String getString(EditText editText) {
        return editText.getText().toString().trim();
    }


    private boolean isEmpty(EditText editText) {
        return editText.getText().toString().trim().isEmpty();
    }


}
