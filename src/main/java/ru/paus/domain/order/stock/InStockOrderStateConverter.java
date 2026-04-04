package ru.paus.domain.order.stock;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class InStockOrderStateConverter implements AttributeConverter<InStockOrderState, String> {

    @Override
    public String convertToDatabaseColumn(InStockOrderState attribute) {
        if (attribute == null) {
            return null;
        }
        for (InStockStateEnum stateEnum : InStockStateEnum.values()) {
            if (stateEnum.getState().getClass().equals(attribute.getClass())) {
                return stateEnum.name();
            }
        }
        throw new IllegalArgumentException("Unknown state: " + attribute.getClass());
    }

    @Override
    public InStockOrderState convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        return InStockStateEnum.valueOf(dbData).getState();
    }
}
