package ai.tech5.digitalid.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.phoenixcapture.camerakit.AirsnapFace;

import Tech5.OmniMatch.JNI.CoreNative;
import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentNewSettingsBinding;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.viewmodels.SharedViewModel;
import ai.tech5.sdk.abis.T5AirSnap.T5AirSnap;


public class NewSettingsFragment extends Fragment {

    private FragmentNewSettingsBinding binding = null;

    private String baseUrl;
    private AppSharedPreference appSharedPreference;
    private SharedViewModel sharedViewModel;



    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        binding = FragmentNewSettingsBinding.inflate(inflater, container, false);
        appSharedPreference = new AppSharedPreference(requireContext());

        baseUrl = appSharedPreference.getBaseUrl();

        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        setPreferenceData();
        try {
            CoreNative coreNative = new CoreNative();
            T5AirSnap  airSnap = new T5AirSnap(requireContext());
            Log.d("tag", "airSnap: "+airSnap);
            binding.tvVersion.setText(getResources().getString(R.string.versions_label, coreNative.GetVersion().getValue(),
                    AirsnapFace.Factory.getVersion(), T5AirSnap.getVersion()));

        } catch (Exception e) {
            Log.d("tag", "get SDK version failed ");

        }
        return binding.getRoot();

    }

    private void setPreferenceData() {
        binding.tvBaseUrl.setText(appSharedPreference.getBaseUrl());
        binding.scFaceLiveness.setChecked(appSharedPreference.isFaceLivenessEnabled());
        binding.scFingerLiveness.setChecked(appSharedPreference.isFingerLivenessEnabled());
        binding.scBackendProcess.setChecked(appSharedPreference.isBackEndProcessing());
        binding.scUseBackCam.setChecked(appSharedPreference.isUseBackCamera());
        binding.scFaceAutoCapture.setChecked(appSharedPreference.isAutoCapture());
        binding.scCodeTitle.setChecked(appSharedPreference.isTitleEnabled());
        binding.scSecurity.setChecked(appSharedPreference.isSecurityPinFeatureEnabled());
        binding.scDebugFace.setChecked(appSharedPreference.isDebugFeatureEnabled());
        binding.scSignature.setChecked(appSharedPreference.isEnforceFeatureEnabled());
        binding.tvFaceLink.setText(getResources().getString(R.string.face_link_label, appSharedPreference.getMinFaceWidth(), appSharedPreference.getMaxFaceWidth(), appSharedPreference.getBoxWidth()));
    }

    @Override
    public void onResume() {
        super.onResume();
        setPreferenceData();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        binding.ivBaseurl.setOnClickListener(v -> setBaseUrlAlert());
        binding.ivVersion.setOnClickListener(v -> showVersionDialog());
        binding.ivFaceLink.setOnClickListener(v -> NavHostFragment.findNavController(NewSettingsFragment.this)
                .navigate(R.id.action_new_settings_fragment_to_facelink_settings_fragment));
        binding.ivCrypto.setOnClickListener(v -> NavHostFragment.findNavController(NewSettingsFragment.this)
                .navigate(R.id.action_new_settings_fragment_to_settings_fragment));
        binding.btnSave.setOnClickListener(v -> {

            savePreferences();

            if (baseUrl.equals(binding.tvBaseUrl.getText().toString())) {
                NavHostFragment.findNavController(NewSettingsFragment.this)
                        .navigate(R.id.action_new_settings_fragment_to_home_fragment);

            } else {

                getActivity().finish();

                //clear public jws json as it may change on base url change
                appSharedPreference.setPublicKeyJson("");

                Intent intent = new Intent(requireContext(), NavHostActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            }
        });
    }

    private void savePreferences() {
        appSharedPreference.setBaseUrl(binding.tvBaseUrl.getText().toString());
        appSharedPreference.setFaceLiveness(binding.scFaceLiveness.isChecked());
        appSharedPreference.setFingerLiveness(binding.scFingerLiveness.isChecked());
        appSharedPreference.setIsBackendProcessing(binding.scBackendProcess.isChecked());
        appSharedPreference.setUseBackCamera(binding.scUseBackCam.isChecked());
        appSharedPreference.setAutoCapture(binding.scFaceAutoCapture.isChecked());
        appSharedPreference.setIsTitleEnabled(binding.scCodeTitle.isChecked());
        appSharedPreference.setIsSecurityPinFeatureEnabled(binding.scSecurity.isChecked());
        appSharedPreference.setIsDebugFeatureEnabled(binding.scDebugFace.isChecked());
        appSharedPreference.setIsEnforceFeatureEnabled(binding.scSignature.isChecked());
    }

    private void setBaseUrlAlert() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.layout_custom_baseurl, null);
        builder.setView(dialogView);
        final EditText editText = dialogView.findViewById(R.id.editText);

        editText.setText(appSharedPreference.getBaseUrl());

        Button btnCancel = dialogView.findViewById(R.id.btnCancel);
        Button btnOk = dialogView.findViewById(R.id.btnOk);

        final AlertDialog dialog = builder.create();
        dialog.setTitle(requireContext().getString(R.string.app_name));
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnOk.setOnClickListener(v -> {
            if (editText.getText().toString().trim().isEmpty()) {
                Toast.makeText(requireContext(), "Please enter base url", Toast.LENGTH_SHORT).show();
            } else {
                binding.tvBaseUrl.setText(editText.getText().toString());
                dialog.dismiss();
            }
        });

        dialog.show();
    }

    private void showVersionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext(), R.style.CustomAlertDialog);
        builder.setPositiveButton("OK", (dialog, which) -> dialog.dismiss());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.layout_custom_version, null);
        builder.setView(dialogView);

        TextView tvOmnimatch = dialogView.findViewById(R.id.tvOmnimatch);
        TextView tvFace = dialogView.findViewById(R.id.tvFace);
        TextView tvFinger = dialogView.findViewById(R.id.tvFinger);
        TextView tvCrypto = dialogView.findViewById(R.id.tvCrypto);

        final AlertDialog dialog = builder.create();
        dialog.setTitle(requireContext().getString(R.string.app_name));
        CoreNative coreNative = new CoreNative();
        try {
            tvOmnimatch.setText(coreNative.GetVersion().getValue());
            tvFace.setText(AirsnapFace.Factory.getVersion());
            tvFinger.setText(T5AirSnap.getVersion());
            if (sharedViewModel.getT5CryptoClient() != null) {
                tvCrypto.setText(sharedViewModel.getT5CryptoClient().getVersion());
            }

        } catch (Exception e) {
            Log.e("TAG", "unable to get SDK versions : " + e.getLocalizedMessage());
        }

        dialog.show();
    }


}
