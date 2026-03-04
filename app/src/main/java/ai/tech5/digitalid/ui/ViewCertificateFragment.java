package ai.tech5.digitalid.ui;

import android.os.AsyncTask;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.github.barteksc.pdfviewer.listener.OnLoadCompleteListener;
import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentViewCertificateBinding;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;


public class ViewCertificateFragment extends Fragment {

    FragmentViewCertificateBinding binding;

    InputStream inputStream = null;

    public String pdfurl;
    public ViewCertificateFragment() {
        // Required empty public constructor
    }

    public static ViewCertificateFragment newInstance(String param1, String param2) {
        ViewCertificateFragment fragment = new ViewCertificateFragment();

        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        pdfurl = getArguments().getString("pdfUrl");

        Log.d("Tag" , "argument ============= " + pdfurl);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentViewCertificateBinding.inflate(inflater, container, false);

        return binding.getRoot();
//        return inflater.inflate(R.layout.fragment_view_certificate, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

//        String pdfurl = "https://pjlce.seqrdoc.com/pjlce/backend/pdf_file/202401231446401.pdf";
        new RetrivePDFfromUrl().execute(pdfurl);
    }

    class RetrivePDFfromUrl extends AsyncTask<String, Void, InputStream> {
        @Override
        protected InputStream doInBackground(String... strings) {
            // we are using inputstream
            // for getting out PDF.
            try {
                URL url = new URL(strings[0]);
                // below is the step where we are
                // creating our connection.
                HttpURLConnection urlConnection = (HttpsURLConnection) url.openConnection();
                if (urlConnection.getResponseCode() == 200) {
                    // response is success.
                    // we are getting input stream from url
                    // and storing it in our variable.
                    inputStream = new BufferedInputStream(urlConnection.getInputStream());

                }

            } catch (IOException e) {
                // this is the method
                // to handle errors.
                e.printStackTrace();
                return null;
            }
            return inputStream;
        }

        @Override
        protected void onPostExecute(InputStream inputStream) {
            // after the execution of our async
            // task we are loading our pdf in our pdf view.
            binding.viewPdf.fromStream(inputStream).onLoad(new OnLoadCompleteListener() {
                @Override
                public void loadComplete(int nbPages) {
                    binding.loadingProgress.setVisibility(View.GONE);
                }
            }).load();
        }
    }


}