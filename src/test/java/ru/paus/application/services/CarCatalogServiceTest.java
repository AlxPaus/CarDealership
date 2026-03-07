package ru.paus.application.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;
import ru.paus.infrastructure.repository.InMemoryCarRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarCatalogServiceTest {
    private CarCatalogService catalogService;

    @BeforeEach
    void setUp() {
        InMemoryCarRepository repository = new InMemoryCarRepository();

        Car car1 = new Car("BMW", "320i", 3000000L);
        car1.addDetail(new Detail(DetailCategory.COLOR, "Black"));
        car1.addDetail(new Detail(DetailCategory.BODY, "Sedan"));

        Car car2 = new Car("Audi", "A4", 2500000L);
        car2.addDetail(new Detail(DetailCategory.COLOR, "White"));
        car2.addDetail(new Detail(DetailCategory.BODY, "Sedan"));

        Car car3 = new Car("BMW", "X5", 7000000L);
        car3.addDetail(new Detail(DetailCategory.COLOR, "Black"));
        car3.addDetail(new Detail(DetailCategory.BODY, "SUV"));

        repository.add(car1);
        repository.add(car2);
        repository.add(car3);

        catalogService = new CarCatalogService(repository);
    }

    @Test
    void filterCarsByBrandAndModel() {
        CarFilter filter = new CarFilter();
        filter.setBrand("BMW");
        filter.setModel("320i");

        List<Car> result = catalogService.filterCars(filter);

        assertEquals(1, result.size());
        assertEquals("BMW", result.getFirst().getBrand());
        assertEquals("320i", result.getFirst().getModel());
    }

    @Test
    void filterCarsByColorAndBodyType() {
        CarFilter filter = new CarFilter();
        filter.setColor("Black");
        filter.setBodyType("Sedan");

        List<Car> result = catalogService.filterCars(filter);

        assertEquals(1, result.size());
        assertEquals("BMW", result.getFirst().getBrand());
        assertEquals("320i", result.getFirst().getModel());
    }

    @Test
    void filterCarsByMaxPrice() {
        CarFilter filter = new CarFilter();
        filter.setMaxPrice(3500000L);

        List<Car> result = catalogService.filterCars(filter);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.getBasePrice() <= 3500000L));
    }

    @Test
    void filterCarsWithNoMatches() {
        CarFilter filter = new CarFilter();
        filter.setBrand("Lada");

        List<Car> result = catalogService.filterCars(filter);

        assertTrue(result.isEmpty());
    }
}