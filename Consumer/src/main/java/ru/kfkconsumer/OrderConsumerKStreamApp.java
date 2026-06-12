package ru.kfkconsumer;

import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.serialization.Serializer;
import org.apache.kafka.streams.KafkaStreams;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.processor.api.FixedKeyProcessor;
import org.apache.kafka.streams.processor.api.FixedKeyProcessorContext;
import org.apache.kafka.streams.processor.api.FixedKeyRecord;
import ru.kfkconsumer.config.KafkaConfig;
import ru.kfkconsumer.config.KafkaStreamConfig;
import ru.kfkconsumer.deserializer.ObjectDeserializer;
import ru.kfkconsumer.enums.Status;
import ru.kfkconsumer.model.Order;
import ru.kfkconsumer.serializer.ObjectSerializer;

import java.time.Duration;

import static ru.kfkconsumer.utils.LoggerUtils.toLogInfo;

/**
 * Потребитель данных из кафки
 */
public class OrderConsumerKStreamApp {

    public static void main(String[] args) {

        // 1. Создаем Serde для класса Order (используем ObjectDeserializer)
        Serializer<Order> orderSerializer = new ObjectSerializer<>(); // Ваш ранее созданный сериализатор
        Deserializer<Order> orderDeserializer = new ObjectDeserializer<>(Order.class);
        var orderSerde = Serdes.serdeFrom(orderSerializer, orderDeserializer);

        // 2. Создаём стрим
        StreamsBuilder builder = new StreamsBuilder();

        // 3. Читаем поток заказов из топика
        KStream<String, Order> orderStream = builder.stream(
                KafkaConfig.TOPIC_NAME,
                Consumed.with(Serdes.String(), orderSerde)
        );

        // 4. Фильтрует входящие сообщения
        KStream<String, Order> filterStepStream = orderStream.filter((key, order) ->
                (order.getPrice() * order.getQuantity() > 50000) || (order.getStatus() == Status.NEW)
        );

        // 5. Логируем вообще фильтрованные заказы
        // Нашёл как получить метаданные, но пришлось обновиться до 4.0.0 версии kafka-client
        KStream<String, Order> LoggStepStream = filterStepStream.processValues(() ->
                new FixedKeyProcessor<String, Order, Order>() {
                    // Объявляем контекст, типизированный под KIn, VIn
                    private FixedKeyProcessorContext<String, Order> context;

                    @Override
                    public void init(FixedKeyProcessorContext<String, Order> context) {
                        // Сохраняем контекст, предоставленный средой выполнения Kafka 4.0
                        this.context = context;
                    }

                    @Override
                    public void process(FixedKeyRecord<String, Order> record) {
                        Order order = record.value();
                        var recordMetadata  = context.recordMetadata().orElse(null); // Получаем метаданные из контекста Kafka

                        // Безопасно извлекаем параметры (если метаданные по какой-то причине пусты, ставим дефолт)
                        String topic = (recordMetadata != null) ? recordMetadata.topic() : "unknown";
                        int partition = (recordMetadata != null) ? recordMetadata.partition() : -1;
                        long offset = (recordMetadata != null) ? recordMetadata.offset() : -1;


                        // Логируем со ВСЕМИ параметрами, как вы хотели в обычном Consumer:
                        toLogInfo("topic={}, partition={}, offset={}, key={} value={}",
                                topic,
                                partition,
                                offset,
                                record.key(),
                                order
                        );

                        /// Пробрасываем текущую запись дальше по топологии стрима
                        context.forward(record);
                    }
                }
        );

        // 6. Подсчет статистики по категориям
        // Группируем по категории (ключ) и считаем количество,
        // используя MATERIALIZED (Создает локальное хранилище состояний)
        // данные будут доступны после перезапуска stream
        LoggStepStream
                .groupBy((key, order) -> key,
                        Grouped.with(Serdes.String(), orderSerde))
                .count(Materialized.as("orders-count-by-category"))
                .toStream()
                .peek((category, count) ->
                        toLogInfo("Статистика - Категория: {}, Количество отфильтрованных заказов: {}", category, count)
                );

//        // 7. Сборка и запуск
        KafkaStreams streams = new KafkaStreams(builder.build(), KafkaStreamConfig.getStreamConfig());
        streams.start();

        // 8. Закрытие при остановке приложения
        Runtime.getRuntime().addShutdownHook(new Thread(streams::close));

    }
}
