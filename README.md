# Restaurant orders with Kafka

## 1. Start Kafka
    docker compose up -d
    docker logs kafka | grep "Kafka Server started"

## 2. Create topic
    docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic restaurant.orders.created --partitions 3 --replication-factor 1
    docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic restaurant.orders.created

## 3. Start consumers (3 terminals)
    ./gradlew -q runConsumer --args="kitchen"
    ./gradlew -q runConsumer --args="inventory"
    ./gradlew -q runConsumer --args="notification"

## 4. Produce orders
    ./gradlew -q runProducer --args="RESTAURANT-101 Nachiket Pizza,Coke"
    ./gradlew -q runProducer --args="RESTAURANT-102 Aayush Burger,Fries"
Run each a few times: RESTAURANT-101 always prints the same partition (0), RESTAURANT-102 always another (1).

## 5. Replay
Stop kitchen, then:

    docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --group kitchen-service-group --topic restaurant.orders.created --reset-offsets --to-earliest --execute

Start kitchen again: it re-reads every old event. The other groups are unaffected.

## Stop
    docker compose down
