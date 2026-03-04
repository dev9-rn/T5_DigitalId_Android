package ai.tech5.digitalid.network;

import java.util.List;

import ai.tech5.digitalid.models.BarCodeResponse;
import okhttp3.MultipartBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Url;

public interface IdencodeService {



    @Multipart
    @POST()
    Call<BarCodeResponse> createBarCode(@Url String url, @Part List<MultipartBody.Part> parts);


    @GET
    Call<ResponseBody> getPublicKeys(@Url String url);





}