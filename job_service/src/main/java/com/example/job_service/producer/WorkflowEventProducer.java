package com.example.job_service.producer;

import com.example.job_service.dto.WorkflowEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkflowEventProducer {

    private final KafkaTemplate<String, WorkflowEvent> kafkaTemplate;

    public void publishEvent(WorkflowEvent event) {

        kafkaTemplate.send(
                "Manufacturing-Process-events",
                event
        );

        System.out.println("Event Published : " + event);
    }
}