package ai.tech5.digitalid.utils;

import static ai.tech5.digitalid.utils.Constants.CRYPTOGRAPH_IMAGES_DIR;
import static ai.tech5.digitalid.utils.Constants.FACELINK_IMAGES_FOLDER_NAME;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import ai.tech5.digitalid.models.Configuration;


public class FileUtils {

    private static final String CONFIGURATION_FILE_NAME = "working_copy.json";


    private FileUtils() {

    }


    public static File createExternalDirectory(Context context, String folder) {

        String var1 = getAppDirectory(context) + File.separator + folder;

        File var2 = new File(var1);
        makeDirs(var2);

        return var2;
    }

    public static String getAppDirectory(Context context) {

        String var0 = context.getExternalFilesDir(null).getAbsolutePath() + File.separator + "T5BBC";  //NOSONAR
        File var1 = new File(var0);
        makeDirs(var1);
        return var1.toString();
    }


    private static void makeDirs(File file) {

        if (!file.exists()) {
            boolean isDirCreated = file.mkdirs();
            Log.d("TAG", "isDirCreated " + isDirCreated);
        }

    }


    public static boolean saveCryptographImage(Context context, byte[] bytes, @NonNull String name) {


        if (bytes == null || bytes.length == 0) {
            return false;
        }


        File userDIR = createExternalDirectory(context, CRYPTOGRAPH_IMAGES_DIR);
        if (!userDIR.exists()) {

            boolean isCreated = userDIR.mkdirs();

            Log.d("TAG", " is created : " + isCreated);
        }

        File file = new File(userDIR, name);
        try (FileOutputStream outPut = new FileOutputStream(file)) {  //NOSONAR

            outPut.write(bytes);

            return true;

        } catch (Exception e) {
            Log.e("TAG", "failed to save cryptograph image ", e);
        }

        return false;

    }


    public static boolean saveImage(Context context, String transaction, byte[] bytes, @NonNull String name) throws IOException {
        boolean saved = false;


        try {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ContentResolver resolver = context.getContentResolver();
                ContentValues contentValues = new ContentValues();

                contentValues.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
                contentValues.put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg");
                contentValues.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM + File.separator + FACELINK_IMAGES_FOLDER_NAME + File.separator + transaction);

                Uri imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues);
                try (OutputStream fos = resolver.openOutputStream(imageUri)) {
                    fos.write(bytes);
                }
            } else {
                String imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM).toString() + File.separator + FACELINK_IMAGES_FOLDER_NAME + File.separator + transaction;

                File file = new File(imagesDir);


                if (!file.exists()) {
                    file.mkdirs();
                }

                File image = new File(imagesDir, name);


                try (OutputStream fos = new FileOutputStream(image)) {
                    fos.write(bytes);
                }


            }


        } catch (Exception e) {
            Log.e("TAG", "failed to save image file ", e);
        }

        return saved;
    }


    public static List<String> getListOfCryptographImages(Context context) {

        List<String> list = new ArrayList<>();


        File cryptosDirectory = createExternalDirectory(context, CRYPTOGRAPH_IMAGES_DIR);

        if (!cryptosDirectory.exists() && !cryptosDirectory.isDirectory()) {
            return list;
        }


        // Get all files from a directory.
        File[] fList = cryptosDirectory.listFiles();


        if (fList != null && fList.length > 0) {
            for (File file : fList) {

                Log.d("TAG", "file name : " + file);

                if (file.isFile() && file.getName().contains(".bmp") || file.getName().contains(".png")) {
                    Log.d("TAG", "file added to list : " + file);
                    list.add(file.getAbsolutePath());
                }

            }

        }


        return list;


    }


    public static void saveConfigFile(Context context, byte[] configFile) {

        if (configFile == null || configFile.length == 0) {
            return;
        }


        File userDIR = createExternalDirectory(context, "Config");
        if (!userDIR.exists()) {

            boolean isCreated = userDIR.mkdirs();

            Log.d("TAG", " created : " + isCreated);
        }

        File file = new File(userDIR, CONFIGURATION_FILE_NAME);
        try (FileOutputStream outPut = new FileOutputStream(file)) {  //NOSONAR

            outPut.write(configFile);

        } catch (Exception e) {
            Log.e("TAG", "failed to save config file ", e);
        }

    }


    public static void saveFile(Context context, byte[] configFile, String fileName) {

        if (configFile == null || configFile.length == 0) {
            return;
        }


        File userDIR = createExternalDirectory(context, "enroll");
        if (!userDIR.exists()) {

            boolean isCreated = userDIR.mkdirs();

            Log.d("TAG", "is directory created : " + isCreated);
        }

        File file = new File(userDIR, fileName);
        try (FileOutputStream outPut = new FileOutputStream(file)) {  //NOSONAR

            outPut.write(configFile);

        } catch (Exception e) {
            Log.e("TAG", "failed to save config file ", e);
        }

    }


    public static boolean isConfigFileExists(Context context) {


        File file = new File(getConfigurationFilePath(context));
        return file.exists();

    }

    public static String getConfigurationFilePath(Context context) {


        File userDIR = createExternalDirectory(context, "Config");
        File file = new File(userDIR, CONFIGURATION_FILE_NAME);

        return file.getAbsolutePath();
    }


    public static Configuration loadConfiguration(Context context) {
        String configJson;


        try {
            if (isConfigFileExists(context)) {


                configJson = new String(readFileBytes(getConfigurationFilePath(context)));


            } else {

                Log.d("TAG", "config file not exists reading from assets ");

                configJson = new String(readFileFromAssets(context, CONFIGURATION_FILE_NAME));


            }

            return new Gson().fromJson(configJson, Configuration.class);


        } catch (Exception e) {
            Log.e("TAG", "error in loading config", e);
        }

        return null;
    }


    public static byte[] readFileFromAssets(Context context, String fileName) {


        byte[] buffer = null;

        try (InputStream stream = context.getAssets().open(fileName);) {

            int size = stream.available();
            buffer = new byte[size];
            int bytesRead = stream.read(buffer);
            Log.d("TAG", "bytes read: " + bytesRead);

            return buffer;
        } catch (IOException e) {

            Log.e("TAG", "unable to read file from assets");
        }

        return buffer;


    }


    public static byte[] readFileBytes(String path) {
        File file = new File(path);
        int size = (int) file.length();
        byte[] bytes = new byte[size];
        try (FileInputStream fis = new FileInputStream(file)) {
            BufferedInputStream buf = new BufferedInputStream(fis);
            buf.read(bytes, 0, bytes.length);
            buf.close();
        } catch (IOException e) {

            return new byte[]{};
        }
        return bytes;
    }


}
