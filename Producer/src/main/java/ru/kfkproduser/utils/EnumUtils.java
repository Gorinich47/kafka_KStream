package ru.kfkproduser.utils;

import ru.kfkproduser.enums.ITitleEnums;

import java.util.Random;

public class EnumUtils {

    private static final Random RANDOM = new Random();

    // Универсальный generic-метод для любого Enum
    public static <T extends Enum<?>> T getRandomValue(Class<T> enumClass) {
        T[] values = enumClass.getEnumConstants();
        return values[RANDOM.nextInt(values.length)];
    }

    // Универсальный generic-метод для любого Enum
    public static <T extends Enum<?>> T getValue(Class<T> enumClass, int count) {
        T[] values = enumClass.getEnumConstants();
        if (count > values.length){
            throw new IllegalArgumentException("Количество должно быть меньше или равно числу "+(values.length-1));
        }
        return values[count];
    }

    // Универсальный generic-метод для любого Enum возврат title
    public static <T extends Enum<T> & ITitleEnums> String getRandomTitle(Class<T> enumClass) {
        T[] values = enumClass.getEnumConstants();
        return values[RANDOM.nextInt(values.length)].getTitle();
    }

    // Универсальный generic-метод для любого Enum возврат title по индексу
    public static <T extends Enum<T> & ITitleEnums> String getTitle(Class<T> enumClass, int count) {
        T[] values = enumClass.getEnumConstants();
        if (count > values.length){
            throw new IllegalArgumentException("Количество должно быть меньше или равно числу "+(values.length-1));
        }
        return values[count].getTitle();
    }
}