package com.fullstack.service;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.fullstack.controller.Message;

import jakarta.mail.BodyPart;
import jakarta.mail.Folder;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.Store;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailServiceImpl.class);

    private final JavaMailSender mailSender;

    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    // ---------- SIMPLE EMAIL ----------

    @Override
    public void sendEmail(String to, String subject, String message) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);
        mail.setFrom("gurunathmule825@gmail.com");

        mailSender.send(mail);
        logger.info("Simple email sent");
    }

    @Override
    public void sendEmail(String[] to, String subject, String message) {

        SimpleMailMessage mail = new SimpleMailMessage();
        mail.setTo(to);
        mail.setSubject(subject);
        mail.setText(message);
        mail.setFrom("gurunathmule825@gmail.com");

        mailSender.send(mail);
        logger.info("Bulk email sent");
    }

    // ---------- HTML EMAIL ----------

    @Override
    public void sendEmailWithHtml(String to, String subject, String htmlContent) {

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true, "UTF-8");

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            helper.setFrom("gurunathmule825@gmail.com");

            mailSender.send(mimeMessage);
            logger.info("HTML email sent");

        } catch (Exception e) {
            throw new RuntimeException("Failed to send HTML email", e);
        }
    }

    // ---------- FILE ATTACHMENT ----------

    @Override
    public void sendEmailWithFile(String to, String subject, String message, File file) {

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(message);
            helper.setFrom("gurunathmule825@gmail.com");

            FileSystemResource resource = new FileSystemResource(file);
            helper.addAttachment(resource.getFilename(), file);

            mailSender.send(mimeMessage);
            logger.info("Email with file sent");

        } catch (Exception e) {
            throw new RuntimeException("Failed to send email with file", e);
        }
    }

    // ---------- STREAM ATTACHMENT ----------

    @Override
    public void sendEmailWithFile(
            String to,
            String subject,
            String message,
            InputStream inputStream) {

        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper =
                    new MimeMessageHelper(mimeMessage, true);

            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(message);
            helper.setFrom("gurunathmule825@gmail.com");

            File tempFile = File.createTempFile("mail-", ".tmp");
            Files.copy(inputStream, tempFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);

            helper.addAttachment(tempFile.getName(), tempFile);

            mailSender.send(mimeMessage);
            logger.info("Email with stream attachment sent");

        } catch (Exception e) {
            throw new RuntimeException("Failed to send email with stream file", e);
        }
    }

    // ---------- INBOX CONFIG ----------

    @Value("${mail.store.protocol}")
    private String protocol;

    @Value("${mail.imaps.host}")
    private String host;

    @Value("${mail.imaps.port}")
    private String port;

    @Value("${spring.mail.username}")
    private String username;

    @Value("${spring.mail.password}")
    private String password;

    // ---------- READ INBOX ----------

    @Override
    public List<Message> getInboxMessages() throws MessagingException {

        Properties props = new Properties();
        props.setProperty("mail.store.protocol", protocol);
        props.setProperty("mail.imaps.host", host);
        props.setProperty("mail.imaps.port", port);

        Session session = Session.getInstance(props);
        Store store = session.getStore();

        store.connect(username, password);

        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);

        jakarta.mail.Message[] messages = inbox.getMessages();
        List<Message> list = new ArrayList<>();

        for (jakarta.mail.Message msg : messages) {
            String content = getContentFromEmailMessage(msg);
            List<String> files = getFilesFromEmailMessage(msg);

            list.add(
                Message.builder()
                        .subjects(msg.getSubject())
                        .content(content)
                        .files(files)
                        .build()
            );
        }

        inbox.close();
        store.close();

        return list;
    }

    // ---------- ATTACHMENTS ----------

    private List<String> getFilesFromEmailMessage(jakarta.mail.Message message) {

        List<String> files = new ArrayList<>();

        try {
            if (message.isMimeType("multipart/*")) {

                Multipart multipart = (Multipart) message.getContent();

                File dir = new File("src/main/resources/email");
                if (!dir.exists()) dir.mkdirs();

                for (int i = 0; i < multipart.getCount(); i++) {

                    BodyPart bodyPart = multipart.getBodyPart(i);

                    if (Part.ATTACHMENT.equalsIgnoreCase(bodyPart.getDisposition())) {

                        InputStream inputStream = bodyPart.getInputStream();
                        File file = new File(dir, bodyPart.getFileName());

                        Files.copy(inputStream, file.toPath(),
                                StandardCopyOption.REPLACE_EXISTING);

                        files.add(file.getAbsolutePath());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Failed to read attachments", e);
        }

        return files;
    }

    // ---------- EMAIL CONTENT ----------

    private String getContentFromEmailMessage(jakarta.mail.Message message) {

        try {
            if (message.isMimeType("text/plain") || message.isMimeType("text/html")) {
                return message.getContent().toString();
            }

            if (message.isMimeType("multipart/*")) {

                Multipart multipart = (Multipart) message.getContent();

                for (int i = 0; i < multipart.getCount(); i++) {

                    BodyPart bodyPart = multipart.getBodyPart(i);

                    if (bodyPart.isMimeType("text/plain")) {
                        return bodyPart.getContent().toString();
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Failed to read email content", e);
        }

        return null;
    }
}
