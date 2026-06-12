package ru.kfkconsumer.utils;

import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Класс для логирования
 */
public final class LoggerUtils {
    // создаём логер
    private static final Logger logger = LoggerFactory.getLogger(LoggerUtils.class);

    // приватная конструктор
    private LoggerUtils(){
    }

    /**
     * Метод записывает успешное получение сообщения и его метаданные
     * @param consumerRecord - сообщение
     */
    public static void toLogInfo(ConsumerRecord<?, ?>  consumerRecord) {
        logger.info("topic={}, partition={}, offset={}, key={} value={}",
                consumerRecord.topic(),
                consumerRecord.partition(),
                consumerRecord.offset(),
                consumerRecord.key(),
                consumerRecord.value()
        );
    }

    /**
     * Метод записывающий информацию в лог
     * @param message - текст сообщения для записи
     */
    public static void toLogInfo(String message){
        logger.info(message);
    }

    public static void toLogInfo(String format, Object arg1, Object arg2){
        logger.info(format, arg1, arg2);
    };
    public static void toLogInfo(String format, Object... arguments){
        logger.info(format, arguments);
    };
}
