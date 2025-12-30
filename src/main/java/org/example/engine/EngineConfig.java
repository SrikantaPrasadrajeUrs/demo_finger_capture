package org.example.engine;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.config.BiometricType;
import org.example.exception.DeviceNotFoundException;
import org.example.finger.FingerCaptureConfig;
import org.example.finger.FingerCaptureService;

import java.util.List;

public class EngineConfig {
    @JsonProperty("fingerConfig")
    private FingerCaptureConfig fingerCaptureConfig;
    @JsonProperty("requiredBiometric")
    private List<BiometricType> requiredBiometric;
    @JsonProperty("host")
    private String host;
    @JsonProperty("port")
    private String port;

    public static EngineConfig fromJson(String json) throws DeviceNotFoundException, JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        EngineConfig engineConfig = objectMapper.readValue(json, EngineConfig.class);

        engineConfig.validate();
        engineConfig.fingerCaptureConfig.validate();

        FingerCaptureService.fingerCaptureConfig = engineConfig.fingerCaptureConfig;

        return engineConfig;
    }


    public void validate(){

    }

    public String getHost(){
        return host;
    }

    public String getPort(){
        return port;
    }

    public List<BiometricType> getRequiredBiometric(){
        return requiredBiometric;
    }
}
