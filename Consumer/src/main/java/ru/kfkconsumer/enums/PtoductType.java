package ru.kfkconsumer.enums;

public enum PtoductType implements ITitleEnums{

    ELECTRONICS("electronics"),
    CLOTHES("clothes"),
    BOOKS("books");

    private final String title;
    PtoductType(String title){
        this.title = title;
    }

    public String getTitle() {
        return title;
    }
}
