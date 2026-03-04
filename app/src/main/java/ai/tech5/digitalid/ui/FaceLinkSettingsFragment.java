package ai.tech5.digitalid.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.tech5.safetynet.databinding.FragmentFacelinkSettingsBinding;
import ai.tech5.digitalid.preferences.AppSharedPreference;

public class FaceLinkSettingsFragment extends Fragment {

    FragmentFacelinkSettingsBinding binding = null;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        binding = FragmentFacelinkSettingsBinding.inflate(inflater, container, false);
        AppSharedPreference appSharedPreference = new AppSharedPreference(requireContext());
        binding.etBoxWidth.setText(String.valueOf(appSharedPreference.getBoxWidth()));
        binding.etMinWidth.setText(String.valueOf(appSharedPreference.getMinFaceWidth()));
        binding.etMaxWidth.setText(String.valueOf(appSharedPreference.getMaxFaceWidth()));
        binding.btnSave.setOnClickListener(v -> {
            if (isEmpty(binding.etBoxWidth)) {
                binding.etBoxWidth.setError("Box width should not be empty");
                return;
            }
            if (isEmpty(binding.etMinWidth)) {
                binding.etMinWidth.setError("Min Face width should not be empty");
                return;
            }
            if (isEmpty(binding.etMinWidth)) {
                binding.etMinWidth.setError("Max Face width should not be empty");
                return;
            }
            int boxWidth = Integer.parseInt(binding.etBoxWidth.getText().toString().trim());

            int minFaceWidth = Integer.parseInt(binding.etMinWidth.getText().toString().trim());

            int maxFaceWidth = Integer.parseInt(binding.etMaxWidth.getText().toString().trim());

            if (boxWidth < 50 || boxWidth > 100) {
                binding.etBoxWidth.setError("Box Width should be between 50 to 100");
                return;
            }
            if (maxFaceWidth <= minFaceWidth) {

                binding.etMaxWidth.setError("Max Face width should be greater than min face width");
                return;
            }
            appSharedPreference.setBoxWidth(boxWidth);
            appSharedPreference.setMinFaceWidth(minFaceWidth);
            appSharedPreference.setMaxFaceWidth(maxFaceWidth);

            NavHostFragment.findNavController(FaceLinkSettingsFragment.this)
                    .popBackStack();

        });
        return binding.getRoot();
    }

    private boolean isEmpty(EditText editText) {
        return editText.getText().toString().trim().isEmpty();
    }
}
