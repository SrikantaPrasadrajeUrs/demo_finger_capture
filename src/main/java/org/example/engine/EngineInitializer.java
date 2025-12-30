package org.example.engine;

import org.example.config.BiometricType;
import org.example.config.LicenseConfig;
import org.example.exception.DeviceNotFoundException;
import org.example.exception.LicenseException;
import org.example.finger.FingerCaptureService;
import org.example.license.LicenseManager;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EngineInitializer {
    /**
    * @param faceCaptureConfigJson configuration json [FACE, FINGERPRINT, ID]
    * */
    public static Map<BiometricType, String> initEngine(String faceCaptureConfigJson) throws DeviceNotFoundException, IOException, DeviceNotFoundException {
//            NeurotecNativeLoader.loadAllFrom("win32-x86-64");
            Map<BiometricType, String> messages = new HashMap<>();
            EngineConfig engineConfig = EngineConfig.fromJson(faceCaptureConfigJson);
            String host = engineConfig.getHost();
            String port = engineConfig.getPort();
            host = host==null||host.isBlank()? LicenseConfig.getLicenseHost():host;
            port = port==null||port.isBlank()?LicenseConfig.getLicensePort():port;
            List<BiometricType> biometricTypes = engineConfig.getRequiredBiometric();
            for(BiometricType biometricType: biometricTypes){
                try {
                    String obtainedLicenses = LicenseManager.obtainLicence(biometricType, host, port);
                    setObtainedLicenses(biometricType, obtainedLicenses);
                }catch (LicenseException l) {
                    messages.put(biometricType, l.getMessage());
                }
            }
            return messages;
    }

    private static void setObtainedLicenses(BiometricType biometricType, String obtainedLicenses){
        switch (biometricType){
            case FINGERPRINT -> {
                FingerCaptureService.fingerCaptureConfig.setObtainedLicenses(obtainedLicenses);
            }
            case ID -> {}
        }
    }
}



