package com.micro.notificationservice.test;


import com.micro.notificationservice.dto.WorkflowEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;


@Service
@RequiredArgsConstructor
public class KafkaTestProducer {


    private final KafkaTemplate<String, WorkflowEvent> kafkaTemplate;


    public void sendTestEvent(){


        WorkflowEvent event = new WorkflowEvent();

        event.setActor("SYSTEM");
        event.setEventType("TEST_NOTIFICATION");
        event.setJobId(1001L);
        event.setMessage("Kafka notification test working");
        event.setTime(LocalDateTime.now());


        kafkaTemplate.send(
                "Manufacturing-Process-events",
                event
        );


        System.out.println("Test event published");

    }

}