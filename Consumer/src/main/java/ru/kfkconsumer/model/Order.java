package ru.kfkconsumer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.kfkconsumer.enums.Status;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    private int order_id; //    "order_id" : 12345,
    private String customer;//  "customer": "Иванов Иван",
    private String product;//   "product": "Ноутбук",
    private int quantity;//     "quantity": 1, // Количество
    private int price;//        "price": 75000,
    private Status status; //   "status": "NEW"

}
