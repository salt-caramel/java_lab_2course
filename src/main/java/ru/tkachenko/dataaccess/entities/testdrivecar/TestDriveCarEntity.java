package ru.tkachenko.dataaccess.entities.testdrivecar;

import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;
import org.springframework.stereotype.Service;
import ru.tkachenko.dataaccess.entities.BaseEntity;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockEntity;

@Getter
@NoArgsConstructor
@Entity(name="test_drive_cars")
@Table(name="test_drive_cars")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE test_drive_cars SET removed = true WHERE id = ?")
public class TestDriveCarEntity extends BaseEntity {

    @Setter
    @OneToOne
    @JoinColumn(name="car_id")
    private CarInStockEntity testDriveCarInStock;
}
