package ru.tkachenko.businesslogic.messaging.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitConfig {

    @Value("${spring.rabbitmq.username}")
    private String username;

    @Value("${spring.rabbitmq.password}")
    private String password;

    @Value("${spring.rabbitmq.host}")
    private String host;

    @Value("${spring.rabbitmq.port}")
    private Integer port;

    public static final String STORAGE_EXCHANGE = "storage.service.exchange";
    public static final String ORDER_EXCHANGE = "order.service.exchange";

    public static final String DETAIL_QUEUE = "storage.service.detail.queue";
    public static final String DETAIL_ROUTING_KEY = "detail";

    public static final String CAR_IN_STOCK_QUEUE = "storage.service.car.in.stock.queue";
    public static final String CAR_IN_STOCK_ROUTING_KEY = "car_in_stock";

    public static final String CONFIGURATION_STORAGE_PRODUCE_QUEUE = "storage.service.configuration.queue";
    public static final String CONFIGURATION_ORDER_PRODUCE_QUEUE = "order.service.configuration.queue";
    public static final String CONFIGURATION_ROUTING_KEY = "configuration";

    public static final String ORDER_IN_STOCK_REQUEST_QUEUE = "order.service.order.in.stock.request.queue";
    public static final String ORDER_IN_STOCK_REQUEST_ROUTING_KEY = "order_in_stock_request_routing_key";

    public static final String ORDER_IN_STOCK_RESPONSE_QUEUE = "storage.service.order.in.stock.response.queue";
    public static final String ORDER_IN_STOCK_RESPONSE_ROUTING_KEY = "order_in_stock_response_routing_key";

    public static final String ORDER_WITH_SPECIFIC_CONFIGURATION_REQUEST_QUEUE = "order.service.order.with.specific.configuration.request.queue";
    public static final String ORDER_WITH_SPECIFIC_CONFIGURATION_REQUEST_ROUTING_KEY = "order_with_specific_configuration_request_routing_key";

    public static final String ORDER_WITH_SPECIFIC_CONFIGURATION_RESPONSE_QUEUE = "storage.service.order.with.specific.configuration.response.queue";
    public static final String ORDER_WITH_SPECIFIC_CONFIGURATION_RESPONSE_ROUTING_KEY = "order_with_specific_configuration_response_routing_key";

    @Bean
    public DirectExchange storageExchange(){
        return new DirectExchange(STORAGE_EXCHANGE);
    }

    @Bean
    public DirectExchange orderExchange(){
        return new DirectExchange(ORDER_EXCHANGE);
    }

    @Bean
    public Queue detailQueue(){
        return new Queue(DETAIL_QUEUE, true);
    }

    @Bean
    public Queue carInStockQueue(){
        return new Queue(CAR_IN_STOCK_QUEUE, true);
    }

    @Bean
    public Queue configurationStorageQueue(){
        return new Queue(CONFIGURATION_STORAGE_PRODUCE_QUEUE, true);
    }

    @Bean
    public Queue configurationOrderQueue(){
        return new Queue(CONFIGURATION_ORDER_PRODUCE_QUEUE, true);
    }

    @Bean
    public Queue orderInStockRequestQueue(){
        return new Queue(ORDER_IN_STOCK_REQUEST_QUEUE, true);
    }

    @Bean
    public Queue orderInStockResponseQueue(){
        return new Queue(ORDER_IN_STOCK_RESPONSE_QUEUE, true);
    }

    @Bean
    public Queue orderWithSpecificConfiguraitonRequestQueue(){
        return new Queue(ORDER_WITH_SPECIFIC_CONFIGURATION_REQUEST_QUEUE, true);
    }

    @Bean
    public Queue orderWithSpecificConfiguraitonResponseQueue(){
        return new Queue(ORDER_WITH_SPECIFIC_CONFIGURATION_RESPONSE_QUEUE, true);
    }

    @Bean
    public Binding detailQueueBinding(){
        return BindingBuilder
                .bind(detailQueue())
                .to(storageExchange())
                .with(DETAIL_ROUTING_KEY);
    }

    @Bean
    public Binding carInStockQueueBinding(){
        return BindingBuilder
                .bind(carInStockQueue())
                .to(storageExchange())
                .with(CAR_IN_STOCK_ROUTING_KEY);
    }

    @Bean
    public Binding configurationStorageQueueBinding(){
        return BindingBuilder
                .bind(configurationStorageQueue())
                .to(storageExchange())
                .with(CONFIGURATION_ROUTING_KEY);
    }

    @Bean
    public Binding configurationOrderQueueBinding(){
        return BindingBuilder
                .bind(configurationOrderQueue())
                .to(orderExchange())
                .with(CONFIGURATION_ROUTING_KEY);
    }

    @Bean
    public Binding orderInStockRequestQueueBinding(){
        return BindingBuilder
                .bind(orderInStockRequestQueue())
                .to(orderExchange())
                .with(ORDER_IN_STOCK_REQUEST_ROUTING_KEY);
    }

    @Bean
    public Binding orderInStockResponseQueueBinding(){
        return BindingBuilder
                .bind(orderInStockResponseQueue())
                .to(storageExchange())
                .with(ORDER_IN_STOCK_RESPONSE_ROUTING_KEY);
    }

    @Bean
    public Binding orderWithSpecificConfigurationRequestQueueBinding(){
        return BindingBuilder
                .bind(orderWithSpecificConfiguraitonRequestQueue())
                .to(orderExchange())
                .with(ORDER_WITH_SPECIFIC_CONFIGURATION_REQUEST_ROUTING_KEY);
    }

    @Bean
    public Binding orderWithSpecificConfigurationResponseQueueBinding(){
        return BindingBuilder
                .bind(orderWithSpecificConfiguraitonResponseQueue())
                .to(storageExchange())
                .with(ORDER_WITH_SPECIFIC_CONFIGURATION_RESPONSE_ROUTING_KEY);
    }


    @Bean
    public CachingConnectionFactory connectionFactory(){
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(host, port);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        return connectionFactory;
    }


    @Bean
    public RabbitTemplate rabbitTemplate(CachingConnectionFactory connectionFactory, ObjectMapper objectMapper){
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(new Jackson2JsonMessageConverter(objectMapper));
        return template;
    }

}
