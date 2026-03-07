package ru.paus.infrastructure.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryDetailRepositoryTest {

    private InMemoryDetailRepository repository;
    private Detail detail1;
    private Detail detail2;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDetailRepository();
        detail1 = new Detail(DetailCategory.WHEELS, "19'' M-Sport");
        detail2 = new Detail(DetailCategory.COLOR, "Black Metallic");
    }

    @Test
    void addAndFindDetail() {
        repository.add(detail1);

        Optional<Detail> foundDetail = repository.findDetail(detail1.getId());

        assertTrue(foundDetail.isPresent());
        assertEquals(detail1, foundDetail.get());
    }

    @Test
    void findDetailReturnsEmptyWhenNotFound() {
        Optional<Detail> foundDetail = repository.findDetail(UUID.randomUUID());

        assertFalse(foundDetail.isPresent());
    }

    @Test
    void getDetailsReturnsAllAddedDetails() {
        repository.add(detail1);
        repository.add(detail2);

        List<Detail> details = repository.getDetails();

        assertEquals(2, details.size());
        assertTrue(details.contains(detail1));
        assertTrue(details.contains(detail2));
    }

    @Test
    void deleteDetailRemovesDetailFromStorage() {
        repository.add(detail1);
        repository.deleteDetail(detail1.getId());

        Optional<Detail> foundDetail = repository.findDetail(detail1.getId());
        List<Detail> allDetails = repository.getDetails();

        assertFalse(foundDetail.isPresent());
        assertTrue(allDetails.isEmpty());
    }
}