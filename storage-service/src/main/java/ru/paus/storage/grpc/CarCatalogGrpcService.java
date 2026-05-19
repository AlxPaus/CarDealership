package ru.paus.storage.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;
import ru.paus.grpc.catalog.*;
import ru.paus.storage.domain.Car;
import ru.paus.storage.repository.CarRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@GrpcService
@RequiredArgsConstructor
public class CarCatalogGrpcService extends CarCatalogServiceGrpc.CarCatalogServiceImplBase {

    private final CarRepository carRepository;

    @Override
    public void getAvailableCars(EmptyRequest request, StreamObserver<CarListResponse> responseObserver) {
        log.info("gRPC Request: Запрошен список всех доступных автомобилей");
        List<Car> cars = carRepository.findAll();

        List<CarResponse> carResponses = cars.stream()
                .map(this::mapToCarResponse)
                .collect(Collectors.toList());

        CarListResponse response = CarListResponse.newBuilder()
                .addAllCars(carResponses)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();

    }

    @Override
    public void getCarById(CarIdRequest request, StreamObserver<CarResponse> responseObserver) {
        log.info("gRPC Request: Запрошен автомобиль с ID {}", request.getId());
        try {
            UUID carId = UUID.fromString(request.getId());

            carRepository.findById(carId).ifPresentOrElse(
                    car -> {
                        responseObserver.onNext(mapToCarResponse(car));
                        responseObserver.onCompleted();
                    },
                    () -> responseObserver.onError(Status.NOT_FOUND
                            .withDescription("Автомобиль с ID " + request.getId() + " не найден")
                            .asRuntimeException())
            );
        } catch (IllegalArgumentException e) {
            responseObserver.onError(Status.INVALID_ARGUMENT
                    .withDescription("Неверный формат ID: " + request.getId())
                    .asRuntimeException());
        }
    }

    private CarResponse mapToCarResponse(Car car) {
        return CarResponse.newBuilder()
                .setId(car.getId().toString())
                .setBrand(car.getBrand())
                .setModel(car.getModel())
                .setBasePrice(car.getBasePrice())
                .setIsAvailableForTestDrive(car.isAvailableForTestDrive())
                .build();
    }
}