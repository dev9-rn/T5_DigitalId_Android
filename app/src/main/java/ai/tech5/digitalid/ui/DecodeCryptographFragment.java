package ai.tech5.digitalid.ui;

import android.content.DialogInterface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import java.io.File;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentDecodeBarcodeBinding;

import ai.tech5.digitalid.dialog.GifProgressDialog;
import ai.tech5.digitalid.utils.Constants;
import ai.tech5.digitalid.utils.CryptographResultCode;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.viewmodels.DecodeCryptographViewModel;
import ai.tech5.digitalid.viewmodels.SharedViewModel;


public class DecodeCryptographFragment extends Fragment {

    FragmentDecodeBarcodeBinding binding;


    private GifProgressDialog gifProgressDialog;

    private AlertDialog alertDialog;

    private File selectedFile;

    private SharedViewModel sharedViewModel;
    private DecodeCryptographViewModel decodeCryptographViewModel;

    private AppSharedPreference appSharedPreference;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        binding = FragmentDecodeBarcodeBinding.inflate(inflater, container, false);
        gifProgressDialog = new GifProgressDialog(requireContext());

        appSharedPreference  = new AppSharedPreference(requireContext());

        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);
        sharedViewModel.setDecodedCryptographResult(null);

        decodeCryptographViewModel = new ViewModelProvider(DecodeCryptographFragment.this).get(DecodeCryptographViewModel.class);
        decodeCryptographViewModel.init(sharedViewModel.getT5CryptoClient());


        if (getArguments() != null) {

            String path = getArguments().getString("selectedImage");

            File file = new File(path);
            if (file.exists()) {

                binding.imgBarCode.setImageURI(Uri.fromFile(file));
                binding.txtBarcodeName.setText(file.getName());
                selectedFile = file;


            }

        }


        return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);


        binding.btnAddBarcode.setOnClickListener(v -> {

            decodeCryptographViewModel.reset();
            NavHostFragment.findNavController(DecodeCryptographFragment.this)
                    .navigate(R.id.action_decode_fragment_to_gallery_fragment);


        });

        binding.btnDecode.setOnClickListener(v -> {

            if (selectedFile != null) {
                Log.e("TAG", "binding.btnDecode.setOnClickListener : kunal " + selectedFile.getAbsolutePath() + " public key "+appSharedPreference.getPublicKeyJson());
                decodeCryptographViewModel.decodeCryptograph(selectedFile.getAbsolutePath(), appSharedPreference.getPublicKeyJson());
            } else {
                showAlertDialog("Please add Cryptograph");
            }

        });


        decodeCryptographViewModel.getDecodedResult().observe(getViewLifecycleOwner(), result -> {


            if (result == null) {
                return;
            }

            if(result.getResultCode()==0) {

                sharedViewModel.setDecodedCryptographResult(result);

                Bundle bundle = new Bundle();
                bundle.putString(Constants.FROM_WHERE, Constants.FROM_DECODE_SCREEN);

                NavHostFragment.findNavController(DecodeCryptographFragment.this)
                        .navigate(R.id.action_decode_fragment_to_result_fragment, bundle);

            }else{

                CryptographResultCode cryptographResultCode = new CryptographResultCode(result.getResultCode());

                showAlertDialog(cryptographResultCode.getErrorDescription().asString(requireContext()));

            }


        });

        decodeCryptographViewModel.getErrorMessage().observe(getViewLifecycleOwner(), s -> {

            if (s != null) {
                showAlertDialog(s);
            }


        });

        decodeCryptographViewModel.getIsProcessing().observe(getViewLifecycleOwner(), aBoolean -> showProgressDialog(Boolean.TRUE.equals(aBoolean)));
    }


    public void showAlertDialog(String message) {

        AlertDialog.Builder builder = new androidx.appcompat.app.AlertDialog.Builder(requireContext());

        builder.setTitle(getResources().getString(R.string.app_name));
        builder.setMessage(message);
        builder.setCancelable(true);
        builder.setNeutralButton("Ok", (DialogInterface dialog, int which) ->
                dialog.dismiss());
        alertDialog = builder.show();


    }


    private void showProgressDialog(boolean isSShow) {


        if (isSShow) {
            gifProgressDialog.showDialog(R.raw.load, null);
        } else {
            gifProgressDialog.hideDialog();
        }
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();

        if (alertDialog != null && alertDialog.isShowing()) {
            alertDialog.dismiss();
        }

        showProgressDialog(false);
    }
}
