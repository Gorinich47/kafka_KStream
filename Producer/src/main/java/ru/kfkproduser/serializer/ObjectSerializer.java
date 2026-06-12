package ru.kfkproduser.serializer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.common.header.Headers;
import org.apache.kafka.common.serialization.Serializer;
import ru.kfkproduser.model.Order;

import java.io.IOException;
import java.util.Map;

public class ObjectSerializer<T> implements Serializer<T> {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Конфигурация сериализатора
     * @param configs - ассоциативный массив, который заполняем из Properties продюсера
     * @param isKey - true если это ключ, false для значений
     */
    @Override
    public void configure(Map<String, ?> configs, boolean isKey) {
        Serializer.super.configure(configs, isKey);
    }

    /**
     * Это главный метод сериализации, он вызывается для каждого сообщения перед отправкой в брокер
     * он преобразует объект T в байты
     * @param topic топик в который отправляем данные
     * @param data данные сообщения
     * @return
     */
    @Override
    public byte[] serialize(String topic, T data) {
        if(data == null){
            return null;
        }
        // в методе кодируем Объект T в байтовый массив
        try{
            return mapper.writeValueAsBytes(data);
        } catch(IOException e){
            throw new RuntimeException("Ошибка сериализации объекта в топике: " + topic, e);
        }
    }

    @Override
    public byte[] serialize(String topic, Headers headers, T data) {
        if(data == null){
            return null;
        }
        // в методе кодируем Объект T в байтовый массив
        try{
            return mapper.writeValueAsBytes(data);
        } catch(IOException e){
            throw new RuntimeException("Ошибка сериализации объекта в топике: " + topic, e);
        }
    }

    @Override
    public void close() {
        //Serializer.super.close();
    }
}
