package org.example.finger;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.neurotec.biometrics.NExtractionScenario;
import org.example.exception.DeviceNotFoundException;

public class FingerCaptureConfig {
    @JsonProperty("deviceName")
    private String deviceName;

    @JsonProperty("fingerQualityThreshold")
    private Byte fingerQualityThreshold = 60;

    @JsonProperty("extractionScenario")
    private NExtractionScenario extractionScenario = NExtractionScenario.OptimizedSpeed;

    @JsonSetter("obtainedLicenses")
    private String obtainedLicenseComponents;

    @Override
    public String toString() {
        return "FaceCaptureConfig{" +
                "deviceName='" + deviceName + '\'' +
                ", fingerQualityThreshold=" + fingerQualityThreshold +
                ", extractionScenario=" + extractionScenario +
                '}';
    }

    public void validate() throws DeviceNotFoundException {
        if(deviceName==null||deviceName.isBlank()){
            throw new DeviceNotFoundException("No devices selected, please select a device");
        }
        if(fingerQualityThreshold<0||fingerQualityThreshold>100){
            throw new IllegalArgumentException("fingerQualityThreshold must be [0-100]");
        }
    }

    public String getObtainedLicenses(){
        return obtainedLicenseComponents;
    }

    public void setObtainedLicenses(String obtainedLicenses){
        this.obtainedLicenseComponents = obtainedLicenses;
    }


    public String getDeviceName(){
        return deviceName;
    }

    public Byte getFingerQualityThreshold(){
        return fingerQualityThreshold;
    }

    public NExtractionScenario getExtractionScenario(){
        return extractionScenario;
    }
}
