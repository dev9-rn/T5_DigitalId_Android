package ai.tech5.digitalid.ui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragemntFacelinkResultBinding;

import ai.tech5.digitalid.utils.Constants;
import ai.tech5.digitalid.utils.EncryptedFileUtils;


public class FaceLinkResultFragment extends Fragment {


    FragemntFacelinkResultBinding binding;

    private ArrayList<String> demographics = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragemntFacelinkResultBinding.inflate(inflater, container, false);
        View view = binding.getRoot();


        DemographicsAdapter adapter = new DemographicsAdapter(demographics);
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.recyclerView.setAdapter(adapter);

        if (getArguments() != null) {

            float score = getArguments().getFloat(Constants.EXTRA_SCORE);


            boolean isMatchSuccess = false;


            if (score > 4) {
                binding.ivStatusImage.setBackgroundResource(R.drawable.green_check_circle);
                binding.tvStatus.setText("Match Success");
                binding.tvResult.setText(String.valueOf(score));

                isMatchSuccess = true;
            } else {


                binding.ivStatusImage.setBackgroundResource(R.drawable.wrong);
                binding.tvStatus.setText("Match Failure");
                binding.tvResult.setText(String.valueOf(score));
            }


            if (isMatchSuccess && getArguments().getString(Constants.EXTRA_DEMOGRAPHICS) != null && getArguments().getString(Constants.EXTRA_DEMOGRAPHICS).trim().length() > 0) {

                String[] demographicsArray = getArguments().getString(Constants.EXTRA_DEMOGRAPHICS).split(",");

                List<String> demographicsList = Arrays.asList(demographicsArray);

                if (!demographicsList.isEmpty()) {

                    demographics.addAll(demographicsList);

                    adapter.notifyDataSetChanged();

                }


            }


            try {


                String faceImageName = getArguments().getString(Constants.EXTRA_FACE_IMAGE_NAME);


                EncryptedFileUtils encryptedFileUtils = new EncryptedFileUtils(requireContext());

                byte[] faceImageBytes = encryptedFileUtils.readEncryptedFile(faceImageName);

                Log.d("TAG", "decrypted face image bytes length : " + faceImageBytes.length);

                Bitmap bitmap = BitmapFactory.decodeByteArray(faceImageBytes, 0, faceImageBytes.length);

                if (bitmap != null) {
                    binding.ivFaceimage.setImageBitmap(bitmap);
                } else {
                    binding.ivFaceimage.setImageBitmap(null);
                }

            } catch (Exception e) {

                binding.ivFaceimage.setImageBitmap(null);
            }


        }


        return view;
    }


}