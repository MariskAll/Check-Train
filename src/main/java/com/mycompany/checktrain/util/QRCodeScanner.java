/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;

import java.awt.image.BufferedImage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class QRCodeScanner {

    private final Webcam webcam;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Consumer<String> onDecoded;

    public QRCodeScanner(Consumer<String> onDecoded) {
        this.onDecoded = onDecoded;
        this.webcam = Webcam.getDefault();
        this.webcam.setViewSize(WebcamResolution.VGA.getSize());
    }

    public void start() {
        webcam.open(true);
        executor.submit(() -> {
            try {
                Reader reader = new MultiFormatReader();
                while (webcam.isOpen()) {
                    BufferedImage image = webcam.getImage();
                    if (image == null) continue;

                    LuminanceSource source = new BufferedImageLuminanceSource(image);
                    BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

                    try {
                        Result result = reader.decode(bitmap);
                        if (result != null) {
                            onDecoded.accept(result.getText());
                            break;
                        }
                    } catch (NotFoundException e) {
                        // no QR en este frame
                    }
                    Thread.sleep(100);
                }
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                webcam.close();
            }
        });
    }

    public void stop() {
        executor.shutdownNow();
        if (webcam.isOpen()) webcam.close();
    }
}
