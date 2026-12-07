import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.errors.WakeupException;

import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Consumer {

    public static void main(String[] args) {
        String service = args.length > 0 ? args[0] : "";
        if (!List.of("kitchen", "inventory", "notification").contains(service)) {
            System.err.println("Usage: runConsumer --args=\"kitchen|inventory|notification\"");
            return;
        }
        String group = service + "-service-group";

        Properties p = new Properties();
        p.put("bootstrap.servers", "localhost:9092");
        p.put("group.id", group);
        p.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        p.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer");
        p.put("enable.auto.commit", "false");
        p.put("auto.offset.reset", "earliest");

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(p);
        Thread main = Thread.currentThread();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            consumer.wakeup();
            try {
                main.join(5000);
            } catch (InterruptedException ignored) {
            }
        }));

        System.out.println("[" + service + "] started, group=" + group);
        try {
            consumer.subscribe(List.of("restaurant.orders.created"), new ConsumerRebalanceListener() {
                @Override
                public void onPartitionsAssigned(Collection<TopicPartition> partitions) {
                    System.out.println("[" + service + "] assigned partitions: " + partitions);
                }

                @Override
                public void onPartitionsRevoked(Collection<TopicPartition> partitions) {
                    System.out.println("[" + service + "] revoked partitions: " + partitions);
                }
            });

            while (true) {
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(500));
                for (ConsumerRecord<String, String> r : records) {
                    String id = field(r.value(), "order_id");
                    String customer = field(r.value(), "customer_name");
                    String action = switch (service) {
                        case "kitchen" -> "preparing order for " + customer;
                        case "inventory" -> "deducting stock for order";
                        default -> "notifying " + customer + ": order received";
                    };
                    System.out.println("[" + service + "] partition=" + r.partition()
                            + " offset=" + r.offset()
                            + " key=" + r.key()
                            + " order=" + id
                            + " -> " + action);

                    consumer.commitSync(Map.of(
                            new TopicPartition(r.topic(), r.partition()),
                            new OffsetAndMetadata(r.offset() + 1)
                    ));
                }
            }
        } catch (WakeupException e) {
            System.out.println("[" + service + "] stopped");
        } finally {
            consumer.close();
        }
    }

    private static String field(String json, String name) {
        if (json == null) {
            return "?";
        }
        Matcher m = Pattern.compile("\"" + name + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : "?";
    }
}