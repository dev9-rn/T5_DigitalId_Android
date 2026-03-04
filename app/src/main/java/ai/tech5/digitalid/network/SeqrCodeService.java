package ai.tech5.digitalid.network;

import java.util.List;
import java.util.Map;

import ai.tech5.digitalid.models.DemoGetCall;
import ai.tech5.digitalid.models.login.VerifierLoginResponse;
import ai.tech5.digitalid.models.login.VerifierloginRequest;
import ai.tech5.digitalid.models.scanHistory.VerifierScanHistoryData;
import ai.tech5.digitalid.models.scanHistory.VerifierScanHistoryRequest;
import ai.tech5.digitalid.models.scanHistory.VerifierScanHistoryResponse;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.HeaderMap;
import retrofit2.http.Headers;
import retrofit2.http.POST;

public interface SeqrCodeService {


//    @GET("/scan-history")
//    Call<List>

    @GET("/todos")
    Call<List<DemoGetCall>> getDemoReponse();

//    @Headers({
//            "Accept: application/json",
//            "Content-Type: application/json",
//            "accesstoken: 8Jl6YFB7Jm6dij0B0FgITuG4X3cvzcmvhhTGLHyV",
//            "apikey: GSka~2nu@D,knVOfz{+/RL1WMF{bka"
//    })
    @POST("/api/scan-history")
    Call<VerifierScanHistoryResponse> getVerifierScanHistory(@HeaderMap Map<String, String> headers , @Body VerifierScanHistoryRequest body);

    @POST("/api/user-login")
    Call<VerifierLoginResponse> verifierLogin(@HeaderMap Map<String , String> headers , @Body VerifierloginRequest body);
}
