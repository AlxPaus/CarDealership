package ru.paus.infrastructure.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.MapJoin;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import ru.paus.application.services.CarFilter;
import ru.paus.domain.car.Car;
import ru.paus.domain.car.Detail;
import ru.paus.domain.car.DetailCategory;

import java.util.ArrayList;
import java.util.List;

public class CarSpecifications {

    public static Specification<Car> withFilter(CarFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (filter.getBrand() != null && !filter.getBrand().isBlank()) {
                predicates.add(cb.equal(root.get("brand"), filter.getBrand()));
            }
            if (filter.getModel() != null && !filter.getModel().isBlank()) {
                predicates.add(cb.equal(root.get("model"), filter.getModel()));
            }
            if (filter.getMaxPrice() != null && filter.getMaxPrice() > 0) {
                predicates.add(cb.lessThanOrEqualTo(root.get("basePrice"), filter.getMaxPrice()));
            }

            addDetailPredicate(predicates, root, cb, DetailCategory.BODY, filter.getBodyType());
            addDetailPredicate(predicates, root, cb, DetailCategory.FUEL_TYPE, filter.getFuelType());
            addDetailPredicate(predicates, root, cb, DetailCategory.TRANSMISSION, filter.getTransmission());
            addDetailPredicate(predicates, root, cb, DetailCategory.DRIVE_TYPE, filter.getDriveType());
            addDetailPredicate(predicates, root, cb, DetailCategory.COLOR, filter.getColor());

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void addDetailPredicate(List<Predicate> predicates, jakarta.persistence.criteria.Root<Car> root,
                                           jakarta.persistence.criteria.CriteriaBuilder cb,
                                           DetailCategory category, String value) {
        if (value != null && !value.isBlank() && !value.equals("string")) {
            MapJoin<Car, DetailCategory, Detail> detailsJoin = root.joinMap("baseDetails");
            predicates.add(cb.and(
                    cb.equal(detailsJoin.key(), category),
                    cb.equal(detailsJoin.value().get("name"), value)
            ));
        }
    }
}