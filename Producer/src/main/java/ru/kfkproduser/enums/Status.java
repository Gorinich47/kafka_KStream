package ru.kfkproduser.enums;

public enum Status implements ITitleEnums {
    NEW("Новый заказ"),
    IN_PROGRESS ("Заказ в обработке"),
     COMPLETED("Выполнен");

    private final String title;
    Status (String title){
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
