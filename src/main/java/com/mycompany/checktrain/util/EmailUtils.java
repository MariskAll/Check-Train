/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.checktrain.util;

/**
 *
 * @author oscar
 */
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.Properties;
import javax.activation.DataHandler;
import javax.imageio.ImageIO;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

public class EmailUtils {

    // Para Gmail:
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String USER      = "checkandtrainssuport@gmail.com";
    private static final String PASS      = "rtsm xqqp zmmm itmq";

    /**
     * Envía el correo con QR en un hilo aparte si shouldSend == true.
     */
    public static void sendEmailWithQRCodeAsync(
        boolean shouldSend,
        String to,
        String subject,
        String body,
        BufferedImage qrImage
    ) {
        if (!shouldSend) return;

        new Thread(() -> {
            try {
                sendEmailWithQRCode(to, subject, body, qrImage);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }).start();
    }

    /**
     * Lógica síncrona de envío de correo con adjunto QR.
     */
    public static void sendEmailWithQRCode(
        String to,
        String subject,
        String body,
        BufferedImage qrImage
    ) throws Exception {
        // 1) Configuración SMTP
        Properties props = new Properties();
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.starttls.enable", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(USER, PASS);
            }
        });

        // 2) Construcción del mensaje
        MimeMessage message = new MimeMessage(session);
        message.setFrom(new InternetAddress(USER));
        message.setRecipients(
            Message.RecipientType.TO,
            InternetAddress.parse(to)
        );
        message.setSubject(subject);

        Multipart multipart = new MimeMultipart();

        // 2a) Parte de texto
        MimeBodyPart textPart = new MimeBodyPart();
        textPart.setText(body);
        multipart.addBodyPart(textPart);

        // 2b) Parte de imagen (QR)
        MimeBodyPart imagePart = new MimeBodyPart();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(qrImage, "PNG", baos);

        ByteArrayDataSource ds =
            new ByteArrayDataSource(baos.toByteArray(), "image/png");
        imagePart.setDataHandler(new DataHandler(ds));
        imagePart.setFileName("qr-code.png");
        multipart.addBodyPart(imagePart);

        message.setContent(multipart);

        // 3) Envío
        Transport.send(message);
    }
}