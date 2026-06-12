package ru.kfkproduser.utils;

import ru.kfkproduser.enums.PtoductType;
import ru.kfkproduser.enums.Status;
import ru.kfkproduser.model.Order;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static ru.kfkproduser.utils.LoggerUtils.toLogError;

public class DemoUtils {

    // рандомайзер
    private static final Random RANDOM = new Random();
    // генератор ID
    private static final AtomicInteger idGenerator = new AtomicInteger(0);

    static public class FIO {

        // списки для генерации ФИО
        private static List<String> listNamesMale;
        private static List<String> listNamesFemale;
        private static List<String> listSurnamesMale;
        private static List<String> listSurnamesFemale;
        private static List<String> listPatronymicsMale;
        private static List<String> listPatronymicsFemale;


        // Статические блок инициализации
        static {
            // 1. Загружаем базовые списки имен и фамилии
            listNamesMale = loadFioList("male_names_rus");
            listNamesFemale = loadFioList("female_names_rus");
            listSurnamesMale = loadFioList("male_surnames_rus");

            // 2. Генерируем фамилии и отчества один раз при старте
            listSurnamesFemale = generateFemaleSurnames(listSurnamesMale);
            listPatronymicsMale = generatePatronymics(listNamesMale, true);
            listPatronymicsFemale = generatePatronymics(listNamesMale, false);
        }

        public static List<String> loadFioList(String fileName) {

            // Получаем InputStream через ClassLoader текущего потока
            InputStream inputStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream("fio_list/" + fileName + ".txt");

            // 1. Проверка на существование файла
            if (inputStream == null) {
                toLogError("Файл не найден", new RuntimeException());
                return Collections.emptyList();
            }

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {

                List<String> lines = reader.lines()
                        .map(String::trim)
                        .filter(line -> !line.isEmpty()) // Игнорируем пустые строки
                        .collect(Collectors.toList());

                // 2. Проверка на пустоту контента
                if (lines.isEmpty()) {
                    toLogError("Файл пуст", new RuntimeException());
                    return Collections.emptyList();
                }

                return lines;

            } catch (Exception e) {
                // log.error("Ошибка при чтении файла", e);
                return Collections.emptyList();
            }
        }

        static String randomName(int type, boolean isMale) {

            List<String> names = switch (type) {
                case 1 -> (isMale ? listSurnamesMale : listSurnamesFemale);
                case 2 -> (isMale ? listNamesMale : listNamesFemale);
                case 3 -> (isMale ? listPatronymicsMale : listPatronymicsFemale);
                default -> new ArrayList<>();
            };

            return names.get(RANDOM.nextInt(names.size() - 1));
        }

        public static Date randomDate() {
            int yearRnd = RANDOM.nextInt(1926, 2016);
            int monthRnd = RANDOM.nextInt(1, 13);
            int dayRnd = RANDOM.nextInt(1, YearMonth.of(yearRnd, monthRnd).lengthOfMonth() + 1);

            return Date.valueOf(LocalDate.of(yearRnd, monthRnd, dayRnd));
        }

        public static String randomEmail(String firstName, String lastName) {

            String[] DOMAINS = {
                    "gmail.com", "yahoo.com", "hotmail.com", "mail.ru",
                    "yandex.ru", "bk.ru", "list.ru", "inbox.ru"
            };

            String domain = DOMAINS[RANDOM.nextInt(DOMAINS.length)];
            String separator = RANDOM.nextBoolean() ? "." : "_";
            // Транслитерация кириллицы в латиницу

            String latinFirstName = transliterate(firstName);
            String latinLastName = transliterate(lastName);

            String namePart = latinFirstName.toLowerCase(); // + separator + latinLastName.toLowerCase();

            // С вероятностью 20% добавляем случайные цифры
            //if (random.nextDouble() < 0.8) {
            int number = RANDOM.nextInt(99999) + 1;
                namePart += number;
            //}

            return String.format("%s@%s", namePart, domain);
        }

        public static String randomFIO(){
            boolean isMale = RANDOM.nextBoolean();
            return String.format("%s %s %s %td.%4$tm.%4$tY",
                    randomName(1, isMale),
                    randomName(2, isMale),
                    randomName(3, isMale),
                    randomDate()

            );
        }

        /*
        public static Client randomClient() {

            boolean isMale = random.nextBoolean();
            String fam = randomName(1, isMale);
            String im = randomName(2, isMale);
            String ot = randomName(3, isMale);
            Date dateOfBirth = randomDate();
            String phoneNumber = randomPhoneNumber();
            String Email = randomEmail(fam, im);
            String Address = randomAddress();

            Client client = Client.builder()
                    .lastName(fam)
                    .firstName(im)
                    .patronymic(ot)
                    .birthDate(dateOfBirth)
                    .phoneNumber(phoneNumber)
                    .emailAddress(Email)
                    .address(Address)
                    .comment("")
                    .build();

            return client;

        }
        */


        public static String randomPhoneNumber() {

            return String.format("+7 (9%d%d) %d-%d-%d",
                    RANDOM.nextInt(10), RANDOM.nextInt(10),
                    RANDOM.nextInt(900) + 100,
                    RANDOM.nextInt(90) + 10,
                    RANDOM.nextInt(90) + 10);
        }

        public static String randomAddress() {
            String[] streets = {
                    "Ленина", "Гагарина", "Пушкина", "Лермонтова", "Толстого",
                    "Чехова", "Достоевского", "Тургенева", "Горького", "Маяковского",
                    "Жукова", "Кутузова", "Суворова", "Бауманская", "Новослободская",
                    "Профсоюзная", "Варшавское", "Ленинградский", "Юдина", "Кима",
                    "Комсомольский", "Щелковское", "Новая", "Первая", "Универсальная",
                    "Центральная", "Крестьянская", "Загородная", "Зеленая", "Петра первого",
                    "Юбилейная", "Советская", "Кирова", "Шоссейная", "Болотная", "Грибоедова",
                    "Невский", "Смоленская", "Рязанская", "Новгородская", "Ярославская",
                    "Грибной", "Большое Село"
            };
            String[] types = {
                    "ул.", "пер.", "пр-кт", "ш.", "б-р."
            };

            String streetType = types[RANDOM.nextInt(types.length)];
            String streetName = streets[RANDOM.nextInt(streets.length)];
            int houseNumber = RANDOM.nextInt(200) + 1;

            return String.format("г. Москва, %s %s, д. %d",
                    streetType, streetName, houseNumber);

        }

        private static List<String> generateFemaleSurnames(List<String> maleSurnames) {
            return maleSurnames.stream().map(fam -> {
                if (fam.endsWith("ый") || fam.endsWith("ий")) return fam.substring(0, fam.length() - 2).concat("ая");
                if (fam.matches(".*(ов|ев|ин|ын)$")) return fam.concat("а");
                return fam;
            }).toList();
        }

        public static String transliterate(String cyrillic) {
            Map<Character, String> map = new HashMap<>();
            map.put('а', "a");
            map.put('б', "b");
            map.put('в', "v");
            map.put('г', "g");
            map.put('д', "d");
            map.put('е', "e");
            map.put('ё', "yo");
            map.put('ж', "zh");
            map.put('з', "z");
            map.put('и', "i");
            map.put('й', "y");
            map.put('к', "k");
            map.put('л', "l");
            map.put('м', "m");
            map.put('н', "n");
            map.put('о', "o");
            map.put('п', "p");
            map.put('р', "r");
            map.put('с', "s");
            map.put('т', "t");
            map.put('у', "u");
            map.put('ф', "f");
            map.put('х', "h");
            map.put('ц', "ts");
            map.put('ч', "ch");
            map.put('ш', "sh");
            map.put('щ', "sch");
            map.put('ъ', "");
            map.put('ы', "y");
            map.put('ь', "");
            map.put('э', "e");
            map.put('ю', "yu");
            map.put('я', "ya");

            StringBuilder result = new StringBuilder();
            for (char c : cyrillic.toLowerCase().toCharArray()) {
                if (map.containsKey(c)) {
                    result.append(map.get(c));
                } else if (Character.isLetterOrDigit(c)) {
                    result.append(c);
                }
            }
            return result.toString();
        }

        private static List<String> generatePatronymics(List<String> maleNames, boolean isMale) {
            return maleNames.stream().map(name -> {
                if (name.endsWith("ий")) return name.substring(0, name.length() - 2).concat(isMale ? "ьевич" : "ьевна");
                if (name.endsWith("й")) return name.substring(0, name.length() - 1).concat(isMale ? "евич" : "евна");
                return name.concat(isMale ? "ович" : "овна");
            }).toList();
        }
    }

    static public class Product{


        static String[] Title1 = {"АКБ", "Блок питания", "Компьютер", "Клавиатура", "Монитор", "Мышь компьютерная", "Ноутбук", "Планшетный ПК","Принтер", "Смартфон", "Телефон" };
        static String[] Title2 = {"Брюки", "Джинсы", "Рубашка", "Куртка", "Шорты", "Футболка", "Платье", "Свитер","Юбка"};

        public static String random_electronics(){
            return Title1[RANDOM.nextInt(Title1.length)];
        }

        public static String random_clothes(){
            return Title2[RANDOM.nextInt(Title2.length)];
        }

        public static String random_books(){
            return String.format("Книга №%d", RANDOM.nextInt(127));
        }

    }

    static public class CreateObject{


        /**
         * Создадим Order
         *
         * @return Order случайный объект
         */
        public static Order create(PtoductType type) {

            String product = switch (type){
                case PtoductType.ELECTRONICS -> Product.random_electronics();
                case PtoductType.CLOTHES -> Product.random_clothes();
                case PtoductType.BOOKS-> Product.random_books();
                default -> Product.random_books();
            };

            return new Order(
                    idGenerator.incrementAndGet(),  /*"order_id" : 12345,*/
                    FIO.randomFIO(),                /*"customer": "Иванов Иван",*/
                    product,                        /*"product": "Ноутбук",*/
                    RANDOM.nextInt(5),        /*"quantity": 1,*/
                    RANDOM.nextInt(100000),      /*"price": 75000,*/
                    EnumUtils.getRandomValue(Status.class) /* "status": "NEW"*/
            );

        }

    }
}
