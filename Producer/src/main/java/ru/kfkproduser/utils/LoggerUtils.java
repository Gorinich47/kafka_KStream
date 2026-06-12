package ru.kfkproduser.utils;

import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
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
     * Метод записи ошибки в Лог, сообщение и исключение
     * @param producerRecord - сообщение
     * @param exception - ошибка
     */
    public static void toLogError(ProducerRecord<?, ?> producerRecord, Exception exception){
        logger.warn("Отправлено: key={}, value={}",
                producerRecord.key(),
                producerRecord.value(),
                exception);
    }

    /**
     * Метод записи ошибки в Лог, текст ошибки и исключение
     * @param errorMessage - сообщение
     * @param exception - ошибка
     */
    public static void toLogError( String errorMessage, Exception exception ){
        logger.error(errorMessage, exception);
    }

    /**
     * Метод записывает успешную отправку сообщения и его метаданные
     * @param producerRecord - сообщение
     * @param metaData - метаданные о сообщении
     */
    public static void toLogInfo(ProducerRecord<?, ?>  producerRecord, RecordMetadata metaData) {
        logger.info("Отправлено: key={}, value={} metadata (topic={}, partition={}, offset={}, timestamp={})",
                producerRecord.key(),
                producerRecord.value(),
                metaData.topic(),
                metaData.partition(),
                metaData.offset(),
                metaData.timestamp()
        );
    }

    /**
     * Метод записывает успешную отправку сообщения
     * @param producerRecord - сообщение
     */
    public static void toLogInfo(ProducerRecord<?, ?>  producerRecord) {
        logger.info("Sent: {}, value: {}",
                producerRecord.key(),
                producerRecord.value()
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
