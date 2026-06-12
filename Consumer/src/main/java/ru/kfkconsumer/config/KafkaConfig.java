package ru.kfkconsumer.config;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.streams.StreamsConfig;
import ru.kfkconsumer.deserializer.ObjectDeserializer;
import ru.kfkconsumer.model.Order;

import java.util.Properties;

public class KafkaConfig {
    /* Имя топика в который будут отправляться сообщения */
    public static final String TOPIC_NAME = "shop_orders";
    private static final String BOOTSTRAP_SERVERS = "localhost:9093";
    private static final String GROUP_ID="my-consumer-group";


    private KafkaConfig(){
    }

    //    создаем статический метод возвращающий конфигурацию для продюсера Kafka
    public static Properties getConsumerConfig(){
        Properties properties = new Properties();
        // устанавливаем адреса кафка брокеров для подключения
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
        // регистрация группы слушателей
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, GROUP_ID);

        // Можно указать в конструкторе KafkaConsumer Десериализатор ключа и значения
        // Установили класс для десериализации ключей сообщений (byte[] -> String)
        //properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        // Установили класс десирилизации значений, ObjectDeserializer с конструктором, что бы передать тип класса
        //var valueDeserializer = new ObjectDeserializer<>(Order.class);
        //properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ObjectDeserializer.class.getName());
        /*
         * Разные настройки можно посмотреть тут:
         */

        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "order-stream-processor-v1");
        //properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaConfig.getConsumerConfig().get("bootstrap.servers"));
        //properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass().getName());

        //Управление поведением получателя данных при первом подключении к топику иои при потере сохранения смещения
        // earliest - считываем сообщение с самого начала топика
        // latest - считываем сообщения с самого последнего доступного смещения
        // none - если нет ни одного доступного смещения, то выбрашиваем исключение
        // error - будет ошибка если нет доступного смещения (offset)
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG,"earliest");

        return properties;
    }
}
