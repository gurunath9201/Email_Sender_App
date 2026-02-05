package com.fullstack;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.fullstack.controller.Message;
import com.fullstack.service.EmailService;

@SpringBootTest
class EmailSenderAppApplicationTests {

    @Autowired
    private EmailService emailService;

    @Test
    void contextLoads() {
    }

    @Test
    void getInbox() throws Exception {

        List<Message> inboxMessages = emailService.getInboxMessages();

        inboxMessages.forEach(item -> {
            System.out.println("Subject : " + item.getSubjects());
            System.out.println("Content : " + item.getContent());
            System.out.println("Files   : " + item.getFiles());
            System.out.println("------");
        });
    }
}
