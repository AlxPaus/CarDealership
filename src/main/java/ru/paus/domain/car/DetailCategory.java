package ru.paus.domain.car;


public enum DetailCategory {

    BODY(true, "Кузов"),
    FUEL_TYPE(true, "Тип топлива"),
    ENGINE_POWER(true, "Мощность двигателя"),
    ENGINE_VOLUME(true, "Объем двигателя"),
    TRANSMISSION(true, "КПП"),
    DRIVE_TYPE(true, "Привод"),
    COLOR(true, "Цвет"),
    WHEELS(true, "Колеса"),
    STEERING_WHEEL(true, "Руль"),
    INTERIOR(true, "Интерьер салона");

    private final boolean required;
    private final String name;

    DetailCategory(boolean required, String name) {
        this.required = required;
        this.name = name;
    }

    public boolean isRequired() {
        return required;
    }

    public String getName() {
        return name;
    }
}
