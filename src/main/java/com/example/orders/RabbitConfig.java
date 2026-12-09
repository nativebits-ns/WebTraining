package com.nachiket.orders;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "orders_exchange";
    public static final String DLX = "orders_dlx";
    public static final String INVENTORY_Q = "inventory.queue";
    public static final String ANALYTICS_Q = "analytics.queue";
    public static final String DLQ = "orders.dlq";

    @Bean 
    MessageConverter converter() { return new JacksonJsonMessageConverter(); }

    @Bean 
    TopicExchange ordersExchange() { return new TopicExchange(EXCHANGE); }
    
    @Bean 
    DirectExchange deadLetterExchange() { return new DirectExchange(DLX); }

    @Bean 
    Queue inventoryQueue() {
        return QueueBuilder.durable(INVENTORY_Q)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", "order.invalid")
                .build();
    }
    @Bean 
    Queue analyticsQueue() { return QueueBuilder.durable(ANALYTICS_Q).build(); }
    
    @Bean 
    Queue deadLetterQueue() { return QueueBuilder.durable(DLQ).build(); }

    @Bean 
    Binding inventoryBinding() {
        return BindingBuilder.bind(inventoryQueue()).to(ordersExchange()).with("order.created.*");
    }
    
    @Bean 
    Binding analyticsBinding() {
        return BindingBuilder.bind(analyticsQueue()).to(ordersExchange()).with("order.created.electronics");
    }

    @Bean 
    Binding dlqBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with("order.invalid");
    }
}
