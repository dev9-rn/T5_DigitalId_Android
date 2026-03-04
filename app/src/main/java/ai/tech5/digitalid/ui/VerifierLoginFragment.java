package ai.tech5.digitalid.ui;

import static ai.tech5.digitalid.utils.AppUtils.showMessage;

import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentVerifierLoginBinding;
import com.tech5.safetynet.databinding.FragmentVerifierScanHistoryBinding;

import java.util.Map;

import ai.tech5.digitalid.models.CaptureAct;
import ai.tech5.digitalid.models.login.VerifierLoginResponse;
import ai.tech5.digitalid.models.login.VerifierloginRequest;
import ai.tech5.digitalid.network.ApiSeQRClient;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.utils.AppUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerifierLoginFragment extends Fragment {

    FragmentVerifierLoginBinding binding;

    AppSharedPreference appSharedPreference;

    public VerifierLoginFragment() {

    }

    public static VerifierLoginFragment newInstance(String param1, String param2) {
        VerifierLoginFragment fragment = new VerifierLoginFragment();
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentVerifierLoginBinding.inflate(inflater, container, false);


        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appSharedPreference = new AppSharedPreference(requireContext());

        NavController navController = NavHostFragment.findNavController(VerifierLoginFragment.this);

        binding.scanHistory.setOnClickListener(v -> {
            if(isValidData()){

                String username = String.valueOf(binding.userName.getText());
                String password = String.valueOf(binding.password.getText());

                Log.d("Tag" , "Username : " + username);
                Log.d("Tag" , "Password : " + password);

                loginAsVerifier(username , password);

            }else{
                showMessage(requireContext(), getString(R.string.fill_data));
            }
        });

        binding.scanQr.setOnClickListener(v -> {
            showMessage(requireContext(), getString(R.string.fill_data));
            scanCode();
        });

        binding.viewCertificate.setOnClickListener((v ->{

            Bundle args = new Bundle();
            args.putString("pdfUrl", "https://pjlce.seqrdoc.com/pjlce/backend/pdf_file/202401231446401.pdf"); // Replace "value" with your actual data

            navController.navigate(R.id.action_verifierLoginFragment_to_viewCertificateFragment ,args);
        }));
    }

    private void loginAsVerifier(String username , String password){
        VerifierloginRequest verifierloginRequest = new VerifierloginRequest(username , password);
        Map<String, String> headers = AppUtils.getLoginApiHeader(requireContext());

        ApiSeQRClient.getInstance().seqrCodeService.verifierLogin(headers , verifierloginRequest).enqueue(new Callback<VerifierLoginResponse>() {
            @Override
            public void onResponse(Call<VerifierLoginResponse> call, Response<VerifierLoginResponse> response) {
                if (response.isSuccessful()) {
                    // Handle the successful response here
                    VerifierLoginResponse apiResponse = response.body();

                    if (apiResponse != null && apiResponse.getData() != null) {

                        VerifierLoginResponse.ResponseData responseData = apiResponse.getData();

                        appSharedPreference.setAccessToken(responseData.access_token);

                        Log.d("Tag" , "Api response success " + responseData.access_token);
                    }else {
                        Log.d("Tag" , "Api Response else " + response);
                    }
                } else {
                    Log.d("Tag" , "Api Response fail " + response);
                }
            }

            @Override
            public void onFailure(Call<VerifierLoginResponse> call, Throwable t) {
                Log.d("Tag" , "Api Response failure " + t.getLocalizedMessage());
            }
        });
    }

    private boolean isValidData() {

        boolean isValid = true;
        if (isEmpty(binding.userName)) {
            isValid = false;
            binding.userName.setError("Name should not be empty");
        }

        if (isEmpty(binding.password)) {
            isValid = false;
            binding.password.setError("Password should not be empty");
        }

//        throw new RuntimeException("This is a crash");

        return isValid;
    }

    private boolean isEmpty(EditText editText) {
        return editText.getText().toString().trim().isEmpty();
    }

    public void scanCode(){
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.QR_CODE);
        options.setPrompt("Scan a barcode");
//        options.setCameraId(0);  // Use a specific camera of the device
        options.setBeepEnabled(false);
        options.setBarcodeImageEnabled(true);
        options.setOrientationLocked(true);
        options.setCaptureActivity(CaptureAct.class);
        barcodeLauncher.launch(options);
    }
    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(new ScanContract(),
        result -> {
            if(result.getContents() == null) {
                Log.d("Tag", "Canceled: ");
            } else {
                Log.d("Tag", "Scanned: " + result);
            }
    });

}