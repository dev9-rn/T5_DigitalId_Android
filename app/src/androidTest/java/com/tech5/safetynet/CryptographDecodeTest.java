package com.tech5.safetynet;

import static com.tech5.safetynet.TestFilesUtil.CRYPTOGRAPHS_PATH;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.util.Log;
import android.view.ContextThemeWrapper;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import Tech5.OmniMatch.Common;
import ai.tech5.digitalid.models.Result;
import ai.tech5.digitalid.tlvdecoder.TLVDecodeException;
import ai.tech5.digitalid.utils.SignatureVerifyException;
import ai.tech5.digitalid.viewmodels.CryptographDecodeUtil;
import ai.tech5.sdk.abis.cryptograph.T5CryptoClient;

@RunWith(AndroidJUnit4.class)
public class CryptographDecodeTest extends LicenseSetup {

    private static final String ENCRYPTION_KEY = "0c5204df931ae3e7e75b9fd99d8098a7adf29fc1dfd931150133ea222fe0b0e616ecd232cb12a6f5391f6ee20062386d7e1e105d9d8cf4911d9f8fe949cbe9cf6301b4bcb208abbf204ee13377aa35091e9edbac97c41500b8c917e6bee4a6fa36659e6369fd6e658fb517e8518575f6c4703922332b9ba79cda52ede2b9e0be";


    private static T5CryptoClient t5CryptoClient;

    private static CryptographDecodeUtil cryptographDecodeUtil;


    @BeforeClass
    public static void beforeAll() {

        Context targetContext = InstrumentationRegistry.getInstrumentation().getTargetContext();

        ContextThemeWrapper appContext = new ContextThemeWrapper(targetContext, 0);
        int retCode = initCrypto(appContext);

        assertTrue("Cryptograph should be initialized but retcode: " + retCode, (retCode == Common.ResultCode.Success_VALUE));


        cryptographDecodeUtil = new CryptographDecodeUtil(t5CryptoClient, false);


    }


    @AfterClass
    public static void close() {
        if (t5CryptoClient != null) {
            t5CryptoClient.cancel();
        }
    }


    public static int initCrypto(Context context) {
        int errcode = 0;
        if (t5CryptoClient == null) {
            t5CryptoClient = new T5CryptoClient(context);


            Log.d("TAG", "Cryptograph SDK version :" + t5CryptoClient.getVersion());

            //base64 decoded encryption key to be passed here
            errcode = t5CryptoClient.create(ENCRYPTION_KEY.getBytes());
            if (errcode != 0) {

                t5CryptoClient = null;
            }
        }
        return errcode;
    }


    @Test
    public void cryptographDecodeTest() throws IOException, SignatureVerifyException, TLVDecodeException {

        byte[] cryptographImage = Files.readAllBytes(new File(CRYPTOGRAPHS_PATH + "2000000000000001_face_only.png").toPath());

        Result result = cryptographDecodeUtil.decodeBarcodeImage(cryptographImage, null);


        assertNotNull("decode result should not be null", result);


        assertNotNull("face template should be present", result.getFaceTemplate());

        assertNotNull("compressed face image  should be present", result.getCompressedImage());




    }

}
