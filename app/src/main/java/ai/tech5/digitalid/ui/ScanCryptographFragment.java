package ai.tech5.digitalid.ui;

import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.view.TransformExperimental;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.tech5.safetynet.R;

import ai.tech5.digitalid.camera.CameraException;
import ai.tech5.digitalid.dialog.GifProgressDialog;
import ai.tech5.digitalid.utils.Constants;
import ai.tech5.digitalid.utils.CryptographResultCode;

import com.tech5.safetynet.databinding.CameraxLayoutBinding;

import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.viewmodels.CameraViewModel;
import ai.tech5.digitalid.viewmodels.SharedViewModel;
import ai.tech5.sdk.abis.cryptograph.ResultCode;


public class ScanCryptographFragment extends Fragment {


    CameraxLayoutBinding binding;


    private SharedViewModel sharedViewModel;
    private CameraViewModel cameraViewModel;
    AppSharedPreference appSharedPreference;

    boolean isAutoCapture;

    Bitmap capturedImage;
    private GifProgressDialog gifProgressDialog;


    @Nullable
    @Override
    @TransformExperimental
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = CameraxLayoutBinding.inflate(inflater, container, false);

        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        cameraViewModel = new ViewModelProvider(ScanCryptographFragment.this).get(CameraViewModel.class);

        cameraViewModel.init(sharedViewModel.getT5CryptoClient());
        appSharedPreference = new AppSharedPreference(requireContext());


        binding.photoControlsLayout.setVisibility(View.GONE);

        isAutoCapture = new AppSharedPreference(requireContext()).isAutoCapture();

        binding.ivCaptureImage.setVisibility(isAutoCapture ? View.GONE : View.VISIBLE);


        return binding.getRoot();
    }


    @Override
    @ExperimentalGetImage
    @TransformExperimental
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        binding.capturedHand.setText("Searching for Cryptograph...");
        gifProgressDialog = new GifProgressDialog(requireActivity());
        binding.close.setOnClickListener(v -> NavHostFragment.findNavController(ScanCryptographFragment.this)
                .navigate(R.id.action_scan_fragment_to_home_fragment));


        binding.viewFinder.post(() -> {

            try {
                cameraViewModel.startCapture(getViewLifecycleOwner(), binding.viewFinder, appSharedPreference.isAutoCapture());
            } catch (CameraException e) {

                Log.e("TAG", "unable to start camera : " + e.getLocalizedMessage());
            }

        });


        binding.ivCaptureImage.setOnClickListener(v -> {

            capturedImage = null;
            cameraViewModel.takePicture();

        });

        binding.flashOnOff.setOnClickListener(v -> cameraViewModel.toggleFlash());

        binding.btnRetake.setOnClickListener(v -> {

            binding.photoControlsLayout.setVisibility(View.GONE);
            binding.cameraControlsLayout.setVisibility(View.VISIBLE);
            capturedImage = null;
            try {
                cameraViewModel.startCapture(getViewLifecycleOwner(), binding.viewFinder, appSharedPreference.isAutoCapture());
            } catch (CameraException e) {
                Log.e("TAG", "unable to start camera : " + e.getLocalizedMessage());
            }

        });

        binding.btnDecode.setOnClickListener(v -> {
            Log.e("TAG", "binding.btnDecode.setOnClickListener kunal: " + capturedImage);

            if (capturedImage != null) {

                Log.e("TAG", "binding.btnDecode.setOnClickListener kunal: " + capturedImage);

                cameraViewModel.decodeCryptographImage(capturedImage);
            }

        });


        cameraViewModel.getDetectionResult().observe(getViewLifecycleOwner(), result -> {

            if (result != null && result.getResultCode() == ResultCode.successful) {
                cameraViewModel.stopCamera();


                sharedViewModel.setDecodedCryptographResult(result);

                Bundle bundle = new Bundle();
                bundle.putString(Constants.FROM_WHERE, Constants.FROM_SCAN_SCREEN);

                NavHostFragment.findNavController(ScanCryptographFragment.this)
                        .navigate(R.id.action_scan_fragment_to_result_fragment, bundle);
            } else {

                CryptographResultCode cryptographResultCode = new CryptographResultCode(result.getResultCode());
                showAlertDialog(cryptographResultCode.getErrorDescription().asString(requireContext()));
            }

        });


        cameraViewModel.getErrorMessage().observe(getViewLifecycleOwner(), s -> {

            cameraViewModel.stopCamera();

            showAlertDialog(s.asString(requireContext()));

        });


        cameraViewModel.getFlashState().observe(getViewLifecycleOwner(), state -> {

            if (state == 0) {
                binding.flashOnOff.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_flash_off_black_24dp, null));
            } else if (state == 1) {
                binding.flashOnOff.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_flash_on_black_24dp, null));
            }

        });


        cameraViewModel.getCapturedBitmapLiveData().observe(getViewLifecycleOwner(), bitmap -> {

            if (bitmap != null) {

                capturedImage = bitmap;

                binding.cameraControlsLayout.setVisibility(View.GONE);
                binding.photoControlsLayout.setVisibility(View.VISIBLE);

                cameraViewModel.stopCamera();
            }

        });


        cameraViewModel.getIsProcessing().observe(getViewLifecycleOwner(), aBoolean -> showProgressDialog(Boolean.TRUE.equals(aBoolean)));
    }


    private void showAlertDialog(String message) {

        androidx.appcompat.app.AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());
        builder.setTitle(getResources().getString(R.string.app_name));
        builder.setMessage(message);
        builder.setCancelable(true);
        builder.setNeutralButton("Ok", (DialogInterface dialog, int which) -> dialog.dismiss());
        builder.show();

    }


    public void showProgressDialog(boolean isSShow) {

        Log.d("TAG", "show progress dialog here " + isSShow);
        if (isSShow) {
            gifProgressDialog.showDialog(R.raw.load, null);
        } else {
            gifProgressDialog.hideDialog();
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();

        showProgressDialog(false);
    }
}
