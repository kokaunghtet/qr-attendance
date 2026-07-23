package com.school.qr_attendance.service;

import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import javafx.application.Platform;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import org.bytedeco.javacv.Frame;
import org.bytedeco.javacv.FrameGrabber;
import org.bytedeco.javacv.Java2DFrameConverter;
import org.bytedeco.javacv.OpenCVFrameGrabber;

import java.awt.image.BufferedImage;
import java.util.function.Consumer;

public class QrWebcamService {

    private final ImageView view;
    private FrameGrabber grabber;
    private final Java2DFrameConverter converter = new Java2DFrameConverter();
    private Thread worker;
    private volatile boolean running = false;

    private final MultiFormatReader reader = new MultiFormatReader();

    private String lastText = null;
    private long lastScanMs = 0;
    private static final long COOLDOWN_MS = 1500;

    private Consumer<String> onQrDecoded = s -> {};
    private Consumer<String> onStatus = s -> {};

    public QrWebcamService(ImageView view) {
        this.view = view;
    }

    public void setOnQrDecoded(Consumer<String> handler) {
        this.onQrDecoded = handler != null ? handler : (s -> {});
    }

    public void setOnStatus(Consumer<String> handler) {
        this.onStatus = handler != null ? handler : (s -> {});
    }

    public void start() {
        if (running) return;

        grabber = new OpenCVFrameGrabber(0);
        grabber.setImageWidth(640);
        grabber.setImageHeight(480);

        try {
            grabber.start();
        } catch (FrameGrabber.Exception e) {
            onStatus.accept("No webcam detected: " + e.getMessage());
            grabber = null;
            return;
        }

        running = true;
        onStatus.accept("Scanning...");

        worker = new Thread(this::loop, "qr-webcam-loop");
        worker.setDaemon(true);
        worker.start();
    }

    public void stop() {
        running = false;
        try { if (worker != null) worker.interrupt(); } catch (Exception ignored) {}
        try { if (grabber != null) grabber.stop(); } catch (Exception ignored) {}
        onStatus.accept("Stopped.");
    }

    private void loop() {
        while (running) {
            try {
                Frame capturedFrame = grabber.grab();
                if (capturedFrame == null) continue;

                BufferedImage frame = converter.getBufferedImage(capturedFrame);
                if (frame == null) continue;

                Platform.runLater(() ->
                        view.setImage(SwingFXUtils.toFXImage(frame, null))
                );

                String text = decode(frame);
                if (text != null) {
                    long now = System.currentTimeMillis();
                    boolean newText = !text.equals(lastText);
                    boolean cooldownOver = (now - lastScanMs) > COOLDOWN_MS;

                    if (newText || cooldownOver) {
                        lastText = text;
                        lastScanMs = now;
                        onQrDecoded.accept(text);
                    }
                }

                Thread.sleep(60);
            } catch (InterruptedException e) {
                break;
            } catch (Exception ignored) {}
        }
    }

    private String decode(BufferedImage image) {
        try {
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
            Result result = reader.decode(bitmap);
            reader.reset();
            return result.getText();
        } catch (NotFoundException e) {
            return null;
        } catch (Exception e) {
            reader.reset();
            return null;
        }
    }
}
