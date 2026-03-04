package com.tech5.safetynet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;
import android.view.ContextThemeWrapper;

import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.AfterClass;
import org.junit.BeforeClass;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

import Tech5.OmniMatch.Common;
import Tech5.OmniMatch.JNI.Android.AndroidNative;
import Tech5.OmniMatch.JNI.CoreNative;

public class LicenseSetup {
    static CoreNative coreNative;

    @BeforeClass
    public static void beforeAll() throws Exception {


        Context targetContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        String testDataDir = "omnimatch";


        String fullPath = targetContext.getExternalFilesDir(null) + File.separator + testDataDir + File.separator;

        TestFilesUtil.TESTIMAGESFOLDERPATH = fullPath;

        TestFilesUtil.FACE_FILES_PATH = TestFilesUtil.TESTIMAGESFOLDERPATH + "face" + File.separator;
        TestFilesUtil.FINGER_FILES_PATH = TestFilesUtil.TESTIMAGESFOLDERPATH + "finger" + File.separator;
        TestFilesUtil.IRIS_FILES_PATH = TestFilesUtil.TESTIMAGESFOLDERPATH + "iris" + File.separator;
        TestFilesUtil.CRYPTOGRAPHS_PATH = TestFilesUtil.TESTIMAGESFOLDERPATH + "cryptograph" + File.separator;


        Log.d("TAG","test images folder path : "+TestFilesUtil.TESTIMAGESFOLDERPATH);


        ContextThemeWrapper appContext = new ContextThemeWrapper(targetContext, 0);



        copyFileOrDirFromAssetsToInternal(appContext, "omnimatch");


        Log.d("TAG", "appContext : " + appContext);
        Log.d("TAG", "files directory " + appContext.getFilesDir());


        coreNative = new CoreNative();


        AndroidNative<Context> androidNative = new AndroidNative<>();


        int resultCode = androidNative.SetLicense(appContext, "");
        Log.d("ATG", "set License result code " + resultCode);


        if (resultCode < 0) {


            assertEquals("packages should be matched", "com.tech5.safetynet", targetContext.getPackageName());


            String url = "https://pheonix-lic.tech5.tech/license/" + targetContext.getPackageName() + "/" + Math.abs(resultCode);

            Log.d("TAG", "sending  license request to " + url);

            String token = sendHttpRequest(url);

            assertNotNull("token shpuldnt be null", token);

            resultCode = androidNative.SetLicense(appContext, token);


              resultCode = androidNative.SetLicense(appContext, token);


            Log.d("TAG", "token from server: " + token);


            Log.d("ATG", "set License result code2 " + resultCode);

        }


        //assertEquals(Common.ResultCode.Success.getNumber(), resultCode, "ResultCode should be success");

        Common.LicenseInfo retrievedLicense = coreNative.GetLicense();
        assertNotNull("Retrieved LicenseInfo NotNull", retrievedLicense);


    }


    private static String sendHttpRequest(String urlString) {

        HttpURLConnection urlConnection = null;

        String result = "";
        try {
            URL url = new URL(urlString);
            urlConnection = (HttpURLConnection) url.openConnection();

            int code = urlConnection.getResponseCode();

            if (code == 200) {
                InputStream in = new BufferedInputStream(urlConnection.getInputStream());

                if (in != null) {
                    BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(in));


                    String line = "";

                    while ((line = bufferedReader.readLine()) != null) result += line;
                }
                in.close();
            }

            return result;
        } catch (Exception e) {
            Log.e("TAG", "get token failed : " + e.getMessage());
        } finally {
            urlConnection.disconnect();
        }
        return result;

    }

    @AfterClass
    public static void close() {

    }


    public static void copyFileOrDirFromAssetsToInternal(Context context, String path) {
        AssetManager assetManager = InstrumentationRegistry.getInstrumentation().getContext().getAssets();


        String assets[] = null;
        try {
            assets = assetManager.list(path);
            if (assets.length == 0) {
                copyFile(context, path);
            } else {
                String fullPath = context.getExternalFilesDir(null) + File.separator + path;
                File dir = new File(fullPath);
                if (!dir.exists()) dir.mkdir();
                for (int i = 0; i < assets.length; ++i) {
                    copyFileOrDirFromAssetsToInternal(context, path + File.separator + assets[i]);
                }
            }
        } catch (IOException ex) {
            Log.e("tag", "I/O Exception", ex);
        }
    }

    private static void copyFile(Context context, String filename) {
        AssetManager assetManager = InstrumentationRegistry.getInstrumentation().getContext().getAssets();


        InputStream in = null;
        OutputStream out = null;


        try {
            in = assetManager.open(filename);
            String newFileName = context.getExternalFilesDir(null) + File.separator + filename;

            System.out.println("file : " + newFileName);

            File outFile = new File(newFileName);

            if (!outFile.exists()) {
                out = Files.newOutputStream(Paths.get(newFileName));


                byte[] buffer = new byte[1024];
                int read;
                while ((read = in.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }

                out.flush();
            }

        } catch (Exception e) {
            Log.e("tag", e.getMessage());
        } finally {
            try {
                in.close();
            } catch (Exception e) {

            }
            try {
                out.close();
            } catch (Exception e) {

            }
        }

    }


}
