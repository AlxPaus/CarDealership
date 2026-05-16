package ru.paus.order.presentation.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import ru.paus.order.domain.custom.CustomOrder;
import ru.paus.order.domain.custom.CustomOrderState;
import ru.paus.order.domain.stock.InStockOrder;
import ru.paus.order.domain.stock.InStockOrderState;
import ru.paus.order.presentation.dto.ManagerDTO;
import ru.paus.order.presentation.dto.OrderDTO;

@Mapper(componentModel = "spring")
public interface OrderMapper {

    @Mapping(source = "client.username", target = "clientName")
    @Mapping(source = "manager.username", target = "managerName")
    @Mapping(source = "state", target = "status")
    @Mapping(target = "carName", ignore = true)
    @Mapping(target = "price", ignore = true)
    ManagerDTO.OrderResponse toManagerCustomOrderDto(CustomOrder order);

    @Mapping(source = "client.username", target = "clientName")
    @Mapping(source = "manager.username", target = "managerName")
    @Mapping(source = "state", target = "status")
    @Mapping(target = "carName", ignore = true)
    @Mapping(target = "price", ignore = true)
    ManagerDTO.OrderResponse toManagerInStockOrderDto(InStockOrder order);

    @Mapping(source = "state", target = "status")
    @Mapping(target = "carName", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    OrderDTO.Response toClientCustomOrderDto(CustomOrder order);

    @Mapping(source = "state", target = "status")
    @Mapping(target = "carName", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    OrderDTO.Response toClientInStockOrderDto(InStockOrder order);


    default String map(CustomOrderState state) {
        if (state == null) {
            return null;
        }
        return state.getClass().getSimpleName();
    }

    default String map(InStockOrderState state) {
        if (state == null) {
            return null;
        }
        return state.getClass().getSimpleName();
    }
}