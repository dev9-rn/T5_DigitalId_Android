package ai.tech5.digitalid.viewmodels;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import ai.tech5.digitalid.utils.FileUtils;

public class GalleryViewModel extends ViewModel {

    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>();

    private MutableLiveData<List<String>> images = new MutableLiveData<>();

    public LiveData<Boolean> getIsLoading() {

        return isLoading;
    }

    public LiveData<List<String>> getImages() {
        return images;
    }

    public void getListOfFiles(Context context) {


        new Thread(() -> {

            isLoading.postValue(true);


            List<String> imagesList = FileUtils.getListOfCryptographImages(context);


            isLoading.postValue(false);
            images.postValue(imagesList);


        }).start();


    }



}
