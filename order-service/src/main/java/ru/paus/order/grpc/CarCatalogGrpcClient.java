package ru.paus.order.grpc;

import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import ru.paus.grpc.catalog.CarCatalogServiceGrpc;
import ru.paus.grpc.catalog.CarIdRequest;
import ru.paus.grpc.catalog.CarListResponse;
import ru.paus.grpc.catalog.CarResponse;
import ru.paus.grpc.catalog.EmptyRequest;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CarCatalogGrpcClient {

    @GrpcClient("storage-grpc-server")
    private CarCatalogServiceGrpc.CarCatalogServiceBlockingStub catalogStub;

    public List<Map<String, Object>> getAvailableCars() {
        log.info("Отправка gRPC запроса на получение всех автомобилей");
        try {
            CarListResponse response = catalogStub
                    .withDeadlineAfter(3, TimeUnit.SECONDS)
                    .getAvailableCars(EmptyRequest.newBuilder().build());

            log.info("Успешно получен список автомобилей от StorageService");
            return response.getCarsList().stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());

        } catch (StatusRuntimeException e) {
            log.error("Ошибка при вызове getAvailableCars: {}", e.getStatus());
            handleGrpcError(e);
            return null;
        }
    }

    public Map<String, Object> getCarById(String id) {
        log.info("Отправка gRPC запроса на полчение автомобиля с id: {}", id);
        try {
            CarResponse response = catalogStub
                    .withDeadlineAfter(3, TimeUnit.SECONDS)
                    .getCarById(CarIdRequest.newBuilder().setId(id).build());
            log.info("Успешно получен автомобиль с id: {}", id);
            return mapToDto(response);
        } catch (StatusRuntimeException e) {
            log.error("Ошибка при вызове getCarById: {}", e.getStatus());
            handleGrpcError(e);
            return null;
        }
    }

    private void handleGrpcError(StatusRuntimeException e) {
        switch (e.getStatus().getCode()) {
            case UNAVAILABLE:
            case DEADLINE_EXCEEDED:
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "StorageService временно недоступен");
            case NOT_FOUND:
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getStatus().getDescription());
            case INVALID_ARGUMENT:
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getStatus().getDescription());
            default:
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Внутренняя ошибка при обращении к складу");
        }
    }

    private Map<String, Object> mapToDto(CarResponse response) {
        return Map.of(
                "id", response.getId(),
                "brand", response.getBrand(),
                "model", response.getModel(),
                "basePrice", response.getBasePrice(),
                "availableForTestDrive", response.getIsAvailableForTestDrive()
        );
    }
}