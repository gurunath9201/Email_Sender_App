package com.fullstack.service;

import java.io.File;
import java.io.InputStream;
import java.util.List;
import java.util.ListResourceBundle;
import com.fullstack.controller.Message;

import jakarta.mail.MessagingException;

public interface EmailService {
	//send email to single person
	void sendEmail(String to,String subject,String message);
	
	//send email to multiple person
	void sendEmail(String[] to,String subject,String message);
	
	//void sendEmailWithHtml
	void sendEmailWithHtml(String to,String subject,String htmlContent);
	
	//void send email with file
	void sendEmailWithFile(String to,String subject,String message,File file);

	void sendEmailWithFile(String to,String subject,String message,InputStream inputStream);

	List<Message> getInboxMessages() throws MessagingException;
}
