package com.fullstack.controller;

import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.fullstack.service.EmailService;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/email")
public class EmailController {

    private EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }

    // -------- SEND NORMAL / HTML EMAIL --------
    @PostMapping("/send")
    public ResponseEntity<CustomResponse> sendEmail(@RequestBody EmailRequest request) {

        emailService.sendEmailWithHtml(
                request.getTo(),
                request.getSubject(),
                request.getMessage()
        );

        CustomResponse response =
                new CustomResponse("Email Sent Successfully", HttpStatus.OK, true);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // -------- SEND EMAIL WITH FILE --------
    @PostMapping("/send-with-file")
    public ResponseEntity<CustomResponse> sendWithFile(
            @RequestPart("to") String to,
            @RequestPart("subject") String subject,
            @RequestPart("message") String message,
            @RequestPart("file") MultipartFile file
    ) throws IOException {

        emailService.sendEmailWithFile(
                to,
                subject,
                message,
                file.getInputStream()
        );

        CustomResponse response =
                new CustomResponse("Email with file sent successfully", HttpStatus.OK, true);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
