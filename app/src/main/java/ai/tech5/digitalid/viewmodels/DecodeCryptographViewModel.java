package ai.tech5.digitalid.viewmodels;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import ai.tech5.digitalid.models.Result;
import ai.tech5.digitalid.tlvdecoder.TLVDecodeException;
import ai.tech5.digitalid.utils.FileUtils;
import ai.tech5.digitalid.utils.SignatureVerifyException;
import ai.tech5.sdk.abis.cryptograph.T5CryptoClient;

public class DecodeCryptographViewModel extends ViewModel {

    private T5CryptoClient t5CryptoClient;

    private CryptographDecodeUtil cryptographDecodeUtil;


    private MutableLiveData<Result> decodedResult = new MutableLiveData<>();

    private MutableLiveData<String> errorMessage = new MutableLiveData<>();

    private MutableLiveData<Boolean> isProcessing = new MutableLiveData<>();

    public LiveData<Result> getDecodedResult() {

        return decodedResult;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsProcessing() {
        return isProcessing;
    }

    public void init(T5CryptoClient t5CryptoClient) {

        this.t5CryptoClient = t5CryptoClient;

        this.cryptographDecodeUtil = new CryptographDecodeUtil(t5CryptoClient,false);
    }


    public void decodeCryptograph(String path,String jwsJson) {


        new Thread(() -> {

            isProcessing.postValue(true);


            if (t5CryptoClient == null) {

                isProcessing.postValue(false);
                errorMessage.postValue("Cryptograph SDK not initialized");

                return;

            }

            byte[] cryptographImageBytes = FileUtils.readFileBytes(path);


            if (cryptographImageBytes.length == 0) {
                isProcessing.postValue(false);
                errorMessage.postValue("Unable to read cryptograph image");

                return;
            }

            Log.e("TAG", "cryptographDecodeUtil.decodeBarcodeImage : kunal " + cryptographImageBytes);

            try {

                Result result = cryptographDecodeUtil.decodeBarcodeImage(cryptographImageBytes,jwsJson);
                decodedResult.postValue(result);
                Log.e("TAG", "decodedResult.postValue(result); : kunal " + result);
                isProcessing.postValue(false);
            } catch (TLVDecodeException e) {
                isProcessing.postValue(false);
                errorMessage.postValue("Unable to decode Cryptograph: " + e.getLocalizedMessage());

            } catch (SignatureVerifyException e) {
                isProcessing.postValue(false);
                errorMessage.postValue("Unable to verify signature: " + e.getLocalizedMessage());
            }

        }).start();


    }


    //reset all the livedata
    public void reset() {

        decodedResult.setValue(null);
        errorMessage.setValue(null);
        isProcessing.setValue(false);

    }
}
