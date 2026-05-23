package ru.tkachenko.businesslogic.messaging.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableScheduling;

@Async
@Configuration
@EnableScheduling
public class EventConfig {
}
