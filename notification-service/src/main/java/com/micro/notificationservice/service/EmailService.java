package com.micro.notificationservice.service;


import com.micro.notificationservice.dto.WorkflowEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class EmailService {


    private final JavaMailSender mailSender;



    public void sendNotification(WorkflowEvent event){


        SimpleMailMessage message =
                new SimpleMailMessage();


        message.setTo("test@gmail.com");

        message.setSubject(
                "Manufacturing Process Notification - "
                        + event.getEventType()
        );


        message.setText(
                "Actor : " + event.getActor()
                        + "\nJob ID : " + event.getJobId()
                        + "\nMessage : " + event.getMessage()
        );


        mailSender.send(message);


        System.out.println("Email Sent Successfully");

    }

}