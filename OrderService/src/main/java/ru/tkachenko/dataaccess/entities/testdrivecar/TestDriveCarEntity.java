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
import ru.tkachenko.dataaccess.entities.BaseInOrderEntity;
import ru.tkachenko.dataaccess.entities.BaseInOrderEntityGeneratedId;
import ru.tkachenko.dataaccess.entities.carinstock.CarInStockInOrderEntity;

@Getter
@NoArgsConstructor
@Entity(name="test_drive_cars")
@Table(name="test_drive_cars")
@Where(clause = "removed = false")
@SQLDelete(sql = "UPDATE test_drive_cars SET removed = true WHERE id = ?")
public class TestDriveCarEntity extends BaseInOrderEntityGeneratedId {
    @Setter
    @OneToOne
    @JoinColumn(name="car_id")
    private CarInStockInOrderEntity testDriveCarInStock;
}
