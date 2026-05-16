package ru.paus.storage.domain;

import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLRestriction;
import ru.paus.common.domain.BaseEntity;

import java.util.HashMap;
import java.util.Map;
import jakarta.persistence.*;
import ru.paus.storage.domain.exceptions.IncompatibleComponentException;

@Entity
@Table(name = "details")
@SQLRestriction("removed = false")
public class Detail extends BaseEntity {

    @Getter
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private DetailCategory detailCategory;

    @Getter
    @Setter
    @Column(name = "name", nullable = false)
    private String name;

    @ElementCollection
    @CollectionTable(name = "detail_compatibilities", joinColumns = @JoinColumn(name = "detail_id"))
    @MapKeyColumn(name = "car_name")
    @Column(name = "surcharge")
    private final Map<String, Long> compatibleModelsPrice = new HashMap<>();

    protected Detail() {
    }

    public Detail(DetailCategory detailCategory, String name) {
        this.detailCategory = detailCategory;
        this.name = name;
    }

    public void addCompatible(String carName, Long surcharge) {
        compatibleModelsPrice.put(carName, surcharge);
    }

    public void changeCompatibleSurcharge(String carName, Long surcharge) {
        compatibleModelsPrice.put(carName, surcharge);
    }

    public void removeCompatible(String carName) {
        compatibleModelsPrice.remove(carName);
    }

    public Long getSurcharge(String carName) {
        if (!compatibleModelsPrice.containsKey(carName)) {
            throw new IncompatibleComponentException
                    ("Detail " + name + " is incompatible with model " + carName);
        }
        return compatibleModelsPrice.get(carName);
    }

    public boolean isCompatibleWith(String carName) {
        return compatibleModelsPrice.containsKey(carName);
    }


}