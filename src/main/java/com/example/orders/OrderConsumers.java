package com.nachiket.orders;

import com.rabbitmq.client.Channel;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OrderConsumers {

    private final Set<String> inventoryProcessed = ConcurrentHashMap.newKeySet();
    private final Set<String> analyticsProcessed = ConcurrentHashMap.newKeySet();

    @RabbitListener(queues = RabbitConfig.INVENTORY_Q)
    public void inventory(OrderRequest order, Message msg, Channel channel) throws IOException {
        String id = msg.getMessageProperties().getMessageId();
        long tag = msg.getMessageProperties().getDeliveryTag();

        if (inventoryProcessed.contains(id)) {
            System.out.println("Inventory Service: duplicate order " + id + " skipped");
            channel.basicAck(tag, false);
            return;
        }
        if (order.quantity() <= 0) {
            System.out.println("Inventory Service: invalid quantity for order " + id + ", rejecting");
            channel.basicReject(tag, false); 
            return;
        }
        System.out.println("Inventory Service: reserved " + order.quantity() + " x "
                + order.category() + " for order " + id);
        inventoryProcessed.add(id);
        channel.basicAck(tag, false);
    }

    @RabbitListener(queues = RabbitConfig.ANALYTICS_Q)
    public void analytics(OrderRequest order, Message msg, Channel channel) throws IOException {
        String id = msg.getMessageProperties().getMessageId();
        long tag = msg.getMessageProperties().getDeliveryTag();

        if (analyticsProcessed.add(id)) {
            System.out.println("Analytics Service: Recording high-value electronics sale for order " + id);
        }
        channel.basicAck(tag, false);
    }

    @RabbitListener(queues = RabbitConfig.DLQ)
    public void deadLetters(Message msg, Channel channel) throws IOException {
        System.out.println("Error Logger: Invalid order " + msg.getMessageProperties().getMessageId()
                + " routed to DLX");
        channel.basicAck(msg.getMessageProperties().getDeliveryTag(), false);
    }
}
