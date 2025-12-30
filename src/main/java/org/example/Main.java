package org.example;

import com.neurotec.biometrics.NFPosition;
import org.example.finger.FingerCaptureMode;
import org.example.finger.FingerCaptureService;

import java.io.IOException;
import java.util.concurrent.ExecutionException;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws org.example.exception.DeviceNotFoundException, ExecutionException, InterruptedException, IOException {

        String json = """
{
  "requiredBiometric": ["FACE", "FINGERPRINT"],
  "host":"/local",
  "port":"5000",
  "fingerConfig": {
                              "deviceName": "Name",
                              "fingerQualityThreshold": 90,
                              "extractionScenario": "OptimizedSpeed"
                            }
}
""";
        org.example.engine.EngineInitializer.initEngine(json);
        FingerCaptureService.startFingerCapturePreview(FingerCaptureMode.LEFT_FINGER_PLAIN, new NFPosition[]{});
    }
}