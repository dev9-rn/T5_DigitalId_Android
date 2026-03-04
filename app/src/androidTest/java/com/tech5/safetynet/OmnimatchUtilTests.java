package com.tech5.safetynet;


import static com.tech5.safetynet.TestFilesUtil.FACE_FILES_PATH;
import static com.tech5.safetynet.TestFilesUtil.FINGER_FILES_PATH;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;

import Tech5.OmniMatch.AuthMatcher;
import Tech5.OmniMatch.BioCommon;
import Tech5.OmniMatch.Common;
import Tech5.OmniMatch.FaceCommon;
import Tech5.OmniMatch.FingerCommon;
import Tech5.OmniMatch.JNI.Matchers.AuthMatcherInstance;
import Tech5.OmniMatch.JNI.Matchers.AuthMatcherNative;
import Tech5.OmniMatch.JNI.OmniMatchException;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorNNInstance;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorNNNative;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorPropFingerInstance;
import Tech5.OmniMatch.JNI.TemplateCreators.TemplateCreatorPropFingerNative;
import Tech5.OmniMatch.MatcherCommon;
import Tech5.OmniMatch.TemplateCreatorNn;
import ai.tech5.digitalid.viewmodels.OmniMatchUtil;


@RunWith(AndroidJUnit4.class)
public class OmnimatchUtilTests extends LicenseSetup {


    TemplateCreatorPropFingerNative templateCreatorPropFingerNative;
    TemplateCreatorPropFingerInstance templateCreatorPropFingerInstance;
    TemplateCreatorNNNative templateCreatorNNNative = null;
    TemplateCreatorNNInstance templateCreatorNNFaceLightInstance = null;

    private AuthMatcherInstance authMatcherInstance = null;
    private AuthMatcherNative authMatcherNative = null;

    OmniMatchUtil omniMatchUtil;

    private static final int MAX_TEMPLATE_SIZE = 184;
    private static final int FACE_NN_TEMPLATE_SIZE = 136;

    private static final float THRESHOLD = 4.0f;


    @Before
    public void setUp() throws OmniMatchException {
        templateCreatorPropFingerNative = new TemplateCreatorPropFingerNative();
        Common.BaseConfiguration configuration = Common.BaseConfiguration.newBuilder().
                setDebugMode(false).setThreadsNumber(0).build();
        templateCreatorPropFingerInstance = templateCreatorPropFingerNative.CreateInstance(configuration);
        assertNotEquals("Instance value should not be -1", -1, templateCreatorPropFingerInstance.getValue());


        templateCreatorNNNative = new TemplateCreatorNNNative();

        TemplateCreatorNn.TemplateCreatorNnConfiguration templateCreatorNnFaceLightConfiguration = TemplateCreatorNn.TemplateCreatorNnConfiguration.newBuilder()
                .setAlgorithm(BioCommon.Algorithm.newBuilder()
                        .setFace(FaceCommon.FaceAlgorithm.DetFace_100Light))
                .setBase(Common.BaseConfiguration.newBuilder().setDebugMode(false).setThreadsNumber(1).build())
                .setBatch(Common.BatchConfiguration.newBuilder().setBatchSize(1).build())
                .setBioType(BioCommon.BioType.Face).build();

        templateCreatorNNFaceLightInstance = templateCreatorNNNative.CreateInstance(templateCreatorNnFaceLightConfiguration);


        assertNotEquals("Instance value should not be -1", -1, templateCreatorNNFaceLightInstance.getValue());


        authMatcherNative = new AuthMatcherNative();
        AuthMatcher.AuthMatcherConfiguration authMatcherConfiguration = AuthMatcher.AuthMatcherConfiguration.newBuilder()
                .setAlgorithms(BioCommon.Algorithms.newBuilder()
                        .setFace(FaceCommon.FaceAlgorithm.DetFace_100Light)
                        .setFinger(FingerCommon.FingerAlgorithm.ChiFinger_100Light).build())
                .setDebugMode(true).build();
        authMatcherInstance = authMatcherNative.CreateInstance(authMatcherConfiguration);


        omniMatchUtil = new OmniMatchUtil();
    }

    @After
    public void tearDown() throws OmniMatchException {
        templateCreatorPropFingerNative.DeleteInstance(templateCreatorPropFingerInstance);


        if (templateCreatorNNNative != null) {
            templateCreatorNNNative.DeleteInstance(templateCreatorNNFaceLightInstance);
        }


        if (authMatcherNative != null) {
            authMatcherNative.DeleteInstance(authMatcherInstance);
        }

    }


    @Test
    public void nistT5TemplateCreationTest() throws IOException, OmniMatchException {

        byte[] fingerImage = Files.readAllBytes(new File(FINGER_FILES_PATH + "1000000000000001_RM.wsq").toPath());

        byte[] template = omniMatchUtil.createNISTT5FingerTemplate(templateCreatorPropFingerNative, templateCreatorPropFingerInstance, fingerImage, Common.ImageFormat.WSQ, MAX_TEMPLATE_SIZE);


        assertNotNull("template bytes should not be empty", template);

        assertNotEquals("template size should be greater than 0", 0, template.length);

        assertTrue("NIST T5 template size should be <= " + MAX_TEMPLATE_SIZE + " but " + template.length, template.length <= MAX_TEMPLATE_SIZE);


    }


    @Test
    public void batchNistT5TemplatesCreationTest() throws IOException, OmniMatchException {


        Map<Integer, String> fingerFilesMap = new HashMap<>();
        fingerFilesMap.put(1, "1000000000000001_RT.wsq");
        fingerFilesMap.put(2, "1000000000000001_RI.wsq");
        fingerFilesMap.put(3, "1000000000000001_RM.wsq");
        fingerFilesMap.put(4, "1000000000000001_RR.wsq");
        fingerFilesMap.put(5, "1000000000000001_RL.wsq");

        fingerFilesMap.put(6, "1000000000000001_LT.wsq");
        fingerFilesMap.put(7, "1000000000000001_LI.wsq");
        fingerFilesMap.put(8, "1000000000000001_LM.wsq");
        fingerFilesMap.put(9, "1000000000000001_LR.wsq");
        fingerFilesMap.put(10, "1000000000000001_LL.wsq");


        Map<Integer, byte[]> fingerprintsMap = new HashMap<>();

        for (Map.Entry<Integer, String> entry : fingerFilesMap.entrySet()) {

            fingerprintsMap.put(entry.getKey(), Files.readAllBytes(new File(FINGER_FILES_PATH + entry.getValue()).toPath()));

        }


        Map<Integer, byte[]> templatesMap = omniMatchUtil.createMinexNistT5Templates(templateCreatorPropFingerNative, templateCreatorPropFingerInstance,
                fingerprintsMap, Common.ImageFormat.WSQ, MAX_TEMPLATE_SIZE);

        for (Map.Entry<Integer, byte[]> entry : templatesMap.entrySet()) {

            assertNotNull("template bytes should not be empty", entry.getValue());

            assertNotEquals("template size should be greater than 0", 0, entry.getValue().length);

            assertTrue("NIST T5 template size should be <= " + MAX_TEMPLATE_SIZE + " but " + entry.getValue().length, entry.getValue().length <= MAX_TEMPLATE_SIZE);
        }


    }


    @Test
    public void createFaceTemplateTest() throws IOException, OmniMatchException {

        byte[] faceImage = Files.readAllBytes(new File(FACE_FILES_PATH + "1000000000000001_FACE.jpg").toPath());

        byte[] template = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNFaceLightInstance, faceImage, Common.ImageFormat.JPEG);


        assertNotNull("face template bytes should not be empty", template);

        assertNotEquals("face template size should be greater than 0", 0, template.length);

        assertTrue("face NN lite template size should be  " + FACE_NN_TEMPLATE_SIZE + " but " + template.length, template.length == FACE_NN_TEMPLATE_SIZE);


    }


    @Test
    public void matchFaceTemplatesSuccessTest() throws IOException, OmniMatchException {

        byte[] galleryFace = Files.readAllBytes(new File(FACE_FILES_PATH + "1000000000000001_FACE.jpg").toPath());

        byte[] probeFace = Files.readAllBytes(new File(FACE_FILES_PATH + "2000000000000001_FACE.jpg").toPath());

        byte[] galleryTemplate = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNFaceLightInstance, galleryFace, Common.ImageFormat.JPEG);
        byte[] probeTemplate = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNFaceLightInstance, probeFace, Common.ImageFormat.JPEG);


        assertNotNull("face template bytes should not be empty", galleryTemplate);
        assertNotNull("face template bytes should not be empty", probeTemplate);


        MatcherCommon.RecordResult matchResult = omniMatchUtil.matchFaceTemplates(authMatcherNative, authMatcherInstance, galleryTemplate, probeTemplate);

        System.out.println("Face Verify Score - " + matchResult.getCandidate().getScores().getFace().getLogFAR());

        assertTrue("Face Light Verify LogFAR Score should be >= 4", matchResult.getCandidate().getScores().getFace().getLogFAR() >= 4);


    }


    @Test
    public void matchFaceTemplatesFailureTest() throws IOException, OmniMatchException {

        byte[] galleryFace = Files.readAllBytes(new File(FACE_FILES_PATH + "1000000000000001_FACE.jpg").toPath());

        byte[] probeFace = Files.readAllBytes(new File(FACE_FILES_PATH + "2000000000000002_FACE.jpg").toPath());

        byte[] galleryTemplate = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNFaceLightInstance, galleryFace, Common.ImageFormat.JPEG);
        byte[] probeTemplate = omniMatchUtil.createFaceTemplate(templateCreatorNNNative, templateCreatorNNFaceLightInstance, probeFace, Common.ImageFormat.JPEG);


        assertNotNull("face template bytes should not be empty", galleryTemplate);
        assertNotNull("face template bytes should not be empty", probeTemplate);


        MatcherCommon.RecordResult matchResult = omniMatchUtil.matchFaceTemplates(authMatcherNative, authMatcherInstance, galleryTemplate, probeTemplate);

        System.out.println("Face Verify Score - " + matchResult.getCandidate().getScores().getFace().getLogFAR());

        assertTrue("Face Light Verify LogFAR Score should be < 4", matchResult.getCandidate().getScores().getFace().getLogFAR() < 4);


    }



    @Test
    public void nistT5TemplatesMatchSuccessTest() throws IOException, OmniMatchException {

        byte[] galleryFinger = Files.readAllBytes(new File(FINGER_FILES_PATH + "1000000000000001_RM.wsq").toPath());
        byte[] probeFinger = Files.readAllBytes(new File(FINGER_FILES_PATH + "2000000000000001_RM.wsq").toPath());

        byte[] galleryTemplate = omniMatchUtil.createNISTT5FingerTemplate(templateCreatorPropFingerNative, templateCreatorPropFingerInstance, galleryFinger, Common.ImageFormat.WSQ, MAX_TEMPLATE_SIZE);
        byte[] probeTemplate = omniMatchUtil.createNISTT5FingerTemplate(templateCreatorPropFingerNative, templateCreatorPropFingerInstance, probeFinger, Common.ImageFormat.WSQ, MAX_TEMPLATE_SIZE);


        assertNotNull("gallery template  should not be null", galleryTemplate);
        assertNotNull("probe template  should not be null", probeTemplate);

        float logFAR = omniMatchUtil.matchFingerMinexNistT5Templates(authMatcherNative, authMatcherInstance, galleryTemplate, probeTemplate);


        System.out.println("Face Verify Score - " + logFAR);

        assertTrue("Face Light Verify LogFAR Score should be >= "+THRESHOLD, logFAR >= THRESHOLD);


    }



    @Test
    public void nistT5TemplatesMatchFailureTest() throws IOException, OmniMatchException {

        byte[] galleryFinger = Files.readAllBytes(new File(FINGER_FILES_PATH + "1000000000000001_RM.wsq").toPath());
        byte[] probeFinger = Files.readAllBytes(new File(FINGER_FILES_PATH + "2000000000000002_RM.wsq").toPath());

        byte[] galleryTemplate = omniMatchUtil.createNISTT5FingerTemplate(templateCreatorPropFingerNative, templateCreatorPropFingerInstance, galleryFinger, Common.ImageFormat.WSQ, MAX_TEMPLATE_SIZE);
        byte[] probeTemplate = omniMatchUtil.createNISTT5FingerTemplate(templateCreatorPropFingerNative, templateCreatorPropFingerInstance, probeFinger, Common.ImageFormat.WSQ, MAX_TEMPLATE_SIZE);


        assertNotNull("gallery template  should not be null", galleryTemplate);
        assertNotNull("probe template  should not be null", probeTemplate);

        float logFAR = omniMatchUtil.matchFingerMinexNistT5Templates(authMatcherNative, authMatcherInstance, galleryTemplate, probeTemplate);


        System.out.println("Face Verify Score - " + logFAR);

        assertTrue("Face Light Verify LogFAR Score should be < "+THRESHOLD, logFAR < THRESHOLD);


    }


}
