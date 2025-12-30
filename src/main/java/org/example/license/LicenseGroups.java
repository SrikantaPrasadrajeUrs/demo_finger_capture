package org.example.license;

import org.example.config.BiometricType;

import java.util.List;
import java.util.Map;

import static java.util.Map.entry;

public class LicenseGroups {
    final private static Map<BiometricType, List<String>> licenseGroups = Map.ofEntries(
            entry(BiometricType.FACE,List.of(
                    "FaceCapturer",
                    "FaceClient",
                    "FaceCardExtractor",
                    "FaceExtractor",
                    "FaceMatcher"
            )),
            entry(BiometricType.FINGERPRINT, List.of(
//                    "FingerCapturer",
                    "FingerClient",
                    "FingerExtractor",
                    "FingerMatcher",
                    "FingerFastExtractor"
            )),
            entry(BiometricType.ID, List.of(
                    "IDClient",
                    "IDExtractor",
                    "IDMatcher"
            ))
    );

    final private static Map<BiometricType, String>  licenseComponents = Map.ofEntries(
            //Biometrics.FaceExtraction", "Biometrics.FaceSegmentsDetection", "Biometrics.FaceDetection
            entry(BiometricType.FACE, "Biometrics.FaceExtraction,Devices.Cameras"),
            entry(BiometricType.FINGERPRINT, "Biometrics.FingerExtraction,Biometrics.FingerDetection,Devices.FingerScanners,Biometrics.FingerSegmentation")
    );

    /**
     * @param biometricType BiometricType [FACE, FINGERPRINT, ID]
     * @return List<String> A list licenses based on provided BiometricType
     * */
    static public List<String> getLicenseGroup(BiometricType biometricType){
        return licenseGroups.get(biometricType);
    }

    /**
     *
     * @param biometricType BiometricType [FACE, FINGERPRINT, ID]
     * @return List<String> A list components based on provided BiometricType
     */
    static public String getLicenseComponents(BiometricType biometricType){
        return licenseComponents.get(biometricType);
    }
}

/*
*
*     FACE_CAPTURER("FaceCapturer"),
    FACE_CLIENT("FaceClient"),
    FACE_CARD_EXTRACTOR("FaceCardExtractor"),
    FACE_EXTRACTOR("FaceExtractor"),
    FACE_MATCHER("FaceMatcher"),
    FACE_FAST_MATCHER("FaceFastMatcher"),
    SENTIVEILLANCE("SentiVeillance");
* */
