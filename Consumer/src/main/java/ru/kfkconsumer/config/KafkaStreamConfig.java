package ru.kfkconsumer.config;

import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsConfig;

import java.util.Properties;

public class KafkaStreamConfig {

    private KafkaStreamConfig(){
    }

    //    создаем статический метод возвращающий конфигурацию для продюсера Kafka
    public static Properties getStreamConfig() {
        Properties properties = new Properties();
        properties.put(StreamsConfig.APPLICATION_ID_CONFIG, "order-stream-processor-v1");
        properties.put(StreamsConfig.BOOTSTRAP_SERVERS_CONFIG, KafkaConfig.getConsumerConfig().get("bootstrap.servers"));
        properties.put(StreamsConfig.DEFAULT_KEY_SERDE_CLASS_CONFIG, Serdes.String().getClass().getName());
        return properties;
    }
}
