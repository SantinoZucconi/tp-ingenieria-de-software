package ar.uba.fi.ingsoft1.todo_template.common;

import org.springframework.stereotype.Service;


import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.mail.SimpleMailMessage;

@Service
public class MailService {
    private JavaMailSender javaMailSender;
    private SimpleMailMessage message;

    public MailService(JavaMailSender sender) {
        this.javaMailSender = sender;
        this.message = new SimpleMailMessage();
    }

    public void setMessage(String receiver, String subject, String body) {
        this.message.setTo(receiver);
        this.message.setSubject(subject);
        this.message.setText(body);
    }
    
    @Async
    public void sendEmail() {
        javaMailSender.send(message);
    }

}
