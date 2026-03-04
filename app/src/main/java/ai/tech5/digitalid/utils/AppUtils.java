package ai.tech5.digitalid.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.text.TextUtils;
import android.util.Base64;
import android.util.Log;
import android.widget.Toast;

import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import ai.tech5.digitalid.preferences.AppSharedPreference;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;


public class AppUtils {


    private AppUtils() {
    }


    public static byte[] decodeFromBase64(String inputBase64) {
        return Base64.decode(inputBase64, Base64.DEFAULT);
    }

    public static String getBase64(byte[] inputByteArray) {
        return Base64.encodeToString(inputByteArray, Base64.DEFAULT);
    }


    public static void showMessage(Context context, String message) {
        ((Activity) context).runOnUiThread(() -> Toast.makeText(context, message, Toast.LENGTH_LONG).show());
    }

    public static String getDateTime() {
        DateFormat dateFormat = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss", Locale.US);
        Date date = new Date();
        return dateFormat.format(date);
    }

    public static boolean isValidEmail(String email) {
        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }


    @SuppressWarnings("squid:S4042")
    public static boolean deleteFileOrDirectory(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory()) {
            for (File child : Objects.requireNonNull(fileOrDirectory.listFiles())) {
                deleteFileOrDirectory(child);
            }
        }


        return fileOrDirectory.delete();
    }

    public static byte[] readByteArrayFromFile(String urlString) {
        // Working fine

        byte[] fileData = null;
        File file = new File(urlString);
        try (DataInputStream dis = new DataInputStream((new FileInputStream(file)));) {

            fileData = new byte[(int) file.length()];
            dis.readFully(fileData);

        } catch (Exception e) {
            Log.d("TAG", "key file not present");

        }
        return fileData;
    }

    public static MultipartBody.Part byteArrayToMultipartFile(String key, byte[] content, String filename, String contentType) {


        RequestBody prtFile = RequestBody.create(MediaType.parse(contentType), content);

        // MultipartBody.Part is used to send also the actual file name
        return MultipartBody.Part.createFormData(key, filename, prtFile);


    }


    @SuppressLint("DefaultLocale")
    public static String formatTo2Digits(int num) {
        return String.format("%02d", num);
    }

    public static String formatNameForBarcode(String name) {
        if (name.length() <= 6) {
            return name;
        } else {
            return name.substring(0, 6);
        }
    }

    public static byte[] getByteArray(String inputBase64) {
        return Base64.decode(inputBase64, Base64.DEFAULT);
    }


    public static String getFingerPositionString(int pos) {
        switch(pos) {
            case 1:
                return "r1";
            case 2:
                return "r2";
            case 3:
                return "r3";
            case 4:
                return "r4";
            case 5:
                return "r5";
            case 6:
                return "l1";
            case 7:
                return "l2";
            case 8:
                return "l3";
            case 9:
                return "l4";
            case 10:
                return "l5";
            default:
                return "";
        }
    }


    public static int getCompressionLevel(int faceCompressionSize) {

        int compressionLevel = 5;

        if (faceCompressionSize == 800) {
            compressionLevel = 1;
        } else if (faceCompressionSize == 900) {
            compressionLevel = 2;
        } else if (faceCompressionSize == 1000) {
            compressionLevel = 3;
        } else if (faceCompressionSize == 1100) {
            compressionLevel = 4;
        } else if (faceCompressionSize == 1200) {
            compressionLevel = 5;
        }


        return compressionLevel;
    }

    public static Map<String, String> getApiHeader(Context context){

        AppSharedPreference appSharedPreference = new AppSharedPreference(context);

        String accessToken = appSharedPreference.getAccessToken();
        String apiKey = appSharedPreference.getApiKey();

        Map<String, String> headers = new HashMap<>();
        headers.put("Accept", "application/json");
        headers.put("Content-Type", "application/json");
        headers.put("accesstoken", accessToken);
        headers.put("apikey", apiKey);

        return headers;
    }

    public static Map<String, String> getLoginApiHeader(Context context){

        AppSharedPreference appSharedPreference = new AppSharedPreference(context);

        String accessToken = appSharedPreference.getAccessToken();
        String apiKey = appSharedPreference.getApiKey();

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("apikey", apiKey);

        return headers;
    }
}
