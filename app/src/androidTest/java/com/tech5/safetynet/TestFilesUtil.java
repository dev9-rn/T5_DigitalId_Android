package com.tech5.safetynet;

import java.io.File;

public class TestFilesUtil {

    //  public static String TESTIMAGESFOLDERPATH = "/storage/emulated/0/Android/data/ai.tech5.omnimatch/files/test-data/";

    public static String TESTIMAGESFOLDERPATH = "/storage/emulated/0/Android/data/ai.tech5.omnimatch/files/omnimatch/";

    public static String FACE_FILES_PATH = TESTIMAGESFOLDERPATH + "face" + File.separator;

    public static String CRYPTOGRAPHS_PATH = TESTIMAGESFOLDERPATH + "cryptograph" + File.separator;

    public static String FINGER_FILES_PATH = TESTIMAGESFOLDERPATH + "finger" + File.separator;

    public static String IRIS_FILES_PATH = TestFilesUtil.TESTIMAGESFOLDERPATH + "iris" + File.separator;


//    public static BioCommon.Template deserializeTemplate(ByteString templateData) {
//
//        return BioCommon.Template.newBuilder().setData(templateData).build();
//    }
//
//
//    public static BioCommon.MatcherTemplate createMatcherTemplate(BioCommon.Template template, int position) {
//
//        BioCommon.MatcherTemplate.Builder matcherFaceTemplateBuilder = BioCommon.MatcherTemplate.newBuilder()
//                .setTemplateData(template).setPosition(position);
//
//        return matcherFaceTemplateBuilder.build();
//    }
//
//
//    public static MatcherCommon.Record createRecord(ByteString faceTemplate,
//                                                    Map<Integer, ByteString> fingerTemplates,
//                                                    Map<Integer, ByteString> irisTemplates) {
//
//        MatcherCommon.Record.Builder matcherCommonRecordBuilder = MatcherCommon.Record.newBuilder();
//
//
//        if (faceTemplate != null) {
//
//
//            BioCommon.Template tmpl = deserializeTemplate(faceTemplate);
//
//            BioCommon.MatcherTemplate faceMatcherTemplate = createMatcherTemplate(tmpl, 0);
//
//            matcherCommonRecordBuilder.setFace(faceMatcherTemplate);
//
//        }
//
//        if (fingerTemplates != null && fingerTemplates.size() > 0) {
//
//            for (Map.Entry<Integer, ByteString> mapElement : fingerTemplates.entrySet()) {
//
//
//                BioCommon.Template tmpl = deserializeTemplate(mapElement.getValue());
//
//                BioCommon.MatcherTemplate matcherTemplate = createMatcherTemplate(tmpl, mapElement.getKey());
//
//                matcherCommonRecordBuilder.addFingers(matcherTemplate);
//
//
//            }
//
//
//        }
//
//
//        if (irisTemplates != null && irisTemplates.size() > 0) {
//
//            for (Map.Entry<Integer, ByteString> mapElement : irisTemplates.entrySet()) {
//
//
//                BioCommon.Template tmpl = deserializeTemplate(mapElement.getValue());
//
//                BioCommon.MatcherTemplate matcherTemplate = createMatcherTemplate(tmpl, mapElement.getKey());
//
//                matcherCommonRecordBuilder.addIrises(matcherTemplate);
//
//
//            }
//
//
//        }
//
//        return matcherCommonRecordBuilder.build();
//    }
//
//
//    public static Map<Integer, ByteString> buildFingerTemplatesMap(String[][] templateFiles) throws IOException {
//
//        Map<Integer, ByteString> templatesMap = new HashMap<>();
//
//
//        for (String[] fingerImageAndPos : templateFiles) {
//
//            int position = Integer.parseInt(fingerImageAndPos[0]);
//            String fingerTemplate = fingerImageAndPos[1];
//
//            ByteString template = ByteString.copyFrom(Files.readAllBytes(
//                    new File(FINGER_FILES_PATH + fingerTemplate).toPath()));
//
//            templatesMap.put(position, template);
//
//
//        }
//
//
//        return templatesMap;
//
//
//    }
//
//
//    public static Map<Integer, ByteString> buildIrisTemplatesMap(String[][] templateFiles) throws IOException {
//
//        Map<Integer, ByteString> templatesMap = new HashMap<>();
//
//
//        for (String[] fingerImageAndPos : templateFiles) {
//
//            int position = Integer.parseInt(fingerImageAndPos[0]);
//            String fingerTemplate = fingerImageAndPos[1];
//
//            ByteString template = ByteString.copyFrom(Files.readAllBytes(
//                    new File(IRIS_FILES_PATH + fingerTemplate).toPath()));
//
//            templatesMap.put(position, template);
//
//
//        }
//
//
//        return templatesMap;
//
//
//    }

}
