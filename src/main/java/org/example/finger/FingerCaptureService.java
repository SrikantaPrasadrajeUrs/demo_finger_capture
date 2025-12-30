package org.example.finger;

import com.neurotec.biometrics.*;
import com.neurotec.biometrics.client.NBiometricClient;
import com.neurotec.biometrics.swing.NFingerView;
import com.neurotec.biometrics.swing.NFingerViewBase;
import com.neurotec.devices.*;
import com.neurotec.io.NBuffer;
import com.neurotec.licensing.NLicense;
import org.example.exception.DeviceNotFoundException;
import org.example.exception.LicenseException;

import javax.swing.*;
import java.io.IOException;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public class FingerCaptureService {
    public static FingerCaptureConfig fingerCaptureConfig;

    public static String startFingerCapturePreview(FingerCaptureMode captureMode, NFPosition[] missingFingers)
            throws DeviceNotFoundException, IOException {

        CompletableFuture<CaptureResult> completableFuture = new CompletableFuture<>();

        try {
//            LoggerUtil.info(FingerCaptureService.class, "Starting finger capture preview with config: " + fingerCaptureConfig);
            System.out.println("captureMode: " + captureMode + " missingFingers: " + Arrays.toString(missingFingers));

            NBiometricClient biometricClient = new NBiometricClient();

            if (!NLicense.isComponentActivated("Biometrics.FingerExtraction") ||
                    !NLicense.isComponentActivated("Devices.FingerScanners")) {
                throw new LicenseException("Required licenses not activated");
            }

            NSubject subject = new NSubject();
            NFinger finger = new NFinger();
            NFScanner scanner = getScannerByName(biometricClient);

            configureBiometricClient(biometricClient, scanner);
            prepareSubject(subject, finger, captureMode, missingFingers);

            NFingerView fingerView = new NFingerView();
            fingerView.setAutofit(true);
            fingerView.setShownImage(NFingerViewBase.ShownImage.ORIGINAL);
            fingerView.setShowWrongHandWarning(true);
            fingerView.setFinger(finger);

            // Pass everything to UI – capture starts only on button press
            FingerCaptureUi ui = new FingerCaptureUi(biometricClient, fingerView, subject, finger, completableFuture);
            ui.showUi();

            // Wait for user to complete capture (60 sec timeout)
            return completableFuture.get(60, TimeUnit.SECONDS).toJson();

        } catch (TimeoutException e) {
            throw new RuntimeException("FINGER_CAPTURE_TIMEOUT");
        } catch (Exception e) {
//            LoggerUtil.error(FingerCaptureService.class, "Error during fingerprint capture: " + e.getMessage(), e);
            throw new RuntimeException(e);
        }
    }

    private static void prepareSubject(NSubject subject, NFinger finger, FingerCaptureMode captureMode, NFPosition[] missingFingers) {
        finger.setCaptureOptions(EnumSet.of(NBiometricCaptureOption.STREAM));
        finger.setImpressionType(NFImpressionType.LIVE_SCAN_PLAIN);
        finger.setTipsWarning(true);
        finger.setWrongHandWarning(true);

        switch (captureMode) {
            case LEFT_FINGER_PLAIN -> finger.setPosition(NFPosition.PLAIN_LEFT_FOUR_FINGERS);
            case RIGHT_FINGER_PLAIN -> finger.setPosition(NFPosition.PLAIN_RIGHT_FOUR_FINGERS);
            default -> finger.setPosition(NFPosition.PLAIN_THUMBS);
        }

        subject.getFingers().add(finger);

        if (missingFingers != null && missingFingers.length > 0) {
            subject.getMissingFingers().addAll(Arrays.asList(missingFingers));
        }
    }

    private static void configureBiometricClient(NBiometricClient client, NFScanner scanner) {
        client.setFingersDetectLiveness(false);
        client.setFingersReturnBinarizedImage(true);
        client.setFingerScanner(scanner);
        client.setFingersDeterminePatternClass(false);
        client.setFingersCalculateNFIQ(false);
        client.setFingersQualityThreshold((byte) 60);

    }

    private static NFScanner getScannerByName(NBiometricClient client) throws DeviceNotFoundException {
        client.setUseDeviceManager(true);
        NDeviceManager deviceManager = client.getDeviceManager();
        StringBuilder availableDevices = new StringBuilder();

        deviceManager.setDeviceTypes(EnumSet.of(NDeviceType.FINGER_SCANNER, NDeviceType.BIOMETRIC_DEVICE));
        deviceManager.initialize();

        String deviceName = fingerCaptureConfig.getDeviceName();

        for (NDevice device : deviceManager.getDevices()) {
            if (device instanceof NFingerScanner scanner) {
                String displayName = scanner.getDisplayName();
                availableDevices.append(displayName).append(",");
                if (Objects.equals(displayName, deviceName)) {
                    System.out.println(scanner.getSupportedPositions());
                    return scanner;
                }
            }
        }

//        LoggerUtil.logException("Available devices: " + availableDevices);
        throw new DeviceNotFoundException("No device found with name: " + deviceName + ". Available: [" + availableDevices + "]");
    }

    // Called from UI when user presses Capture button
    public static void startCaptureTask(NBiometricClient biometricClient,
                                        NSubject subject,
                                        JLabel lblStatus,
                                        JLabel lblQuality,
                                        JFrame frame,
                                        CompletableFuture<CaptureResult> future) {

        lblStatus.setText("Status: Capturing...");

        NBiometricTask task = biometricClient.createTask(
                EnumSet.of(NBiometricOperation.CAPTURE, NBiometricOperation.CREATE_TEMPLATE),
                subject
        );

        if (task == null) {
            future.complete(new CaptureResult("Failed: Task creation returned null"));
            JOptionPane.showMessageDialog(frame, "Failed to create capture task", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        biometricClient.performTaskAsync(task);

        task.addPropertyChangeListener(evt -> {
            NBiometricStatus status = task.getStatus();
            if ("Status".equalsIgnoreCase(evt.getPropertyName()) &&( status == NBiometricStatus.OK|| status == NBiometricStatus.BAD_OBJECT)) {
                SwingUtilities.invokeLater(() ->
                        onCaptureCompleted(task, subject, lblStatus, lblQuality, frame, future)
                );
            }
        });
    }

    private static void onCaptureCompleted(NBiometricTask task,
                                           NSubject subject,
                                           JLabel lblStatus,
                                           JLabel lblQuality,
                                           JFrame frame,
                                           CompletableFuture<CaptureResult> future) {
        System.out.println("Extracting result");
        NBiometricStatus status = task.getStatus();
        lblStatus.setText("Final Status: " + status);

        if (status == NBiometricStatus.CANCELED) {
            future.complete(new CaptureResult("Capture canceled"));
            return;
        }

        if (status == NBiometricStatus.OK || status == NBiometricStatus.BAD_OBJECT) {
            if (!subject.getFingers().isEmpty()) {
                NFinger f = subject.getFingers().get(0);
                System.out.println("Finger status: " + f.getStatus());
                System.out.println("Objects count: " + f.getObjects().size());

                if (!f.getObjects().isEmpty()) {
                    int quality = f.getObjects().get(0).getQuality();
                    lblQuality.setText("Quality: " + quality);
                }
            }

            CaptureResult result = extractFingerprintTemplate(subject);
            if (result != null) {
                future.complete(result);
                JOptionPane.showMessageDialog(frame, "Thank you", "Capture Completed", JOptionPane.INFORMATION_MESSAGE);
            } else {
                future.complete(new CaptureResult("Failed: Template is null"));
                JOptionPane.showMessageDialog(frame, "Failed to extract template", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            future.complete(new CaptureResult("Capture failed: " + status));
            JOptionPane.showMessageDialog(frame, "Capture failed: " + status, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static CaptureResult extractFingerprintTemplate(NSubject subject) {
        if (subject.getTemplate() == null || subject.getTemplateBuffer() == null) {
            return new CaptureResult("Template extraction failed: null template");
        }

        NBuffer buffer = subject.getTemplateBuffer();
        String base64Data = Base64Utils.encodeBase64String(buffer.toByteArray());
        return new CaptureResult(base64Data); // Uses constructor with only base64DataFile
    }
}