package ru.tkachenko.dataaccess.entities.cardealershipmanger;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import ru.tkachenko.dataaccess.entities.BaseEntity;

@Getter
@SuperBuilder
@NoArgsConstructor
@Entity(name="car_dealership_managers")
@Table(name="car_dealership_managers")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE car_dealership_managers SET removed = true WHERE id = ?")
public class CarDealershipManagerEntity extends BaseEntity {
    private String name;
}
