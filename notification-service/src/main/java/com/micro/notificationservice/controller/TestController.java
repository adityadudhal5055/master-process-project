package com.micro.notificationservice.controller;


import com.micro.notificationservice.test.KafkaTestProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {


    private final KafkaTestProducer producer;



    @GetMapping("/send")
    public String send(){


        producer.sendTestEvent();

        return "Event sent";

    }

}