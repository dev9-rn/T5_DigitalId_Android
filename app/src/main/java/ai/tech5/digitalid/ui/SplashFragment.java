package ai.tech5.digitalid.ui;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.tech5.safetynet.BuildConfig;
import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.SplashFragmentBinding;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import ai.tech5.digitalid.utils.FileUtils;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.viewmodels.SharedViewModel;

public class SplashFragment extends Fragment {

    private SharedViewModel sharedViewModel;
    private LinkedHashMap<String, Boolean> allPermissions;
    private final ArrayList<String> permissionsToRequest = new ArrayList<>();

    AppSharedPreference appSharedPreference;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        SplashFragmentBinding binding = SplashFragmentBinding.inflate(inflater, container, false);


        appSharedPreference = new AppSharedPreference(requireContext());


        binding.tvBuildVersion.setText(BuildConfig.VERSION_NAME);


        Context activityContext
                = requireActivity();


        Log.d("TAG", "requireActivity() is instance of ContextThemeWrapper " + (activityContext instanceof android.view.ContextThemeWrapper));

        Context context = requireContext();


        Log.d("TAG", "requireContext is instance of ContextThemeWrapper " + (context instanceof android.view.ContextThemeWrapper));


        Context applicationContext = requireContext().getApplicationContext();


        Log.d("TAG", "applicationContext is instance of ContextThemeWrapper " + (applicationContext instanceof android.view.ContextThemeWrapper));


        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);


        if (!FileUtils.isConfigFileExists(requireContext())) {

            byte[] configFileBytes = FileUtils.readFileFromAssets(requireContext(), "working_copy.json");
            FileUtils.saveConfigFile(requireContext(), configFileBytes);
        }


        String[] permissions = null;


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            permissions = new String[]{
                    Manifest.permission.CAMERA
            };

        } else {
            permissions = new String[]{
                    Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE
            };
        }


        allPermissions = new LinkedHashMap<>();
        for (String permission : permissions) {
            allPermissions.put(permission, false);
        }

        checkPermissionsToRequest();

        Log.d("TAG", "Permissions to request " + permissionsToRequest);

        if (!permissionsToRequest.isEmpty()) {

            requestPermissionLauncher.launch(permissionsToRequest.toArray(new String[permissionsToRequest.size()]));

        } else {

            sharedViewModel.initSDKs(requireContext());


        }


        sharedViewModel.isSDKInitialized().observe(getViewLifecycleOwner(), aBoolean -> {

            if (Boolean.TRUE.equals(aBoolean)) {

                sharedViewModel.getPublicKeys(requireContext());

            }

        });

        sharedViewModel.getJwsKeys().observe(getViewLifecycleOwner(), s -> {

            Log.d("TAG", "on jws response received");

            if (s != null && s.length() > 0) {
                appSharedPreference.setPublicKeyJson(s);
            }

            NavHostFragment.findNavController(SplashFragment.this)
                    .navigate(R.id.action_splash_fragment_to_home_fragment);
        });


        return binding.getRoot();


    }


    private void checkPermissionsToRequest() {

        for (Map.Entry<String, Boolean> entry : allPermissions.entrySet()) {

            allPermissions.put(entry.getKey(), hasPermission(entry.getKey()));

            if (hasPermission(entry.getKey())) {
                allPermissions.put(entry.getKey(), true);
            } else {
                allPermissions.put(entry.getKey(), false);
                permissionsToRequest.add(entry.getKey());
            }
        }


    }


    private boolean hasPermission(String permission) {
        return (ContextCompat.checkSelfPermission(requireContext(), permission) == PackageManager.PERMISSION_GRANTED);
    }


    private final ActivityResultLauncher<String[]> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {

                boolean isAllPermissionsGranted = true;

                for (Boolean isGranted : result.values()) {

                    if (Boolean.FALSE.equals(isGranted)) {
                        isAllPermissionsGranted = false;
                        break;

                    }
                }

                if (isAllPermissionsGranted) {
                    sharedViewModel.initSDKs(requireContext());
                }


            });


}
