package ru.paus.order.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import ru.paus.grpc.catalog.CarCatalogServiceGrpc;
import ru.paus.grpc.catalog.CarListResponse;
import ru.paus.grpc.catalog.CarResponse;
import ru.paus.grpc.catalog.EmptyRequest;

import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CarCatalogGrpcClientTest {

    @Mock
    private CarCatalogServiceGrpc.CarCatalogServiceBlockingStub catalogStub;

    @InjectMocks
    private CarCatalogGrpcClient grpcClient;

    @Test
    void getAvailableCars_Success() {
        CarResponse car = CarResponse.newBuilder()
                .setId("123")
                .setBrand("BMW")
                .setModel("X5")
                .setBasePrice(5000000)
                .setIsAvailableForTestDrive(true)
                .build();

        CarListResponse response = CarListResponse.newBuilder().addCars(car).build();

        when(catalogStub.withDeadlineAfter(anyLong(), any(TimeUnit.class))).thenReturn(catalogStub);
        when(catalogStub.getAvailableCars(any(EmptyRequest.class))).thenReturn(response);

        List<Map<String, Object>> result = grpcClient.getAvailableCars();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("BMW", result.get(0).get("brand"));
    }

    @Test
    void getAvailableCars_ServiceUnavailable() {
        when(catalogStub.withDeadlineAfter(anyLong(), any(TimeUnit.class))).thenReturn(catalogStub);
        when(catalogStub.getAvailableCars(any(EmptyRequest.class)))
                .thenThrow(new StatusRuntimeException(Status.UNAVAILABLE));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> grpcClient.getAvailableCars());

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }

    @Test
    void getAvailableCars_TimeoutExceeded() {
        when(catalogStub.withDeadlineAfter(anyLong(), any(TimeUnit.class))).thenReturn(catalogStub);
        when(catalogStub.getAvailableCars(any(EmptyRequest.class)))
                .thenThrow(new StatusRuntimeException(Status.DEADLINE_EXCEEDED));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> grpcClient.getAvailableCars());

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatusCode());
    }
}