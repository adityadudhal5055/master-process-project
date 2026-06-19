package com.micro.notificationservice.consumer;


import com.micro.notificationservice.dto.WorkflowEvent;
import com.micro.notificationservice.service.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
public class WorkflowEventConsumer {


    private final EmailService emailService;



    @KafkaListener(
            topics = "Manufacturing-Process-events",
            groupId = "notification-group"
    )
    public void consume(WorkflowEvent event){


        System.out.println(
                "Kafka Event Received : " + event
        );


        emailService.sendNotification(event);

    }

}