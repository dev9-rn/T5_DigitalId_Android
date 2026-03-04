package ai.tech5.digitalid.ui;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentVerifierScanHistoryBinding;

import java.util.List;
import java.util.Map;

import ai.tech5.digitalid.models.scanHistory.VerifierScanHistoryData;
import ai.tech5.digitalid.models.scanHistory.VerifierScanHistoryRequest;
import ai.tech5.digitalid.models.scanHistory.VerifierScanHistoryResponse;
import ai.tech5.digitalid.network.ApiSeQRClient;
import ai.tech5.digitalid.preferences.AppSharedPreference;
import ai.tech5.digitalid.utils.AppUtils;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link VerifierScanHistoryFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class VerifierScanHistoryFragment extends Fragment {

    FragmentVerifierScanHistoryBinding binding;

    AppSharedPreference appSharedPreference;

    AlertDialog alertDialog;

    List<VerifierScanHistoryData> scanHistoryList;

    public VerifierScanHistoryFragment() {
        // Required empty public constructor
    }

    public static VerifierScanHistoryFragment newInstance(String param1, String param2) {
        VerifierScanHistoryFragment fragment = new VerifierScanHistoryFragment();
//        Bundle args = new Bundle();
//        args.putString(ARG_PARAM1, param1);
//        args.putString(ARG_PARAM2, param2);
//        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
//        if (getArguments() != null) {
//            mParam1 = getArguments().getString(ARG_PARAM1);
//            mParam2 = getArguments().getString(ARG_PARAM2);
//        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentVerifierScanHistoryBinding.inflate(inflater, container, false);

        return binding.getRoot();

        // Inflate the layout for this fragment

//        return inflater.inflate(R.layout.fragment_verifier_scan_history, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        appSharedPreference = new AppSharedPreference(requireContext());

        binding.scanHistory.setOnClickListener(v -> {
            //================= GET Demo Api Call=====================
//            ApiSeQRClient.getInstance().seqrCodeService.getDemoReponse().enqueue(new Callback<List<DemoGetCall>>() {
//                @Override
//                public void onResponse(Call<List<DemoGetCall>> call, Response<List<DemoGetCall>> response) {
//                    Log.d("Tag" , "Api Response success " + response.body().get(1).getTitle());
//                }
//
//                @Override
//                public void onFailure(Call<List<DemoGetCall>> call, Throwable t) {
//                  Log.d("Tag" , "Api Response failure " + t.getLocalizedMessage());
//                }
//            });
            // ===============END================================


            //================= POST Verifier Scan history Api Call=====================

            VerifierScanHistoryRequest veriRequest = new VerifierScanHistoryRequest("android" , 1);

            Map<String, String> headers = AppUtils.getApiHeader(requireContext());

//            Log.d("Tag" , "Header ======" + headers);

            ApiSeQRClient.getInstance().seqrCodeService.getVerifierScanHistory(headers, veriRequest).enqueue(new Callback<VerifierScanHistoryResponse>() {
                @Override
                public void onResponse(Call<VerifierScanHistoryResponse> call, Response<VerifierScanHistoryResponse> response) {
                    if (response.isSuccessful()) {
                        // Handle the successful response here
                        VerifierScanHistoryResponse apiResponse = response.body();

                        if (apiResponse != null && apiResponse.getData() != null) {
                            scanHistoryList = apiResponse.getData();

                            binding.resultScrollView.removeAllViews();
                            binding.resultScrollView.addView(createScanHistoryLayout());

                            // Navigation without click
                            NavHostFragment.findNavController(VerifierScanHistoryFragment.this).navigate(R.id.verifierLoginFragment);

                        }else {
                            Log.d("Tag" , "Api Response " + response);
                        }
                    } else {
                        Log.d("Tag" , "Api Response else " + response);
                    }
                }

                @Override
                public void onFailure(Call<VerifierScanHistoryResponse> call, Throwable t) {
                    Log.d("Tag" , "Api Response failure " + t.getLocalizedMessage());
                }
            });

            // ===============END================================

        });
    }

    private LinearLayout createScanHistoryLayout() {

        LinearLayout outerLayout = new LinearLayout(requireContext());
        outerLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT);
        outerLayout.setLayoutParams(layoutParams);
        LayoutInflater inflater;

        for (VerifierScanHistoryData data : scanHistoryList) {

            if(data.getDocument_id() != null || data.getDocument_id() == "") {

                LinearLayout innerLayout = new LinearLayout(requireContext());

                innerLayout.setOrientation(LinearLayout.VERTICAL);
                innerLayout.setLayoutParams(layoutParams);
                inflater = (LayoutInflater) requireContext().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                View resultView = inflater.inflate(R.layout.scan_history_result_template, null);

                TextView doc_id = resultView.findViewById(R.id.doc_id);
                TextView scan_on = resultView.findViewById(R.id.scan_on);

                doc_id.setText("Document ID : " +data.getDocument_id());
                scan_on.setText("Scanned On : " +data.getDate_time());

                innerLayout.addView(resultView);
                outerLayout.addView(innerLayout);
            }
        }

        return outerLayout;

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

    @Override
    public void onDestroyView() {
        super.onDestroyView();

    }

}