package com.micro.notificationservice.config;


import com.micro.notificationservice.dto.WorkflowEvent;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.*;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;


@Configuration
public class KafkaConsumerConfig {


    @Bean
    public ConsumerFactory<String, WorkflowEvent> consumerFactory() {


        JsonDeserializer<WorkflowEvent> deserializer =
                new JsonDeserializer<>(WorkflowEvent.class);


        deserializer.addTrustedPackages("*");


        Map<String,Object> props = new HashMap<>();


        props.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "localhost:9041"
        );


        props.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "notification-group"
        );


        props.put(
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG,
                StringDeserializer.class
        );


        return new DefaultKafkaConsumerFactory<>(
                props,
                new StringDeserializer(),
                deserializer
        );
    }



    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, WorkflowEvent>
    kafkaListenerContainerFactory(){


        ConcurrentKafkaListenerContainerFactory<String, WorkflowEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();


        factory.setConsumerFactory(consumerFactory());


        return factory;
    }

}