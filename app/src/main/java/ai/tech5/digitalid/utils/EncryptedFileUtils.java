package ai.tech5.digitalid.utils;

import android.content.Context;
import android.security.keystore.KeyGenParameterSpec;

import androidx.security.crypto.EncryptedFile;
import androidx.security.crypto.MasterKeys;

import com.google.common.io.ByteStreams;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.GeneralSecurityException;

public class EncryptedFileUtils {

    private Context context;


    public EncryptedFileUtils(Context context) {
        this.context = context;


    }


    public String writeToEncryptedFile(byte[] data, String fileName) throws GeneralSecurityException, IOException {


        KeyGenParameterSpec keyGenParameterSpec = MasterKeys.AES256_GCM_SPEC;
        String mainKeyAlias = MasterKeys.getOrCreate(keyGenParameterSpec);


        File file = new File(context.getFilesDir(), fileName);
        EncryptedFile encryptedFile = new EncryptedFile.Builder(file, context,
                mainKeyAlias, EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB).build();


        try (FileOutputStream encryptedOutputStream = encryptedFile.openFileOutput()) {


            encryptedOutputStream.write(data);
            encryptedOutputStream.flush();

            return file.getAbsolutePath();
        }


    }


    public byte[] readEncryptedFile(String fileName) throws GeneralSecurityException, IOException {


        KeyGenParameterSpec keyGenParameterSpec = MasterKeys.AES256_GCM_SPEC;
        String mainKeyAlias = MasterKeys.getOrCreate(keyGenParameterSpec);


        File file = new File(context.getFilesDir(), fileName);


        EncryptedFile encryptedFile = new EncryptedFile.Builder(file, context, mainKeyAlias, EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB).build();


        try (FileInputStream inputStream = encryptedFile.openFileInput()) {


            return ByteStreams.toByteArray(inputStream);


        }


    }

}
