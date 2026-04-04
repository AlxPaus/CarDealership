package ru.paus.presentation.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import ru.paus.domain.order.custom.CustomOrder;
import ru.paus.domain.order.stock.InStockOrder;
import ru.paus.presentation.dto.ManagerDTO;
import ru.paus.presentation.dto.OrderDTO;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface OrderMapper {

    @Mapping(target = "clientName", source = "client.username")
    @Mapping(target = "managerName", source = "manager.username")
    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "price", source = "price")
    ManagerDTO.OrderResponse toManagerCustomOrderDto(CustomOrder order);

    @Mapping(target = "clientName", source = "client.username")
    @Mapping(target = "managerName", source = "manager.username")
    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "price", source = "car.basePrice")
    ManagerDTO.OrderResponse toManagerInStockOrderDto(InStockOrder order);

    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "totalPrice", source = "price")
    OrderDTO.Response toClientCustomOrderDto(CustomOrder order);

    @Mapping(target = "carName", expression = "java(order.getCar().getBrand() + \" \" + order.getCar().getModel())")
    @Mapping(target = "status", expression = "java(order.getState().toString())")
    @Mapping(target = "totalPrice", source = "car.basePrice")
    OrderDTO.Response toClientInStockOrderDto(InStockOrder order);
}