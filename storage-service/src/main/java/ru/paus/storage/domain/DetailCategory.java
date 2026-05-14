package ru.paus.storage.domain;


public enum DetailCategory {

    BODY("Кузов"),
    FUEL_TYPE("Тип топлива"),
    ENGINE_POWER("Мощность двигателя"),
    ENGINE_VOLUME("Объем двигателя"),
    TRANSMISSION("КПП"),
    DRIVE_TYPE("Привод"),
    COLOR("Цвет"),
    WHEELS("Колеса"),
    STEERING_WHEEL("Руль"),
    INTERIOR("Интерьер салона");

    private final String name;

    DetailCategory(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
