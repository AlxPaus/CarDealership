package ru.paus.domain.order.stock;

import ru.paus.domain.exceptions.WrongStateException;
import ru.paus.domain.order.custom.CustomOrder;

public interface InStockOrderState {
    default void approve(InStockOrder order) {
        throw new WrongStateException("Действие 'Подтвердить' недоступно");
    }

    default void waitPayment(InStockOrder order) {
        throw new WrongStateException("Действие 'Ожидать оплату' недоступно");
    }

    default void pay(InStockOrder order) {
        throw new WrongStateException("Действие 'Оплатить' недоступно");
    }

    default void readyForPickup(InStockOrder order) {
        throw new WrongStateException("Действие 'Ждать получения' недоступно");
    }

    default void complete(InStockOrder order) {
        throw new WrongStateException("Действие 'Завершить' недоступно");
    }

    default void cancel(InStockOrder order) {
        throw new WrongStateException("Действие 'Отменить' недоступно");
    }

    default void changeDetail(InStockOrder order) {
        throw new WrongStateException("Действие 'Изменить деталь' недоступно");
    }
}
