package ru.paus.storage.domain;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.common.domain.BaseEntity;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import jakarta.persistence.*;
@Entity
@Table(name = "cars")
@SQLRestriction("removed = false")
public class Car extends BaseEntity {

    @Getter
    @Column(name = "brand", nullable = false)
    private String brand;

    @Getter
    @Column(name = "model", nullable = false)
    private String model;

    @Setter
    @Getter
    @Column(name = "base_price", nullable = false)
    private Long basePrice;

    @Setter
    @Getter
    @Column(name = "is_available_for_test_drive", nullable = false)
    private boolean availableForTestDrive = false;

    @ManyToMany
    @JoinTable(
            name = "car_base_details",
            joinColumns = @JoinColumn(name = "car_id"),
            inverseJoinColumns = @JoinColumn(name = "detail_id")
    )
    @MapKey(name = "detailCategory")
    private final Map<DetailCategory, Detail> baseDetails = new HashMap<>();

    protected Car() {
    }

    public Car(String brand, String model, Long basePrice) {
        this.brand = brand;
        this.model = model;
        this.basePrice = basePrice;
    }

    public void addDetail(Detail detail) {
        baseDetails.put(detail.getDetailCategory(), detail);
    }

    public Detail getDetailByCategory(DetailCategory category) {
        return baseDetails.get(category);
    }

    public String getCarName() {
        return brand + " " + model;
    }

    public Map<DetailCategory, Detail> getBaseDetails() {
        return Collections.unmodifiableMap(baseDetails);
    }

}