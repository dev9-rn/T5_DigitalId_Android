package ai.tech5.digitalid.ui;

import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.view.transform.OutputTransform;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import com.tech5.safetynet.R;

import ai.tech5.digitalid.camera.CameraException;
import ai.tech5.digitalid.utils.Constants;

import com.tech5.safetynet.databinding.FaceLinkFragmentBinding;

import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.viewmodels.FaceLinkViewModel;
import ai.tech5.digitalid.viewmodels.SharedViewModel;


@androidx.camera.view.TransformExperimental
public class FaceLinkFragment extends Fragment {

    SharedViewModel sharedViewModel = null;

    FaceLinkViewModel faceLinkViewModel = null;

    long startTime = -1;

    FaceLinkFragmentBinding binding;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {


        binding = FaceLinkFragmentBinding.inflate(inflater, container, false);
        View view = binding.getRoot();


        AppSharedPreference appSharedPreferences = new AppSharedPreference(requireContext());


        binding.graphicOverlay.init(appSharedPreferences);


        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);


        DisplayMetrics displayMetrics = getResources().getDisplayMetrics();
        int height = displayMetrics.heightPixels;
        int width = displayMetrics.widthPixels;


        faceLinkViewModel = new ViewModelProvider(this).get(FaceLinkViewModel.class);
        faceLinkViewModel.init(appSharedPreferences, binding.graphicOverlay);
        faceLinkViewModel.setDisplaySize(width, height);
        faceLinkViewModel.initOmniMatchInstances(sharedViewModel.getTemplateCreatorNNNative(),
                sharedViewModel.getTemplateCreatorNNFaceLightInstance(),
                sharedViewModel.getAuthMatcherNative(),
                sharedViewModel.getAuthMatcherInstance(),
                sharedViewModel.getFaceDetectorNative(),
                sharedViewModel.getFaceDetectorInstance(),
                sharedViewModel.getT5CryptoClient()
        );


        observeViewModelResults();


        binding.viewFinder.post(() -> {
            try {
                faceLinkViewModel.startCapture(FaceLinkFragment.this, binding.viewFinder);
            } catch (CameraException e) {
                Log.e("TAG", "unable to start camera : " + e.getLocalizedMessage());
            }
        });


        binding.flash.setOnClickListener(flashView -> faceLinkViewModel.toggleFlash());


        return view;
    }


    private void observeViewModelResults() {

        faceLinkViewModel.getIsPreviewingStarted().observe(getViewLifecycleOwner(), aBoolean -> {

            OutputTransform outputTransform = binding.viewFinder.getOutputTransform();

            if (Boolean.TRUE.equals(aBoolean) && outputTransform != null) {


                faceLinkViewModel.setSource(outputTransform);


            }

        });


        faceLinkViewModel.getDetectedFaces().observe(getViewLifecycleOwner(), detectedFaces -> {

            binding.graphicOverlay.drawFaceBoundingBoxes(detectedFaces);

            //consider start time when first time face is detected
            if (detectedFaces != null && !detectedFaces.isEmpty() && startTime == -1) {

                startTime = System.currentTimeMillis();

            }

        });


        faceLinkViewModel.isDetectionCompleted().observe(getViewLifecycleOwner(), aBoolean -> {

            if (Boolean.TRUE.equals(aBoolean)) {

                faceLinkViewModel.perfromMatching();

                binding.progressCircular.setVisibility(View.VISIBLE);

                faceLinkViewModel.stopCamera();

            }

        });


        faceLinkViewModel.getDetectionError().observe(getViewLifecycleOwner(), uiText -> {

            if (null != uiText) {


                faceLinkViewModel.stopCamera();

                Toast.makeText(requireContext(), uiText.asString(requireContext()), Toast.LENGTH_LONG).show();

            }

        });


        faceLinkViewModel.getMatchingResponse().observe(getViewLifecycleOwner(), matchingResponse -> {

            binding.progressCircular.setVisibility(View.GONE);


            if (matchingResponse == null) {
                return;
            }

            Log.d("TAG", "start time :" + startTime + " current time : " + (System.currentTimeMillis()));

            long totalTimeTakenInMillis = (System.currentTimeMillis() - startTime);

            double timeInSeconds = totalTimeTakenInMillis / 1000d;


            Toast.makeText(requireContext(), String.format("Total time : %.2f s", timeInSeconds), Toast.LENGTH_LONG).show();


            Bundle bundle = new Bundle();
            bundle.putFloat(Constants.EXTRA_SCORE, matchingResponse.getMatchScore());
            bundle.putString(Constants.EXTRA_FACE_IMAGE_NAME, matchingResponse.getFaceImageFileName());
            bundle.putString(Constants.EXTRA_DEMOGRAPHICS, matchingResponse.getDemographics());


            NavHostFragment.findNavController(FaceLinkFragment.this)
                    .navigate(R.id.action_facelink_fragment_to_facelink_result_fragment, bundle);


        });


        faceLinkViewModel.getFlashState().observe(getViewLifecycleOwner(), state -> {

            if (state == 0) {
                binding.flash.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_flash_off_black_24dp, null));


            } else if (state == 1) {
                binding.flash.setBackground(ResourcesCompat.getDrawable(getResources(), R.drawable.ic_flash_on_black_24dp, null));
            }

        });
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();

        faceLinkViewModel.stopCamera();
    }


}
