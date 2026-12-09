package com.nachiket.orders;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
public class OrderController {

    private final RabbitTemplate rabbit;

    public OrderController(RabbitTemplate rabbit) { this.rabbit = rabbit; }

    @PostMapping("/api/orders")
    public ResponseEntity<Map<String, String>> placeOrder(@RequestBody OrderRequest order) {
        String orderId = UUID.randomUUID().toString();
        rabbit.convertAndSend(RabbitConfig.EXCHANGE,
                "order.created." + order.category().toLowerCase(),
                order,
                msg -> { msg.getMessageProperties().setMessageId(orderId); return msg; });
        return ResponseEntity.accepted().body(Map.of("message", "Order placed", "orderId", orderId));
    }
}
