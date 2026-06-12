package ru.kfkconsumer;

import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import ru.kfkconsumer.config.KafkaConfig;
import ru.kfkconsumer.deserializer.ObjectDeserializer;
import ru.kfkconsumer.enums.Status;
import ru.kfkconsumer.model.Order;

import java.time.Duration;
import java.util.*;

import static ru.kfkconsumer.utils.LoggerUtils.*;

/**
 * Потребитель данных из кафки
 */
public class OrderConsumerApp {

    private static final Duration DURATION_10_MILLISECONDS = Duration.ofMillis(10);

    public static void main(String[] args) {
        var valueDeserializer = new ObjectDeserializer<>(Order.class);
        KafkaConsumer<String, Order> consumer = new KafkaConsumer<>(
                KafkaConfig.getConsumerConfig(), // Установленные в конфиге параметры
                new StringDeserializer(), // Десериализатор ключей
                valueDeserializer //Дезириалиазация значений
        );

        try(consumer){
            // Подписались на топик из конфиг файла
            //1. Читает сообщения из топика shop_orders
            consumer.subscribe(Collections.singletonList(KafkaConfig.TOPIC_NAME));
            while (true){
                // Опрашиваем Кафку о наличии новых сообщений
                ConsumerRecords<String, Order> consumerRecords = consumer.poll(DURATION_10_MILLISECONDS);
                // Итерации по всем полученным сообщениям в текущем пакете

                List<Order> orders=new ArrayList<>();
                int count = 0;
                int summ = 0;
                Map<String, Integer> group = new HashMap<>();

                for (var record :  consumerRecords ) {
                    Order order = record.value();
                    // 2. Фильтрует заказы и выводит только те, у которых: Сумма заказа (quantity * price) больше 50000 ИЛИ статус "NEW"
                    if(order.getPrice() * order.getQuantity()>50000 || order.getStatus()==Status.NEW){
                        toLogInfo("topic={}, partition={}, offset={}, key={} value={}",
                                record.topic(),
                                record.partition(),
                                record.offset(),
                                record.key(),
                                record.value()
                        );
                        // Статистика
                        group.merge(record.key(), (order.getPrice()*order.getQuantity()), Integer::sum);
                        count++;
                        summ += order.getPrice()*order.getQuantity();
                    }
                }
                if (count>0) {
                    // 3. Подсчитывает статистику:
                    // o Общее количество полученных заказов
                    toLogInfo("Общее количество полученных заказов {}", count);
                    //o Количество заказов по каждой категории (электроника, одежда, книги)
                    toLogInfo("Статистика по группам {}", group);
                    //o Общую сумму всех заказов
                    toLogInfo("Общая сумма полученных заказов {}", summ);
                }
            }
        }
    }
}
