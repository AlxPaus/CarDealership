package ru.paus.order.domain.custom;

import ru.paus.common.domain.exceptions.WrongStateException;

public interface CustomOrderState {
    default void approve(CustomOrder order) {
        throw new WrongStateException("Действие 'Подтвердить' недоступно");
    }

    default void waitPayment(CustomOrder order) {
        throw new WrongStateException("Действие 'Ожидать оплату' недоступно");
    }

    default void pay(CustomOrder order) {
        throw new WrongStateException("Действие 'Оплатить' недоступно");
    }

    default void waitDelivery(CustomOrder order) {
        throw new WrongStateException("Действие 'Ожидать доставки' недоступно");
    }

    default void readyForPickup(CustomOrder order) {
        throw new WrongStateException("Действие 'Ждать получения' недоступно");
    }

    default void complete(CustomOrder order) {
        throw new WrongStateException("Действие 'Завершить' недоступно");
    }

    default void cancel(CustomOrder order) {
        throw new WrongStateException("Действие 'Отменить' недоступно");
    }

    default void changeDetail(CustomOrder order) {
        throw new WrongStateException("Действие 'Изменить деталь' недоступно");
    }
}
