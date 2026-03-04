package ai.tech5.digitalid.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;


import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentHomeBinding;
import com.tech5.safetynet.BuildConfig;

import ai.tech5.digitalid.preferences.AppSharedPreference;

public class HomeFragment extends Fragment {

    AppSharedPreference appSharedPreference;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        FragmentHomeBinding binding = FragmentHomeBinding.inflate(inflater, container, false);


        NavController navController = NavHostFragment.findNavController(HomeFragment.this);

        binding.btnEnroll.setOnClickListener(v -> navController.navigate(R.id.action_home_fragment_to_enroll_fragment));


        binding.btnDecode.setOnClickListener(v -> navController.navigate(R.id.action_home_fragment_to_decode_fragment));


        binding.btnScan.setOnClickListener(v -> navController.navigate(R.id.action_home_fragment_to_scan_fragment));

        binding.btnSeqrscan.setOnClickListener(v -> navController.navigate(R.id.action_home_fragment_to_verifier_history_fragment));

        binding.btnLoginscreen.setOnClickListener(v -> navController.navigate(R.id.action_home_fragment_to_verifierLoginFragment));

        binding.btnFaceLink.setOnClickListener(v -> navController.navigate(R.id.action_home_fragment_to_facelink_fragment));


        binding.appVersion.setText(BuildConfig.VERSION_NAME);


        return binding.getRoot();

    }
}
