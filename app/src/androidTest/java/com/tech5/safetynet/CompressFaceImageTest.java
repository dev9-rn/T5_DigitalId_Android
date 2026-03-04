package com.tech5.safetynet;

import static com.tech5.safetynet.TestFilesUtil.FACE_FILES_PATH;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.util.Log;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import Tech5.OmniMatch.Common;
import Tech5.OmniMatch.FaceCommon;
import Tech5.OmniMatch.FaceDigitalId;
import Tech5.OmniMatch.JNI.DigitalId.FaceDigitalIdInstance;
import Tech5.OmniMatch.JNI.DigitalId.FaceDigitalIdNative;
import Tech5.OmniMatch.JNI.OmniMatchException;
import ai.tech5.digitalid.viewmodels.OmniMatchUtil;
import junitparams.JUnitParamsRunner;
import junitparams.Parameters;

@RunWith(JUnitParamsRunner.class)
public class CompressFaceImageTest extends LicenseSetup {


    FaceDigitalIdNative faceDigitalIdNative;
    FaceDigitalIdInstance faceDigitalIdInstance;

    OmniMatchUtil omniMatchUtil;

    @Before
    public void setUp() throws OmniMatchException {


        faceDigitalIdNative = new FaceDigitalIdNative();

        FaceDigitalId.FaceDigitalIdConfiguration faceDigitalIdLightConfiguration = FaceDigitalId.FaceDigitalIdConfiguration.newBuilder()
                .setAlgorithm(FaceCommon.FaceAlgorithm.DetFace_100Light).setBase(Common.BaseConfiguration.newBuilder().setDebugMode(false).setThreadsNumber(1).build())
                .setBatch(Common.BatchConfiguration.newBuilder().setBatchSize(1).build()).setBackgroundRemoval(false).setConfidenceThreshold(0.2f).build();

        faceDigitalIdInstance = faceDigitalIdNative.CreateInstance(faceDigitalIdLightConfiguration);

        assertNotEquals("Instance value should not be -1", -1, faceDigitalIdInstance.getValue());

        omniMatchUtil = new OmniMatchUtil();
    }

    @After
    public void tearDown() throws OmniMatchException {


        if (faceDigitalIdNative != null) {
            faceDigitalIdNative.DeleteInstance(faceDigitalIdInstance);
        }
    }


    @Test
    @Parameters({"1, 800",
            "2, 900", "3,1000", "4,1100", "5,1200"})
    public void compressFaceImageTest(int compressionLevel, int maxSize) throws IOException, OmniMatchException {

        byte[] faceImageBytes = Files.readAllBytes(new File(FACE_FILES_PATH + "1000000000000001_FACE.jpg").toPath());


        byte[] compressedFaceImage = omniMatchUtil.compressFaceImage(faceDigitalIdNative, faceDigitalIdInstance, faceImageBytes, compressionLevel);

        assertNotNull("compressed face image should not be null ", compressedFaceImage);


        Log.d("TAG", "compression level : " + compressionLevel + ", compressed face image size : " + compressedFaceImage.length);

        assertTrue("compressed face image should not be empty ", compressedFaceImage.length > 0);

        assertTrue("compressed face image size should be less than " + maxSize + " but " + compressedFaceImage.length, compressedFaceImage.length <= maxSize);


    }


    @Test
    @Parameters({"1, 800",
            "2, 900", "3,1000", "4,1100", "5,1200"})
    public void decompressPropFaceImageTest(int compressionLevel, int maxSize) throws IOException, OmniMatchException {

        byte[] faceImageBytes = Files.readAllBytes(new File(FACE_FILES_PATH + "1000000000000001_FACE.jpg").toPath());


        byte[] compressedFaceImage = omniMatchUtil.compressFaceImage(faceDigitalIdNative, faceDigitalIdInstance, faceImageBytes, compressionLevel);

        assertNotNull("compressed face image should not be null ", compressedFaceImage);

        assertTrue("compressed face image should not be empty ", compressedFaceImage.length > 0);

        assertTrue("compressed face image size should be less than " + maxSize + " but " + compressedFaceImage.length, compressedFaceImage.length <= maxSize);


        byte[] decompressedFaceImage = omniMatchUtil.decompressProprietaryFaceImage(compressedFaceImage);


        assertNotNull("decompressed face image should not be null ", decompressedFaceImage);

        assertTrue("decompressed face image should not be empty ", decompressedFaceImage.length > 0);


    }

}