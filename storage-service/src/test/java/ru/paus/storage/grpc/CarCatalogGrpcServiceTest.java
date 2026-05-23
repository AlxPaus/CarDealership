package ru.paus.storage.grpc;

import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import ru.paus.grpc.catalog.CarListResponse;
import ru.paus.grpc.catalog.EmptyRequest;
import ru.paus.storage.domain.Car;
import ru.paus.storage.repository.CarRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarCatalogGrpcServiceTest {

    @Mock
    private CarRepository carRepository;

    @Mock
    private StreamObserver<CarListResponse> responseObserver;

    @InjectMocks
    private CarCatalogGrpcService grpcService;

    @Test
    void getAvailableCars_ReturnsMappedList() {

        Car mockCar = new Car("Audi", "A4", 3000000L);
        UUID fakeId = UUID.randomUUID();
        ReflectionTestUtils.setField(mockCar, "id", fakeId);

        when(carRepository.findAll()).thenReturn(List.of(mockCar));
        grpcService.getAvailableCars(EmptyRequest.newBuilder().build(), responseObserver);
        ArgumentCaptor<CarListResponse> responseCaptor = ArgumentCaptor.forClass(CarListResponse.class);
        verify(responseObserver, times(1)).onNext(responseCaptor.capture());
        verify(responseObserver, times(1)).onCompleted();

        CarListResponse capturedResponse = responseCaptor.getValue();
        assertEquals(1, capturedResponse.getCarsCount());
        assertEquals(fakeId.toString(), capturedResponse.getCars(0).getId());
        assertEquals("Audi", capturedResponse.getCars(0).getBrand());
        assertEquals(3000000L, capturedResponse.getCars(0).getBasePrice());
    }
}