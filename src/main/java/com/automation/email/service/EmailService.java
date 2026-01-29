package com.automation.email.service;

import com.automation.email.config.Config;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;

import java.io.IOException;
import java.util.Properties;

public class EmailService {

    public void sendEmail(String toEmail, String subject, String body, String attachmentPath, String logoPath) {
        String host = Config.get("smtp.host");
        String port = Config.get("smtp.port");
        final String username = Config.get("smtp.username");
        final String password = Config.get("smtp.password");
        String auth = Config.get("smtp.auth");
        String starttls = Config.get("smtp.starttls");

        Properties props = new Properties();
        props.put("mail.smtp.auth", auth);
        props.put("mail.smtp.starttls.enable", starttls);
        props.put("mail.smtp.host", host);
        props.put("mail.smtp.port", port);

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });

        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject(subject);

            // Create the message part (HTML Body)
            BodyPart messageBodyPart = new MimeBodyPart();
            messageBodyPart.setContent(body, "text/html; charset=utf-8");

            // Create a multipart message
            Multipart multipart = new MimeMultipart();

            // Add HTML part
            multipart.addBodyPart(messageBodyPart);

            // Add Attachment
            if (attachmentPath != null && !attachmentPath.isEmpty()) {
                MimeBodyPart attachPart = new MimeBodyPart();
                try {
                    attachPart.attachFile(attachmentPath);
                    multipart.addBodyPart(attachPart);
                } catch (IOException e) { // Changed from Exception to IOException
                    System.err.println("Failed to attach file: " + attachmentPath);
                    e.printStackTrace();
                }
            }

            // Add Inline Logo
            if (logoPath != null && !logoPath.isEmpty()) {
                MimeBodyPart logoPart = new MimeBodyPart();
                try {
                    logoPart.attachFile(logoPath);
                    logoPart.setContentID("<company-logo>"); // Set Content-ID
                    logoPart.setDisposition(MimeBodyPart.INLINE); // Set disposition to inline
                    multipart.addBodyPart(logoPart);
                } catch (IOException e) { // Changed from Exception to IOException
                    System.err.println("Failed to attach logo: " + logoPath);
                    e.printStackTrace();
                }
            }

            // Set the complete message parts
            message.setContent(multipart);

            Transport.send(message);
            System.out.println("Email sent successfully to: " + toEmail); // Updated success message

        } catch (MessagingException e) {
            System.err.println("Failed to send email to " + toEmail + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
