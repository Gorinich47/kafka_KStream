package ru.kfkproduser;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import ru.kfkproduser.config.KafkaConfig;
import ru.kfkproduser.enums.PtoductType;
import ru.kfkproduser.model.Order;
import ru.kfkproduser.utils.DemoUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Random;

import static ru.kfkproduser.utils.EnumUtils.getRandomValue;
import static ru.kfkproduser.utils.LoggerUtils.toLogError;
import static ru.kfkproduser.utils.LoggerUtils.toLogInfo;


/**
 * Поставщик данных, асинхронный вызов Callback.
 *
 */
public class OrderProducerApp {

    private static final int MAX_MSG = 10;
    private static final Random RANDOM = new Random();
    /**
     * Генерация уникального идентификатора транзакции
     * @return
     */
    private static String generateIdTransaction(){
        return "TR_N_"+System.currentTimeMillis() +"_"+ RANDOM.nextInt(1000);
    }

    public static void main(String[] args) {
        // Создаём экземпляр KafkaProducer с указанной конфигурацией
        // Параметры <String, String> означают, что ключ и значение будут являться строками
        try (KafkaProducer<String, Order> producer = new KafkaProducer<>(KafkaConfig.getProducerConfig())){
            for (int i=0; i<MAX_MSG; i++) {

                toLogInfo("Система формирования заявок запущена!");
                toLogInfo("Дата операции: {} ", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)); // текущее время

                // получим тип заказа electronics, clothes или books
                PtoductType ptoductType = getRandomValue(PtoductType.class);
                String key = ptoductType.getTitle();
                Order val = DemoUtils.CreateObject.create(ptoductType);

                // Каждое сообщение класса это ProducerRecord
                ProducerRecord<String,Order> producerRec = new ProducerRecord<>(
                        KafkaConfig.TOPIC_NAME,
                        key,
                        val
                );

                // отправка сообщения в топик
                // send возвращает объект Future<RecordMetadata> - это асинхронный вызов
                // CALLBACK - асинхронная обработка результата
                producer.send(producerRec, (md, ex) ->{

                    if(ex != null){
                        toLogError(producerRec,
                                ex);
                    } else {
                        // запишем в лог отправку сообщения
                        toLogInfo(producerRec, md);
                    }
                });

                Thread.sleep(2); //с интервалом в 2 секунды

            }
            toLogInfo("Все заказы успешно переданы");
        } catch(Exception e) {
            toLogError("Ошибка при отправке сообщений в кафку",e);
            Thread.currentThread().interrupt(); // разрываем соединение
        }
    }
}
