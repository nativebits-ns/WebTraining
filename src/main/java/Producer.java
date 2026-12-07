import org.apache.kafka.clients.producer.*;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

public class Producer {

    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: runProducer --args=\"RESTAURANT-101 Asha Pizza,Coke\"");
            return;
        }
        String restaurantId = clean(args[0]);

        Properties p = new Properties();
        p.put("bootstrap.servers", "localhost:9092");
        p.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        p.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer");
        p.put("acks", "all");

        String items = Arrays.stream(args[2].split(","))
                .map(s -> "\"" + clean(s.trim()) + "\"")
                .collect(Collectors.joining(","));
        String json = "{\"order_id\":\"" + UUID.randomUUID() + "\""
                + ",\"restaurant_id\":\"" + restaurantId + "\""
                + ",\"customer_name\":\"" + clean(args[1]) + "\""
                + ",\"items\":[" + items + "]"
                + ",\"order_time\":\"" + Instant.now() + "\""
                + ",\"order_status\":\"CREATED\"}";

        try (KafkaProducer<String, String> producer = new KafkaProducer<>(p)) {
            RecordMetadata m = producer.send(
                    new ProducerRecord<>("restaurant.orders.created", restaurantId, json)).get();
            System.out.println("SENT key=" + restaurantId + " partition=" + m.partition()
                    + " offset=" + m.offset() + "\n" + json);
        }
    }

    private static String clean(String s) {
        return s.replaceAll("[\"\\\\]", "");
    }
}
