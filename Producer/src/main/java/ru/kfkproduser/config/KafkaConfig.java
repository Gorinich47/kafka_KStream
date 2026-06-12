package ru.kfkproduser.config;

import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import ru.kfkproduser.serializer.ObjectSerializer;

import java.util.Properties;

public class KafkaConfig{
    /* Имя топика в который будут отправляться сообщения */
    public static final String TOPIC_NAME = "shop_orders";
    private static final String BOOTSTRAP_SERVERS = "localhost:9093";

    private KafkaConfig(){
    }

//    создаем статический метод возвращающий конфигурацию для продюсера Kafka
    public static Properties getProducerConfig(){
        Properties properties = new Properties();
        // устанавливаем адреса кафка брокеров для подключения
        properties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, BOOTSTRAP_SERVERS);
        //acks гарантию доставки all- Продюсеру будет ждать от всех партиций, включая реплики
        properties.put(ProducerConfig.ACKS_CONFIG, "all");

        // Установили класс для сериализации ключей сообщений (String -> byte[])
        properties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        // Установили класса сириaлизации значений
        properties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ObjectSerializer.class.getName());

        return properties;
    }
}
