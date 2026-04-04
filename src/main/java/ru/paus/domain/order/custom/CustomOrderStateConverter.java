package ru.paus.domain.order.custom;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class CustomOrderStateConverter implements AttributeConverter<CustomOrderState, String> {

    @Override
    public String convertToDatabaseColumn(CustomOrderState attribute) {
        if (attribute == null) {
            return null;
        }
        for (CustomStateEnum stateEnum : CustomStateEnum.values()) {
            if (stateEnum.getState().getClass().equals(attribute.getClass())) {
                return stateEnum.name();
            }
        }
        throw new IllegalArgumentException("Unknown state: " + attribute.getClass());
    }

    @Override
    public CustomOrderState convertToEntityAttribute(String dbData) {
        if (dbData == null) return null;
        return CustomStateEnum.valueOf(dbData).getState();
    }
}