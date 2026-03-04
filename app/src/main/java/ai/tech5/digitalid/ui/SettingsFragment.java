package ai.tech5.digitalid.ui;

import static java.lang.Integer.parseInt;

import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.gson.Gson;

import java.io.File;
import java.util.ArrayList;

import com.tech5.safetynet.R;
import com.tech5.safetynet.databinding.FragmentSettingsBinding;

import ai.tech5.digitalid.dialog.OpenFileDialog;
import ai.tech5.digitalid.models.BarCodeGenParams;
import ai.tech5.digitalid.models.Configuration;
import ai.tech5.digitalid.models.ErrorCorrection;
import ai.tech5.digitalid.models.ExpiryDate;
import ai.tech5.digitalid.models.QuantityAndSize;
import ai.tech5.digitalid.utils.FileUtils;
import ai.tech5.digitalid.utils.AppUtils;


public class SettingsFragment extends Fragment implements AdapterView.OnItemSelectedListener, OpenFileDialog.OnFileSelectedListener {


    private static final String JSON_EXT = ".json";
    private FragmentSettingsBinding binding;

    private String[] fingerPrintSizesArray = null;
    private String[] gridBlocksArray = null;
    private String[] gridSizesArray = null;
    private String[] thicknessArray = null;
    private Configuration configuration = null;

    private OpenFileDialog openFileDialog;
    private int cryptographIdTotalSize;
    private int totalCompressedFaceSize;
    private int totalFaceTemplateSize;
    private int totalFingerTmplSize;
    private int totalDemogSize;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        binding = FragmentSettingsBinding.inflate(inflater, container, false);


        fingerPrintSizesArray = getNumbersBetween(184, 500);
        gridBlocksArray = getEvenNumbersBetween(0, 254);
        gridSizesArray = getNumbersBetween(3, 32);
        thicknessArray = getNumbersBetween(1, 8);


        setupMenu();

        initData();

        binding.btnSubmit.setOnClickListener(this::onClickChangeUrl);


        return binding.getRoot();

    }


    private MenuProvider menuProvider = new MenuProvider() {
        @Override
        public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
            menuInflater.inflate(R.menu.load_config_menu, menu);


        }

        @Override
        public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
            if (R.id.action_load_config == menuItem.getItemId()) {
                if (openFileDialog != null && openFileDialog.isShowing()) {
                    openFileDialog.dismiss();
                }

                openFileDialog = new OpenFileDialog(requireContext(),
                        Environment.getExternalStoragePublicDirectory("").getAbsolutePath(), new String[]{JSON_EXT}, SettingsFragment.this);  //NOSONAR
                openFileDialog.setTitle("Choose config file");
                openFileDialog.show();
            }

            return true;
        }
    };


    private void setupMenu() {


        requireActivity().addMenuProvider(menuProvider);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();

        requireActivity().removeMenuProvider(menuProvider);


        if (openFileDialog != null && openFileDialog.isShowing()) {
            openFileDialog.dismiss();
        }
    }

    private void initData() {


        binding.includedCryptCal.cryptographIdQuantitySpinner.setEnabled(false);
        binding.includedCryptCal.cryptographIdQuantitySpinner.setSelection(1);

        try {
            cryptographIdTotalSize = Integer.parseInt(binding.includedCryptCal.cryptographIdSizeSpinner.getSelectedItem().toString()) + 4;

        } catch (Exception e) {
            Log.e("TAG", "exception in getting crypto size : " + e.getLocalizedMessage());

        }

        binding.includedCryptCal.cryptographIdSizeSpinner.setEnabled(false);
        binding.includedCryptCal.spNumCompressedFaceImgs.setSelection(1);
        binding.includedCryptCal.imgDecrDemgSize.setOnClickListener((View view) -> {
            calculateDemogsSize(true, false);
            calculateTotalCryptoSize();

        });

        binding.includedCryptCal.imgIncrDemgSize.setOnClickListener((View view) -> {

            calculateDemogsSize(true, true);
            calculateTotalCryptoSize();
        });

        ArrayAdapter<String> spinnerArrayAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, fingerPrintSizesArray);
        spinnerArrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.includedCryptCal.spFingerTmplSize.setAdapter(spinnerArrayAdapter);

        binding.includedCryptCal.spNumCompressedFaceImgs.setOnItemSelectedListener(this);
        binding.includedCryptCal.spCompressedFaceSize.setOnItemSelectedListener(this);

        binding.includedCryptCal.spNumFaceTemplates.setOnItemSelectedListener(this);
        binding.includedCryptCal.spFaceTmplSize.setOnItemSelectedListener(this);

        binding.includedCryptCal.spNumFingerTemplates.setOnItemSelectedListener(this);
        binding.includedCryptCal.spFingerTmplSize.setOnItemSelectedListener(this);

        binding.includedCryptCal.spNumDemogs.setOnItemSelectedListener(this);

        binding.includedCryptCal.spGridBlocksY.setOnItemSelectedListener(this);
        binding.includedCryptCal.spGridBlocksX.setOnItemSelectedListener(this);
        binding.includedCryptCal.spErrorCorrection.setOnItemSelectedListener(this);

        binding.includedCryptCal.chkBoxIsExpiryDateEnabled.setOnCheckedChangeListener((CompoundButton compoundButton, boolean b) -> calculateCryptographCapacity());


        ArrayAdapter<String> gridBlocksXAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, gridBlocksArray);
        gridBlocksXAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.includedCryptCal.spGridBlocksX.setAdapter(gridBlocksXAdapter);
        binding.includedCryptCal.spGridBlocksX.setSelection(getSpinnerSelectionIndexByString(getEvenNumbersBetween(2, 254), String.valueOf(12)));


        ArrayAdapter<String> gridBlocksYAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, gridBlocksArray);
        gridBlocksYAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.includedCryptCal.spGridBlocksY.setAdapter(gridBlocksYAdapter);
        binding.includedCryptCal.spGridBlocksY.setSelection(getSpinnerSelectionIndexByString(getEvenNumbersBetween(2, 254), String.valueOf(12)));


        ArrayAdapter<String> gridSizesAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, gridSizesArray);
        gridSizesAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.includedCryptCal.spGridSizes.setAdapter(gridSizesAdapter);
        binding.includedCryptCal.spGridSizes.setSelection(getSpinnerSelectionIndexByString(getNumbersBetween(3, 32), String.valueOf(8)));


        ArrayAdapter<String> thicknessAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_item, thicknessArray);
        thicknessAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.includedCryptCal.spThicknesses.setAdapter(thicknessAdapter);
        binding.includedCryptCal.spThicknesses.setSelection(getSpinnerSelectionIndexByString(getNumbersBetween(1, 8), String.valueOf(2)));


        binding.includedCryptCal.spErrorCorrection.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.error_correction_percents), String.valueOf(17)));

        Configuration config = FileUtils.loadConfiguration(requireContext());


        Log.d("TAG", "configuration is " + new Gson().toJson(configuration));

        if (config != null && config.getBarcodeGenerationParameters() != null) {


            configuration = config;

            initValuesFromConfig(configuration.getBarcodeGenerationParameters());
        }


    }

    public void initValuesFromConfig(BarCodeGenParams barcodeParams) {


        try {
            if (barcodeParams.getCompressedFaceImage() != null) {
                binding.includedCryptCal.spNumCompressedFaceImgs.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.qty_array), String.valueOf(barcodeParams.getCompressedFaceImage().getQty())));
                binding.includedCryptCal.spCompressedFaceSize.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.compression_list), String.valueOf(barcodeParams.getCompressedFaceImage().getSize())));
            }

            if (barcodeParams.getFaceBiometricTemplate() != null) {
                binding.includedCryptCal.spNumFaceTemplates.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.qty_array), String.valueOf(barcodeParams.getFaceBiometricTemplate().getQty())));
                binding.includedCryptCal.spFaceTmplSize.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.face_biometric_template_quality_array), String.valueOf(barcodeParams.getFaceBiometricTemplate().getSize())));
            }

            if (barcodeParams.getFingerprintBiometricTemplates() != null) {
                binding.includedCryptCal.spNumFingerTemplates.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.finger_print_qty_array), String.valueOf(barcodeParams.getFingerprintBiometricTemplates().getQty())));
                binding.includedCryptCal.spFingerTmplSize.setSelection(getSpinnerSelectionIndexByString(fingerPrintSizesArray, String.valueOf(barcodeParams.getFingerprintBiometricTemplates().getSize())));
            }


            binding.includedCryptCal.spGridBlocksX.setSelection(getSpinnerSelectionIndexByString(gridBlocksArray, String.valueOf(barcodeParams.getBlockCols())));
            binding.includedCryptCal.spGridBlocksY.setSelection(getSpinnerSelectionIndexByString(gridBlocksArray, String.valueOf(barcodeParams.getBlockRows())));

            binding.includedCryptCal.spGridSizes.setSelection(getSpinnerSelectionIndexByString(gridSizesArray, String.valueOf(barcodeParams.getGridSize())));
            binding.includedCryptCal.spThicknesses.setSelection(getSpinnerSelectionIndexByString(thicknessArray, String.valueOf(barcodeParams.getThickness())));


            binding.includedCryptCal.spCryptoStyles.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.crypto_styles_array), String.valueOf(barcodeParams.getStyle())));

            if (barcodeParams.getErrorCorrection() != null) {
                binding.includedCryptCal.spErrorCorrection.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.error_correction_percents), String.valueOf(barcodeParams.getErrorCorrection().getPercents())));
            }

            if (barcodeParams.getExpirationDate() != null) {
                binding.includedCryptCal.chkBoxIsExpiryDateEnabled.setChecked(barcodeParams.getExpirationDate().isEnabled());
            }


            if (barcodeParams.getDemographicData() != null) {

                binding.includedCryptCal.spNumDemogs.setSelection(getSpinnerSelectionIndexByString(getResources().getStringArray(R.array.qty_array), String.valueOf(barcodeParams.getDemographicData().getQty())));
                binding.includedCryptCal.txtDemogSize.setText(String.valueOf(barcodeParams.getDemographicData().getSize()));

                int numDemogs = Integer.parseInt(binding.includedCryptCal.spNumDemogs.getSelectedItem().toString());
                totalDemogSize = numDemogs * (barcodeParams.getDemographicData().getSize() + 4);
            }
        } catch (Exception e) {
            Log.e("TAG", "error in initializing values from config");
        }
    }


    @Override
    public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

        Spinner spinner = (Spinner) adapterView;

        int spinnerId = spinner.getId();


        if (spinnerId == R.id.sp_num_compressed_face_imgs || spinnerId == R.id.sp_compressed_face_size) {
            calculateCompressedFaceImageSize();
            calculateTotalCryptoSize();
        } else if (spinnerId == R.id.sp_num_face_templates || spinnerId == R.id.sp_face_tmpl_size) {
            calculateFaceTemplateSize();
            calculateTotalCryptoSize();
        } else if (spinnerId == R.id.sp_num_finger_templates || spinnerId == R.id.sp_finger_tmpl_size) {
            calculateFingerTemplateSize();
            calculateTotalCryptoSize();
        } else if (spinnerId == R.id.sp_num_demogs) {
            calculateDemogsSize(false, false);
            calculateTotalCryptoSize();
        } else if (spinnerId == R.id.sp_grid_blocks_x || spinnerId == R.id.sp_error_correction || spinnerId == R.id.sp_grid_blocks_y) {
            calculateCryptographCapacity();
        } else {
            Log.d("TAG", "default");
        }


    }

    private void calculateCompressedFaceImageSize() {
        int compressedFaceQuantity = Integer.parseInt(binding.includedCryptCal.spNumCompressedFaceImgs.getSelectedItem().toString());
        int compressedFaceSize = Integer.parseInt(binding.includedCryptCal.spCompressedFaceSize.getSelectedItem().toString());
        totalCompressedFaceSize = compressedFaceQuantity * (compressedFaceSize + 4);
    }

    private void calculateFaceTemplateSize() {
        int numFaceTemplates = Integer.parseInt(binding.includedCryptCal.spNumFaceTemplates.getSelectedItem().toString());
        int faceTemplateSize = Integer.parseInt(binding.includedCryptCal.spFaceTmplSize.getSelectedItem().toString());
        totalFaceTemplateSize = numFaceTemplates * (faceTemplateSize + 4);
    }

    private void calculateFingerTemplateSize() {
        int numFingerTemplates = Integer.parseInt(binding.includedCryptCal.spNumFingerTemplates.getSelectedItem().toString());
        int fingerTemplateSize = Integer.parseInt(binding.includedCryptCal.spFingerTmplSize.getSelectedItem().toString());
        totalFingerTmplSize = numFingerTemplates * (fingerTemplateSize + 4);
    }

    private void calculateDemogsSize(boolean changeDemogsSize, boolean increment) {
        try {

            int demographicsSize = parseInt(binding.includedCryptCal.txtDemogSize.getText().toString());
            if (changeDemogsSize && increment) {
                demographicsSize++;
            } else if (changeDemogsSize) {
                demographicsSize--;
            }
            if (demographicsSize < 0) {
                demographicsSize = 0;
            }

            int numDemogs = Integer.parseInt(binding.includedCryptCal.spNumDemogs.getSelectedItem().toString());
            binding.includedCryptCal.txtDemogSize.setText(String.valueOf(demographicsSize));
            totalDemogSize = numDemogs * (demographicsSize + 4);


        } catch (Exception e) {

            Log.e("TAG", "error in calculateDemogsSize", e);

        }
    }

    private int getSpinnerSelectionIndexByString(String[] items, String item) {


        int index = 0;
        int selectedIndex = 0;
        for (String str : items) {
            if (str.equalsIgnoreCase(item)) {
                selectedIndex = (index);
                break;
            }
            index++;
        }

        return selectedIndex;

    }

    @Override
    public void onNothingSelected(AdapterView<?> adapterView) {
        Log.d("TAG", "onNothingSelected");
    }

    private void calculateTotalCryptoSize() {

        try {
            int totalPayload = cryptographIdTotalSize + totalCompressedFaceSize + totalFaceTemplateSize + totalFingerTmplSize + totalDemogSize;
            binding.includedCryptCal.txtTotalPayload.setText(String.valueOf(totalPayload));

        } catch (Exception e) {
            Log.e("TAG", "error in calculateTotalCryptoSize", e);
        }

    }

    private void calculateCryptographCapacity() {

        try {


            int header = -2;
            int rows = Integer.parseInt(binding.includedCryptCal.spGridBlocksY.getSelectedItem().toString());
            int columns = Integer.parseInt(binding.includedCryptCal.spGridBlocksX.getSelectedItem().toString());

            if (rows != 0 && columns != 0) {

                int indexErrorCorrcetionPercents = binding.includedCryptCal.spErrorCorrection.getSelectedItemPosition();
                int errorCorretion = Integer.parseInt(getResources().getStringArray(R.array.error_correction_values)[indexErrorCorrcetionPercents]);

                boolean isExpiryDateEnabled = binding.includedCryptCal.chkBoxIsExpiryDateEnabled.isChecked();

                int expiryTime = isExpiryDateEnabled ? -4 : 0;

                Log.d("TAG", " header " + header + " rows " + rows + " columns " + columns + " errorCorretion " + errorCorretion + " expiryTime " + expiryTime);

                int capacity = (int) (header + expiryTime + (rows * columns * ((48 - errorCorretion) / 4f)));

                binding.includedCryptCal.txtCryptoCapacity.setText(String.valueOf(capacity));

            } else {
                binding.includedCryptCal.txtCryptoCapacity.setText("-");
            }

        } catch (Exception e) {
            Log.e("TAG", "error in calculateCryptographCapacity()", e);
        }
    }


    public String[] getNumbersBetween(int start, int end) {

        ArrayList<String> list = new ArrayList<>();

        for (int index = start; index <= end; index++) {
            list.add(String.valueOf(index));

        }

        return list.toArray(new String[0]);

    }

    public String[] getEvenNumbersBetween(int start, int end) {

        ArrayList<String> list = new ArrayList<>();

        for (int index = start; index <= end; index++) {

            if (index % 2 == 0) {
                list.add(String.valueOf(index));
            }

        }

        return list.toArray(new String[0]);

    }

    public void onClickChangeUrl(View view) {
        Log.d("TAG", "clicked on " + view.getId());


        if (isCryprographCapacityGreaterThanPayload()) {


            setValuesToConfiguration();


            FileUtils.saveConfigFile(requireContext(), new Gson().toJson(configuration).getBytes());

            AppUtils.showMessage(requireContext(), getString(R.string.user_settings_changed));


            NavHostFragment.findNavController(SettingsFragment.this)
                    .navigate(R.id.action_settings_fragment_to_home_fragment);


        } else {
            AppUtils.showMessage(requireContext(), getString(R.string.payload_exceeds_capacity));
        }


    }


    private void setValuesToConfiguration() {

        if (configuration == null) {
            configuration = new Configuration();
        }

        if (configuration.getBarcodeGenerationParameters() == null) {
            configuration.setBarcodeGenerationParameters(new BarCodeGenParams());
        }

        if (configuration.getBarcodeGenerationParameters().getCompressedFaceImage() == null) {
            configuration.getBarcodeGenerationParameters().setCompressedFaceImage(new QuantityAndSize());

        }

        configuration.getBarcodeGenerationParameters().getCompressedFaceImage().setQty(Integer.parseInt(binding.includedCryptCal.spNumCompressedFaceImgs.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().getCompressedFaceImage().setSize(Integer.parseInt(binding.includedCryptCal.spCompressedFaceSize.getSelectedItem().toString()));


        if (configuration.getBarcodeGenerationParameters().getFaceBiometricTemplate() == null) {
            configuration.getBarcodeGenerationParameters().setFaceBiometricTemplate(new QuantityAndSize());
        }

        configuration.getBarcodeGenerationParameters().getFaceBiometricTemplate().setQty(Integer.parseInt(binding.includedCryptCal.spNumFaceTemplates.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().getFaceBiometricTemplate().setSize(Integer.parseInt(binding.includedCryptCal.spFaceTmplSize.getSelectedItem().toString()));


        if (configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates() == null) {
            configuration.getBarcodeGenerationParameters().setFingerprintBiometricTemplates(new QuantityAndSize());
        }

        configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().setQty(Integer.parseInt(binding.includedCryptCal.spNumFingerTemplates.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().getFingerprintBiometricTemplates().setSize(Integer.parseInt(binding.includedCryptCal.spFingerTmplSize.getSelectedItem().toString()));

        if (configuration.getBarcodeGenerationParameters().getDemographicData() == null) {
            configuration.getBarcodeGenerationParameters().setDemographicData(new QuantityAndSize());
        }

        configuration.getBarcodeGenerationParameters().getDemographicData().setQty(Integer.parseInt(binding.includedCryptCal.spNumDemogs.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().getDemographicData().setSize(Integer.parseInt(binding.includedCryptCal.txtDemogSize.getText().toString()));


        configuration.getBarcodeGenerationParameters().setBlockRows(Integer.parseInt(binding.includedCryptCal.spGridBlocksY.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().setBlockCols(Integer.parseInt(binding.includedCryptCal.spGridBlocksX.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().setGridSize(Integer.parseInt(binding.includedCryptCal.spGridSizes.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().setThickness(Integer.parseInt(binding.includedCryptCal.spThicknesses.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().setStyle(binding.includedCryptCal.spCryptoStyles.getSelectedItem().toString());

        if (configuration.getBarcodeGenerationParameters().getErrorCorrection() == null) {
            configuration.getBarcodeGenerationParameters().setErrorCorrection(new ErrorCorrection());

        }
        int errorCorrectionPos = binding.includedCryptCal.spErrorCorrection.getSelectedItemPosition();
        configuration.getBarcodeGenerationParameters().getErrorCorrection().setPercents(Integer.parseInt(binding.includedCryptCal.spErrorCorrection.getSelectedItem().toString()));
        configuration.getBarcodeGenerationParameters().getErrorCorrection().setValue(Integer.parseInt(getResources().getStringArray(R.array.error_correction_values)[errorCorrectionPos]));

        if (configuration.getBarcodeGenerationParameters().getExpirationDate() == null) {
            configuration.getBarcodeGenerationParameters().setExpirationDate(new ExpiryDate());

        }

        configuration.getBarcodeGenerationParameters().getExpirationDate().setEnabled(binding.includedCryptCal.chkBoxIsExpiryDateEnabled.isChecked());

    }


    private boolean isCryprographCapacityGreaterThanPayload() {

        try {


            if (!binding.includedCryptCal.txtCryptoCapacity.getText().toString().equals("-")) {


                int payload = Integer.parseInt(binding.includedCryptCal.txtTotalPayload.getText().toString());

                int capacity = Integer.parseInt(binding.includedCryptCal.txtCryptoCapacity.getText().toString());

                return capacity >= payload;

            } else {
                return true;
            }

        } catch (Exception e) {
            Log.d("TAG", e.getLocalizedMessage());

        }

        return false;
    }


    @Override
    public void onFileSelected(File f) {


        if (f.exists()) {

            byte[] jsonBytes = FileUtils.readFileBytes(f.getAbsolutePath());

            Configuration config = new Gson().fromJson(new String(jsonBytes), Configuration.class);

            if (config != null && config.getBarcodeGenerationParameters() != null) {

                configuration = config;

                initValuesFromConfig(config.getBarcodeGenerationParameters());

            }

        }


    }
}
