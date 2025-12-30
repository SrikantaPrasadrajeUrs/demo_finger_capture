package org.example.finger;

import com.neurotec.biometrics.NFinger;
import com.neurotec.biometrics.NSubject;
import com.neurotec.biometrics.client.NBiometricClient;
import com.neurotec.biometrics.swing.NFingerView;
import com.neurotec.biometrics.swing.NFingerViewBase;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.CompletableFuture;

public class FingerCaptureUi {

    private final NBiometricClient biometricClient;
    private final NFingerView fingerView;
    private final NSubject subject;
    private final NFinger finger;
    private final CompletableFuture<CaptureResult> future;

    private JFrame frame;
    private JLabel lblStatus;
    private JLabel lblQuality;
    private JButton btnCapture;

    private boolean showBinarized = false;

    public FingerCaptureUi(NBiometricClient client, NFingerView view, NSubject subject,
                           NFinger finger, CompletableFuture<CaptureResult> future) {
        this.biometricClient = client;
        this.fingerView = view;
        this.subject = subject;
        this.finger = finger;
        this.future = future;
    }

    public void showUi() {
        SwingUtilities.invokeLater(this::createAndShowUI);
    }

    private void createAndShowUI() {
        frame = new JFrame("Fingerprint Capture");
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setSize(600, 700);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Top toolbar
        JPanel topPanel = new JPanel(new FlowLayout());

        JButton btnToggle = new JButton("Toggle Binarized/Original");
        btnToggle.addActionListener(e -> toggleImageView());

        JButton btnClose = new JButton("Cancel");
        btnClose.addActionListener(e -> {
            biometricClient.cancel();
            future.complete(new CaptureResult("User canceled"));
            frame.dispose();
        });

        topPanel.add(btnToggle);
        topPanel.add(btnClose);

        // Center: fingerprint view
        fingerView.setFinger(finger);
        fingerView.setAutofit(true);
        fingerView.setShownImage(NFingerViewBase.ShownImage.ORIGINAL);

        // Bottom status
        JPanel statusPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblStatus = new JLabel("Status: Place your finger(s) on the scanner", SwingConstants.CENTER);
        lblQuality = new JLabel("Quality: -", SwingConstants.CENTER);

        btnCapture = new JButton("CAPTURE NOW");
        btnCapture.setFont(new Font("Arial", Font.BOLD, 18));
        btnCapture.setPreferredSize(new Dimension(200, 50));
        btnCapture.addActionListener(e -> {
            btnCapture.setEnabled(false);
            btnCapture.setText("Capturing...");
            FingerCaptureService.startCaptureTask(biometricClient, subject, lblStatus, lblQuality, frame, future);
        });

        statusPanel.add(lblStatus);
        statusPanel.add(lblQuality);
        statusPanel.add(btnCapture);

        // Assemble
        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(fingerView, BorderLayout.CENTER);
        frame.add(statusPanel, BorderLayout.SOUTH);

        attachLiveFeedbackListeners();

        frame.setVisible(true);
    }

    private void toggleImageView() {
        showBinarized = !showBinarized;
        fingerView.setShownImage(showBinarized
                ? NFingerViewBase.ShownImage.RESULT
                : NFingerViewBase.ShownImage.ORIGINAL);
    }

    private void attachLiveFeedbackListeners() {
        finger.addPropertyChangeListener(evt -> {
            if ("Image".equalsIgnoreCase(evt.getPropertyName())) {
                SwingUtilities.invokeLater(() -> fingerView.repaint());
            }
        });

        finger.addPropertyChangeListener(evt -> {
            if ("Status".equalsIgnoreCase(evt.getPropertyName())) {
                SwingUtilities.invokeLater(() ->
                        lblStatus.setText("Live Status: " + finger.getStatus())
                );
            }
        });
    }
}